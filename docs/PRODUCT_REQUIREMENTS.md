# Camera AIQC — Product Requirements Document

Version 1.5 | Current release phase: Android-first

## 1. Vision
Camera AIQC is a smart camera and photo studio application. The immediate goal is a reliable Android experience with useful portrait, retouching and creative editing tools, first validated on the Vivo V29e 5G running Android 15. Advanced AI models can be added and upgraded through later app updates.

## 2. Scope and sequencing
### In scope now
- Native Android application using Kotlin, Jetpack Compose and CameraX.
- Camera preview, photo capture, supported controls and saving to Android media storage.
- Photo import, non-destructive editing and export.
- Phase 1 portrait beauty and background effects using on-device face detection, segmentation and conventional image processing where feasible.
- Layer-based overlays and compositing.
- Text, object and person removal only when a compatible inpainting implementation is integrated and quality-validated; do not expose non-working controls.
- Permission, error, offline, memory and thermal handling.

### Later updates
- Higher-quality generative AI restoration, object/person/text removal, advanced background generation and other AI models.
- iOS application and AI Video Studio, after Android is validated.

## 3. Product principles
1. Real, testable functionality; no placeholder AI controls represented as complete.
2. Preserve natural facial identity and geometry.
3. Local-first processing; cloud upload only after explicit consent.
4. Non-destructive edits; preserve originals and export copies.
5. Vietnamese-first, accessible and usable on the target mid-range device.
6. Honest progress, errors and capability limitations.
7. Clearly distinguish conventional image processing, ML-assisted segmentation and generative AI.

## 4. Core Android journeys
### Capture a photo
Open camera → grant permission → preview → select supported portrait/background effect → capture → save to media library → confirm success.

### Enhance a photo
Capture or import → analyze → choose a supported edit → process → before/after preview → export an edited copy.

### Compose with overlays
Open a photo → add an image/logo/sticker/text overlay → move, scale, rotate and adjust opacity → reorder or remove layers → preview → export a flattened copy while retaining the original.

## 5. Functional requirements
### Smart Camera
- CameraX preview and photo capture.
- Night capture preference that selects CameraX quality-priority capture mode; true multi-frame night fusion is a later enhancement and must not be claimed unless implemented and validated.
- Photo export size profiles with maximum long-edge targets of 760 px, 1280 px, 2048 px (2K) and 4096 px (4K), preserving aspect ratio and never upscaling a smaller source.
- Front/rear camera switching.
- Flash, zoom, focus and exposure controls where device capability permits.
- Capability-aware controls and graceful permission-denied behavior.
- Save through MediaStore; import through Android Photo Picker.
- Portrait capture mode with face/subject segmentation and adjustable background blur where the device and integrated segmentation implementation support it. Keep subject edges natural and provide a normal-photo fallback.


### Camera modes and professional controls
- Provide clearly separated Photo, Portrait/Beauty, Pro/Manual, Night, Video and Time-lapse modes, with each mode exposing only controls supported by the active camera.
- Pro/Manual controls: exposure compensation, focus mode/manual focus where supported, white balance presets/manual temperature where supported, ISO and shutter speed only when the Camera2/CameraX device capability and capture pipeline support them. Show unavailable controls as unsupported rather than simulating them.
- Night mode: quality-priority capture in the initial implementation; plan a later multi-frame low-light pipeline with alignment, motion handling, denoising and exposure fusion. Do not market the initial toggle as full computational night photography.
- Photo aspect ratios and framing: include common 4:3, 16:9, 1:1 and 3:4/9:16 compositions where supported, with composition guides.
- Time-lapse: record at configurable capture intervals and/or produce accelerated output with stable timestamps, clear duration controls, storage checks and interruption recovery.
- Video: supported resolution/frame-rate choices, front/rear switching, recording timer, pause/resume where supported, audio permission handling and thermal/storage warnings. 4K capture must be capability-detected; never promise 4K on devices that do not expose it.
- GPS/location watermark: optional timestamp, date, coordinates and place label overlays. Request location permission only after the user enables this feature; provide a clear preview and privacy notice, and allow location details to be omitted.
- ID photo: crop to common passport/ID dimensions, background cleanup/replacement only with validated segmentation, print-sheet layout and export. Include a notice that official acceptance requirements vary by country and issuing authority.

### Photo Studio — filters and creative editor
- Live preview filter families with adjustable intensity; filters must be non-destructive and must not overwrite originals.
- Editor controls: crop and aspect-ratio presets, rotate, straighten, flip, exposure, highlights/shadows where feasible, contrast, white balance, saturation, sharpness and vignette.
- Text, sticker, frame and image overlay editing with move, scale, rotate, opacity, visibility, z-order and undo/redo.
- Export presets at maximum long-edge sizes of 760 px, 1280 px, 2048 px (2K) and 4096 px (4K), preserving aspect ratio. Preserve source dimensions if the source is smaller; 4K export is not equivalent to native 4K sensor capture.

### Photo Studio — beauty and background
- Crop, rotate, exposure, contrast, white balance, saturation and color presets.
- Face detection and landmarks for portrait-aware processing, without identity recognition.
- Adjustable natural skin softening and subtle face-region brightening.
- Subject/background segmentation for background blur, background replacement or subject cutout when supported.
- Before/after preview, undo/reset and export quality selection.

### Photo Studio — remove and repair
- Remove unwanted objects and people using a validated inpainting or generative fill implementation.
- Remove text/watermarks only when the selected region can be reconstructed convincingly; do not promise perfect recovery of pixels hidden underneath text.
- Provide brush/selection controls, mask preview, undo and cancel.
- Keep processing on-device where practical. If cloud processing is later offered, require an explicit user action and consent before upload.
- Do not label a simple blur, crop or clone placeholder as reliable object/person/text removal.

### Photo Studio — overlays and layers
- Add image, transparent PNG, sticker, logo, frame and text overlays.
- Move, resize, rotate, flip and adjust opacity.
- Support layer ordering, visibility, deletion and undo.
- Keep overlay edits non-destructive until export; preserve the original photo.
- Export a composited image to Pictures/CameraAIQC.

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
- Basic photo edits and overlay compositing export viewable image files without overwriting originals.
- Portrait background blur is available only if segmentation and edge quality pass the device test matrix; otherwise the control is clearly marked unsupported/omitted.
- Text, object and person removal are exposed only after a real inpainting engine is integrated and validated with representative images.
- Beauty effects are adjustable and do not visibly damage facial identity or skin texture at normal settings.
- Processing latency, memory use and thermal behavior are recorded.
- Permission denial, offline operation and common failures are handled.
- CI build passes and the exact tested APK is identifiable.

## 8. Deferred acceptance criteria
Generative AI upgrades, iOS and AI Video Studio will receive separate requirements and test matrices when their development phase is approved.

## 9. Success metrics
Camera launch and capture success, image export success, portrait edge quality, retouching quality, removal artifact rate, overlay interaction reliability, p50/p90 processing latency, peak memory, thermal-abort rate, crash-free sessions and user acceptance.
