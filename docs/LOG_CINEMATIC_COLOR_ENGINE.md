# AIQC LOG & Cinematic Color Engine
Version 1.0 | Android-first feature specification

## Goal
Provide controllable, repeatable cinematic color looks for live camera preview and still-photo capture, inspired by the reference clip's one-tap vivid color and adjustable LUT strength. This is a color-processing feature, not a claim of generative AI. It must work locally and must not require cloud upload.

## User-facing controls
- **Looks / LUT presets:** Natural, Vivid, Golden Hour, Cinematic Warm, Teal & Orange, Portrait Soft, Landscape, Vintage and Monochrome. Ship only presets that have been authored, licensed where necessary, and visually QA-reviewed.
- **Strength:** 0–100%, default 70%; 0% is neutral and 100% is the authored look at full intensity.
- **Fine controls:** saturation, contrast, highlights, shadows, temperature and tint. Keep controls bounded and expose a reset action.
- **Before / after:** hold-to-compare and neutral reset; show the selected look name and strength.
- **Live preview:** apply the selected look to the viewfinder with a low-latency preview path. Capture/export must replay the same versioned recipe on the high-quality source.
- **One-tap Auto Color:** optional assisted recommendation based on scene statistics; it must not be labelled AI until a validated model is actually used. Always allow manual override.

## LOG and color-management rules
- Treat LOG as a capture/input color profile, not as a synonym for a LUT or a saturation filter.
- Only expose LOG capture when Camera2 reports a supported output path/profile on the active camera. Never imply that every Vivo lens supports LOG.
- For ordinary SDR camera frames, use a documented SDR input transform; do not apply a LOG-to-Rec.709 transform to already tone-mapped SDR footage.
- If a supported LOG source is available, use a matching, documented input transform before the creative look. Prevent double transforms.
- Preserve correct color-space metadata and handle sRGB / Display P3 / supported HDR paths explicitly. Do not silently label SDR output as HDR or LOG.
- Keep skin tones and highlight detail natural; avoid channel clipping and oversaturation. Offer an intensity slider rather than forcing a strong look.

## Android architecture
1. CameraX/Camera2 adapter supplies preview frames and capability metadata.
2. Color pipeline identifies input transfer function, primaries and dynamic range.
3. A deterministic LUT/3D-LUT renderer applies the technical input transform (when needed), creative look and user adjustments.
4. Preview uses a bounded, reusable GPU texture path where device benchmarking confirms support; otherwise use a lower-cost CPU fallback or disable live look with a clear explanation.
5. Still export replays the same recipe on the full-resolution source, off the UI thread, preserving the original.
6. Persist recipe ID/version, strength and fine-control values with the edit session so results are reproducible.

Use a versioned preset manifest containing preset ID, display name, LUT asset path, LUT size/format, supported input profiles, author/license attribution, version and integrity hash. Never download arbitrary LUT files or execute untrusted shader code.

## Video scope
- The reference's live color while recording is a desired capability. Do not treat the current video recording path as proof that real-time video LUT rendering/export exists.
- Add real-time video looks only after the camera preview and encoder can share a timestamp-safe frame path without breaking audio/video sync, frame pacing, thermal stability or codec compatibility.
- If the recording pipeline cannot encode the processed frames, show the look as preview-only and disclose that the saved video is ungraded; do not claim otherwise.
- Video grading/export is a separately testable milestone and must not block a stable still-photo release.

## Performance, safety and quality gates
- No unbounded frame queues; use latest-frame-wins for preview and release every frame/buffer on all paths.
- Never block the camera or Compose main thread. Adapt preview resolution/effect complexity under memory or thermal pressure.
- Measure preview latency, dropped frames, capture success, export duration, peak memory and thermal behavior on the Vivo V29e 5G / Android 15.
- Test daylight, backlit scenes, night scenes, saturated sunsets, foliage, neutral surfaces and diverse skin tones.
- Validate neutral mode, clipping, banding, color shifts, orientation, metadata and before/after consistency.
- Keep originals untouched; export edited copies through MediaStore.
- No cloud transfer is required for LUT/color processing. Any future cloud-assisted scene recommendation requires explicit consent.

## Acceptance criteria
- A user can select a real bundled look, change strength from 0–100%, reset to neutral and compare before/after.
- The live preview and still export use the same preset version and recipe within documented color tolerances.
- Preset assets are present, integrity-checked and have documented provenance/licensing.
- Unsupported LOG/HDR paths are hidden or clearly disabled based on actual camera capability.
- The app never claims LOG capture, HDR output or graded video unless the produced media is verified to have that property.
- Camera capture remains reliable under sustained preview; performance and thermal measurements are recorded on the target device.
- The feature remains usable offline and preserves the original image.
