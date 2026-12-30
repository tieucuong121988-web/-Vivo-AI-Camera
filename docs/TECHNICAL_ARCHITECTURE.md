# Camera AIQC — Technical Architecture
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


## 7A. Android real-time processing pipeline (AIQC Processing Core)

The Android implementation follows a staged pipeline. The camera sensor and vendor ISP remain responsible for sensor readout, demosaic, baseline noise reduction, white balance and exposure processing. AIQC consumes frames and camera metadata exposed by CameraX/Camera2; it does not claim direct access to raw sensor data unless a supported Camera2 stream explicitly provides it.

```mermaid
flowchart TD
 SENSOR[Camera sensor + vendor ISP] --> CAM[CameraX / Camera2 adapter]
 CAM --> META[Frame metadata + capability snapshot]
 CAM --> PREVIEW[Preview stream]
 PREVIEW --> FRAME[Bounded frame buffer]
 FRAME --> ROUTER[AI task router]
 ROUTER --> DETECT[Detection / landmarks]
 ROUTER --> SEG[Segmentation when a validated model exists]
 DETECT --> SIGNALS[Typed AI signals]
 SEG --> SIGNALS
 SIGNALS --> RENDER[GPU render graph]
 META --> RENDER
 RECIPE[Non-destructive edit recipe] --> RENDER
 RENDER --> VIEW[Preview surface]
 RENDER --> EXPORT[High-quality photo render]
 EXPORT --> STORE[MediaStore / local gallery]
 ```

### Stage contracts
1. **Camera adapter** — owns CameraX use cases, lens selection, exposure/zoom/flash controls and capability reporting. It emits frames/metadata only to consumers that explicitly request them.
2. **Frame ingress** — uses bounded, reusable buffers and an explicit back-pressure policy. Preview must never queue an unbounded backlog; stale analysis frames are dropped rather than delaying the viewfinder.
3. **AI task router** — selects a task-specific local runtime based on model availability, device capability, memory, thermal state and user consent. Do not load TFLite/LiteRT, ONNX Runtime and ML Kit simultaneously by default. Use the smallest validated runtime per task.
4. **Inference adapters** — expose typed inputs and outputs (for example face boxes, landmarks, confidence and segmentation masks). Detection is not beautification. A signal may drive a visual effect only after that effect has its own quality and safety validation.
5. **Render graph** — applies deterministic edit recipes and validated AI masks/signals. Prefer a GPU-backed preview path (OpenGL ES/Vulkan only after device benchmarking); keep a CPU fallback for unsupported devices. Avoid readback from GPU on every preview frame.
6. **Export renderer** — renders from the original/high-quality source, not the reduced preview buffer. Export runs off the UI thread, preserves the original, checks available memory and handles cancellation/partial MediaStore cleanup.
7. **Media output** — photo output uses JPEG/HEIF where supported; RAW is an optional Camera2 capability and must be feature-gated. Video uses a separate timestamp-aware encode pipeline and must not be treated as a sequence of independent still-photo exports.

### Preview and export are separate quality paths
- **Preview path:** low-latency, bounded resolution, latest-frame-wins, adaptive inference cadence and thermal-aware quality scaling.
- **Export path:** full source dimensions where memory permits, deterministic recipe replay, orientation/color-space handling, metadata policy and output verification.
- Both paths consume the same versioned edit recipe so the preview and saved result remain consistent within documented color/codec tolerances.

### Runtime and lifecycle rules
- Camera frames have a single clear owner; close/release ImageProxy and native buffers in all success, failure and cancellation paths.
- Inference is asynchronous and must not block the camera executor or Compose main thread.
- Cancel or supersede stale inference when the selected image/frame changes.
- Reuse model sessions and render resources; do not instantiate a detector for every frame.
- Observe zoom/exposure state rather than assuming capability values are ready synchronously.
- Apply EXIF orientation and color-space handling before analysis/rendering.
- Bound decoded image dimensions and use a working proxy for editing UI; retain a safe route to full-resolution export.
- Monitor memory pressure, frame latency, dropped frames, thermal state and inference failures. Degrade optional effects gracefully instead of crashing or freezing capture.

### Initial Android implementation order
1. Extract camera, media, AI and render responsibilities behind interfaces without changing user-visible behavior.
2. Add bounded image decode/proxy and EXIF-correct import.
3. Stabilize ML Kit detector lifecycle and typed AI result handling.
4. Add a renderer abstraction with deterministic CPU baseline and benchmarked GPU implementation.
5. Add segmentation/portrait models only after license, compatibility, quality, memory and thermal gates pass.
6. Implement advanced photo operations as separately testable tasks; keep cloud processing opt-in.
7. Treat AI video processing as a separate later milestone with timestamp, audio, codec and thermal validation.

### Current implementation status (2026-12-30)
- Implemented: CameraX preview, still capture and video recording; basic camera controls; deterministic color adjustments/presets; local ML Kit face detection for an imported photo; local MediaStore export.
- Not yet implemented: continuous camera-frame AI inference, segmentation masks, portrait beautification, generative edits, dedicated GPU render graph, RAW workflow and AI video effects.
- The existing face detector reports face analysis only. It must not be described as a retouch engine or as producing beauty changes.
- Build success validates compilation/packaging only; physical-device behavior, output quality, memory and thermal performance remain separate acceptance gates.

