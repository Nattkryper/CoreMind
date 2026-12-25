package dev.coremind.core

import java.io.DataInputStream
import java.io.EOFException
import java.io.File

data class ModelInfo(val architecture: String, val tensors: Int)

/** Preflight for little-endian, single-part decoder files. The engine validates tensor types and weights. */
fun inspectModel(file: File, checkpoint: () -> Unit = {}): ModelInfo {
    try {
        return DataInputStream(file.inputStream().buffered(65536)).use {
            Reader(it, file.length(), checkpoint).read()
        }
    } catch (_: EOFException) {
        throw InvalidModel()
    }
}

private class Reader(val input: DataInputStream, val size: Long, val checkpoint: () -> Unit) {
    private var pos = 0L
    private fun checkValue(valid: Boolean) { if (!valid) throw InvalidModel() }
    private fun advance(n: Long) {
        checkValue(n >= 0 && n <= minOf(size, 256L shl 20) - pos)
        pos += n
    }
    private fun int(): Int { advance(4); return Integer.reverseBytes(input.readInt()) }
    private fun long(): Long { advance(8); return java.lang.Long.reverseBytes(input.readLong()) }
    private fun skip(n: Long) {
        advance(n)
        if (input.skipBytes(n.toInt()) != n.toInt()) throw InvalidModel()
    }
    private fun text(): String {
        val n = long()
        checkValue(n in 1..1024L)
        advance(n)
        return ByteArray(n.toInt()).also { input.readFully(it) }.decodeToString()
    }
    private fun skipValues(type: Int, count: Long) {
        checkValue(count in 0..16_777_216L)
        when (type) {
            0, 1, 7 -> skip(count)
            2, 3 -> skip(count * 2)
            4, 5, 6 -> skip(count * 4)
            10, 11, 12 -> skip(count * 8)
            8 -> {
                checkValue(count <= 2_000_000)
                repeat(count.toInt()) {
                    if (it % 1024 == 0) checkpoint()
                    skip(long())
                }
            }
            else -> throw InvalidModel()
        }
    }
    fun read(): ModelInfo {
        checkValue(int() == 0x46554747 && int() in 2..3)
        val tensors = long()
        val entries = long()
        checkValue(tensors in 1..500_000L && entries in 1..100_000L)
        var architecture: String? = null
        var alignment = 32
        repeat(entries.toInt()) {
            checkpoint()
            val key = text()
            val type = int()
            when (key) {
                "general.architecture" -> {
                    checkValue(type == 8 && architecture == null)
                    architecture = text()
                    checkValue(architecture!!.matches(Regex("[a-zA-Z0-9_.-]{1,128}")))
                }
                "general.alignment" -> {
                    checkValue(type == 4)
                    alignment = int()
                    checkValue(alignment in 1..65536 && alignment.countOneBits() == 1)
                }
                "split.count" -> {
                    checkValue(type == 2)
                    advance(2)
                    checkValue(java.lang.Short.reverseBytes(input.readShort()).toInt() == 1)
                }
                else -> if (type == 9) skipValues(int(), long()) else skipValues(type, 1)
            }
        }
        var maxOffset = 0L
        repeat(tensors.toInt()) {
            checkpoint()
            text()
            val rank = int()
            checkValue(rank in 1..4)
            var elements = 1L
            repeat(rank) {
                val dim = long()
                checkValue(dim in 1..(Long.MAX_VALUE / 8 / elements))
                elements *= dim
            }
            checkValue(int() in 0..143)
            val offset = long()
            checkValue(offset >= 0 && offset % alignment == 0L)
            maxOffset = maxOf(maxOffset, offset)
        }
        val start = (pos + alignment - 1) / alignment * alignment
        checkValue(maxOffset < size - start)
        return ModelInfo(architecture ?: throw InvalidModel(), tensors.toInt())
    }
}
