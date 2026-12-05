package com.example.desklauncher.ui.apps

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.desklauncher.ui.LocalPal
import com.example.desklauncher.ui.Txt
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun ClockApp() {
    val pal = LocalPal.current
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000L - now % 1000L + 5L)
        }
    }
    val timeFmt = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
    val dateFmt = remember { SimpleDateFormat("EEEE d MMMM yyyy", Locale.getDefault()) }
    val cal = Calendar.getInstance().apply { timeInMillis = now }
    val h = cal.get(Calendar.HOUR) + cal.get(Calendar.MINUTE) / 60f
    val m = cal.get(Calendar.MINUTE) + cal.get(Calendar.SECOND) / 60f
    val s = cal.get(Calendar.SECOND).toFloat()

    Column(
        Modifier.fillMaxSize().padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Canvas(Modifier.weight(1f).fillMaxWidth()) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val r = min(size.width, size.height) / 2f - 4.dp.toPx()
            drawCircle(pal.field, radius = r, center = c)
            for (i in 0 until 12) {
                val a = Math.toRadians(i * 30.0)
                val inner = r * (if (i % 3 == 0) 0.82f else 0.9f)
                drawLine(
                    pal.sub,
                    Offset(c.x + sin(a).toFloat() * inner, c.y - cos(a).toFloat() * inner),
                    Offset(c.x + sin(a).toFloat() * r * 0.96f, c.y - cos(a).toFloat() * r * 0.96f),
                    strokeWidth = (if (i % 3 == 0) 3.dp else 1.5.dp).toPx(),
                    cap = StrokeCap.Round,
                )
            }
            fun hand(deg: Float, len: Float, width: Float, color: androidx.compose.ui.graphics.Color) {
                val a = Math.toRadians(deg.toDouble())
                drawLine(
                    color, c,
                    Offset(c.x + sin(a).toFloat() * r * len, c.y - cos(a).toFloat() * r * len),
                    strokeWidth = width, cap = StrokeCap.Round,
                )
            }
            hand(h * 30f, 0.5f, 5.dp.toPx(), pal.text)
            hand(m * 6f, 0.75f, 3.dp.toPx(), pal.text)
            hand(s * 6f, 0.85f, 1.5.dp.toPx(), pal.accent)
            drawCircle(pal.accent, radius = 5.dp.toPx(), center = c)
        }
        Txt(timeFmt.format(Date(now)), size = 30.sp, weight = FontWeight.SemiBold, maxLines = 1)
        Txt(
            dateFmt.format(Date(now)).replaceFirstChar { it.uppercase() },
            size = 13.sp, color = pal.sub, maxLines = 1,
        )
    }
}
