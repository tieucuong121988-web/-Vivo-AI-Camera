# Camera AIQC — Product Requirements Document
Version 1.1 | Dual-platform scope approved | iOS 14+ and Android 14+

## 1. Vision
Camera AIQC combines a smart camera with AI photo and video studios. It helps everyday users, creators and small businesses capture, enhance, edit and export professional-looking media with minimal steps.

The product supports **iOS 14 and later** and **Android 14 (API 34) and later**. The 60-second target applies only to defined short-media workflows on supported devices; it is not a guarantee for long clips, large files or cloud generative tasks.

## 2. Product principles
1. Native camera and media integration on each operating system.
2. Preserve identity: portrait enhancement must not silently change facial identity or geometry.
3. Local-first: capture, preview, basic edits and supported inference run on-device.
4. Cloud by consent: upload media only after clear disclosure and explicit user action.
5. Non-destructive: preserve originals and store edit recipes until export.
6. Honest progress and cost-aware cloud routing.
7. Vietnamese-first, accessible and usable on supported mid-range devices.

## 3. Target users
- Everyday users who want attractive photos without complex editing.
- TikTok, Reels, Shorts and YouTube creators.
- Small businesses and online sellers producing product images and promotional clips.

## 4. Core journeys
### Capture and enhance a photo
Open camera → capture → local analysis → recommended edits → before/after preview → save an edited copy.

### Edit a photo
Select media using the platform picker → choose Auto Enhance, Portrait, Background, Object Removal or Color → local processing or consented cloud task → preview → export.

### Create a short video
Select clips → choose 9:16, 16:9 or 1:1 → create editable draft (trim/order/color/text/captions) → preview → export MP4 and verify playback.

## 5. Functional requirements
### Smart Camera
- Android: CameraX preview/capture/recording.
- iOS: AVFoundation capture session, photo output and video recording.
- Front/rear camera switching and flash/torch, zoom, exposure and focus where device capability permits.
- Capability-aware controls and graceful permission-denied behavior.
- Save using MediaStore on Android and Photos framework on iOS; import through Android Photo Picker and iOS Photos picker/documented system selection APIs.

### Photo Studio
- Shared edit-recipe specification with native renderers on each platform.
- Crop, rotate, exposure, contrast, white balance, saturation and color presets.
- Face/subject detection and segmentation as editing signals, not identity recognition.
- Natural portrait retouch with adjustable intensity.
- Background replacement, object removal, denoise and upscale in later phases according to model/device capability.
- Before/after preview and export quality selection.

### Video Studio
- Import, trim, reorder, crop and aspect-ratio conversion.
- Basic transitions, text overlays, color adjustments and optional audio track.
- Optional speech-to-text captions with language selection.
- MP4 export with resolution/bitrate presets, progress and cancellation.
- Android implementation based on Media3; iOS implementation based on AVFoundation.
- Do not market the MVP as a full professional nonlinear editor.

### AI execution
- Shared task contract and model metadata across platforms.
- Native router selects local/cloud based on model availability, memory, thermal state, connectivity, privacy choice and cost.
- Android on-device stack may use ML Kit, MediaPipe and LiteRT; iOS may use Vision and Core ML.
- Cloud upload requires explicit consent for each relevant operation.
- No provider master API keys in either app.
- Provide non-AI fallback for core editing where possible.

### Monetization
- The app is sold as a one-time paid download on Google Play and the Apple App Store.
- No subscriptions, recurring plans, mandatory credit/token purchases or paywalled core features.
- Buyers can use the released app's included features without further mandatory payments.
- Prioritize on-device AI and predictable infrastructure costs. Any cloud feature included in the purchase must have a sustainable, disclosed usage policy; do not silently introduce extra charges.
- Use Google Play Billing and StoreKit only for the one-time app purchase where applicable.


## 6. Non-functional requirements
- Minimum OS: iOS 14; Android 14 / API 34.
- Use the latest applicable App Store and Google Play SDK/build requirements at release.
- Separate platform UI and hardware adapters; share API schemas, design tokens, feature behavior and model contracts.
- Avoid blocking UI thread for media processing.
- Bound memory; use scaled previews/tiling for large images and streaming for video.
- Respect thermal state and reduce inference load when hot.
- Preserve originals; publish exports only after successful render.
- No media content in analytics by default.
- Accessibility: content descriptions, scalable text, adequate touch targets and contrast.

## 7. MVP acceptance criteria
- Camera preview, photo capture and video recording work on supported physical iPhone and Android test devices.
- Android validation includes Vivo V29e 5G running Android 15.
- Imported photos support crop/rotate/basic color edits and export on both platforms.
- Imported video supports trim/crop and playable MP4 export on both platforms.
- At least one real on-device AI feature is integrated and benchmarked separately on each OS.
- Originals are not overwritten by default.
- Cloud upload requires explicit user invocation and confirmation.
- CI builds Android and iOS targets independently.
- Test results include startup, capture, export, memory, thermal and latency results per device.

## 8. Out of scope for MVP
- Full multi-track professional editor.
- Identity recognition or face database.
- Automatic public social-media posting.
- Training foundation models on user media.
- Universal 60-second guarantee.
- Provider API keys embedded in clients.

## 9. Success metrics
Capture/save success, photo/video export success, p50/p90 latency by platform/device class, crash-free sessions, thermal-abort rate, accepted suggestions, repeat use, cloud cost per task and paid-task gross margin.
