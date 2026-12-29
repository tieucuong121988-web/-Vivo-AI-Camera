# AI CAMERA PRO — Development Roadmap
Version 1.0 | Proposed execution plan

## Phase 0 — Repository recovery and build baseline
- Inspect/extract the existing Vivo AI Camera source archive.
- Restore a complete Android Gradle project with an actual :app module.
- Apply AI CAMERA PRO branding and namespace before public release.
- Build debug APK in GitHub Actions.
- Install and launch on Vivo V29e 5G / Android 15.
**Exit gate:** clean CI build, installable APK, camera preview opens, no startup crash.

## Phase 1 — Smart Camera MVP
- CameraX preview, front/rear switch, photo capture and video recording.
- Flash/torch, zoom, exposure and focus where supported.
- MediaStore save and Android Photo Picker import.
- Permission and lifecycle tests.
**Exit gate:** repeatable capture/recording tests pass on reference device.

## Phase 2 — Photo Studio MVP
- Non-destructive edit recipe.
- Crop, rotate, exposure, contrast, saturation, white balance and presets.
- On-device scene/face/subject analysis.
- At least one real on-device enhancement model with model card and benchmark.
- Before/after preview and export.
**Exit gate:** reliable export, original preserved, latency/memory measured.

## Phase 3 — Video Studio MVP
- Import, trim, reorder, crop and aspect-ratio presets.
- Basic color, text overlays and optional soundtrack.
- Media3 Transformer MP4 export.
- Progress, cancellation and output validation.
**Exit gate:** representative clips export and play on reference device.

## Phase 4 — One-Touch AI
- Task router and preset recommendation.
- Combined analysis/processing for photos and short clips.
- Real progress and graceful fallback.
- Benchmark the 60-second target for defined test cases.
**Exit gate:** repeatable device benchmark; publish p50/p90 latency and limitations.

## Phase 5 — Optional AI Cloud
- Backend authentication and short-lived sessions.
- Consent flow and upload disclosure.
- Provider adapters, job queue and metering.
- Quota, cancellation, deletion and retry.
- No provider master keys in APK.
**Exit gate:** security/privacy review and end-to-end cloud tests.

## Phase 6 — Commercial release
- Guest mode and account lifecycle.
- Subscription/credit entitlements.
- Google Play Billing integration.
- Terms, privacy policy, support and deletion workflow.
- Closed test, crash monitoring and staged rollout.
**Exit gate:** billing and policy tests, release signing and rollback plan.

## Definition of done
Every feature has testable acceptance criteria, unit/instrumentation tests, offline/permission/low-memory handling, Vietnamese strings, accessibility review, no secrets/media in logs, passing CI and physical-device validation.
