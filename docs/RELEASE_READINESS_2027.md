# Camera AIQC — 2027 Launch Readiness Plan
Status snapshot: 2027-01-01
Release target: Android-first production launch

## Executive decision
Prepare the first public launch as Camera AIQC Android Edition. Do not publish a build as production until the release gates below are met. A passing CI build is necessary but does not prove physical-device behavior, image quality, or production signing.

## Verified repository snapshot
- The repository has an Android debug build workflow at `.github/workflows/build-apk.yml`.
- A production release workflow exists at `.github/workflows/production-release.yml`. It expects four GitHub Actions secrets: `AIQC_RELEASE_KEYSTORE_BASE64`, `AIQC_RELEASE_KEYSTORE_PASSWORD`, `AIQC_RELEASE_KEY_ALIAS`, and `AIQC_RELEASE_KEY_PASSWORD`.
- Pull request #3 (Phase 1 portrait retouching engine) is still open and marked draft in the snapshot. Its description identifies implemented source areas and explicitly lists several features as not implemented or not validated.
- Recent PR CI has successful build runs, but no production release was found in the repository Releases collection at this snapshot.
- The LOG & Cinematic Color Engine specification has been added to the product documentation. This is a requirement/specification, not evidence that the runtime LUT implementation is complete.

## Release 1 scope — must work, not merely appear in the UI
1. Camera: reliable preview, front/rear switch, capture, flash/zoom/exposure where supported, permission and failure handling.
2. Photo Studio: import, crop/rotate, core color controls, before/after, non-destructive export to local gallery.
3. Portrait enhancement: real processing with adjustable intensity; do not describe face detection alone as retouching. Verify quality on representative photos.
4. Color looks: real bundled presets/LUT assets, strength slider, neutral reset, matching preview/export recipe. Do not claim LOG/HDR support unless the device pipeline and saved media prove it.
5. Privacy: local-first processing, originals preserved, no hidden media upload, clear permissions and disclosures.
6. Release engineering: versioned release, production signing, APK signature verification, reproducible artifact identification and release notes.

## Deferred from Release 1 unless already fully implemented and validated
- Real-time graded video recording and full AI video editing.
- Multi-frame night fusion.
- Full manual Pro controls that the active device does not expose.
- Segmentation, object/person/text removal, background replacement and other generative operations without validated models.
- LOG/HDR capture on unsupported camera paths.

## Mandatory acceptance gates
- [ ] PR #3 reviewed, non-draft, and merged only after code review and successful checks.
- [ ] Main-branch CI build succeeds for the exact release commit.
- [ ] Production signing secrets are configured securely; signing key is not committed to source control.
- [ ] Signed release APK builds and `apksigner verify` passes.
- [ ] Install and launch on Vivo V29e 5G / Android 15; camera capture and repeated use succeed.
- [ ] Photo import, editing, export and original preservation succeed.
- [ ] Portrait retouch and each advertised LUT preset are exercised with real images and inspected for defects.
- [ ] Color preview/export consistency, output metadata and unsupported LOG/HDR fallback are checked.
- [ ] Permission denial, offline operation, low memory, cancellation and thermal behavior are checked.
- [ ] APK version, package ID, SHA-256, release notes and known limitations are published with the artifact.

## Launch policy
- Do not label debug APKs, draft PR artifacts or unsigned packages as the official production release.
- Do not claim physical-device validation until the exact candidate has actually been installed and exercised on the target device.
- The user may perform final hands-on acceptance after a buildable, signed candidate is prepared; that does not remove the need for automated build/signature and source-level checks.
- Keep launch messaging limited to features that pass the acceptance gates. A smaller reliable release is preferable to advertising unfinished features.

## Immediate next actions
1. Review and complete the Phase 1 implementation in PR #3; reconcile the PR with the newly added LUT/LOG requirements.
2. Inspect the actual Android source and add missing production-critical behavior, not placeholder controls.
3. Run main-branch CI and production release workflow after the signing secrets are securely configured.
4. Deliver the signed APK with its exact commit and SHA-256; provide concise installation and known-limitations notes.
5. Collect user acceptance and then schedule subsequent video/advanced camera work.
