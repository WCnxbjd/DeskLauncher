#!/usr/bin/env python3
"""Génère les dossiers android/ et ios/ puis ajoute le code Android."""
import pathlib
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
print("Projet prêt.")
