# AI CAMERA PRO — Technical Architecture
Version 1.0 | Local-first hybrid Android architecture

## 1. System context
Android owns capture, import, editing UI, local inference and export. An AI task router selects on-device or cloud execution. Cloud AI provider credentials remain on the backend.

```mermaid
flowchart TD
 U[User] --> APP[AI CAMERA PRO Android]
 APP --> CAM[CameraX]
 APP --> PHOTO[Photo Studio]
 APP --> VIDEO[Video Studio]
 APP --> ROUTER[AI Task Router]
 ROUTER --> LOCAL[On-device Runtime]
 LOCAL --> ML[ML Kit / MediaPipe / LiteRT]
 ROUTER --> API[Backend API Gateway]
 API --> AUTH[Auth and Entitlements]
 API --> PROVIDER[Cloud AI Providers]
 API --> METER[Usage Metering]
 APP --> MEDIA[MediaStore and App Cache]
```

## 2. Android module boundaries
- :app — application entry point, navigation and dependency wiring.
- :core:common — result types, dispatchers, logging interfaces and feature flags.
- :core:designsystem — Compose theme and reusable components.
- :core:media — metadata, import/export, MediaStore and temporary files.
- :core:camera — CameraX preview, capture, recording and capability discovery.
- :core:ai — task contracts, model registry, inference interfaces and routing.
- :core:network — authenticated API client and retry policy.
- :feature:camera — smart camera UI and capture flow.
- :feature:photo — photo studio and non-destructive edit recipes.
- :feature:video — video timeline, preview and export.
- :feature:gallery — media picker and project library.
- :feature:settings — privacy, storage, model downloads and preferences.
- :feature:account and :feature:billing — later commercial phase.

Introduce modules incrementally. Do not create empty modules merely to match a diagram; split working code when boundaries are justified.

## 3. Technology baseline
| Concern | Proposed technology |
|---|---|
| Language/UI | Kotlin, Jetpack Compose |
| Camera | CameraX |
| Media selection/storage | Android Photo Picker, MediaStore |
| Video editing/export | AndroidX Media3 Transformer |
| Face/subject signals | ML Kit and/or MediaPipe |
| On-device inference | LiteRT where model/delegate is compatible |
| Async/background | Kotlin Coroutines, WorkManager for deferrable jobs |
| Local data | DataStore, Room |
| Network | Retrofit/OkHttp or Ktor; select one stack |
| CI | GitHub Actions |

Pin dependency versions in a version catalog after restoring and building the Android project. Verify actual support on the Vivo chipset; do not assume all delegates/models are available.

## 4. AI task routing policy
Evaluate model availability, memory, accelerator compatibility, thermal/battery state, network, user consent, entitlement and estimated cost.
1. Deterministic edits run locally.
2. Supported lightweight inference runs locally.
3. Cloud upload requires explicit consent for the specific operation.
4. Use cloud for advanced generative tasks only when opted in.
5. If cloud is unavailable, provide local fallback or explain the limitation.

## 5. Model registry contract
Each model must declare model ID/version, task type, input format/dimensions/color normalization, output schema, file size, memory estimate, CPU/GPU/NPU compatibility, license/attribution, local/cloud classification, latency/thermal benchmark, integrity hash and update policy. Verify signed manifests and model hashes before activation.

## 6. Media pipeline
### Photo
Capture/import → read metadata → create working proxy → analyze → apply edit recipe → preview → render full resolution → write a new MediaStore item. Preserve original. Strip sensitive GPS metadata from shared exports by default unless user opts otherwise.

### Video
Import → inspect codec/duration/rotation → create proxy if needed → build edit plan → preview → Media3 Transformer export → validate output → publish to MediaStore. Never load an entire video into memory.

## 7. Backend API outline
- POST /v1/sessions — create short-lived session.
- GET /v1/entitlements — plan and available credits.
- POST /v1/ai/jobs — create approved cloud job.
- GET /v1/ai/jobs/{jobId} — job state/progress.
- POST /v1/ai/jobs/{jobId}/cancel — cancel job.
- GET /v1/usage — usage/credit history.

Every paid job needs idempotency, price/credit estimate and confirmation, server-side quota enforcement and usage record. Provider keys remain server-side.

## 8. Security and privacy
- Request camera/microphone only when relevant feature is invoked.
- Use Photo Picker rather than broad storage permissions when possible.
- Cloud upload is opt-in and disclosed.
- TLS, short-lived scoped tokens, Android Keystore-backed token storage.
- Never log media bytes, face landmarks, access tokens or sensitive prompts.
- Define retention and deletion policy for cloud jobs.
- Keep signing keys outside source control and CI logs.

## 9. Observability
Measure task type, device class, app version, duration, success/failure, memory/thermal category and cloud cost. Do not collect media or face geometry for analytics.

## 10. Architecture decisions
- ADR-001 Local-first hybrid: lower latency/cloud cost while retaining advanced features.
- ADR-002 Non-destructive edits: preserve original and enable undo/re-edit.
- ADR-003 Backend proxy: prevent provider secrets being extracted from APK.
- ADR-004 CameraX and Media3: Android lifecycle/media integration; physical-device tests remain mandatory.
