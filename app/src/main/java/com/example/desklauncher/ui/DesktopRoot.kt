package com.example.desklauncher.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.desklauncher.DesktopViewModel
import com.example.desklauncher.data.AppInfo
import com.example.desklauncher.data.IconCache
import com.example.desklauncher.model.AppKind
import com.example.desklauncher.model.Entry
import com.example.desklauncher.model.key
import com.example.desklauncher.ui.apps.AppContent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Racine du bureau. Utilisée à l'identique sur l'écran du téléphone et sur l'écran externe.
 * [launchApp] lance une app Android tierce (toujours en plein écran, hors de nos fenêtres).
 */
@Composable
fun DesktopRoot(vm: DesktopViewModel, launchApp: (AppInfo) -> Unit) {
    val pal = if (vm.dark) DarkPal else LightPal
    CompositionLocalProvider(LocalPal provides pal) {
        val density = LocalDensity.current.density
        var area by remember { mutableStateOf(IntSize.Zero) }

        val openKind: (AppKind) -> Unit = {
            vm.open(it, area.width.toFloat(), area.height.toFloat(), density)
        }
        val onEntry: (Entry) -> Unit = { e ->
            when (e) {
                is Entry.Native -> openKind(e.kind)
                is Entry.Installed -> {
                    vm.startOpen = false
                    launchApp(e.app)
                }
            }
        }
        val entries: List<Entry> = remember(vm.apps) {
            val builtins: List<Entry> = AppKind.entries.map { Entry.Native(it) }
            val installed: List<Entry> = vm.apps.map { Entry.Installed(it) }
            builtins + installed
        }

        Box(Modifier.fillMaxSize().background(Wallpapers.list[vm.wallpaper].brush)) {
            Column(Modifier.fillMaxSize().safeDrawingPadding()) {
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clipToBounds()
                        .onSizeChanged { area = it }
                ) {
                    DesktopIcons(entries, onEntry)

                    vm.windows.forEach { w ->
                        key(w.id) {
                            WindowFrame(
                                win = w,
                                area = area,
                                isTop = vm.top === w,
                                onFocus = { vm.focus(w) },
                                onMinimize = { vm.minimize(w) },
                                onMaximize = { vm.toggleMaximize(w) },
                                onClose = { vm.close(w) },
                            ) { AppContent(w.kind, vm) }
                        }
                    }

                    if (vm.startOpen) {
                        // Zone transparente : un toucher à côté du menu le referme.
                        Box(Modifier.fillMaxSize().clickable(indication = null, interactionSource = remember {
                            androidx.compose.foundation.interaction.MutableInteractionSource()
                        }) { vm.startOpen = false })
                        StartMenu(
                            entries = entries,
                            onEntry = onEntry,
                            modifier = Modifier.align(Alignment.BottomStart).padding(8.dp),
                        )
                    }
                }
                Taskbar(vm)
            }
        }
    }
}

@Composable
private fun DesktopIcons(entries: List<Entry>, onEntry: (Entry) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(84.dp),
        contentPadding = PaddingValues(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        items(entries, key = { it.key }) { e ->
            Column(
                Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onEntry(e) }
                    .padding(vertical = 8.dp, horizontal = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                EntryIcon(e, 52.dp)
                Spacer(Modifier.height(4.dp))
                Txt(
                    e.label,
                    color = Color.White,
                    size = 11.sp,
                    maxLines = 2,
                    align = TextAlign.Center,
                    shadow = Shadow(Color.Black.copy(alpha = 0.75f), Offset(0f, 1f), 3f),
                )
            }
        }
    }
}

@Composable
fun EntryIcon(e: Entry, size: Dp) {
    when (e) {
        is Entry.Native -> Box(
            Modifier.size(size).clip(RoundedCornerShape(size * 0.26f)).background(e.kind.color),
            contentAlignment = Alignment.Center,
        ) { Txt(e.kind.glyph, size = (size.value * 0.5f).sp) }

        is Entry.Installed -> AppIcon(e.app, size)
    }
}

@Composable
fun AppIcon(app: AppInfo, size: Dp) {
    val pm = LocalContext.current.packageManager
    val bmp by produceState<ImageBitmap?>(IconCache.get(app.key), app.key) {
        if (value == null) value = withContext(Dispatchers.IO) { IconCache.load(pm, app) }
    }
    val b = bmp
    if (b != null) {
        Image(b, contentDescription = null, modifier = Modifier.size(size))
    } else {
        Box(Modifier.size(size).clip(RoundedCornerShape(size * 0.26f)).background(LocalPal.current.field))
    }
}
