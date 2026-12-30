# Camera AIQC — Android AI Photo Studio Specification

## Current scope
This specification covers the current Android-first phase. AI Video Studio and the iOS client are deferred until Android has been implemented and evaluated; they are not current-phase acceptance blockers.

## Product intent
AIQC Intelligence is an in-app assistant for practical photo enhancement. It must orchestrate real image operations and models, not present placeholder controls as working AI.

## User experience
1. User captures or imports a photo.
2. User chooses an available operation or describes the desired enhancement.
3. The app identifies whether processing is on-device or requires an explicitly consented cloud operation.
4. The app shows progress and handles cancellation or failure safely.
5. User compares the result with the original and exports an edited copy.

## Android photo capabilities
### Foundation
- Automatic exposure and white-balance analysis/recommendation.
- Supported denoise and sharpening operations.
- Face/subject detection or segmentation where supported; use only as editing signals, not identity recognition.
- Crop, rotate, exposure, contrast, saturation, white balance and natural presets.
- Before/after comparison and non-destructive export.

### Advanced, only after model integration and validation
- Portrait retouch with adjustable intensity.
- Background replacement, object removal/inpainting, old-photo restoration and super-resolution.
- These must not be advertised as available until a real compatible model or algorithm is integrated and tested on the target device.

## Device and performance validation
- Primary device: Vivo V29e 5G, Android 15.
- Test representative portrait, landscape, low-light and high-resolution images.
- Record input dimensions, output dimensions, processing latency, peak memory, thermal behavior and failure rate.
- Preserve facial identity and geometry; avoid unrequested changes to a person's appearance.
- Handle unsupported formats, insufficient memory, interruption and model-load failures gracefully.

## Architecture and privacy
- Prefer on-device inference using compatible ML Kit, MediaPipe or LiteRT components after verifying dependency and device compatibility.
- Cloud inference is optional and requires explicit user action and consent before media upload.
- Never embed provider master keys in the Android app.
- Do not log image bytes, face landmarks, personal media paths or access tokens.
- Preserve originals and export edited copies.
- Remove location metadata from shared exports by default unless the user opts in.

## Validation gates
Each AI operation must have a named model/algorithm, version, license/attribution, supported input profile, device coverage, quality tests, latency/memory measurements and a failure fallback. No placeholder button may be presented as a working AI feature.

## Deferred work
Short-video workflows, video export and the iOS implementation will be specified and scheduled after Android validation.
