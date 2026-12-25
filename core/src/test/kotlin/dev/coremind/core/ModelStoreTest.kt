package dev.coremind.core

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.CancellationException
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ModelStoreTest {
    @get:Rule val dir = TemporaryFolder()
    private val bytes = ByteBuffer.allocate(128).order(ByteOrder.LITTLE_ENDIAN)
        .putInt(0x46554747).putInt(3).putLong(1).putLong(5).array()

    @Test fun rejectsTruncatedOrUnsupportedHeaders() {
        for (bad in listOf(bytes.take(24).toByteArray(), byteArrayOf(), ByteArray(64),
            bytes.clone().apply { this[4] = 4 }, bytes.clone().apply { this[15] = -1 })) {
            assertThrows(InvalidModel::class.java) {
                ModelStore(dir.root).import(bad.inputStream(), "bad") {}
            }
        }
        assertEquals(0, dir.root.list()!!.size)
    }

    @Test fun containsNamesAndDeduplicatesAfterRestart() {
        val file = ModelStore(dir.root).import(bytes.inputStream(), "../../a.gguf") {}
        assertEquals(dir.root.canonicalFile, file.canonicalFile.parentFile)
        assertArrayEquals(bytes, file.readBytes())
        val reopened = ModelStore(dir.root)
        assertEquals(file, reopened.import(bytes.inputStream(), "another") {})
        assertEquals(listOf(file), reopened.list())
    }

    @Test fun rollsBackLowSpace() {
        assertThrows(StorageFull::class.java) {
            ModelStore(dir.root) { 0 }.import(bytes.inputStream(), "test") {}
        }
        assertEquals(0, dir.root.list()!!.size)
    }

    @Test fun cancellationRemovesPartialCopy() {
        assertThrows(CancellationException::class.java) {
            ModelStore(dir.root).import(bytes.inputStream(), "test") { throw CancellationException() }
        }
        assertEquals(0, dir.root.list()!!.size)
    }
}
