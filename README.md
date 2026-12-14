# Jxmps Patcher v2.0 — Population 1

On-device root patcher for Population: ONE on Meta Quest.
Install the patcher APK on your Quest, tap Install, done.
No PC needed. discord.gg/jxmp

## How it works

Same architecture as the Astryx Gym Class patcher:
1. The patcher runs on your Quest as a regular app
2. It uses root (su) to replace `libmain.so` in Pop1's lib folder with your mod .so
3. The original is backed up as `libmain_orig.so`
4. Next time you start Pop1, the mod loads automatically

## Building the APK

1. Open this folder in **Android Studio**
2. Put your compiled mod `.so` in `app/src/main/assets/pop1mod.so`
3. Build > Build APK
4. Install the APK on your Quest via SideQuest or `adb install`

## The mod .so

The patcher expects `app/src/main/assets/pop1mod.so` — a native arm64 library that:
- Exports `JNI_OnLoad` (so Unity calls it as the main entry)
- Internally `dlopen`s `libmain_orig.so` to chain-load the real Unity loader
- Hooks Pop1's IL2CPP functions (using Dobby or similar)
- Runs the ImGui mod menu

**This .so must contain the string `jxmps JNI_OnLoad`** somewhere in its binary — the
patch.sh checks for this marker to verify the file is a real Jxmps mod (not a random binary).

If you already have a working native mod .so for Pop1, drop it in and rebuild.
If not, this is the C++ project you'd need to build separately (Dobby + ImGui + IL2CPP hooks).

## Project structure

```
JxmpsPatcher/
  app/src/main/
    AndroidManifest.xml          — targets com.BigBoxVR.PopulationONE
    assets/
      patch.sh                   — root shell script (install/restore/status)
      pop1mod.so                 — YOUR mod .so goes here (not included)
    java/com/jxmps/pop1patcher/
      MainActivity.java          — the patcher UI
  build.gradle                   — Android Gradle Plugin 8.7.3
  settings.gradle
```

## Requirements

- Rooted Quest (Magisk)
- Population: ONE installed
- Allow root prompt the first time

## discord.gg/jxmp
