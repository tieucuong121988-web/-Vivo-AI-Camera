# Camera AIQC

**Android-first Smart Camera · AI Photo Studio**

Camera AIQC is being developed in staged releases. The current delivery phase is focused exclusively on a reliable Android application and real AI photo processing, validated first on the Vivo V29e 5G running Android 15.

## Current phase scope
- Android native client: Kotlin, Jetpack Compose and CameraX.
- Real camera preview, photo capture and supported camera controls.
- Photo Studio with non-destructive edits and at least one genuinely integrated AI photo operation.
- On-device-first processing; cloud processing only after explicit user consent.
- Build, install and validate on the physical Vivo V29e 5G.
- Preserve original media and export edited copies.

## Deferred until Android is validated
- iOS application and Xcode/macOS CI.
- AI Video Studio and video editing/export workflows.

These items are deferred, not cancelled. They are not blockers for the current Android milestone.

## Product principles
1. Real, testable functionality; no placeholder AI controls presented as working features.
2. Preserve natural facial identity and original media.
3. Local-first processing, privacy by default.
4. Clear errors and fallbacks when a device cannot support an operation.
5. Measure camera reliability, image quality, latency, memory and thermal behavior on the target device.

## Documentation
- [Product requirements](docs/PRODUCT_REQUIREMENTS.md)
- [Technical architecture](docs/TECHNICAL_ARCHITECTURE.md)
- [Target repository structure](docs/PROJECT_STRUCTURE.md)
- [Development roadmap](docs/DEVELOPMENT_ROADMAP.md)
- [Privacy and security baseline](docs/PRIVACY_SECURITY.md)
- [Camera AIQC visual design system](docs/AIQC_DESIGN_SYSTEM.md)
- [AIQC Intelligence / AI Studio specification](docs/AIQC_AI_STUDIO_SPEC.md)
- [AIQC LOG & Cinematic Color Engine specification](docs/LOG_CINEMATIC_COLOR_ENGINE.md)
- [2027 Production Launch Readiness Plan](docs/RELEASE_READINESS_2027.md)
- [Original AIQC vector brand mark](branding/aiqc-logo.svg)

## Build status and limitations
The repository currently contains a legacy Android source archive and an Android debug APK build workflow. A successful CI build proves that the archived project compiles; it does not prove that the new Camera AIQC camera and AI photo requirements are implemented or validated. The latest debug artifact has not yet been confirmed on a physical Vivo device. Physical-device testing and real AI photo validation remain open acceptance gates.

## Android build
GitHub Actions builds a debug APK using the Android SDK. Debug artifacts are temporary test builds, not signed production releases. Never commit signing credentials or AI provider master keys to this repository.


## Build request
A fresh Android debug APK build was requested for the current Phase 1 handoff.


## Android color processing
- Photo Studio includes a local 3D LUT engine with Natural, Vivid, Cinematic, Golden Hour, Teal & Orange, Vintage and Monochrome looks.
- LUT intensity is adjustable from 0–100%; preview uses a bounded proxy and export replays the same recipe on the source.
- This feature is deterministic local color processing, not generative AI. LOG/HDR and graded video are not claimed by this implementation.


## Android compatibility
- Minimum supported Android API level: 26 (Android 8.0); this includes Android 14 (API 34), Android 15 (API 35), and later Android releases.
- Compile SDK: 35; target SDK: 35.
- Camera features depend on the camera hardware and CameraX-supported device capabilities. Unsupported hardware features are not advertised as available.
- Release acceptance still requires a signed release APK, signature verification, and real-device smoke tests on representative Android 14 and Android 15 devices.
