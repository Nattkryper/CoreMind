package dev.coremind.app

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.datastore.preferences.core.*
import dev.coremind.engine.GenerationSettings
import java.text.NumberFormat

private val threadsKey = intPreferencesKey("threads")
private val contextKey = intPreferencesKey("context")
private val outputKey = intPreferencesKey("output")
private val temperatureKey = floatPreferencesKey("temperature")
private val topKKey = intPreferencesKey("top_k")
private val topPKey = floatPreferencesKey("top_p")
private val minPKey = floatPreferencesKey("min_p")
private val repetitionKey = floatPreferencesKey("repetition")
private val defaults = GenerationSettings()
private val cpus get() = Runtime.getRuntime().availableProcessors().coerceIn(1, 32)

internal fun Preferences.sampling(): GenerationSettings {
    val length = (this[contextKey] ?: defaults.contextLength).coerceIn(512, 8192)
    return runCatching {
        defaults.copy(
            threads = (this[threadsKey] ?: defaults.threads).coerceIn(1, cpus),
            contextLength = length,
            maxTokens = (this[outputKey] ?: defaults.maxTokens).coerceIn(1, length / 2),
            temperature = this[temperatureKey] ?: defaults.temperature,
            topK = this[topKKey] ?: defaults.topK,
            topP = this[topPKey] ?: defaults.topP,
            minP = this[minPKey] ?: defaults.minP,
            repetitionPenalty = this[repetitionKey] ?: defaults.repetitionPenalty
        )
    }.getOrDefault(defaults)
}

@Composable
internal fun Sampling(prefs: Preferences, save: ((MutablePreferences) -> Unit) -> Unit) {
    val settings = prefs.sampling()
    Panel {
        Title(R.string.generation)
        Detail(R.string.generation_info)
        with(settings) {
            if (cpus > 1) Choice(R.string.threads, threads, (1..cpus).toList()) { value ->
                save { it[threadsKey] = value }
            }
            Choice(R.string.context_size, contextLength, listOf(512, 1024, 2048, 4096, 8192)) { value ->
                save {
                    it[contextKey] = value
                    it[outputKey] = maxTokens.coerceAtMost(value / 2)
                }
            }
            Choice(R.string.output, maxTokens, listOf(32, 64, 128, 256, 512, 1024, 2048).filter { it <= contextLength / 2 }) { value ->
                save { it[outputKey] = value }
            }
            Choice(R.string.temperature, temperature, (0..20).map { it / 10f }) { value ->
                save { it[temperatureKey] = value }
            }
            Choice(R.string.top_k, topK, listOf(1, 10, 20, 40, 60, 80, 100, 128, 256)) { value ->
                save { it[topKKey] = value }
            }
            Choice(R.string.top_p, topP, listOf(.5f, .75f, .85f, .9f, .95f, .98f, 1f)) { value ->
                save { it[topPKey] = value }
            }
            Choice(R.string.min_p, minP, listOf(0f, .01f, .02f, .05f, .1f, .15f, .2f)) { value ->
                save { it[minPKey] = value }
            }
            Choice(R.string.repetition, repetitionPenalty, listOf(1f, 1.05f, 1.1f, 1.15f, 1.2f, 1.3f, 1.5f)) { value ->
                save { it[repetitionKey] = value }
            }
        }
        OutlinedButton(onClick = {
            save {
                it.remove(threadsKey)
                it.remove(contextKey)
                it.remove(outputKey)
                it.remove(temperatureKey)
                it.remove(topKKey)
                it.remove(topPKey)
                it.remove(minPKey)
                it.remove(repetitionKey)
            }
        }) { Text(stringResource(R.string.reset_generation)) }
    }
}

@Composable
private fun <T : Number> Choice(label: Int, selected: T, values: List<T>, choose: (T) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val format = NumberFormat.getNumberInstance()
    Box {
        TextButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(label), Modifier.weight(1f))
            Text(format.format(selected))
            Icon(Icons.Outlined.ExpandMore, null)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            values.forEach { value ->
                DropdownMenuItem(
                    text = { Text(format.format(value)) },
                    onClick = {
                        expanded = false
                        choose(value)
                    }
                )
            }
        }
    }
}
