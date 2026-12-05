package com.example.desklauncher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.LruCache
import android.widget.Toast
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap

data class AppInfo(val label: String, val pkg: String, val activity: String) {
    val key: String get() = "$pkg/$activity"
}

object AppRepository {

    /** Liste toutes les apps lançables (sauf nous-mêmes), triées par nom. À appeler hors thread UI. */
    @Suppress("DEPRECATION")
    fun load(pm: PackageManager, selfPackage: String): List<AppInfo> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val results = if (Build.VERSION.SDK_INT >= 33) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            pm.queryIntentActivities(intent, 0)
        }
        return results.asSequence()
            .filter { it.activityInfo.packageName != selfPackage }
            .map { AppInfo(it.loadLabel(pm).toString(), it.activityInfo.packageName, it.activityInfo.name) }
            .distinctBy { it.key }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    /** Les apps tierces s'ouvrent toujours en plein écran (limite d'Android sans accès système). */
    fun launch(context: Context, app: AppInfo) {
        val i = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setClassName(app.pkg, app.activity)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        try {
            context.startActivity(i)
        } catch (e: Exception) {
            Toast.makeText(context, "Impossible d'ouvrir ${app.label}", Toast.LENGTH_SHORT).show()
        }
    }
}

fun isDefaultHome(ctx: Context): Boolean {
    val i = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
    val ri = ctx.packageManager.resolveActivity(i, PackageManager.MATCH_DEFAULT_ONLY)
    return ri?.activityInfo?.packageName == ctx.packageName
}

/** Cache d'icônes borné (120 entrées ≈ quelques Mo) pour rester léger sur 3 Go de RAM. */
object IconCache {
    private val cache = LruCache<String, ImageBitmap>(120)

    fun get(key: String): ImageBitmap? = cache.get(key)

    fun load(pm: PackageManager, app: AppInfo): ImageBitmap? {
        cache.get(app.key)?.let { return it }
        return try {
            val d = pm.getActivityIcon(ComponentName(app.pkg, app.activity))
            val bmp = d.toBitmap(120, 120).asImageBitmap()
            cache.put(app.key, bmp)
            bmp
        } catch (e: Exception) {
            null
        }
    }
}
