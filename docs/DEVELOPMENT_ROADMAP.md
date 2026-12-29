# Camera AIQC — Dual-Platform Development Roadmap
Version 1.1 | iOS 14+ and Android 14+

## Phase 0 — Repository recovery and dual build baseline
- Recover and verify the existing Android source archive.
- Restore a complete Android Gradle app target and debug APK CI.
- Create an iOS Xcode project with deployment target iOS 14.0.
- Add macOS/Xcode simulator build workflow.
- Define shared API schemas, edit recipes and model-card format.
**Exit gate:** Android debug APK builds; iOS simulator build succeeds; both apps launch in their test environments.

## Phase 1 — Native Smart Camera
- Android: CameraX preview, photo capture, video recording, supported camera controls.
- iOS: AVFoundation preview, photo capture, video recording, supported camera controls.
- Save to native media library and import through system pickers.
**Exit gate:** repeatable capture/recording tests on physical Android and iPhone devices.

## Phase 2 — Photo Studio
- Shared non-destructive edit-recipe schema.
- Native crop, rotate, exposure, contrast, saturation, white balance and presets on both platforms.
- Android on-device face/scene/subject analysis; iOS Vision/Core ML equivalents.
- At least one real on-device enhancement model per platform, with benchmarks and model cards.
**Exit gate:** reliable exports, originals preserved, latency/memory measured separately.

## Phase 3 — Video Studio
- Shared edit-plan schema.
- Android Media3 export; iOS AVFoundation export.
- Import, trim, reorder, crop/aspect ratio, basic color/text and MP4 output.
**Exit gate:** representative clips export and play on both platforms.

## Phase 4 — One-Touch AI
- Platform-native AI routers using shared task contracts.
- Automatic recommendations and short-media workflows.
- Real progress, cancel/retry and fallback.
- Benchmark 60-second target for defined test cases on each platform.
**Exit gate:** repeatable p50/p90 performance measurements on reference devices.

## Phase 5 — Optional AI Cloud
- Shared backend authentication and short-lived sessions.
- Explicit upload consent and clear disclosure.
- Provider adapters, job queue, metering, quota, cancellation and deletion.
- No provider master keys in either mobile app.
**Exit gate:** security/privacy review and end-to-end tests from both clients.

## Phase 6 — Commercial release
- Validate one-time store purchase entitlements; no subscription or mandatory credits.
- One-time paid app distribution through Google Play and the App Store; no subscription products.
- Terms, privacy policy, support and deletion workflows.
- Android closed testing and iOS TestFlight testing; then staged store releases.
**Exit gate:** billing/policy tests, secure signing, crash monitoring and rollback plan.

## Definition of done
Each feature has testable acceptance criteria, unit/instrumentation/UI tests, offline/permission/low-memory handling, Vietnamese strings, accessibility review, no secrets/media in logs, passing platform CI and physical-device validation.
