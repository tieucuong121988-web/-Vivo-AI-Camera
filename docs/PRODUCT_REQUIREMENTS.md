# Camera AIQC — Product Requirements Document

Version 1.2 | Current release phase: Android-first

## 1. Vision
Camera AIQC is a smart camera and AI photo enhancement application. The immediate goal is a reliable Android experience with genuinely useful photo processing, first validated on the Vivo V29e 5G running Android 15.

## 2. Scope and sequencing
### In scope now
- Native Android application using Kotlin, Jetpack Compose and CameraX.
- Camera preview, photo capture, supported controls and saving to Android media storage.
- Photo import, non-destructive editing and export.
- At least one real AI photo operation integrated and benchmarked on the target device.
- Permission, error, offline, memory and thermal handling.

### Deferred until Android is validated
- iOS application.
- AI Video Studio, video editing and video export.
These features are deferred, not cancelled, and are not blockers for the current Android milestone.

## 3. Product principles
1. Real, testable functionality; no placeholder AI controls represented as complete.
2. Preserve natural facial identity and geometry.
3. Local-first processing; cloud upload only after explicit consent.
4. Non-destructive edits; preserve originals and export copies.
5. Vietnamese-first, accessible and usable on the target mid-range device.
6. Honest progress, errors and capability limitations.

## 4. Core Android journeys
### Capture a photo
Open camera → grant permission → preview → capture → save to media library → confirm success.

### Enhance a photo
Capture or import → analyze → choose a supported edit/AI operation → process → before/after preview → export an edited copy.

## 5. Functional requirements
### Smart Camera
- CameraX preview and photo capture.
- Front/rear camera switching.
- Flash, zoom, focus and exposure controls where device capability permits.
- Capability-aware controls and graceful permission-denied behavior.
- Save through MediaStore; import through Android Photo Picker.

### Photo Studio
- Crop, rotate, exposure, contrast, white balance, saturation and color presets.
- Face/subject detection and segmentation as editing signals, not identity recognition.
- Natural portrait enhancement with adjustable intensity where supported.
- Before/after preview and export quality selection.
- Advanced operations such as background replacement, object removal, denoise and upscale only after actual compatible models/algorithms are integrated and validated.

### AI execution
- Android task contract and model metadata.
- Prefer on-device inference where supported.
- Cloud upload requires explicit user invocation and consent.
- No provider master API keys in the mobile app.
- Provide a non-AI fallback for core editing where possible.

## 6. Non-functional requirements
- Target device: Vivo V29e 5G, Android 15.
- Avoid blocking the UI thread for media processing.
- Bound memory and use scaled previews for large images.
- Respect thermal state and reduce inference load when the device is hot.
- Preserve originals; publish exports only after successful render.
- Do not log media content or sensitive personal data.
- Provide Vietnamese strings, accessibility descriptions and adequate touch targets.

## 7. Android MVP acceptance criteria
- App installs and launches on the physical Vivo V29e 5G.
- Camera preview and photo capture work repeatedly.
- Captured photos save correctly and can be imported.
- Basic photo edits export playable/viewable image files without overwriting originals.
- At least one real AI photo operation is integrated and demonstrated on the target device.
- AI results are compared against originals and checked for visible defects.
- Processing latency, memory use and thermal behavior are recorded.
- Permission denial, offline operation and common failures are handled.
- CI build passes and the exact tested APK is identifiable.

## 8. Deferred acceptance criteria
iOS and AI Video Studio will receive separate requirements and test matrices when their development phase is approved.

## 9. Success metrics
Camera launch and capture success, image export success, AI quality review, p50/p90 processing latency, peak memory, thermal-abort rate, crash-free sessions and user acceptance.
