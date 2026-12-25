package dev.coremind.engine

import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Assume.assumeTrue
import org.junit.Test

class NativeLifecycleTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val engine = LlamaEngine(context)

    @Test fun nativeRejectsTruncatedModelRepeatedly() = runBlocking {
        val file = File.createTempFile("broken", ".gguf", context.cacheDir)
        try {
            file.writeBytes(ByteBuffer.allocate(24).order(ByteOrder.LITTLE_ENDIAN)
                .put("GGUF".encodeToByteArray()).putInt(3).putLong(1).putLong(1).array())
            repeat(3) {
                try {
                    engine.generate(file, "Hello").toList()
                    fail("Native load accepted a truncated file")
                } catch (error: InferenceException) {
                    assertEquals(Failure.INVALID_MODEL, error.reason)
                }
            }
        } finally {
            file.delete()
        }
    }

    @Test fun cancellationAndReloadWithProvisionedModel() = runBlocking {
        val file = File(context.filesDir, "fixture.gguf")
        assumeTrue("Supply a small, licensed GGUF in files/fixture.gguf", file.isFile)
        val flow = engine.generate(file, "Count from one to ten.", GenerationSettings(
            threads = 4, maxTokens = 16, seed = 42
        ))
        val first = flow.first()
        val text = flow.toList()
        assertTrue(text.size > 1 && text.joinToString("").isNotBlank())
        assertEquals(first, text.first())
        assertEquals(text, flow.toList())
    }
}
