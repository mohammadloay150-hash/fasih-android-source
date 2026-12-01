Fasih Android Source Code

Complete source tree for Fasih TTS (org.pbt.fasih), prepared for native Gradle builds.

Structure:
- app/: Android application module (Gradle project, Java sources, resources across 26 locales, bundled Zayd/BDL/Barq/Rawi assets, JNI bridge, and prebuilt .so libraries for arm64-v8a & armeabi-v7a).
- native/rhvoice-world-unit/: Native C++/JNI/NDK engine overlay (WORLD, Unit Selection, HTS, Sonic, Opus, GitHub Actions NDK workflow).
- native/barq/: Barq neural Arabic diacritizer C++/Android source.
- native/fasih-engine/: Fasih core engine, unit selection, and language rules sources.
