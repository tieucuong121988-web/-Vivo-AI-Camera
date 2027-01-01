# Camera AIQC — Product Requirements Document

Version 1.3 | Current release phase: Android-first

## 1. Vision
Camera AIQC is a smart camera and AI photo enhancement application. The immediate goal is a reliable Android experience with genuinely useful photo processing, first validated on the Vivo V29e 5G running Android 15.

## 2. Scope and sequencing
### In scope now
- Native Android application using Kotlin, Jetpack Compose and CameraX.
- Camera preview, photo capture, supported controls and saving to Android media storage.
- Photo import, non-destructive editing and export.
- At least one real AI photo operation integrated and benchmarked on the target device.
- Deterministic local color looks, adjustable LUT strength and consistent still-photo preview/export.
- Permission, error, offline, memory and thermal handling.

### Deferred until Android is validated
- iOS application.
- Full AI Video Studio, video editing and video export workflows.
- Real-time graded video recording, until timestamp-safe frame processing, encoder integration, audio sync and thermal behavior are validated.
These features are deferred, not cancelled, and are not blockers for the current Android milestone.

## 3. Product principles
1. Real, testable functionality; no placeholder AI controls represented as complete.
2. Preserve natural facial identity and geometry.
3. Local-first processing; cloud upload only after explicit consent.
4. Non-destructive edits; preserve originals and export copies.
5. Vietnamese-first, accessible and usable on the target mid-range device.
6. Honest progress, errors and capability limitations.
7. Color accuracy and capability claims must match the actual camera input and exported media.

## 4. Core Android journeys
### Capture a photo
Open camera → grant permission → preview → capture → save to media library → confirm success.

### Enhance a photo
Capture or import → analyze → choose a supported edit/AI operation → process → before/after preview → export an edited copy.

### Apply a cinematic look
Open camera or Photo Studio → select a bundled color look → adjust strength → compare with neutral → capture/export with the same versioned color recipe.

## 5. Functional requirements
### Smart Camera
- CameraX preview and photo capture.
- Front/rear camera switching.
- Flash, zoom, focus and exposure controls where device capability permits.
- Capability-aware controls and graceful permission-denied behavior.
- Save through MediaStore; import through Android Photo Picker.
- Live color-look preview where the device pipeline can sustain it without compromising capture reliability.

### Photo Studio
- Crop, rotate, exposure, contrast, white balance, saturation and color presets.
- Bundled, versioned LUT looks with adjustable 0–100% strength, neutral reset and before/after comparison.
- Correct input color-space handling; LOG is a capture/input profile and must not be confused with a creative LUT.
- Expose LOG/HDR options only when the active camera and processing/export pipeline genuinely support them.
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
- Deterministic LUT/color processing works offline and is not misrepresented as generative AI.

## 6. Non-functional requirements
- Target device: Vivo V29e 5G, Android 15.
- Avoid blocking the UI thread for media processing.
- Bound memory and use scaled previews for large images.
- Respect thermal state and reduce inference load when the device is hot.
- Preserve originals; publish exports only after successful render.
- Do not log media content or sensitive personal data.
- Provide Vietnamese strings, accessibility descriptions and adequate touch targets.
- Validate color output, frame latency, dropped frames, export integrity and thermal behavior.

## 7. Android MVP acceptance criteria
- App installs and launches on the physical Vivo V29e 5G.
- Camera preview and photo capture work repeatedly.
- Captured photos save correctly and can be imported.
- Basic photo edits export viewable image files without overwriting originals.
- At least one real AI photo operation is integrated and demonstrated on the target device.
- A real bundled color look can be selected, adjusted, reset and exported consistently with its preview.
- AI/color results are compared against originals and checked for visible defects.
- Processing latency, memory use and thermal behavior are recorded.
- Permission denial, offline operation and common failures are handled.
- CI build passes and the exact tested APK is identifiable.

## 8. Deferred acceptance criteria
iOS, full AI Video Studio and real-time graded video recording will receive separate requirements and test matrices when their development phase is approved.

## 9. Success metrics
Camera launch and capture success, image export success, AI quality review, color consistency, p50/p90 processing latency, dropped-frame rate, peak memory, thermal-abort rate, crash-free sessions and user acceptance.
