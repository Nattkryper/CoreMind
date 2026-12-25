package dev.coremind.app

import android.content.ActivityNotFoundException
import android.text.format.Formatter
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import java.io.File
import dev.coremind.core.inspectModel
import dev.coremind.core.validSha256
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.ensureActive
import dev.coremind.engine.GenerationSettings

@Composable
internal fun Chat(
    session: LocalSession,
    draft: String,
    edit: (String) -> Unit,
    instructions: String,
    settings: GenerationSettings,
    openModels: () -> Unit
) {
    val model = session.selected
    if (model == null) {
        Surface(Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(28.dp)) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Icon(Icons.Outlined.Layers, null, Modifier.size(40.dp))
                Text(stringResource(R.string.start), style = MaterialTheme.typography.headlineSmall)
                Text(stringResource(R.string.start_info))
                Button(onClick = openModels) { Text(stringResource(R.string.choose)) }
            }
        }
        Panel {
            Title(R.string.privacy)
            Detail(R.string.privacy_info)
        }
        return
    }
    val keyboard = LocalSoftwareKeyboardController.current
    Panel {
        TextButton(onClick = openModels) {
            Icon(Icons.Outlined.Layers, null)
            Spacer(Modifier.width(8.dp))
            Text(model.name, Modifier.weight(1f))
            Icon(Icons.Outlined.ExpandMore, stringResource(R.string.choose))
        }
        Detail(R.string.single_turn)
        BoundedInput(draft, R.string.message, 16384, edit)
        if (!session.busy) {
            Button(onClick = {
                keyboard?.hide()
                session.generate(draft.trim(), instructions, settings)
                edit("")
            }, enabled = draft.isNotBlank()) { Text(stringResource(R.string.send)) }
        }
    }
    if (session.prompt.isNotEmpty()) {
        Panel {
            Title(R.string.you)
            SelectionContainer { Text(session.prompt) }
            TextButton(onClick = { edit(session.prompt) }) { Text(stringResource(R.string.reuse)) }
        }
    }
    if (session.response.isNotEmpty()) {
        Panel {
            Title(R.string.reply)
            SelectionContainer { Text(session.response) }
        }
    }
}

@Composable
internal fun Models(session: LocalSession, chat: () -> Unit) {
    val context = LocalContext.current
    var remove by remember { mutableStateOf<File?>(null) }
    var pickerError by remember { mutableStateOf(false) }
    var expected by rememberSaveable { mutableStateOf("") }
    val valid = expected.isEmpty() || validSha256(expected)
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            session.importModel(uri, expected.ifEmpty { null })
            expected = ""
        }
    }
    Panel {
        Title(R.string.library)
        Detail(R.string.import_info)
        OutlinedTextField(
            value = expected,
            onValueChange = { expected = it.trim().take(65) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !session.busy,
            label = { Text(stringResource(R.string.session_digest)) },
            isError = !valid,
            supportingText = { Text(stringResource(R.string.session_digest_hint)) }
        )
        val free = remember(session.busy, session.models) { context.filesDir.usableSpace }
        Text(stringResource(R.string.free, Formatter.formatShortFileSize(context, free)),
            style = MaterialTheme.typography.labelLarge)
        Button(enabled = !session.busy && valid, onClick = {
            pickerError = false
            try {
                picker.launch(arrayOf("*/*"))
            } catch (_: ActivityNotFoundException) {
                pickerError = true
            }
        }) {
            Icon(Icons.Outlined.Add, null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.import_file))
        }
        if (pickerError) Text(stringResource(R.string.picker_error), color = MaterialTheme.colorScheme.error)
    }
    if (session.models.isEmpty()) Detail(R.string.empty)
    session.models.forEach { model ->
        Panel {
            val architecture by produceState<String?>(null, model) {
                value = withContext(Dispatchers.IO) {
                    try { inspectModel(model) { ensureActive() }.architecture }
                    catch (_: java.io.IOException) { null }
                }
            }
            architecture?.let { Text(it, style = MaterialTheme.typography.labelLarge) }
            Text(model.name, style = MaterialTheme.typography.titleMedium)
            Text(Formatter.formatShortFileSize(context, model.length()))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(enabled = !session.busy, onClick = {
                    session.select(model)
                    chat()
                }) {
                    Text(stringResource(if (model == session.selected) R.string.open_chat else R.string.use))
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { remove = model }, enabled = !session.busy) {
                    Icon(Icons.Outlined.Delete, stringResource(R.string.delete_file, model.name))
                }
            }
        }
    }
    remove?.let { model ->
        AlertDialog(
            onDismissRequest = { remove = null },
            title = { Text(stringResource(R.string.delete_file, model.name)) },
            text = { Detail(R.string.delete_info) },
            confirmButton = {
                TextButton(onClick = { session.delete(model); remove = null }, enabled = !session.busy) {
                    Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { remove = null }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }
}
