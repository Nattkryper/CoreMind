package dev.coremind.app

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.io.IOException

private val Context.preferences by preferencesDataStore("preferences")
private val themeKey = stringPreferencesKey("theme")
private val dynamic = booleanPreferencesKey("dynamic")
private val advanced = booleanPreferencesKey("advanced")
private val protect = booleanPreferencesKey("screen_protection")
private val instructions = stringPreferencesKey("instructions")

// Only keep unsent text across configuration changes. Never serialize it into a saved-state bundle.
internal class Drafts : ViewModel() {
    var message by mutableStateOf("")
    var instructions by mutableStateOf<String?>(null)
}

private enum class Tab(val label: Int, val icon: ImageVector) {
    Chat(R.string.chat, Icons.Outlined.ChatBubbleOutline),
    Models(R.string.models, Icons.Outlined.Layers),
    Assistants(R.string.assistants, Icons.Outlined.Face),
    Performance(R.string.performance, Icons.Outlined.Speed),
    Settings(R.string.settings, Icons.Outlined.Settings)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        setContent {
            var failed by remember { mutableStateOf(false) }
            val flow = remember { preferences.data.catch { error ->
                if (error !is IOException) throw error
                failed = true
                emit(emptyPreferences())
            } }
            val prefs by flow.collectAsState(initial = null)
            val values = prefs
            if (values == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                return@setContent
            }
            val appearance = Appearance.entries.find { it.name == values[themeKey] } ?: Appearance.SYSTEM
            AppTheme(appearance, values[dynamic] == true) { dark ->
                val view = LocalView.current
                SideEffect {
                    WindowCompat.getInsetsController(window, view).apply {
                        isAppearanceLightStatusBars = !dark
                        isAppearanceLightNavigationBars = !dark
                    }
                    if (failed || values[protect] == true) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                    else window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
                val scope = rememberCoroutineScope()
                Shell(values, failed, save = { change ->
                    scope.launch {
                        try {
                            preferences.edit { change(it) }
                        } catch (_: IOException) {
                            failed = true
                        }
                    }
                })
            }
        }
    }
}

