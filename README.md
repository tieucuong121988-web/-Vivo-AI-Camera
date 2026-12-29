# AI CAMERA PRO

**Smart Camera · AI Photo Studio · AI Video Studio**

AI CAMERA PRO is an Android application project combining a smart camera and AI-powered photo/video editing. The approved architecture is **local-first hybrid**: ordinary capture and supported editing/inference run on the phone; optional advanced AI tasks use a cloud backend only after user consent.

## Product direction
- Brand: AI CAMERA PRO
- Platform: Android
- Reference device: Vivo V29e 5G, Android 15
- UI: Kotlin + Jetpack Compose (target)
- Camera: CameraX
- Video pipeline: AndroidX Media3 Transformer
- On-device AI: ML Kit / MediaPipe / LiteRT, selected per model and device compatibility
- Cloud AI: backend gateway with provider secrets kept server-side
- First languages: Vietnamese

## Documentation
- [Product requirements](docs/PRODUCT_REQUIREMENTS.md)
- [Technical architecture](docs/TECHNICAL_ARCHITECTURE.md)
- [Target repository structure](docs/PROJECT_STRUCTURE.md)
- [Development roadmap](docs/DEVELOPMENT_ROADMAP.md)
- [Privacy and security baseline](docs/PRIVACY_SECURITY.md)

## Repository status — important
This repository currently contains the earlier **Vivo AI Camera** source archive and Gradle metadata. At the time this documentation was added, the root repository did not contain an `app/` directory, so it must not be treated as a verified, buildable AI CAMERA PRO Android project yet.

The next engineering step is to inspect and restore the source archive into a complete Gradle Android project, then establish a passing CI APK build. The older source described CameraX capture, ML Kit face detection, gallery/voice basics, but its own README identified the beauty control as a placeholder rather than real pixel retouching. These capabilities must be re-tested before being accepted into AI CAMERA PRO.

## Product principles
1. Preserve original media and use non-destructive edits.
2. Preserve natural facial identity; no silent facial geometry changes.
3. Local-first processing; cloud upload only with explicit consent.
4. Never embed AI provider master API keys in the APK.
5. Measure performance on physical devices and report real processing time.
6. Treat the 60-second goal as a benchmark for defined short-media workflows, not a universal guarantee.

## Development
Follow the phase gates in [Development Roadmap](docs/DEVELOPMENT_ROADMAP.md). Do not mark a feature complete until CI passes and the feature has been tested on the reference device.
