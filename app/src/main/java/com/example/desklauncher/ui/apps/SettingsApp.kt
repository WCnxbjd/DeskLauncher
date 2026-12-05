package com.example.desklauncher.ui.apps

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.desklauncher.DesktopViewModel
import com.example.desklauncher.data.isDefaultHome
import com.example.desklauncher.ui.LocalPal
import com.example.desklauncher.ui.Txt
import com.example.desklauncher.ui.Wallpapers

@Composable
fun SettingsApp(vm: DesktopViewModel) {
    val pal = LocalPal.current
    val ctx = LocalContext.current
    val isDefault = remember(vm.resumeTick) { isDefaultHome(ctx) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Title("Fond d'écran")
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Wallpapers.list.forEachIndexed { i, wp ->
                val sel = vm.wallpaper == i
                val shape = RoundedCornerShape(14.dp)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier
                            .size(62.dp)
                            .clip(shape)
                            .background(wp.brush)
                            .border(if (sel) 3.dp else 1.dp, if (sel) pal.accent else pal.border, shape)
                            .clickable { vm.chooseWallpaper(i) }
                    )
                    Spacer(Modifier.height(4.dp))
                    Txt(wp.name, size = 11.sp, color = if (sel) pal.text else pal.sub, maxLines = 1)
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        Title("Thème")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pill("☀️ Clair", !vm.dark) { vm.chooseDark(false) }
            Pill("🌙 Sombre", vm.dark) { vm.chooseDark(true) }
        }

        Spacer(Modifier.height(6.dp))
        Title("Launcher")
        Txt(
            if (isDefault) "DeskLauncher est votre écran d'accueil par défaut."
            else "DeskLauncher n'est pas le launcher par défaut.",
            color = pal.sub, size = 13.sp,
        )
        Pill("Choisir le launcher par défaut", false) {
            try {
                ctx.startActivity(Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (_: Exception) {
                ctx.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }

        Spacer(Modifier.height(6.dp))
        Title("Écran externe")
        Txt(
            if (vm.externalConnected) "Connecté : le bureau s'affiche aussi sur l'écran externe."
            else "Aucun écran externe détecté.",
            color = pal.sub, size = 13.sp,
        )
    }
}

@Composable
private fun Title(t: String) = Txt(t, weight = FontWeight.SemiBold, size = 15.sp)

@Composable
private fun Pill(label: String, selected: Boolean, onClick: () -> Unit) {
    val pal = LocalPal.current
    Box(
        Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) pal.accent else pal.field)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) { Txt(label, size = 13.sp, color = if (selected) Color.White else pal.text) }
}
