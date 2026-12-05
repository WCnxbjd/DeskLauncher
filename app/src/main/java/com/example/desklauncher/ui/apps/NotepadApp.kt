package com.example.desklauncher.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.desklauncher.DesktopViewModel
import com.example.desklauncher.ui.LocalPal
import com.example.desklauncher.ui.Txt

@Composable
fun NotepadApp(vm: DesktopViewModel) {
    val pal = LocalPal.current
    Column(Modifier.fillMaxSize()) {
        BasicTextField(
            value = vm.notes,
            onValueChange = { vm.onNotesChange(it) },
            textStyle = TextStyle(color = pal.text, fontSize = 15.sp, lineHeight = 22.sp),
            cursorBrush = SolidColor(pal.accent),
            modifier = Modifier.weight(1f).fillMaxWidth().padding(14.dp),
            decorationBox = { inner ->
                Box {
                    if (vm.notes.isEmpty()) {
                        Txt("Écrivez ici… (sauvegarde automatique)", color = pal.sub, size = 15.sp)
                    }
                    inner()
                }
            },
        )
        Box(Modifier.fillMaxWidth().background(pal.title).padding(horizontal = 14.dp, vertical = 6.dp)) {
            Txt("${vm.notes.length} caractères · enregistré automatiquement", color = pal.sub, size = 11.sp)
        }
    }
}
