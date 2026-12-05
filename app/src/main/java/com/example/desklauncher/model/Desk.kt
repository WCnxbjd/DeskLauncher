package com.example.desklauncher.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.example.desklauncher.data.AppInfo
import java.math.BigDecimal
import java.math.MathContext

/** Mini-apps intégrées. w/h = taille par défaut en dp. */
enum class AppKind(val title: String, val glyph: String, val color: Color, val w: Int, val h: Int) {
    CALC("Calculatrice", "🧮", Color(0xFFFF9500), 270, 400),
    NOTES("Bloc-notes", "📝", Color(0xFFE6B800), 340, 320),
    CLOCK("Horloge", "🕒", Color(0xFF34C759), 290, 380),
    FILES("Fichiers", "📁", Color(0xFF32ADE6), 360, 400),
    SETTINGS("Paramètres", "⚙️", Color(0xFF8E8E93), 340, 420),
}

/** Une entrée affichable : mini-app interne ou app Android installée. */
sealed interface Entry {
    val label: String

    data class Native(val kind: AppKind) : Entry {
        override val label: String get() = kind.title
    }

    data class Installed(val app: AppInfo) : Entry {
        override val label: String get() = app.label
    }
}

val Entry.key: String
    get() = when (this) {
        is Entry.Native -> "n_${kind.name}"
        is Entry.Installed -> app.key
    }

/** État d'une fenêtre interne. Positions/tailles en pixels. */
class WinState(
    val id: Int,
    val kind: AppKind,
    x: Float, y: Float, w: Float, h: Float,
) {
    var x by mutableFloatStateOf(x)
    var y by mutableFloatStateOf(y)
    var w by mutableFloatStateOf(w)
    var h by mutableFloatStateOf(h)
    var minimized by mutableStateOf(false)
    var maximized by mutableStateOf(false)
}

/** Logique de la calculatrice (état dans le ViewModel pour survivre à la minimisation / 2 écrans). */
class CalcState {
    var display by mutableStateOf("0")
        private set
    private var acc = 0.0
    private var op: String? = null
    private var typing = true

    fun press(k: String) {
        if (display == "Erreur") reset()
        when {
            k.length == 1 && k[0].isDigit() -> {
                if (!typing || display == "0") display = k
                else if (display.length < 15) display += k
                typing = true
            }
            k == "." -> {
                if (!typing) {
                    display = "0."
                    typing = true
                } else if (!display.contains('.')) display += "."
            }
            k == "C" -> reset()
            k == "←" -> {
                display = if (typing && display.length > 1 && !(display.length == 2 && display.startsWith("-"))) {
                    display.dropLast(1)
                } else "0"
            }
            k == "±" -> if (display != "0") display = if (display.startsWith("-")) display.drop(1) else "-$display"
            k == "%" -> {
                display = fmt(display.toDouble() / 100.0)
                typing = false
            }
            k == "+" || k == "−" || k == "×" || k == "÷" -> {
                val cur = display.toDouble()
                val pending = op
                if (pending != null && typing) {
                    val r = compute(acc, cur, pending)
                    if (r == null) {
                        fail()
                        return
                    }
                    acc = r
                    display = fmt(r)
                } else acc = cur
                op = k
                typing = false
            }
            k == "=" -> {
                val pending = op
                if (pending != null) {
                    val r = compute(acc, display.toDouble(), pending)
                    if (r == null) fail() else display = fmt(r)
                    op = null
                    typing = false
                }
            }
        }
    }

    private fun compute(a: Double, b: Double, o: String): Double? = when (o) {
        "+" -> a + b
        "−" -> a - b
        "×" -> a * b
        else -> if (b == 0.0) null else a / b
    }

    private fun reset() {
        display = "0"; acc = 0.0; op = null; typing = true
    }

    private fun fail() {
        display = "Erreur"; acc = 0.0; op = null; typing = true
    }

    private fun fmt(d: Double): String {
        if (d.isNaN() || d.isInfinite()) return "Erreur"
        val s = BigDecimal(d).round(MathContext(12)).stripTrailingZeros().toPlainString()
        return if (s == "-0") "0" else s
    }
}
