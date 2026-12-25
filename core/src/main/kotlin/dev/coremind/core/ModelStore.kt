package dev.coremind.core

import java.io.*
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import java.security.MessageDigest

class InvalidModel : IOException()
class StorageFull : IOException()
class ChecksumMismatch : IOException()

fun validSha256(value: String) = value.matches(Regex("[A-Fa-f0-9]{64}"))

/** Single writer. Never interpret a provider's display name as a path. */
class ModelStore(private val directory: File, private val free: () -> Long = { directory.usableSpace }) {
    fun list() = directory.listFiles().orEmpty().filter { it.isFile && it.extension == "gguf" }
        .sortedByDescending { it.lastModified() }

    fun import(source: InputStream, name: String, expected: String? = null, progress: (Long) -> Unit): File {
        if (expected != null && !validSha256(expected)) throw ChecksumMismatch()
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
            val digest = hash.digest().joinToString("") { "%02x".format(it) }
            if (expected != null && !digest.equals(expected, ignoreCase = true)) throw ChecksumMismatch()
            inspectModel(temp) { progress(total) }
            val suffix = "-" + digest.take(24) + ".gguf"
            list().firstOrNull { it.name.endsWith(suffix) }?.let { existing ->
                // A filename fingerprint alone cannot establish integrity after storage corruption.
                if (expected != null) {
                    existing.inputStream().use { stream ->
                        val block = ByteArray(512 * 1024)
                        while (true) {
                            val n = stream.read(block)
                            if (n < 0) break
                            hash.update(block, 0, n)
                            progress(total)
                        }
                    }
                    if (hash.digest().joinToString("") { "%02x".format(it) } != digest) throw ChecksumMismatch()
                }
                return existing
            }
            val label = name.take(128).removeSuffix(".gguf").replace(Regex("[^a-zA-Z0-9._-]"), "_")
                .trim('.').take(64).ifBlank { "model" }
            return Files.move(temp.toPath(), File(directory, label + suffix).toPath()).toFile()
        } finally {
            temp.delete()
        }
    }
}
