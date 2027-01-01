# Camera AIQC production release checklist

## Android compatibility
- Minimum supported API level: 26.
- Android 14: API 34; Android 15: API 35; later Android versions are included by the minSdk/targetSdk compatibility policy.
- Build with JDK 17 and Android SDK 35.

## Signing requirements
The production workflow intentionally fails closed if a release signing key is not configured. Configure these GitHub Actions repository secrets before publishing:
- `AIQC_RELEASE_KEYSTORE_BASE64`: base64-encoded Java keystore file.
- `AIQC_RELEASE_KEYSTORE_PASSWORD`: keystore password.
- `AIQC_RELEASE_KEY_ALIAS`: key alias.
- `AIQC_RELEASE_KEY_PASSWORD`: key password.

Never commit the keystore, passwords, or signing credentials to the repository. Keep a secure offline backup of the keystore. Losing the key can prevent future updates from being accepted as updates to the same Android application.

## Release gates
1. Android CI build succeeds for the exact release commit.
2. Signed release APK and AAB build successfully.
3. `apksigner verify --verbose` passes on the release APK.
4. Install and smoke-test on at least one Android 14 device and one Android 15 device, including camera permission, photo capture, video capture, Photo Studio import, editing, and export.
5. Publish the APK/AAB only after the above checks. A debug APK artifact is not a production release.
