# Vivo AI Camera — Android 15 target build (v1.1)

Target device: Vivo V29e 5G running Android 15.
Build target: Android SDK 35, JDK 17, Gradle 8.9, Android Gradle Plugin 8.7.3.

## Included
- CameraX live preview, front/back camera switching and photo capture.
- Photos saved to `Pictures/VivoAICamera` using MediaStore (no broad storage permission).
- On-device ML Kit face detection with latest-frame-only analysis and queue depth 1.
- Vietnamese voice commands: “chụp ảnh” and “làm đẹp”.
- Android 15 system-bar inset handling.
- Gallery picker opens the selected image with the Android viewer.

## Important limitations
- The “Làm đẹp” switch is currently a UI placeholder/basic mode indicator. It does not yet retouch skin pixels or alter saved photos.
- ML Kit detects face locations; it does not identify who a person is.
- Voice recognition depends on an installed Android speech recognition service and may require network access.
- Camera output quality and available lenses are controlled by the device Camera2 implementation and must be verified on the physical Vivo V29e 5G.
- This project has not been built or tested on the user's physical phone in this environment.

## Build APK
Push the project to a GitHub repository on `main` or `master`, then open Actions and run `Build Vivo AI Camera APK`. Download the `vivo-ai-camera-apk` artifact and extract `app-debug.apk`.

For local build, use JDK 17, Android SDK platform 35 and Gradle 8.9:
`gradle assembleDebug`

## Next development steps
1. Add actual face-aware beauty processing and preview effects.
2. Add zoom, exposure, flash and lens selection after checking camera capabilities on-device.
3. Add in-app photo viewer/editor and configurable image quality.
4. Test thermal behavior, autofocus and camera switching on the actual handset.
