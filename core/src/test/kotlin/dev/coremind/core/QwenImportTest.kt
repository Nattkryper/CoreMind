package dev.coremind.core

import java.io.File
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class QwenImportTest {
    @get:Rule val dir = TemporaryFolder()

    @Test fun verifiesKnownQwenFixture() {
        val file = File(requireNotNull(System.getProperty("fixture")))
        val store = ModelStore(dir.root)
        val expected = "74a4da8c9fdbcd15bd1f6d01d621410d31c6fc00986f5eb687824e7b93d7a9db"
        val copy = file.inputStream().use { store.import(it, file.name, expected) {} }
        assertTrue(copy.name.endsWith("-74a4da8c9fdbcd15bd1f6d01.gguf"))
        assertEquals(491400032L, copy.length())
        val info = inspectModel(copy)
        assertEquals("qwen2", info.architecture)
        assertTrue(info.tensors > 100)
        println(info)
    }
}
