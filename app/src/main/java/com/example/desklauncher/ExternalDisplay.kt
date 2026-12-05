package com.example.desklauncher

import android.app.Presentation
import android.hardware.display.DisplayManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Display
import androidx.activity.ComponentActivity
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.desklauncher.data.AppInfo
import com.example.desklauncher.ui.DesktopRoot

/** Fenêtre affichée sur l'écran externe : même bureau, même état que sur le téléphone. */
class DeskPresentation(
    private val activity: ComponentActivity,
    display: Display,
    private val vm: DesktopViewModel,
    private val launch: (AppInfo) -> Unit,
) : Presentation(activity, display) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val view = ComposeView(context).apply { setContent { DesktopRoot(vm, launch) } }
        // ComposeView a besoin des "owners" d'une Activity ; une Presentation n'en a pas, on réutilise ceux de l'Activity.
        window?.decorView?.let {
            it.setViewTreeLifecycleOwner(activity)
            it.setViewTreeViewModelStoreOwner(activity)
            it.setViewTreeSavedStateRegistryOwner(activity)
        }
        setContentView(view)
    }
}

/** Détecte un écran externe (HDMI / USB-C / sans fil) et y affiche / retire la Presentation. */
class ExternalDisplayController(
    private val activity: ComponentActivity,
    private val vm: DesktopViewModel,
    private val launch: (AppInfo) -> Unit,
) {
    private val dm = activity.getSystemService(DisplayManager::class.java)
    private var presentation: DeskPresentation? = null

    private val listener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) = update()
        override fun onDisplayRemoved(displayId: Int) = update()
        override fun onDisplayChanged(displayId: Int) {}
    }

    fun start() {
        dm.registerDisplayListener(listener, Handler(Looper.getMainLooper()))
        update()
    }

    fun stop() {
        dm.unregisterDisplayListener(listener)
        presentation?.dismiss()
        presentation = null
        vm.externalConnected = false
    }

    private fun update() {
        if (activity.isFinishing || activity.isDestroyed) return
        val target = dm.getDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION)
            .firstOrNull { it.displayId != Display.DEFAULT_DISPLAY }
        val current = presentation

        if (target == null) {
            current?.dismiss()
            presentation = null
            vm.externalConnected = false
            return
        }
        if (current != null && current.isShowing && current.display.displayId == target.displayId) return

        current?.dismiss()
        presentation = try {
            DeskPresentation(activity, target, vm, launch).also { it.show() }
        } catch (e: Exception) {
            null
        }
        vm.externalConnected = presentation != null
    }
}
