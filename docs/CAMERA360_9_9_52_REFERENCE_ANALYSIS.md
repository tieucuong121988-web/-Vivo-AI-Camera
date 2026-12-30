# Camera360 9.9.52 — Static Reference Analysis for Camera AIQC

Date: 2026-12-30  
Source examined: user-supplied `Camera360+_Photo+Editor&Selfie_9.9.52_APKPure.apk`

## Purpose and boundary

This document records a static inventory of the supplied APK to inform an independent Camera AIQC implementation. It is not an authorization to copy Camera360 source code, proprietary models, filters, LUTs, makeup packs, artwork, branding, or other protected assets. Camera AIQC must use original code and assets, open-source components under compatible licenses, or components for which the project obtains a license.

Static inspection does not establish that a feature works at runtime, its quality, or its exact user-facing behavior. Do not describe inferred capabilities as verified runtime features.

## 1. APK inventory observed

- ZIP entries: 6,040.
- DEX files: `classes.dex` through `classes7.dex`, plus `assets/39285EFA.dex`.
- Native library ABI directory observed: `armeabi-v7a` only.
- Native shared libraries observed: 34.
- Largest components include `libil2cpp.so` (~49.5 MB), `libunity.so` (~16.7 MB), `libDeepRetouch.so` (~12.6 MB), `libpg_face_detector.so` (~7.0 MB), and `libPinguoImageSDK.so` (~6.6 MB).
- Unity-related assets include `assets/bin/Data/Managed/Metadata/global-metadata.dat` and `assets/bin/Data` content.
- The package contains filter catalog data, LUT images, makeup configuration JSON and makeup archives.
- Model-like assets observed include `pg13_face_restoration_mobile_arch.fb` and a `.pth.fb` asset. Their exact model architecture, license and runtime use have not been established.

## 2. Native library names observed

The following names were present under `lib/armeabi-v7a/`:

`lib39285EFA.so`, `libBugly.so`, `libBugly_Native.so`, `libDeepRetouch.so`, `libDeepVision.so`, `libMemoryTest.so`, `libPinguoImageSDK.so`, `libblingbling.so`, `libc++_shared.so`, `libgifimage.so`, `libijkffmpeg.so`, `libijkplayer.so`, `libijksdl.so`, `libil2cpp.so`, `libimage-native.so`, `libimagepipeline.so`, `libmain.so`, `libnative-filters.so`, `libnative-imagetranscoder.so`, `libomp.so`, `libpg_face_detector.so`, `libpl_droidsonroids_gif.so`, `libremoverpen.so`, `libsignature.so`, `libsignaturekey.so`, `libstatic-webp.so`, `libtrace-canary.so`, `libunity-interface.so`, `libunity.so`, `libweibosdkcore.so`, `libxlua.so`, and SoundTouch-related libraries.

Library names suggest areas such as portrait processing, face detection, image filters, media playback/transcoding and Unity runtime. Names alone do not prove exact algorithms or features.

## 3. Assets and resource families observed

- `assets/builtin_data/beauty/makeup.zip`
- `assets/builtin_data/beauty/selfdefmakeup/*_cn.json` and `*_en.json`
- `assets/builtin_data/beauty/stylemakeup/*_cn.json` and `*_en.json`
- `assets/builtin_data/filters/` with filter catalog databases, JSON descriptors, thumbnails and image assets
- `assets/lut/` with LUT image files
- `assets/shader/lut.glsl`
- `assets/standard_face_points.json`
- `assets/pg13_face_restoration_mobile_arch.fb`

These resources indicate that the APK packages substantial beauty/makeup/filter data and image-processing assets. They must remain reference evidence only unless the relevant rights holder grants a license.

## 4. Clean-room Camera AIQC feature map

| Reference area suggested by package | Independent AIQC implementation target | Validation required |
|---|---|---|
| Face detector library and face-point data | Use a licensed or open-source face landmark detector; define our own face mesh contract | Pose, occlusion, multiple faces, varied lighting |
| Deep retouch / face restoration assets | Build or license a portrait enhancement model | Identity preservation, skin texture, artifacts, latency |
| Makeup configuration and archives | Create original makeup styles, assets and rendering pipeline | Alignment, skin-tone range, intensity controls |
| Filter catalog, LUT and shader assets | Create original color presets and LUTs | Color accuracy, preview/export consistency |
| Remover-related native library | Implement or license object removal/inpainting | Edge quality, complex backgrounds, failure handling |
| IJK/FFmpeg/SoundTouch family | Evaluate compatible media libraries under their licenses | Codec support, export stability, audio sync |
| Unity/IL2CPP runtime | Do not copy runtime or app code; keep AIQC's native Android architecture unless a measured need justifies a different engine | APK size, startup, memory, maintainability |

## 5. Implications for current Camera AIQC architecture

The current project requirements specify Kotlin, Jetpack Compose and CameraX. Keep that architecture for the Android camera shell unless benchmarks justify a deliberate change. Add independently testable modules behind stable interfaces:

1. `face-analysis`: face landmarks and quality signals.
2. `portrait-enhancement`: licensed/owned model inference, strength controls and identity-preservation checks.
3. `makeup-renderer`: original makeup assets and landmark-driven overlays.
4. `color-engine`: original LUT/preset pipeline with matching preview and export.
5. `object-removal`: separately licensed or developed inpainting engine.
6. `media-engine`: video decode/encode and audio processing using license-reviewed dependencies.
7. `model-runtime`: model versioning, device capability checks, memory/thermal limits and graceful fallback.

Each module needs an explicit input/output contract, unit tests, instrumentation tests and benchmark records. No AI feature should be marked complete merely because its screen or button exists.

## 6. ABI and device compatibility note

Only `armeabi-v7a` native libraries were observed in this APK inventory. This does not prove that the app cannot run on a 64-bit phone; Android compatibility depends on package metadata, OS support and device configuration. For AIQC, build and validate the required ABIs deliberately, including `arm64-v8a` for modern Android devices, and test on the Vivo V29e 5G.

## 7. Work not yet performed

- No runtime installation or interaction test of Camera360 was performed.
- No full DEX decompilation or native reverse engineering was performed.
- No model inference or output-quality benchmark was performed.
- No license or ownership verification was performed for any third-party component.
- No Camera AIQC code was copied from this APK.

## 8. Acceptance rule

Camera AIQC may claim parity with a reference capability only after an independently implemented or properly licensed feature is demonstrated on supported devices, with reproducible tests and documented quality/performance results.
