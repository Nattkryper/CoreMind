package dev.coremind.app

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

internal enum class Appearance(val label: Int) {
    SYSTEM(R.string.system), LIGHT(R.string.light), DARK(R.string.dark), BLACK(R.string.black)
}

private val dayPalette = lightColorScheme(
    primary = Color(0xff006956), onPrimary = Color.White,
    primaryContainer = Color(0xffb4f5de), onPrimaryContainer = Color(0xff00382c),
    secondaryContainer = Color(0xffd1f3e7), onSecondaryContainer = Color(0xff00483a),
    background = Color(0xfff6f9f7), surface = Color(0xfff6f9f7),
    onSurface = Color(0xff12221f), onSurfaceVariant = Color(0xff465752),
    surfaceContainer = Color(0xffe8f0ec), surfaceContainerLow = Color.White
)
private val nightPalette = darkColorScheme(
    primary = Color(0xff80dec2), onPrimary = Color(0xff00382c),
    primaryContainer = Color(0xff0d493e), onPrimaryContainer = Color(0xffb4f5de),
    secondaryContainer = Color(0xff194538), onSecondaryContainer = Color(0xffb4f5de),
    background = Color(0xff101816), surface = Color(0xff101816),
    onSurface = Color(0xffe4efeb), onSurfaceVariant = Color(0xffb8c9c3),
    surfaceContainer = Color(0xff23312c), surfaceContainerLow = Color(0xff192521)
)

@Composable
internal fun AppTheme(appearance: Appearance, dynamic: Boolean, content: @Composable (Boolean) -> Unit) {
    val dark = when (appearance) {
        Appearance.SYSTEM -> isSystemInDarkTheme()
        Appearance.LIGHT -> false
        else -> true
    }
    val context = LocalContext.current
    val palette = if (dynamic && Build.VERSION.SDK_INT >= 31) {
        if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else if (dark) nightPalette else dayPalette
    val scheme = if (appearance == Appearance.BLACK) {
        palette.copy(background = Color.Black, surface = Color.Black)
    } else palette
    MaterialTheme(colorScheme = scheme) { content(dark) }
}
