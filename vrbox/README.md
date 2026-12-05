# VR Box

Lanceur d'applications pour casque VR Box (Flutter, Android et iOS).

## Utilisation
1. Ouvre l'app, tiens le téléphone droit devant toi et touche l'écran pour centrer.
2. Insère le téléphone dans le casque.
3. Tourne la tête pour viser ; fixe une case 2 secondes pour l'activer.

## Réalité mixte et mains
La caméra arrière montre la pièce. Mets la main devant la caméra, place le
curseur sur une case puis pince le pouce et l'index pour l'ouvrir. Sans main
visible, la visée avec la tête reste active. Le cache avant du casque doit
laisser la caméra dégagée. L'image est la même pour les deux yeux (pas de relief).

## Limites
- Une application lancée s'ouvre normalement, pas en VR.
- iPhone : la liste des apps est écrite à la main dans `lib/apps.dart` (`iosApps`).
- Pas de correction de la distorsion des lentilles.

## Construire
Avec [Flutter](https://docs.flutter.dev/get-started/install) installé :

    cd vrbox
    python3 tool/setup.py
    flutter run

Les dossiers `android/` et `ios/` sont générés par ce script.

## Sans rien installer (GitHub Actions)
Après un push, ouvre l'onglet **Actions**. L'APK Android se télécharge dans
l'artefact `vrbox-android`. Pour iOS, le workflow vérifie seulement la
compilation : installer sur un iPhone demande un Mac, Xcode et un compte Apple.
