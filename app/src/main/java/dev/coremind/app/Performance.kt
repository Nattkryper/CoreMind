package dev.coremind.app

import android.app.ActivityManager
import android.content.Context
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import android.text.format.Formatter
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource

private data class Reading(
    val free: Long, val total: Long, val battery: Int, val thermal: Int?, val powerSaver: Boolean
)

private fun Context.readDevice(): Reading {
    val memory = ActivityManager.MemoryInfo()
    getSystemService(ActivityManager::class.java)!!.getMemoryInfo(memory)
    val battery = getSystemService(BatteryManager::class.java)!!
    val power = getSystemService(PowerManager::class.java)!!
    return Reading(
        memory.availMem, memory.totalMem,
        battery.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY),
        if (Build.VERSION.SDK_INT >= 29) power.currentThermalStatus else null,
        power.isPowerSaveMode
    )
}

@Composable
internal fun Performance(advanced: Boolean) {
    val context = LocalContext.current
    var reading by remember { mutableStateOf(context.readDevice()) }
    Panel {
        Title(R.string.available)
        Text(Formatter.formatShortFileSize(context, reading.free),
            style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary)
        LinearProgressIndicator(
            progress = { (reading.free.toFloat() / reading.total.coerceAtLeast(1)).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth()
        )
        Text(stringResource(R.string.total, Formatter.formatShortFileSize(context, reading.total)))
        Detail(R.string.memory_note)
    }
    Panel {
        Title(R.string.device)
        if (reading.battery in 0..100) Text(stringResource(R.string.battery, reading.battery))
        Detail(if (reading.powerSaver) R.string.saver_on else R.string.saver_off)
        if (advanced) {
            Text(stringResource(R.string.cpu, Runtime.getRuntime().availableProcessors()))
            Text(Build.SUPPORTED_ABIS.joinToString())
            reading.thermal?.let { Text(stringResource(R.string.thermal, it)) }
        }
        OutlinedButton(onClick = { reading = context.readDevice() }) { Text(stringResource(R.string.refresh)) }
    }
}
