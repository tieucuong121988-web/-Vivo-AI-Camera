# Camera AIQC — Clean-room rebuild plan (Camera360 as UX benchmark)

## Decision
Rebuild the Android experience around the quality bar and interaction patterns of a mature camera/photo editor such as Camera360. This is a clean-room implementation: no proprietary Camera360 source code, assets, model weights, filters/LUTs, private APIs, or extracted resources are to be copied.

## Target device
- Vivo V2317
- Funtouch OS 15 / Android 15
- Firmware reported by the owner: PD2325CF_EX_A_15.2.35.0.W20

## Product principles
1. Launch reliably before initializing camera or AI dependencies.
2. Ask for camera/microphone/media access only when the relevant feature is opened.
3. Keep capture, editing and export as separate screens/modules.
4. Preserve originals and use non-destructive edit recipes.
5. Do not label a capability as AI unless a real model/algorithm is integrated and tested.
6. Keep the Camera AIQC name, logo and black/gold visual identity.

## UX and implementation scope

### Stage A — stable app shell
- Branded home screen and navigation.
- Camera screen opened on demand.
- Photo Studio opened on demand.
- Clear permission-denied, unsupported-camera and initialization-error states.
- Crash-safe error reporting without logging personal media or secrets.

### Stage B — camera foundation
- CameraX preview, photo capture, video recording, front/back switching.
- Capability-aware resolution and quality selection.
- Flash, zoom, exposure compensation, aspect ratio and grid.
- Lifecycle-safe binding/unbinding and recovery after camera interruption.
- Validate on Vivo V2317 / Android 15, not only on hosted CI.

### Stage C — Photo Studio
- Import via Android Photo Picker.
- Crop, rotate, flip, exposure, contrast, saturation, temperature and tint.
- Presets with documented parameters.
- Before/after comparison.
- Full-resolution export with EXIF orientation handling and memory-safe decoding.

### Stage D — portrait and AI
- Face/subject detection as editing guidance, not identity recognition.
- Natural retouch controls only after validated algorithms are integrated.
- Advanced segmentation, restoration, object removal and generative effects only with licensed, tested models.
- Cloud AI requires explicit per-operation consent; no provider secrets in the app.

## Architecture direction
Separate application shell, camera, media, editor and AI task routing. Keep deterministic editing local. Use CameraX for capture and Android media APIs for export. Avoid eager initialization of camera providers or ML models during app launch.

## Release gates
A build is not a release. Before handing an APK to the owner:
- Gradle build succeeds.
- APK manifest, package, minSdk and targetSdk are inspected.
- App launches to home without camera permission.
- Camera screen handles permission grant/denial and camera bind failure.
- Capture and export smoke tests pass on an emulator or physical device.
- Clearly report any test that could not be performed. The owner's Vivo acceptance remains a separate final check.

## Current known limitation
The previous implementation is a compact single-Activity prototype and has not been proven to launch on the owner's Vivo device. The latest CI build succeeded, but that does not establish runtime compatibility. The rebuild must not repeat that mistake.
