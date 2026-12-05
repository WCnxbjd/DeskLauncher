package com.example.desklauncher

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.desklauncher.data.AppInfo
import com.example.desklauncher.data.AppRepository
import com.example.desklauncher.data.Prefs
import com.example.desklauncher.model.AppKind
import com.example.desklauncher.model.CalcState
import com.example.desklauncher.model.WinState
import com.example.desklauncher.ui.Wallpapers
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.min

/**
 * État unique du bureau, partagé par l'écran du téléphone ET l'écran externe
 * (deux "racines" Compose lisent le même état).
 */
class DesktopViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = Prefs(app)

    var wallpaper by mutableIntStateOf(prefs.wallpaper.coerceIn(0, Wallpapers.list.lastIndex))
        private set
    var dark by mutableStateOf(prefs.dark)
        private set

    var startOpen by mutableStateOf(false)
    var apps by mutableStateOf<List<AppInfo>>(emptyList())
        private set
    var externalConnected by mutableStateOf(false)
    var resumeTick by mutableIntStateOf(0)

    /** Ordre de la liste = ordre d'empilement (le dernier est au premier plan). */
    val windows = mutableStateListOf<WinState>()
    val top: WinState? get() = windows.lastOrNull { !it.minimized }

    val calc = CalcState()

    var notes by mutableStateOf(prefs.loadNotes())
        private set
    private var saveJob: Job? = null
    private var nextId = 1

    fun chooseWallpaper(i: Int) {
        wallpaper = i; prefs.wallpaper = i
    }

    fun chooseDark(v: Boolean) {
        dark = v; prefs.dark = v
    }

    fun refreshApps() {
        val pm = getApplication<Application>().packageManager
        val self = getApplication<Application>().packageName
        viewModelScope.launch {
            apps = withContext(Dispatchers.Default) { AppRepository.load(pm, self) }
        }
    }

    // ---- Fenêtres ----

    fun open(kind: AppKind, areaW: Float, areaH: Float, density: Float) {
        startOpen = false
        windows.firstOrNull { it.kind == kind }?.let { focus(it); return }
        val w = min(kind.w * density, areaW * 0.94f)
        val h = min(kind.h * density, areaH * 0.92f)
        val step = 28f * density
        val n = (windows.size % 5) - 2
        val x = ((areaW - w) / 2f + n * step).coerceIn(0f, max(0f, areaW - w))
        val y = ((areaH - h) / 2f + n * step).coerceIn(0f, max(0f, areaH - h))
        windows.add(WinState(nextId++, kind, x, y, w, h))
    }

    fun focus(w: WinState) {
        w.minimized = false
        startOpen = false
        if (windows.lastOrNull() !== w) {
            windows.remove(w)
            windows.add(w)
        }
    }

    fun taskbarClick(w: WinState) {
        when {
            w.minimized -> focus(w)
            top === w -> w.minimized = true
            else -> focus(w)
        }
    }

    fun minimize(w: WinState) {
        w.minimized = true
    }

    fun toggleMaximize(w: WinState) {
        w.maximized = !w.maximized
    }

    fun close(w: WinState) {
        windows.remove(w)
    }

    // ---- Bloc-notes (sauvegarde différée de 500 ms) ----

    fun onNotesChange(text: String) {
        notes = text
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            delay(500)
            withContext(Dispatchers.IO) { prefs.saveNotes(text) }
        }
    }

    fun flushNotes() {
        saveJob?.cancel()
        prefs.saveNotes(notes)
    }
}
