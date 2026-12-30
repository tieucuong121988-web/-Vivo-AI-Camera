# Open Camera 1.57.1 — Camera AIQC Baseline Assessment

Date: 2026-12-30
Status: Initial binary inspection; source-level compatibility review pending.

## 1. Input artifact inspected

- User-provided file: `open-camera-1-57-1.apk`
- Container size: approximately 5.0 MiB.
- APK archive contains compiled DEX files and Android build metadata.
- Embedded version-control metadata reports Git revision:
  `f8e19e4ec2e4069c3802c44fbaf2960872101e98`
- The APK includes a copy of the GPL-3.0 license text.

This is a compiled APK, not an editable Android source project. Binary inspection alone does not establish the exact source tree, dependency graph, build reproducibility, runtime behavior, or device compatibility.

## 2. Engineering decision

Do not patch or re-sign the supplied APK as the product development strategy. Recover and inspect the corresponding Open Camera source at the embedded revision, establish a reproducible source build, and compare its camera implementation with Camera AIQC's existing Android architecture.

The existing Camera AIQC architecture specifies a native Kotlin/Jetpack Compose/CameraX client. Open Camera may be used as a technical reference and, if source-level evaluation supports it, as a GPL-3.0 codebase for a compliant derivative. A decision to incorporate its code must be explicit and must account for GPL-3.0 obligations, including providing corresponding source and preserving required notices when distributing a derivative. Keep a clean-room/native implementation option open if the project intends a proprietary distribution model incompatible with GPL obligations.

## 3. Candidate capabilities to evaluate from source

- Camera preview and lifecycle handling.
- Photo capture and supported capture controls.
- Focus, exposure, zoom, flash and camera switching.
- Camera2 capability discovery and device-specific fallbacks.
- Image output, metadata handling and MediaStore persistence.
- Video recording pipeline and supported output profiles.
- Permission handling, orientation and interruption recovery.

No capability is considered adopted or validated until source inspection, build tests and physical-device tests confirm it.

## 4. Camera AIQC product layer

The Open Camera baseline is only the capture foundation. Camera AIQC must add its own user experience and processing architecture:

1. Voice-first natural-language command entry.
2. Intent parsing into a typed, reviewable edit plan.
3. Task routing to real local algorithms/models or an explicitly consented cloud operation.
4. Non-destructive image processing with original preservation.
5. Before/after preview, cancellation and clear failure recovery.
6. Quality checks and device-aware output sizing.

Initial voice commands should map to a limited set of real operations (for example exposure, white balance, crop, denoise/sharpen when supported and export). Advanced requests such as object removal, generative replacement and 6K enhancement must remain unavailable until compatible models/pipelines are integrated and benchmarked.

## 5. 6K and hardware constraints

Treat 6K as a quality/output target, not a guaranteed capture mode. Separate:
- native sensor capture resolution and supported video profiles;
- AI or conventional upscaling output dimensions;
- actual recovered detail versus interpolated pixels.

On the Vivo V29e 5G, validate camera sensor modes, Camera2/CameraX capabilities, codec profiles, memory pressure, thermal behavior and processing time before exposing any 6K claim. A 6K export must be clearly identified as upscaled when it is not native capture.

## 6. Required next engineering steps

- Obtain the upstream source corresponding to the embedded revision and inspect its license and build files.
- Inventory modules, dependencies, Android minimum SDK and camera API usage.
- Build the unmodified source reproducibly before making changes.
- Run a feature/capability comparison against the Camera AIQC requirements.
- Decide whether to reuse GPL source or implement the required capture behavior natively.
- Prototype the voice-to-edit-plan flow separately from the capture engine.
- Validate capture and at least one real AI photo operation on the Vivo V29e 5G.

## 7. Acceptance rule

A successful build is not proof of a working product. Each delivered feature requires implementation evidence, repeatable tests, documented device limitations and physical-device validation. Do not label a feature "AI-powered" unless a real model or algorithm performs the operation.
