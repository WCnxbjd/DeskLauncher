package com.example.desklauncher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import com.example.desklauncher.data.AppRepository
import com.example.desklauncher.data.isDefaultHome
import com.example.desklauncher.ui.DesktopRoot

/**
 * Lancée soit comme launcher (intent HOME), soit normalement depuis le tiroir d'apps.
 * Dans les deux cas elle affiche le même bureau.
 */
class MainActivity : ComponentActivity() {

    private val vm: DesktopViewModel by viewModels()
    private var external: ExternalDisplayController? = null

    // Rafraîchit la liste quand une app est installée / désinstallée.
    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            vm.refreshApps()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )

        vm.refreshApps()
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        ContextCompat.registerReceiver(this, packageReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)

        // Retour : ferme le menu Démarrer ; si on est le launcher par défaut on ne quitte jamais ;
        // en lancement normal, on laisse Android quitter l'appli.
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when {
                    vm.startOpen -> vm.startOpen = false
                    isDefaultHome(this@MainActivity) -> Unit
                    else -> {
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                        isEnabled = true
                    }
                }
            }
        })

        val launch = { app: com.example.desklauncher.data.AppInfo -> AppRepository.launch(this, app) }
        setContent { DesktopRoot(vm, launch) }

        external = ExternalDisplayController(this, vm, launch).also { it.start() }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Bouton Accueil pressé alors qu'on est déjà au premier plan : on referme le menu Démarrer.
        if (intent.hasCategory(Intent.CATEGORY_HOME)) vm.startOpen = false
    }

    override fun onResume() {
        super.onResume()
        vm.resumeTick++
    }

    override fun onPause() {
        vm.flushNotes()
        super.onPause()
    }

    override fun onDestroy() {
        external?.stop()
        unregisterReceiver(packageReceiver)
        super.onDestroy()
    }
}
