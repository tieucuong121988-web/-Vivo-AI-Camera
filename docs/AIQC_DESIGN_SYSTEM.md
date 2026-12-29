# Camera AIQC — Design System v1

## Brand direction
- Product name: Camera AIQC
- Brand signature: Lâm Quốc Cường
- Positioning: Smart Camera · AI Photo Studio · AI Video Studio
- Core palette: deep navy/black (#080D19), metallic gold (#F4BD45), electric blue (#14618B / #64C8EF), white.
- Visual principle: premium, precise, camera-first, clear Vietnamese labels, restrained glow. Avoid clutter and avoid copying any other camera app's proprietary screen.

## Original identity assets
- Primary vector mark: ../branding/aiqc-logo.svg
- The mark combines a camera lens and an abstract dragon-like sweep. Use the same mark on launcher icon, splash screen, app header and exported brand materials.
- Export adaptive Android launcher icon foreground/background from the SVG; do not use a screenshot of the promotional mockup as the launcher icon.

## Main navigation
1. Camera
2. Photo Studio
3. Video Studio
4. AI Studio
5. Gallery / Projects
6. Settings

## Camera screen
- Viewfinder occupies the majority of the screen.
- Top controls: flash, HDR/auto mode, timer, settings.
- Zoom row: only expose physical/logical camera ratios actually reported by CameraX; never fake 0.6x/2x.
- Modes: Night, Portrait, Photo, Video, Short Video.
- Capture button, gallery thumbnail, camera switch.
- Quick settings: aspect ratio (1:1, 4:3, 16:9, full sensor), timer (off/3/5/10 s), grid, level, anti-shake when supported.
- Camera permissions must be requested contextually and denial must not crash the app.

## Photo Studio
- Non-destructive editing. Preserve the original by default.
- Sections: Light, Color, Detail, HSL, Curves, Filters, Crop.
- Sliders: exposure, brightness, contrast, highlights, shadows, saturation, vibrance, temperature, tint, sharpness, clarity, noise reduction.
- HSL: hue, saturation and luminance per supported color channel.
- Curves: RGB composite and per-channel curves.
- Live preview, numeric value, reset per slider, reset all, undo/redo, compare original, export copy.
- All controls must change rendered pixels, not just update labels.

## Video Studio
- Import a video, trim, crop, rotate, basic color adjustments, preview, export MP4.
- AI short-video workflows accept clips up to 60 seconds in the first supported profile. Display the actual duration/size limit and reject longer inputs gracefully; do not claim every operation finishes within 60 seconds.
- Preserve source video; export a new file.

## Accessibility and usability
- Minimum 48dp touch targets, high contrast, readable Vietnamese labels, screen-reader descriptions.
- Avoid icon-only controls without content descriptions.
- Provide progress, cancellation where safe, and clear error messages.
