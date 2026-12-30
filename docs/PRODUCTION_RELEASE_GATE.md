# Camera AIQC — Production Release Gate

This repository must not publish a debug APK as an official product release.

## Release signing setup

Configure these repository Actions secrets before running the production workflow:

- `AIQC_RELEASE_KEYSTORE_BASE64`: base64-encoded Android upload/release keystore.
- `AIQC_RELEASE_KEYSTORE_PASSWORD`: keystore password.
- `AIQC_RELEASE_KEY_ALIAS`: signing key alias.
- `AIQC_RELEASE_KEY_PASSWORD`: signing key password.

Keep the keystore and passwords outside Git. Back up the keystore securely; losing the app signing key can prevent future updates. Never paste credentials into issues, commits, chat, or workflow logs.

The workflow `.github/workflows/production-release.yml` builds a signed APK and Android App Bundle, verifies the APK signature, and publishes a GitHub Release only when invoked by a version tag.

## Product gates — not yet certified

A successful signed build is packaging evidence, not proof that the product is ready. Before tagging a public 1.0 release, the team must demonstrate:

- Reliable camera preview, capture, recording, camera switching, and media export on supported Android devices.
- Full-resolution non-destructive photo editing and correct output handling.
- At least one genuinely integrated AI photo operation, with model/provider, license, privacy, latency, memory and quality evidence documented.
- No placeholder AI controls represented as working features.
- Permission-denied, offline, low-memory, interrupted-task and thermal behavior tested.
- Privacy policy, terms, support contact, data deletion and cloud-consent disclosures published.
- Dependency, license and security review completed.
- Exact release APK/AAB checksums and test evidence retained.

## Current known gap

The current Android source implements CameraX capture/recording and basic color adjustments. Those color adjustments are conventional image processing, not an AI photo enhancement model. The repository does not yet provide evidence that a real AI photo operation has been integrated and validated on the Vivo V29e 5G. Do not declare Production 1.0 ready until this gap and the other gates are closed.
