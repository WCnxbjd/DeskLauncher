package com.example.desklauncher.data

import android.content.Context
import java.io.File

/** Préférences (fond d'écran, thème) + fichier du bloc-notes. Tout est local et minuscule. */
class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("desk_prefs", Context.MODE_PRIVATE)
    private val notesFile = File(context.filesDir, "notes.txt")

    var wallpaper: Int
        get() = sp.getInt("wallpaper", 0)
        set(v) {
            sp.edit().putInt("wallpaper", v).apply()
        }

    var dark: Boolean
        get() = sp.getBoolean("dark", true)
        set(v) {
            sp.edit().putBoolean("dark", v).apply()
        }

    fun loadNotes(): String = try {
        if (notesFile.exists()) notesFile.readText() else ""
    } catch (e: Exception) {
        ""
    }

    fun saveNotes(text: String) {
        try {
            notesFile.writeText(text)
        } catch (_: Exception) {
        }
    }
}
