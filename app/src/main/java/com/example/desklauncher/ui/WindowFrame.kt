package com.example.desklauncher.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.desklauncher.model.WinState
import kotlin.math.max
import kotlin.math.roundToInt

private fun Float.clampTo(lo: Float, hi: Float) = coerceIn(lo, max(lo, hi))

/**
 * Fenêtre interne : déplaçable (barre de titre), redimensionnable (coin bas-droit),
 * réduire / agrandir / fermer. Toucher n'importe où → premier plan.
 *
 * Quand elle est réduite, elle reste composée (l'état de l'app est conservé)
 * mais n'est ni mesurée, ni dessinée, ni touchable → coût quasi nul.
 */
@Composable
fun WindowFrame(
    win: WinState,
    area: IntSize,
    isTop: Boolean,
    onFocus: () -> Unit,
    onMinimize: () -> Unit,
    onMaximize: () -> Unit,
    onClose: () -> Unit,
    content: @Composable () -> Unit,
) {
    val pal = LocalPal.current
    val density = LocalDensity.current
    val shape = RoundedCornerShape(if (win.maximized) 0.dp else 14.dp)
    val minW = with(density) { 240.dp.toPx() }
    val minH = with(density) { 200.dp.toPx() }
    val keepVisible = with(density) { 90.dp.toPx() }
    val titleH = 40.dp
    val titleHPx = with(density) { titleH.toPx() }

    Layout(
        modifier = Modifier
            .offset { if (win.maximized) IntOffset.Zero else IntOffset(win.x.roundToInt(), win.y.roundToInt()) }
            .pointerInput(win) {
                // Passe "Initial" : on observe le toucher sans le consommer, puis on passe au premier plan.
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    onFocus()
                }
            },
        content = {
            Box(Modifier.fillMaxSize()) {
                Column(
                    Modifier
                        .fillMaxSize()
                        .shadow(if (win.maximized) 0.dp else if (isTop) 14.dp else 4.dp, shape)
                        .clip(shape)
                        .background(pal.window)
                        .border(1.dp, if (isTop) pal.accent.copy(alpha = 0.7f) else pal.border, shape)
                ) {
                    // ---- Barre de titre ----
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(titleH)
                            .background(pal.title)
                            .pointerInput(win) { detectTapGestures(onDoubleTap = { onMaximize() }) }
                            .pointerInput(win, area) {
                                detectDragGestures { change, drag ->
                                    change.consume()
                                    if (!win.maximized) {
                                        win.x = (win.x + drag.x).clampTo(-win.w + keepVisible, area.width - keepVisible)
                                        win.y = (win.y + drag.y).clampTo(0f, area.height - titleHPx)
                                    }
                                }
                            }
                            .padding(start = 12.dp, end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Txt(win.kind.glyph, size = 15.sp)
                        Spacer(Modifier.width(8.dp))
                        Txt(
                            win.kind.title,
                            modifier = Modifier.weight(1f),
                            size = 13.sp,
                            maxLines = 1,
                        )
                        WinButton("–", pal.field, pal.text, onMinimize)
                        Spacer(Modifier.width(6.dp))
                        WinButton(if (win.maximized) "❐" else "□", pal.field, pal.text, onMaximize)
                        Spacer(Modifier.width(6.dp))
                        WinButton("×", pal.danger, androidx.compose.ui.graphics.Color.White, onClose)
                    }
                    // ---- Contenu de la mini-app ----
                    Box(Modifier.weight(1f).fillMaxWidth().clipToBounds()) { content() }
                }

                // ---- Poignée de redimensionnement (coin bas-droit) ----
                if (!win.maximized) {
                    val handleColor = pal.sub
                    Box(
                        Modifier
                            .align(Alignment.BottomEnd)
                            .size(40.dp)
                            .pointerInput(win, area) {
                                detectDragGestures { change, drag ->
                                    change.consume()
                                    win.w = (win.w + drag.x).clampTo(minW, area.width - win.x)
                                    win.h = (win.h + drag.y).clampTo(minH, area.height - win.y)
                                }
                            }
                    ) {
                        Canvas(Modifier.align(Alignment.BottomEnd).padding(8.dp).size(14.dp)) {
                            val s = size.width
                            for (i in 0..2) {
                                val o = s * (0.35f + 0.3f * i)
                                drawLine(
                                    handleColor, Offset(s, o), Offset(o, s),
                                    strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round,
                                )
                            }
                        }
                    }
                }
            }
        },
    ) { measurables, _ ->
        if (win.minimized) {
            layout(0, 0) {}
        } else {
            val w = if (win.maximized) area.width else win.w.roundToInt()
            val h = if (win.maximized) area.height else win.h.roundToInt()
            val p = measurables[0].measure(Constraints.fixed(w.coerceAtLeast(0), h.coerceAtLeast(0)))
            layout(w, h) { p.place(0, 0) }
        }
    }
}

@Composable
private fun WinButton(
    glyph: String,
    bg: androidx.compose.ui.graphics.Color,
    fg: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
) {
    Box(
        Modifier.size(28.dp).clip(CircleShape).background(bg).clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) { Txt(glyph, color = fg, size = 14.sp) }
}
