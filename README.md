# DeskLauncher — launcher « mode bureau » (Kotlin + Jetpack Compose)

Launcher léger inspiré de Samsung DeX pour téléphone d'entrée de gamme (testé sur le papier pour Tecno Spark Go 2, 3 Go de RAM).
minSdk 26 · targetSdk 34 · aucune bibliothèque lourde (pas de Material, pas de Coil, pas d'icônes étendues).

## Compiler l'APK avec Android Studio

1. Installez Android Studio (Koala 2024.1 ou plus récent). Il embarque le JDK 17 nécessaire.
2. `File > Open…` puis choisissez le dossier `DeskLauncher` (celui qui contient `settings.gradle.kts`).
3. Laissez la **synchronisation Gradle** se terminer (téléchargement de Gradle 8.7 et des dépendances, connexion Internet requise la première fois).
   Si Android Studio propose de mettre à jour le plugin Gradle / Kotlin, vous pouvez accepter.
4. **APK de test** : `Build > Build Bundle(s) / APK(s) > Build APK(s)`.
   Fichier : `app/build/outputs/apk/debug/app-debug.apk`.
5. **APK optimisé (plus léger / plus fluide, recommandé)** : `Build > Select Build Variant…` → `release`, puis `Build APK(s)`.
   Fichier : `app/build/outputs/apk/release/app-release.apk` (signé avec la clé debug : installable directement, usage personnel).
6. Copiez l'APK sur le téléphone, ouvrez-le et autorisez « installer des apps inconnues ».
   Ou branchez le téléphone (débogage USB activé) et cliquez sur ▶ Run.

En ligne de commande (si Gradle est installé) : `gradle assembleRelease`.

## Définir comme launcher par défaut

Appuyez sur le bouton Accueil → Android demande quel launcher utiliser → choisissez **DeskLauncher** → « Toujours ».
Ou : Paramètres du téléphone > Apps > Apps par défaut > App d'accueil. Un bouton existe aussi dans la mini-app Paramètres.
Sans cela, l'appli fonctionne normalement depuis son icône.

## Ce qui est impossible sans accès système (honnêteté)

- **Les apps tierces (WhatsApp, Chrome, etc.) ne s'ouvrent PAS dans les fenêtres internes.** Android ne permet pas à une appli d'embarquer l'écran d'une autre appli sans droits système (signature plateforme / root / mode « fenêtres libres » du fabricant). Elles se lancent en plein écran, comme avec n'importe quel launcher.
- **La barre des tâches n'affiche que les fenêtres internes** (calculatrice, bloc-notes…), pas les apps tierces : un launcher n'a pas le droit de lister les apps en cours d'exécution.
- Les fenêtres internes sont des fenêtres *dessinées par l'appli* : elles sont toutes dans le même écran, et disparaissent si le système tue l'appli.
- **Écran externe** : la Presentation API affiche le même bureau (mêmes fenêtres, même état) sur l'écran externe. Ce n'est pas un second bureau indépendant comme DeX. Les apps tierces lancées depuis l'écran externe s'ouvrent sur le téléphone. Le tactile du second écran n'existe pas : il faut une souris (ou un clavier) branchée/Bluetooth pour y interagir. Certains téléphones d'entrée de gamme ne sortent aucune image en USB-C (pas de DisplayPort) ; le HDMI sans fil/Miracast dépend du fabricant.
- Gestionnaire de fichiers : lire le stockage partagé exige l'autorisation « Accès à tous les fichiers » (bouton fourni). Il liste et navigue, il ne copie/supprime/ouvre pas les fichiers.
- Le code n'a pas pu être compilé dans l'environnement où il a été écrit (pas d'Android SDK) : si la première synchronisation signale une erreur, ce sera une petite correction (version de dépendance, import).

## Structure

```
app/src/main/java/com/example/desklauncher/
  MainActivity.kt        activité launcher + retour + receiver d'installation d'apps
  DesktopViewModel.kt    état partagé : fenêtres, fond, thème, apps, notes
  ExternalDisplay.kt     Presentation API (écran externe)
  data/                  Prefs, liste d'apps + cache d'icônes borné
  model/Desk.kt          AppKind, WinState, CalcState
  ui/                    Theme, DesktopRoot, WindowFrame, Taskbar, StartMenu
  ui/apps/               Calculatrice, Bloc-notes, Horloge, Fichiers, Paramètres
```

## Pourquoi c'est léger

- Fonds d'écran = dégradés dessinés (aucune image en mémoire).
- Icônes d'apps chargées à la demande, cache LRU de 120 entrées.
- Grille et menu Démarrer en `Lazy*` : seuls les éléments visibles existent.
- Fenêtre réduite : reste en mémoire (état conservé) mais n'est ni mesurée ni dessinée.
- Horloge de la barre des tâches : 1 mise à jour par minute ; batterie par broadcast système.
