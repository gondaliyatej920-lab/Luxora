LUXORA v1.1 — Android Studio project

Added automatic person foreground segmentation using the bundled Google ML Kit Selfie Segmenter.
The detected person is rendered as a transparent foreground layer above the clock, creating the
depth-style overlap in the app preview. Works best with a clear photo containing a visible person.
It does not guarantee segmentation for pets, objects, or complex backgrounds.

Build:
1. Open this folder in Android Studio.
2. Allow Gradle sync (internet required to download dependencies).
3. Build > Build APK(s).

This is source code, not a prebuilt APK. The preview can be saved by screenshot in this version;
applying a generated image as the actual system lock-screen wallpaper is a separate feature.
