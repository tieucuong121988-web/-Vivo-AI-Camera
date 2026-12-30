# Camera AIQC — Android-First Development Roadmap

Version 1.2 | Current phase: Android camera and real AI photo processing

## Scope decision
The current milestone is Android-first. Validate the application on the Vivo V29e 5G (Android 15) before expanding to other platforms or media workflows.

**Deferred, not cancelled:** iOS development and AI Video Studio. Neither is a blocker for the current Android milestone. Revisit both after Android functionality and user experience have been evaluated.

## Phase A — Android foundation and device validation
- Inspect and recover the actual Android source project; verify Gradle modules and dependencies.
- Establish reproducible debug builds and retain build logs/artifacts.
- Install and launch on Vivo V29e 5G.
- Verify camera permission flows, preview, front/rear switching, focus/exposure, zoom, flash where supported, photo capture and MediaStore save.
- Record device-specific failures and fix them before adding advanced features.

**Exit gate:** repeatable successful launch, preview, capture and save tests on the physical Vivo device. A CI-only build is insufficient.

## Phase B — Android Photo Studio foundation
- Import images using Android Photo Picker.
- Implement crop, rotate, exposure, contrast, saturation, white balance and natural color presets.
- Preserve originals and export edited copies.
- Provide before/after comparison, progress, cancellation where safe and clear error states.

**Exit gate:** repeatable full-resolution exports with original files preserved.

## Phase C — Real AI photo processing
- Select and document actual on-device models/algorithms compatible with the target device.
- First priority: practical photo enhancement such as exposure/white-balance analysis and supported denoise/sharpen or portrait analysis.
- Integrate at least one real AI operation; do not expose mock buttons as completed capabilities.
- Measure quality, latency, memory and thermal impact on representative images.
- Add model version, license, input/output constraints and integrity information.
- Provide a deterministic non-AI fallback if inference is unavailable.

**Exit gate:** demonstrated AI output on the Vivo device, repeatable quality checks and recorded performance results.

## Phase D — Android stabilization and test release
- Run functional, permission, offline, low-memory and interrupted-processing tests.
- Fix crashes and regressions; verify output integrity and metadata handling.
- Produce a clearly identified debug/test APK and installation instructions.
- Obtain user validation on the Vivo device before declaring the Android milestone complete.

**Exit gate:** user-confirmed device test plus passing documented acceptance checks.

## Later roadmap — deferred
- AI Video Studio: import, trim, crop, color, preview and MP4 export.
- iOS native application and its own physical-device validation.
- Cross-platform shared services and commercial store release work.

## Definition of done for the current phase
A feature is complete only when implemented, testable, documented and verified on the target Android device. A successful APK build or product specification alone does not satisfy this definition.