@Composable
private fun Shell(
    prefs: Preferences, failed: Boolean, save: ((MutablePreferences) -> Unit) -> Unit,
    session: LocalSession = viewModel(),
    drafts: Drafts = viewModel()
) {
    var tab by rememberSaveable { mutableStateOf(Tab.Chat) }
    val edits = drafts.instructions
    BackHandler(tab != Tab.Chat) { tab = Tab.Chat }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= 600.dp
        val compact = maxWidth < 380.dp || LocalDensity.current.fontScale > 1.15f
        val keyboard = LocalSoftwareKeyboardController.current
        Scaffold(
            modifier = Modifier.imePadding(),
            floatingActionButton = {
                if (session.busy) ExtendedFloatingActionButton(onClick = { session.stop() }) {
                    Icon(Icons.Outlined.Stop, null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.stop))
                }
            },
            bottomBar = {
                if (!wide) NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Tab.entries.forEach { page ->
                        NavigationBarItem(
                            selected = tab == page,
                            onClick = { keyboard?.hide(); tab = page },
                            icon = { Icon(page.icon, if (compact) stringResource(page.label) else null) },
                            label = if (compact) null else {
                                { Text(stringResource(page.label), style = MaterialTheme.typography.labelSmall) }
                            }
                        )
                    }
                }
            }
        ) { insets ->
            Row(Modifier.padding(insets).fillMaxSize()) {
                if (wide) NavigationRail(windowInsets = WindowInsets(0,0,0,0)) {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        Tab.entries.forEach { page ->
                            NavigationRailItem(
                                selected = tab == page,
                                onClick = { keyboard?.hide(); tab = page },
                                icon = { Icon(page.icon, null) },
                                label = { Text(stringResource(page.label)) }
                            )
                        }
                    }
                }
                Box(Modifier.weight(1f), contentAlignment = Alignment.TopCenter) {
                    val scroll = key(tab) { rememberScrollState() }
                    Column(
                        Modifier.widthIn(max = 720.dp).fillMaxWidth()
                            .verticalScroll(scroll).padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(painterResource(R.drawable.ic_launcher), null, Modifier.size(38.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(stringResource(R.string.app_name), Modifier.weight(1f),
                                style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Surface(color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(50)) {
                                Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.Lock, null, Modifier.size(14.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(stringResource(R.string.local), style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                        Text(stringResource(tab.label), Modifier.semantics { heading() },
                            style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                        if (failed) Text(stringResource(R.string.preferences_error), color = MaterialTheme.colorScheme.error)
                        if (tab == Tab.Chat || tab == Tab.Models) {
                            if (session.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                            if (session.status.isNotBlank()) SelectionContainer { Text(session.status) }
                        }
                        val prompt = prefs[instructions].orEmpty()
                        when (tab) {
                            Tab.Chat -> Chat(session, drafts.message, { drafts.message = it }, prompt, prefs.sampling()) { tab = Tab.Models }
                            Tab.Models -> Models(session) { tab = Tab.Chat }
                            Tab.Performance -> Performance(prefs[advanced] == true)
                            Tab.Assistants -> Panel {
                                Title(R.string.personal)
                                Detail(R.string.instructions_info)
                                BoundedInput(
                                    value = edits ?: prompt,
                                    label = R.string.instructions,
                                    limit = 4096
                                ) { drafts.instructions = it }
                                Button(enabled = edits != null && edits != prompt, onClick = {
                                    val updated = edits.orEmpty()
                                    save { it[instructions] = updated }
                                }) { Text(stringResource(R.string.save)) }
                                if (edits == prompt && !failed) Detail(R.string.saved)
                            }
                            Tab.Settings -> {
                                Panel {
                                    Title(R.string.appearance)
                                    Column(Modifier.selectableGroup()) {
                                        Appearance.entries.forEach { mode ->
                                            val selected = (prefs[themeKey] ?: Appearance.SYSTEM.name) == mode.name
                                            Row(
                                                Modifier.fillMaxWidth().selectable(selected, role = Role.RadioButton,
                                                    onClick = { save { it[themeKey] = mode.name } }).heightIn(min = 48.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                RadioButton(selected, null)
                                                Spacer(Modifier.width(14.dp))
                                                Text(stringResource(mode.label))
                                            }
                                        }
                                    }
                                    if (Build.VERSION.SDK_INT >= 31) {
                                        Toggle(R.string.dynamic, prefs[dynamic] == true) { value -> save { it[dynamic] = value } }
                                    }
                                }
                                Panel {
                                    Toggle(R.string.protect, prefs[protect] == true) { value -> save { it[protect] = value } }
                                    Toggle(R.string.advanced, prefs[advanced] == true) { value -> save { it[advanced] = value } }
                                    Detail(R.string.advanced_info)
                                }
                                if (prefs[advanced] == true) Sampling(prefs, save)
                            }
                        }
                        if (session.busy) Spacer(Modifier.height(80.dp))
                    }
                }
            }
        }
    }
}

@Composable
internal fun BoundedInput(value: String, label: Int, limit: Int, edit: (String) -> Unit) {
    var rejected by remember(value) { mutableStateOf(false) }
    OutlinedTextField(
        value = value,
        onValueChange = {
            rejected = it.length > limit
            if (!rejected) edit(it)
        },
        label = { Text(stringResource(label)) },
        modifier = Modifier.fillMaxWidth(),
        minLines = 3, maxLines = 8,
        isError = rejected,
        supportingText = {
            if (rejected) Text(stringResource(R.string.limit, limit))
            else if (value.length >= limit * 0.8) Text("${value.length} / $limit")
        }
    )
}

@Composable
internal fun Panel(content: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable
internal fun Title(label: Int) = Text(stringResource(label),
    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

@Composable
internal fun Detail(label: Int) = Text(stringResource(label), color = MaterialTheme.colorScheme.onSurfaceVariant)

@Composable
private fun Toggle(label: Int, checked: Boolean, change: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().toggleable(checked, role = Role.Switch, onValueChange = change),
        verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(label), Modifier.weight(1f))
        Switch(checked, null)
    }
}
