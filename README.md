# Camera AIQC

**Smart Camera · AI Photo Studio · AI Video Studio**

Camera AIQC is a dual-platform mobile product for **iOS 14+ and Android 14+**. It combines a smart camera with AI photo/video editing using a local-first hybrid architecture: supported capture, editing and inference run on-device; advanced optional AI tasks use a shared cloud backend after explicit user consent.

## Approved product direction
- Brand: Camera AIQC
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

## Repository status — important
This repository originated as the Vivo AI Camera Android project and currently contains an earlier source archive and Gradle metadata. It does not yet contain a verified complete Android application module or an iOS Xcode project. The documentation now defines the dual-platform product direction; it does not mean either new platform build is complete.

Next engineering work: recover and verify the Android source, create the iOS app target, establish independent CI builds, and test on physical devices. The older Android source README identified its beauty control as a placeholder rather than actual pixel retouching; do not treat it as a completed AI feature.

## Architecture principles
1. Native camera/media integration on each OS; shared backend and AI task contracts.
2. Preserve original media and use non-destructive edits.
3. Preserve natural facial identity.
4. Local-first processing; cloud upload only with explicit consent.
5. Never embed AI provider master API keys in mobile apps.
6. Measure performance on real devices; 60 seconds is a benchmark for defined short-media workflows, not a universal guarantee.

## Build and release
Android CI uses a Linux runner and Android SDK. iOS CI requires a macOS runner and Xcode. Simulator/debug builds can be validated in CI; App Store distribution requires Apple signing credentials and provisioning profiles managed securely outside source control. Android release signing must also be stored securely.
