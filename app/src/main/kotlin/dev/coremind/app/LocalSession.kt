package dev.coremind.app

import android.app.Application
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.coremind.core.*
import dev.coremind.engine.*
import java.io.File
import java.io.IOException
import kotlinx.coroutines.*

class LocalSession(private val app: Application) : AndroidViewModel(app) {
    private val store = ModelStore(File(app.noBackupFilesDir, "models"))
    private val engine: InferenceEngine = LlamaEngine(app)
    private var task: Job? = null
    var models by mutableStateOf(store.list())
        private set
    var selected by mutableStateOf(models.firstOrNull())
        private set
    var prompt by mutableStateOf("")
        private set
    var response by mutableStateOf("")
        private set
    var status by mutableStateOf("")
        private set
    var busy by mutableStateOf(false)
        private set

    private fun runTask(initial: Int, action: suspend () -> Unit) {
        if (busy) return
        busy = true
        status = app.getString(initial)
        task = viewModelScope.launch {
            try {
                action()
            } catch (e: CancellationException) {
                status = app.getString(R.string.session_stop)
                throw e
            } catch (e: Exception) {
                status = app.getString(when (e) {
                    is StorageFull -> R.string.session_space
                    is InvalidModel -> R.string.session_bad
                    is ChecksumMismatch -> R.string.session_digest_error
                    is InferenceException -> when (e.reason) {
                        Failure.LOW_MEMORY -> R.string.session_ram
                        Failure.CONTEXT_LIMIT -> R.string.session_context
                        Failure.INVALID_MODEL -> R.string.session_bad
                        Failure.GENERATION -> R.string.session_failed
                    }
                    is IOException, is SecurityException -> R.string.session_io
                    else -> R.string.session_failed
                })
            } catch (_: UnsatisfiedLinkError) {
                status = app.getString(R.string.session_failed)
            } finally {
                busy = false
            }
        }
    }

    fun importModel(uri: Uri, expected: String?) = runTask(R.string.session_copy) {
        val file = withContext(Dispatchers.IO) {
            if (uri.scheme != "content") throw IOException()
            val resolver = app.contentResolver
            val name = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { if (it.moveToFirst()) it.getString(0) else null } ?: "model"
            resolver.openInputStream(uri)?.use { source ->
                store.import(source, name, expected) { ensureActive() }
            } ?: throw IOException()
        }
        models = store.list()
        selected = file
        status = app.getString(if (expected == null) R.string.session_ready else R.string.session_verified)
    }

    fun select(file: File) {
        if (busy || file !in models) return
        selected = file
        status = ""
    }

    fun delete(file: File) {
        if (busy || file !in models) return
        status = if (file.delete()) "" else app.getString(R.string.session_io)
        models = store.list()
        if (selected !in models) selected = models.firstOrNull()
    }

    fun generate(message: String, instructions: String, settings: GenerationSettings = GenerationSettings()) {
        val model = selected ?: return
        if (message.isBlank()) return
        runTask(R.string.session_load) {
            prompt = message
            response = ""
            val input = listOf(instructions.trim(), message).filter { it.isNotEmpty() }.joinToString("\n\n")
            engine.generate(model, input, settings).collect {
                status = ""
                response += it
            }
            if (response.isBlank()) status = app.getString(R.string.session_empty)
        }
    }

    fun stop() { task?.cancel() }
}
