# AI CAMERA PRO — Dual-Platform Repository Structure
Target layout for iOS 14+ and Android 14+. Existing repository currently contains an older Android source archive and Gradle metadata; app targets still need to be restored/created and build-verified.

```text
AI-CAMERA-PRO/
├── android/
│   ├── app/
│   ├── core/{common,designsystem,media,camera,ai,network}/
│   └── feature/{camera,photo,video,gallery,settings,account,billing}/
├── ios/
│   ├── AICameraPro.xcodeproj/
│   ├── App/
│   ├── DesignSystem/
│   ├── CameraKit/
│   ├── MediaKit/
│   ├── AIKit/
│   ├── PhotoStudio/
│   ├── VideoStudio/
│   └── SharedNetworking/
├── shared/
│   ├── api-schema/
│   ├── edit-recipes/
│   ├── model-cards/
│   └── design-tokens/
├── backend/
│   ├── api/
│   ├── providers/
│   ├── metering/
│   └── deployment/
├── docs/
├── .github/workflows/
└── README.md
```

## Platform identity
- Android application ID/namespace: `com.aicamerapro.android` (proposed).
- iOS bundle identifier: `com.aicamerapro.ios` (proposed).
- Minimum deployment: Android API 34; iOS 14.0.
- Do not change published identifiers after store release without an explicit migration plan.

## Build order
1. Recover Android source and produce a reproducible Android debug build.
2. Create iOS Xcode project and simulator CI build with deployment target 14.0.
3. Define and test shared edit-recipe and AI task API contracts.
4. Implement camera and media library flows on both platforms.
5. Implement Photo Studio, then Video Studio, with per-platform renderers.
6. Add backend cloud AI only after local workflows and consent UX are verified.
7. Add account and native in-app purchases in a later commercial phase.

## Repository hygiene
Never commit provider keys, signing keys, user media or unlicensed model binaries. Keep Android and Apple signing materials in protected CI secrets. Model files require license review, versioning and integrity hashes.
