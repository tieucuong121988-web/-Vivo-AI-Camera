# Camera AIQC — AI Studio Product & Technical Specification

## Product intent
AIQC Intelligence is an in-app assistant focused on image enhancement and short-video creation. It is a workflow orchestrator, not a claim of unrestricted general intelligence.

## User experience
1. User chooses an image or a supported short clip.
2. User describes the desired result or chooses a named operation.
3. AIQC shows the proposed edits, processing location (on-device or cloud), estimated resource needs and any upload notice.
4. User confirms.
5. The app processes, previews the result, and lets the user compare, undo, or export a copy.

## Image capabilities — phased
- Foundation: automatic exposure/white-balance suggestion, denoise/sharpen where supported, portrait face detection/segmentation where supported.
- Advanced: object removal/inpainting, background replacement, portrait retouch, old-photo restoration, super-resolution, cinematic looks.
- Never promise a capability until a real model or algorithm is integrated and validated on target devices.

## Short video
- Initial supported input profile: clip duration up to 60 seconds.
- First workflows: trim/crop, color correction, stabilization where supported, selected AI enhancement/effect pipeline.
- A 60-second input limit is not a 60-second processing-time guarantee. Show actual progress and allow cancellation when safe.
- Validate codec, resolution, frame rate, thermal load, memory and output size. Fall back to a simpler local pipeline when necessary.

## Architecture and privacy
- Prefer on-device inference using supported LiteRT/MediaPipe/ML Kit/Core ML models.
- Cloud inference is optional and requires an explicit user action and consent before media upload.
- Do not embed provider master keys in the mobile app.
- Keep credentials server-side; use scoped, short-lived tokens if cloud is enabled.
- Do not log image/video bytes, face landmarks, personal media paths or access tokens.
- Preserve originals; use non-destructive edit recipes and export copies.
- Remove location metadata from shared exports by default unless the user opts in.
- Provide a clear explanation when a feature needs cloud processing or is unavailable offline.

## Validation gates
- Each operation must have a named model/algorithm, supported input profile, device coverage, quality tests, latency/memory measurements and a failure fallback.
- No placeholder button may be presented as a working AI feature.
- Measure quality and speed on representative photos and clips, including low-light and portrait samples.
