package dev.coremind.engine

import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class InferenceTest {
    @get:Rule val temp = TemporaryFolder()

    @Test fun rejectsBrokenOrUnboundedHeaders() {
        val file = temp.newFile()
        fun header(version: Int, count: Long) {
            file.writeBytes(ByteBuffer.allocate(24).order(ByteOrder.LITTLE_ENDIAN)
                .put("GGUF".encodeToByteArray()).putInt(version).putLong(count).putLong(1).array())
        }
        assertThrows(InferenceException::class.java) { checkHeader(file) }
        header(3, Long.MAX_VALUE)
        assertThrows(InferenceException::class.java) { checkHeader(file) }
        header(1, 1)
        assertThrows(InferenceException::class.java) { checkHeader(file) }
        header(3, 1)
        checkHeader(file)
    }

    @Test fun reservesHeadroomBeforeLoading() {
        assertEquals(500L, cacheBudget(1000, 200, 250))
        assertEquals(250L, cacheBudget(1000, 500, 250))
        val error = assertThrows(InferenceException::class.java) { cacheBudget(1000, 200, 750) }
        assertEquals(Failure.LOW_MEMORY, error.reason)
    }

    @Test fun validatesSamplerInputs() {
        assertThrows(IllegalArgumentException::class.java) { GenerationSettings(temperature = Float.NaN) }
        assertThrows(IllegalArgumentException::class.java) { GenerationSettings(topP = 0f) }
        assertThrows(IllegalArgumentException::class.java) { GenerationSettings(maxTokens = 2048) }
        assertThrows(IllegalArgumentException::class.java) { GenerationSettings(threads = 0) }
        GenerationSettings(seed = 7, temperature = 0f)
    }

    @Test fun joinsUnicodeAcrossTokens() {
        val decoder = PieceDecoder()
        val text = "blåbær 🫐"
        val result = text.encodeToByteArray().joinToString("") { decoder.decode(byteArrayOf(it)) }
        assertEquals(text, result)
        assertEquals("", decoder.decode(byteArrayOf(0xf0.toByte())))
        assertEquals("\ufffd", decoder.decode(byteArrayOf(), final = true))
    }
}
