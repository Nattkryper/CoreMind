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
    private val bytes = ByteBuffer.allocate(160).order(ByteOrder.LITTLE_ENDIAN)
        .putInt(0x46554747).putInt(3).putLong(1).putLong(1)
        .putLong(20).put("general.architecture".encodeToByteArray()).putInt(8)
        .putLong(5).put("llama".encodeToByteArray())
        .putLong(1).put(65.toByte()).putInt(1).putLong(1).putInt(0).putLong(0).array()

    @Test fun readsMetadata() {
        val f = dir.newFile().apply { writeBytes(bytes) }
        assertEquals(ModelInfo("llama", 1), inspectModel(f))
    }

    @Test fun rejectsBadMetadataAndMissingTensorData() {
        val f = dir.newFile()
        for (bad in listOf(bytes.copyOf(128), bytes.clone().apply { this[24] = -1 },
            bytes.clone().apply { this[52] = 99 }, bytes.clone().apply { this[78] = 0 })) {
            f.writeBytes(bad)
            assertThrows(InvalidModel::class.java) { inspectModel(f) }
        }
    }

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
