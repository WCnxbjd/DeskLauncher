package com.example.desklauncher.ui.apps

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.desklauncher.ui.LocalPal
import com.example.desklauncher.ui.Txt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private class Listing(val files: List<File>?)

private fun humanSize(b: Long): String = when {
    b < 1024 -> "$b o"
    b < 1024 * 1024 -> "${b / 1024} Ko"
    b < 1024L * 1024 * 1024 -> String.format("%.1f Mo", b / 1048576.0)
    else -> String.format("%.2f Go", b / 1073741824.0)
}

private fun openFilesPermission(ctx: Context) {
    try {
        val i = if (Build.VERSION.SDK_INT >= 30) {
            Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:${ctx.packageName}"))
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${ctx.packageName}"))
        }
        ctx.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: Exception) {
        try {
            ctx.startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
        }
    }
}

@Suppress("DEPRECATION")
@Composable
fun FileManagerApp() {
    val ctx = LocalContext.current
    val pal = LocalPal.current

    val roots = remember {
        listOf(
            "Application" to ctx.filesDir,
            "Stockage" to Environment.getExternalStorageDirectory(),
            "Téléchargements" to Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
            "Documents" to Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS),
        )
    }
    var root by remember { mutableStateOf(roots[1].second) }
    var dir by remember { mutableStateOf(roots[1].second) }
    var tick by remember { mutableIntStateOf(0) }
    var info by remember { mutableStateOf("") }

    val listing by produceState<Listing?>(null, dir, tick) {
        value = null
        value = withContext(Dispatchers.IO) {
            Listing(dir.listFiles()?.sortedWith(compareBy<File>({ !it.isDirectory }, { it.name.lowercase() })))
        }
    }

    Column(Modifier.fillMaxSize()) {
        // Raccourcis vers les dossiers racines
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            roots.forEach { (name, f) ->
                val sel = root == f
                Box(
                    Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (sel) pal.accent else pal.field)
                        .clickable { root = f; dir = f; info = "" }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) { Txt(name, size = 12.sp, color = if (sel) Color.White else pal.text, maxLines = 1) }
            }
        }
        // Barre de chemin
        Row(
            Modifier.fillMaxWidth().background(pal.title).padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SmallBtn("↑") { if (dir != root) dir.parentFile?.let { dir = it } }
            Spacer(Modifier.width(6.dp))
            SmallBtn("↻") { tick++ }
            Spacer(Modifier.width(8.dp))
            Txt(dir.absolutePath, color = pal.sub, size = 11.sp, maxLines = 1, modifier = Modifier.weight(1f))
        }

        Box(Modifier.weight(1f).fillMaxWidth()) {
            val l = listing
            val files: List<File>? = l?.files
            when {
                l == null -> Txt("Chargement…", color = pal.sub, modifier = Modifier.padding(16.dp))
                files == null -> Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Txt("Accès refusé à ce dossier.", color = pal.danger)
                    Txt("Autorisez l'accès aux fichiers pour parcourir le stockage.", color = pal.sub, size = 12.sp)
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(pal.accent)
                            .clickable { openFilesPermission(ctx) }
                            .padding(horizontal = 14.dp, vertical = 9.dp)
                    ) { Txt("Autoriser l'accès", color = Color.White, size = 13.sp) }
                }

                files.isEmpty() -> Txt("Dossier vide", color = pal.sub, modifier = Modifier.padding(16.dp))
                else -> LazyColumn(Modifier.fillMaxSize()) {
                    items(files, key = { it.absolutePath }) { f ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (f.isDirectory) {
                                        dir = f; info = ""
                                    } else info = "${f.name} · ${humanSize(f.length())}"
                                }
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Txt(if (f.isDirectory) "📁" else "📄", size = 18.sp)
                            Spacer(Modifier.width(10.dp))
                            Txt(f.name, modifier = Modifier.weight(1f), maxLines = 1, size = 14.sp)
                            if (!f.isDirectory) Txt(humanSize(f.length()), color = pal.sub, size = 11.sp)
                        }
                    }
                }
            }
        }
        if (info.isNotEmpty()) {
            Box(Modifier.fillMaxWidth().background(pal.title).padding(horizontal = 12.dp, vertical = 6.dp)) {
                Txt(info, color = pal.sub, size = 11.sp, maxLines = 1)
            }
        }
    }
}

@Composable
private fun SmallBtn(glyph: String, onClick: () -> Unit) {
    val pal = LocalPal.current
    Box(
        Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(pal.field)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 5.dp)
    ) { Txt(glyph, size = 14.sp) }
}
