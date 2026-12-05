package com.example.desklauncher.ui.apps

import androidx.compose.runtime.Composable
import com.example.desklauncher.DesktopViewModel
import com.example.desklauncher.model.AppKind

@Composable
fun AppContent(kind: AppKind, vm: DesktopViewModel) {
    when (kind) {
        AppKind.CALC -> CalculatorApp(vm)
        AppKind.NOTES -> NotepadApp(vm)
        AppKind.CLOCK -> ClockApp()
        AppKind.FILES -> FileManagerApp()
        AppKind.SETTINGS -> SettingsApp(vm)
    }
}
