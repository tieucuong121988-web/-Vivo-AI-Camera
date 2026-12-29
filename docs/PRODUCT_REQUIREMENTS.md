# AI CAMERA PRO — Product Requirements Document
Version 1.0 | Product direction approved | Android

## Vision
Combine a smart camera with AI photo and video studios. Help everyday users, creators, and small businesses capture, enhance, edit, and export professional-looking media with minimal steps.

The 60-second target applies only to defined short-media workflows on supported devices. It is not a guarantee for long clips, large files, or cloud generative tasks.

## Product principles
1. Preserve identity: portrait enhancement must not silently change facial identity or geometry.
2. Local-first: capture, preview, basic edits, and supported inference run on-device.
3. Cloud by consent: upload media only after a clear explanation and explicit user action.
4. Non-destructive: preserve originals and store edit recipes until export.
5. Honest progress: report real progress and explain delays.
6. Cost-aware: route to cloud only when it adds meaningful value; meter costly tasks.
7. Vietnamese-first, accessible, and usable on mid-range Android phones.

## Target users
- Everyday users who want attractive photos without complex editing.
- TikTok, Reels, Shorts, and YouTube creators.
- Small businesses and online sellers producing product images and promotional clips.

## Core journeys
### Capture and enhance a photo
Open camera → capture → local analysis → recommended edits → before/after preview → save an edited copy.

### Edit a photo
Choose an image with Android Photo Picker → select Auto Enhance, Portrait, Background, Object Removal, or Color → local processing or consented cloud task → preview → export.

### Create a short video
Select clips → choose 9:16, 16:9, or 1:1 → create editable draft (trim/order/color/text/captions) → preview → export MP4 and verify playback.

## Functional requirements
### Smart Camera
- CameraX preview, front/rear switch, photo capture, video recording.
- Flash/torch, zoom, exposure and focus where device capabilities permit.
- Capability-aware controls; graceful permission-denied behavior.
- Save via MediaStore; import via Android Photo Picker.

### Photo Studio
- Non-destructive edit recipe tied to original media.
- Crop, rotate, exposure, contrast, white balance, saturation, color presets.
- Face/subject detection and segmentation as editing signals, not identity recognition.
- Natural portrait retouch with adjustable strength.
- Background replacement, object removal, denoise and upscale in later phases based on model/device capability.
- Before/after preview and export quality selection.

### Video Studio
- Import, trim, reorder, crop and aspect-ratio conversion.
- Basic transitions, text overlays, color adjustments, optional audio track.
- Optional speech-to-text captions with language selection.
- MP4 export with resolution/bitrate presets, progress and cancellation.
- Do not market the MVP as a full professional nonlinear editor.

### AI execution
- Task router chooses local or cloud based on model availability, device memory/thermal state, connectivity, privacy choice, and cost.
- Model cards define input/output, size, memory, latency, license and device compatibility.
- No provider master API keys in the APK.
- Provide non-AI fallback for core editing where possible.

### Accounts and monetization (later phase)
- Guest mode for local features.
- Subscription/credit ledger only after core product validation.
- Show price/credit cost before paid cloud tasks; support purchase restore and cancellation.

## Non-functional requirements
- Proposed minimum Android 10 (API 29), subject to dependency and device tests.
- Use the current Google Play target SDK requirement at release; SDK 35 is only the existing baseline.
- Vietnamese first; externalize strings for localization.
- Never block main thread with media processing.
- Bound memory; use scaled previews/tiling for large images and streaming for video.
- Respect thermal status and reduce inference load when hot.
- Preserve originals; publish exports only after successful render.
- Do not collect media content by default in analytics.
- Accessibility: content descriptions, scalable text, adequate touch targets and contrast.

## MVP acceptance criteria
- Camera preview, photo capture and video recording work on Vivo V29e 5G / Android 15.
- Imported photos support crop/rotate/basic color edits and export.
- Imported video supports trim/crop and playable MP4 export.
- At least one real on-device AI feature is integrated and benchmarked on the reference phone.
- Original media is not overwritten by default.
- Cloud upload requires explicit user invocation and confirmation.
- CI creates an installable debug APK; release signing is separate and secure.
- Record startup, capture, export, memory, thermal and latency test results.

## Out of scope for MVP
- Full multi-track professional editor.
- Identity recognition or face database.
- Automatic public social-media posting.
- Training foundation models on user media.
- Universal 60-second guarantee.
- Provider API keys embedded in client.

## Success metrics
Capture/save success, photo/video export success, p50/p90 latency by device class, crash-free sessions, thermal-abort rate, accepted suggestions, repeat use, cloud cost per completed task, and paid-task gross margin.
