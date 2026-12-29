# AI CAMERA PRO — Repository Structure
This is the target layout. The repository currently contains an earlier Vivo AI Camera source ZIP and Gradle metadata; the Android app module must be restored and verified before this tree can be called buildable.

```text
AI-CAMERA-PRO/
├── app/
├── core/
│   ├── common/
│   ├── designsystem/
│   ├── media/
│   ├── camera/
│   ├── ai/
│   └── network/
├── feature/
│   ├── camera/
│   ├── photo/
│   ├── video/
│   ├── gallery/
│   ├── settings/
│   ├── account/       # later
│   └── billing/       # later
├── backend/
│   ├── api/
│   ├── providers/
│   ├── metering/
│   └── deployment/
├── model-cards/
├── docs/
├── gradle/
│   └── libs.versions.toml
├── .github/workflows/
├── settings.gradle
├── build.gradle
└── README.md
```

## Package identity
Proposed namespace: `com.aicamerapro.android`. Keep the application ID stable after public release.

## Module introduction order
1. Restore a complete :app module from the existing source archive.
2. Validate camera capture and lifecycle tests.
3. Extract :core:media and :core:camera.
4. Add :feature:photo and :core:ai.
5. Add :feature:video and export tests.
6. Add :core:network and backend integration after local-first MVP works.

## Repository hygiene
Never commit provider keys, signing keys, user media, generated build outputs, or model binaries without license review. Use documented model versions, integrity hashes and licenses. Use synthetic or licensed test media.
