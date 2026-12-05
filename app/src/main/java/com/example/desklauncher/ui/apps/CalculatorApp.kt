package com.example.desklauncher.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.desklauncher.DesktopViewModel
import com.example.desklauncher.ui.LocalPal
import com.example.desklauncher.ui.Txt

private val ROWS = listOf(
    listOf("C", "←", "%", "÷"),
    listOf("7", "8", "9", "×"),
    listOf("4", "5", "6", "−"),
    listOf("1", "2", "3", "+"),
    listOf("±", "0", ".", "="),
)

@Composable
fun CalculatorApp(vm: DesktopViewModel) {
    val pal = LocalPal.current
    val calc = vm.calc
    Column(
        Modifier.fillMaxSize().padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .weight(1.2f)
                .clip(RoundedCornerShape(14.dp))
                .background(pal.field)
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.CenterEnd,
        ) {
            val len = calc.display.length
            Txt(
                calc.display,
                size = when {
                    len <= 8 -> 36.sp
                    len <= 11 -> 28.sp
                    else -> 22.sp
                },
                weight = FontWeight.Medium,
                maxLines = 1,
                softWrap = false,
            )
        }
        ROWS.forEach { row ->
            Row(
                Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                row.forEach { k ->
                    val isOp = k in listOf("÷", "×", "−", "+", "=")
                    val bg = when {
                        k == "=" -> pal.accent
                        isOp -> pal.accent.copy(alpha = 0.28f)
                        k == "C" -> pal.danger.copy(alpha = 0.25f)
                        else -> pal.field
                    }
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(12.dp))
                            .background(bg)
                            .clickable { calc.press(k) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Txt(
                            k,
                            size = 20.sp,
                            color = if (k == "=") Color.White else pal.text,
                            weight = FontWeight.Medium,
                        )
                    }
                }
            }
        }
    }
}
