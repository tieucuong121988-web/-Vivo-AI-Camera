# AI CAMERA PRO — Technical Architecture
Version 1.1 | Native dual-platform clients, shared cloud services

## 1. Platform decision
Build two native clients:
- **Android 14+ (API 34+):** Kotlin, Jetpack Compose, CameraX, AndroidX Media3, ML Kit/MediaPipe/LiteRT where compatible.
- **iOS 14+:** Swift, SwiftUI with UIKit interoperability where needed, AVFoundation, Photos framework, Vision and Core ML.

This is preferred over forcing camera capture, codec and inference through one cross-platform abstraction. Both apps share product behavior, API contracts, design tokens, edit-recipe schema, model cards and backend services. Platform-specific rendering and hardware adapters remain native.

## 2. System context
```mermaid
flowchart TD
 U[User] --> A[Android App: Kotlin]
 U --> I[iOS App: Swift]
 A --> AC[CameraX / Media3]
 I --> IC[AVFoundation / Photos]
 A --> AR[Android AI Task Router]
 I --> IR[iOS AI Task Router]
 AR --> AL[ML Kit / MediaPipe / LiteRT]
 IR --> IL[Vision / Core ML]
 AR --> API[Shared Backend API]
 IR --> API
 API --> AUTH[Auth and Entitlements]
 API --> PROVIDER[Cloud AI Providers]
 API --> METER[Usage Metering]
 A --> AM[MediaStore]
 I --> IM[Photo Library]
```

## 3. Repository/module boundaries
### Android
- :app — application entry point, navigation and dependency wiring.
- :core:common — shared result types and utilities.
- :core:designsystem — Compose theme/components.
- :core:media — import/export, metadata, MediaStore and cache.
- :core:camera — CameraX preview/capture/recording.
- :core:ai — task contracts, model registry, inference and routing.
- :core:network — authenticated API client.
- :feature:camera, :feature:photo, :feature:video, :feature:gallery, :feature:settings.
- Later: :feature:account and :feature:billing.

### iOS
- AI Camera Pro app target and app lifecycle/navigation.
- DesignSystem — shared visual tokens and reusable SwiftUI components.
- CameraKit — AVFoundation capture and device capability layer.
- MediaKit — Photos import/export, metadata and temporary media.
- AIKit — task contracts, Core ML/Vision adapters and local/cloud router.
- PhotoStudio — non-destructive photo editing UI and renderer.
- VideoStudio — timeline, preview and AVFoundation export.
- SharedNetworking — backend client and authentication.
- Later: Account and StoreKit billing features.

### Shared contracts/backend
- OpenAPI/API schema and generated/validated client models.
- Edit recipe schema and preset identifiers.
- Model cards, task capability matrix and benchmark format.
- Backend API, provider adapters, job queue, entitlements and usage metering.

## 4. Platform technology
| Concern | Android 14+ | iOS 14+ |
|---|---|---|
| Language | Kotlin | Swift |
| UI | Jetpack Compose | SwiftUI / UIKit |
| Camera | CameraX | AVFoundation |
| Media library | MediaStore / Photo Picker | Photos / PHPickerViewController |
| Video | Media3 Transformer | AVFoundation |
| On-device AI | ML Kit / MediaPipe / LiteRT | Vision / Core ML |
| Settings | DataStore | UserDefaults / Keychain as appropriate |
| Background work | WorkManager | BackgroundTasks where permitted |
| CI | Linux + Android SDK | macOS + Xcode |

Important: validate every dependency's actual minimum OS version. iOS 14 is a strict deployment target; do not adopt a library version that silently raises it. Where a capability is unavailable, provide a documented fallback or feature gate.

## 5. AI task routing
Each client evaluates model availability, memory, accelerator compatibility, thermal/battery state, network, user consent, entitlement and estimated cost.
1. Deterministic edits run locally.
2. Supported lightweight inference runs locally.
3. Cloud upload requires explicit consent for the specific operation.
4. Advanced generative tasks may use cloud after opt-in.
5. If unavailable, provide local fallback or explain the limitation.

## 6. Model registry contract
Each model declares ID/version, task, input/output formats, dimensions/color normalization, memory estimate, CPU/GPU/NPU compatibility, license/attribution, local/cloud classification, latency/thermal benchmark, integrity hash and update policy. Verify signed manifests and hashes before activation.

## 7. Media pipeline
### Photo
Capture/import → metadata → working proxy → analyze → apply edit recipe → preview → full-resolution render → platform media library export. Preserve original. Remove sensitive GPS metadata from shared exports by default unless user opts otherwise.

### Video
Import → inspect codec/duration/rotation → proxy if needed → edit plan → preview → native platform export (Media3 on Android, AVFoundation on iOS) → validate output → publish. Never load an entire video into memory.

## 8. Shared backend API outline
- POST /v1/sessions — create short-lived session.
- GET /v1/entitlements — plan and available credits.
- POST /v1/ai/jobs — create approved cloud job.
- GET /v1/ai/jobs/{jobId} — job state/progress.
- POST /v1/ai/jobs/{jobId}/cancel — cancel job.
- GET /v1/usage — usage/credit history.

Paid jobs require idempotency, price/credit estimate and confirmation, server-side quota enforcement and usage record. Provider keys remain server-side.

## 9. Privacy and security
- Request camera/microphone/photo access only when feature is invoked.
- Use system media pickers and least-privilege permissions.
- Cloud upload is opt-in and disclosed.
- TLS, short-lived scoped tokens, Android Keystore and iOS Keychain.
- Never log media bytes, face landmarks, access tokens or sensitive prompts.
- Define cloud retention/deletion policy.
- Keep Android signing keys and Apple certificates/profiles outside source control and CI logs.

## 10. CI and release
- Android CI: Linux runner, JDK, Android SDK, Gradle; build/test APK.
- iOS CI: macOS runner with Xcode; build/test simulator target.
- Store signing credentials in protected CI secrets only.
- App Store/TestFlight distribution requires Apple Developer signing/provisioning setup; Play release requires Android signing and Play Console setup.
- CI success does not replace physical-device camera, thermal, media and permission testing.

## 11. Architecture decisions
- ADR-001: Native clients to preserve camera/media performance and platform capabilities.
- ADR-002: Shared backend and contracts to avoid duplicating AI provider integration and billing logic.
- ADR-003: Local-first hybrid execution for privacy, latency and cost.
- ADR-004: Non-destructive edit recipes to preserve original media.
- ADR-005: iOS 14+ compatibility is enforced by dependency/API audits and runtime feature gates.
