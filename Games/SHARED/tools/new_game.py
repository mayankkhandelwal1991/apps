#!/usr/bin/env python3
"""new_game.py GAME_04_Brainy_Kids_Academy brainykidsacademy "Brainy Kids Academy" BrainyKidsAcademy

Creates a new independent game project from GAME_01's build setup (Gradle files, manifest with child-safe
AdMob config, signing guard, test setup, screenshot / upload-key scripts, AdMob + release docs).
Game code, art, sounds and store texts are then written per game.
"""
import pathlib, re, shutil, sys

GAMES = pathlib.Path(__file__).resolve().parents[2]
SRC = GAMES / "GAME_01_Color_Sort_Kids"
OLD_PKG, OLD_NAME, OLD_ROOT, OLD_FOLDER = "colorsortkids", "Color Sort Kids", "ColorSortKids", "GAME_01_Color_Sort_Kids"

FILES = [
    ".gitignore", "build.gradle.kts", "settings.gradle.kts", "gradle.properties", "gradlew", "gradlew.bat",
    "gradle/libs.versions.toml", "gradle/wrapper/gradle-wrapper.jar", "gradle/wrapper/gradle-wrapper.properties",
    "app/build.gradle.kts", "app/proguard-rules.pro", "app/src/main/AndroidManifest.xml",
    "app/src/main/res/values/themes.xml", "app/src/main/res/values/strings.xml",
    "app/src/main/res/xml/backup_rules.xml", "app/src/main/res/xml/data_extraction_rules.xml",
    "app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml", "app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml",
    "scripts/env.sh", "scripts/create-upload-key.sh", "scripts/screenshots.sh",
    "admob/README.md", "docs/RELEASE.md",
]
TEXT_EXT = {".kts", ".toml", ".properties", ".xml", ".sh", ".md", ".pro", ".gitignore", ""}


def main(folder, pkg, name, root):
    dst = GAMES / folder
    if dst.exists():
        sys.exit(f"{dst} exists")
    for f in FILES:
        s, d = SRC / f, dst / f
        d.parent.mkdir(parents=True, exist_ok=True)
        if s.suffix in TEXT_EXT and s.name not in ("gradle-wrapper.jar",):
            t = s.read_text(encoding="utf-8")
            t = (t.replace(OLD_FOLDER, folder).replace(OLD_ROOT, root).replace(OLD_PKG.upper(), pkg.upper())
                  .replace(OLD_PKG, pkg).replace(OLD_NAME, name))
            # Game-specific lines in the AdMob doc are rewritten by the game; keep the generic parts.
            d.write_text(t, encoding="utf-8")
        else:
            shutil.copy2(s, d)
        if f.endswith(".sh") or f == "gradlew":
            d.chmod(0o755)
    for sub in ("app/src/main/java/com/mayank/" + pkg, "app/src/test/java/com/mayank/" + pkg,
                "app/src/androidTest/java/com/mayank/" + pkg, "app/src/main/res/raw", "app/src/main/res/drawable", "play", "web"):
        (dst / sub).mkdir(parents=True, exist_ok=True)
    print("created", dst)


if __name__ == "__main__":
    main(*sys.argv[1:5])
