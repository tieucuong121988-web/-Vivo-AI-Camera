# Camera AIQC

**Smart Camera · AI Photo Studio · AI Video Studio**

Camera AIQC is a dual-platform mobile product for **iOS 14+ and Android 14+**. It combines a smart camera with AI photo/video editing using a local-first hybrid architecture: supported capture, editing and inference run on-device; advanced optional AI tasks use a shared cloud backend only after explicit user consent.

## Brand and ownership direction
- Product brand: **Camera AIQC**
- Founder / brand originator: **Lâm Quốc Cường**
- Product principle: one-time paid download; no subscription, recurring plan, mandatory credits or pay-per-feature charges.
- Product owner controls final brand, release, store accounts, pricing and legal decisions.

## Approved product direction
- Platforms: iOS 14+ and Android 14+
- Android: Kotlin, Jetpack Compose, CameraX, Media3, ML Kit/LiteRT where supported
- iOS: Swift, SwiftUI/UIKit, AVFoundation, Core ML/Vision
- Shared services: backend API, AI task contracts and optional cloud providers; no mandatory subscription or usage-credit purchase.
- First physical Android test device: Vivo V29e 5G, Android 15
- iOS validation devices: iPhone devices capable of running iOS 14+, to be selected for the test matrix

## Documentation
- [Product requirements](docs/PRODUCT_REQUIREMENTS.md)
- [Technical architecture](docs/TECHNICAL_ARCHITECTURE.md)
- [Target repository structure](docs/PROJECT_STRUCTURE.md)
- [Development roadmap](docs/DEVELOPMENT_ROADMAP.md)
- [Privacy and security baseline](docs/PRIVACY_SECURITY.md)
- [Camera AIQC visual design system](docs/AIQC_DESIGN_SYSTEM.md)
- [AIQC Intelligence / AI Studio specification](docs/AIQC_AI_STUDIO_SPEC.md)
- [Original AIQC vector brand mark](branding/aiqc-logo.svg)

## Repository status — important
This repository originated as an earlier Vivo AI Camera Android project and currently contains an older source archive and Gradle metadata. The legacy Android source is packaged in `Vivo_AI_Camera_Android15_v1.1_Source.zip` and has produced a successful debug build in GitHub Actions. The generated APK has not yet been validated on a physical device or audited against the new Camera AIQC feature specification. An iOS Xcode project is not yet verified. Product documentation and branding are not evidence that either app is complete.

The Android CI workflow is being repaired to install supported SDK packages directly, inspect the extracted archive, build the Android module and publish a debug APK only if the build succeeds. iOS requires a separate Xcode project and macOS CI runner.

## Architecture principles
1. Native camera/media integration on each OS; shared backend and AI task contracts.
2. Preserve original media and use non-destructive edits.
3. Preserve natural facial identity.
4. Local-first processing; cloud upload only with explicit consent.
5. Never embed AI provider master API keys in mobile apps.
6. Measure performance on real devices; 60 seconds is a benchmark for defined short-media workflows, not a universal guarantee.

## Build and release
Android CI uses a Linux runner and Android SDK. iOS CI requires a macOS runner and Xcode. Simulator/debug builds can be validated in CI; App Store distribution requires Apple signing credentials and provisioning profiles managed securely outside source control. Android release signing must also be stored securely.
