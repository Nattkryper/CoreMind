package dev.coremind.core

import java.io.*
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import java.security.MessageDigest

class InvalidModel : IOException()
class StorageFull : IOException()

/** Single writer. Never interpret a provider's display name as a path. */
class ModelStore(private val directory: File, private val free: () -> Long = { directory.usableSpace }) {
    fun list() = directory.listFiles().orEmpty().filter { it.isFile && it.extension == "gguf" }
        .sortedByDescending { it.lastModified() }

    fun import(source: InputStream, name: String, progress: (Long) -> Unit): File {
        if (!directory.isDirectory && !directory.mkdirs()) throw IOException()
        val temp = File.createTempFile("model", ".part", directory)
        try {
            val input = DataInputStream(source.buffered())
            val header = ByteArray(24)
            try { input.readFully(header) } catch (_: EOFException) { throw InvalidModel() }
            val fields = ByteBuffer.wrap(header).order(ByteOrder.LITTLE_ENDIAN)
            if (fields.int != 0x46554747 || fields.int !in 2..3 ||
                fields.long !in 1..500_000L || fields.long !in 1..100_000L) throw InvalidModel()
            val hash = MessageDigest.getInstance("SHA-256")
            var total = 0L
            temp.outputStream().use { output ->
                fun append(bytes: ByteArray, size: Int) {
                    if (free() < size + 32L * 1024 * 1024) throw StorageFull()
                    output.write(bytes, 0, size)
                    hash.update(bytes, 0, size)
                    total += size
                    progress(total)
                }
                append(header, header.size)
                val buffer = ByteArray(512 * 1024)
                while (true) {
                    val n = input.read(buffer)
                    if (n == -1) break
                    if (n == 0) throw IOException()
                    append(buffer, n)
                }
                if (total <= header.size) throw InvalidModel()
                output.fd.sync()
            }
            inspectModel(temp) { progress(total) }
            val suffix = "-" + hash.digest().take(12).joinToString("") { "%02x".format(it) } + ".gguf"
            list().firstOrNull { it.name.endsWith(suffix) }?.let { return it }
            val label = name.take(128).removeSuffix(".gguf").replace(Regex("[^a-zA-Z0-9._-]"), "_")
                .trim('.').take(64).ifBlank { "model" }
            return Files.move(temp.toPath(), File(directory, label + suffix).toPath()).toFile()
        } finally {
            temp.delete()
        }
    }
}
