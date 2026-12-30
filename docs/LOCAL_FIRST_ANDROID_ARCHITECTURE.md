# Camera AIQC — Local-first Android architecture

## Product decision
Phase 1 is offline-first and must not require ChatGPT, OpenAI, a third-party AI account, or a network connection for core camera and media workflows.

## Device execution strategy
- CameraX + Android Camera2 use the Android camera stack and device ISP for capture.
- Android MediaCodec / CameraX Recorder use hardware video encode/decode paths when the device exposes them.
- CPU is the compatibility baseline for local processing.
- GPU and NPU delegates may be selected only after runtime capability checks and device validation; never assume a specific Vivo chipset delegate is available.
- Candidate on-device model runtimes: LiteRT and MediaPipe. Models must be packaged or downloaded through an explicitly designed, optional model update mechanism. No model is considered integrated until its weights, license, memory footprint, latency, and output quality are validated.

## Privacy and networking
- Core camera capture and recording must work with airplane mode enabled.
- No user photo/video is uploaded by the Phase 1 core camera workflow.
- No API key or cloud AI dependency is required in the APK.
- INTERNET and ACCESS_NETWORK_STATE permissions are removed from the current baseline. Add them back only if a justified, user-visible optional feature is implemented with privacy controls.

## Current implementation boundary
- CameraX preview, photo capture, front/back switch, and video recording are implemented in the Android app source.
- This is not yet a complete AI editor. Local AI enhancement, segmentation, object removal, and natural-language command understanding require separately integrated and tested on-device models.
- Validate capture, save-to-gallery, video recording, memory use, thermal behavior, and Android 15 compatibility on the Vivo V29e 5G before release claims.
