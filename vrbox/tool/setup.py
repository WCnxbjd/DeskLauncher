#!/usr/bin/env python3
"""Génère les dossiers android/ et ios/ puis ajoute le code Android."""
import pathlib
import plistlib
import re
import shutil
import subprocess

root = pathlib.Path(__file__).resolve().parent.parent
flutter = shutil.which("flutter")
if not flutter:
    raise SystemExit("Flutter est introuvable : installe-le puis relance ce script.")

subprocess.run(
    [flutter, "create", "--platforms=android,ios", "--org", "com.example",
     "--project-name", "vrbox", "."],
    cwd=root, check=True,
)

target = root / "android/app/src/main/kotlin/com/example/vrbox/MainActivity.kt"
shutil.copyfile(root / "android_overlay/MainActivity.kt", target)

# Android 11+ : déclarer qu'on veut voir les apps présentes dans le lanceur.
manifest = root / "android/app/src/main/AndroidManifest.xml"
text = manifest.read_text(encoding="utf-8")
query = """<queries>
        <intent>
            <action android:name="android.intent.action.MAIN"/>
            <category android:name="android.intent.category.LAUNCHER"/>
        </intent>"""
if "<queries>\n        <intent>\n            <action android:name=\"android.intent.action.MAIN\"/>" not in text:
    if "<queries>" in text:
        text = text.replace("<queries>", query, 1)
    else:
        text = text.replace("</manifest>", f"    {query}\n    </queries>\n</manifest>")
    manifest.write_text(text, encoding="utf-8")
# iOS : autorisation caméra et version minimale 15 (suivi des mains).
plist_path = root / "ios/Runner/Info.plist"
with plist_path.open("rb") as f:
    plist = plistlib.load(f)
plist["NSCameraUsageDescription"] = "La caméra affiche la pièce et suit tes mains."
with plist_path.open("wb") as f:
    plistlib.dump(plist, f)

for name, pattern, value in (
    ("ios/Runner.xcodeproj/project.pbxproj",
     r"IPHONEOS_DEPLOYMENT_TARGET = [\d.]+;", "IPHONEOS_DEPLOYMENT_TARGET = 15.0;"),
    ("ios/Podfile", r"(?m)^#?\s*platform :ios.*$", "platform :ios, '15.0'"),
):
    path = root / name
    if path.exists():
        path.write_text(re.sub(pattern, value, path.read_text(encoding="utf-8")), encoding="utf-8")
# L'outil lint d'Android plante sur le plugin caméra : on saute cette
# vérification facultative des versions release.
gradle = root / "android/build.gradle.kts"
text = gradle.read_text(encoding="utf-8")
if "lintVital" not in text:
    gradle.write_text(text + """
subprojects {
    tasks.configureEach {
        if (name.startsWith("lintVital")) enabled = false
    }
}
""", encoding="utf-8")
# Bibliothèques natives compressées puis extraites à l'installation : évite le
# refus « package non valide » dû à leur alignement dans l'APK.
app_gradle = root / "android/app/build.gradle.kts"
text = app_gradle.read_text(encoding="utf-8")
if "useLegacyPackaging" not in text:
    app_gradle.write_text(
        text + "\nandroid {\n    packaging {\n        jniLibs {\n"
        "            useLegacyPackaging = true\n        }\n    }\n}\n",
        encoding="utf-8")
print("Projet prêt.")
