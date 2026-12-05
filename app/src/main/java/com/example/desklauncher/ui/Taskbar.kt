package com.example.desklauncher.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.text.format.DateFormat
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.desklauncher.DesktopViewModel
import com.example.desklauncher.model.WinState
import kotlinx.coroutines.delay
import java.util.Date

@Composable
fun Taskbar(vm: DesktopViewModel) {
    val pal = LocalPal.current
    Row(
        Modifier.fillMaxWidth().height(52.dp).background(pal.taskbar).padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StartButton(active = vm.startOpen) { vm.startOpen = !vm.startOpen }
        Spacer(Modifier.width(8.dp))

        Row(
            Modifier.weight(1f).horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            vm.windows.sortedBy { it.id }.forEach { w ->
                key(w.id) {
                    TaskButton(w, active = vm.top === w) { vm.taskbarClick(w) }
                }
            }
        }

        Spacer(Modifier.width(8.dp))
        SystemTray()
    }
}

@Composable
private fun StartButton(active: Boolean, onClick: () -> Unit) {
    val pal = LocalPal.current
    Column(
        Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) pal.accent else pal.field)
            .clickable { onClick() },
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val c = if (active) Color.White else pal.accent
        androidx.compose.foundation.Canvas(Modifier.size(18.dp)) {
            val s = size.width
            val g = s * 0.12f
            val q = (s - g) / 2f
            listOf(Offset(0f, 0f), Offset(q + g, 0f), Offset(0f, q + g), Offset(q + g, q + g)).forEach {
                drawRoundRect(c, it, Size(q, q), CornerRadius(3f, 3f))
            }
        }
    }
}

@Composable
private fun TaskButton(w: WinState, active: Boolean, onClick: () -> Unit) {
    val pal = LocalPal.current
    Row(
        Modifier
            .height(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) pal.accent.copy(alpha = 0.30f) else pal.field)
            .clickable { onClick() }
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Txt(w.kind.glyph, size = 15.sp)
        Spacer(Modifier.width(6.dp))
        Txt(
            w.kind.title,
            size = 12.sp,
            maxLines = 1,
            color = if (w.minimized) pal.sub else pal.text,
            weight = if (active) FontWeight.SemiBold else null,
        )
    }
}

// ---- Heure + batterie ----

private class BatteryInfo(val percent: Int, val charging: Boolean)

private fun readBattery(i: Intent?): BatteryInfo {
    if (i == null) return BatteryInfo(-1, false)
    val level = i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
    val scale = i.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
    val status = i.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
    val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
    return BatteryInfo(if (level >= 0 && scale > 0) level * 100 / scale else -1, charging)
}

@Composable
private fun SystemTray() {
    val pal = LocalPal.current
    val ctx = LocalContext.current

    // Batterie : lecture immédiate (intent "sticky") puis mises à jour par receiver.
    var battery by remember {
        mutableStateOf(
            readBattery(ctx.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)))
        )
    }
    DisposableEffect(ctx) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, i: Intent?) {
                battery = readBattery(i)
            }
        }
        ContextCompat.registerReceiver(
            ctx, receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED), ContextCompat.RECEIVER_NOT_EXPORTED
        )
        onDispose { ctx.unregisterReceiver(receiver) }
    }

    // Heure : une mise à jour par minute, alignée sur le changement de minute.
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(60_000L - now % 60_000L + 50L)
        }
    }
    val timeFmt = remember(ctx) { DateFormat.getTimeFormat(ctx) }
    val dateFmt = remember(ctx) { DateFormat.getDateFormat(ctx) }

    Row(verticalAlignment = Alignment.CenterVertically) {
        if (battery.percent >= 0) {
            Txt(
                (if (battery.charging) "⚡" else "🔋") + " ${battery.percent}%",
                size = 12.sp,
                color = if (!battery.charging && battery.percent <= 15) pal.danger else pal.text,
            )
            Spacer(Modifier.width(10.dp))
        }
        Column(horizontalAlignment = Alignment.End) {
            Txt(timeFmt.format(Date(now)), size = 13.sp, weight = FontWeight.SemiBold, maxLines = 1)
            Txt(dateFmt.format(Date(now)), size = 10.sp, color = pal.sub, maxLines = 1)
        }
    }
}
