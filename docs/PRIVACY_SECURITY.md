# Camera AIQC — Privacy and Security Baseline

## Data minimization
- Capture and local editing are on-device by default.
- Use Android Photo Picker for user-selected media.
- Do not request broad media access when a picker is sufficient.
- Face detection supports editing only; no identity recognition.

## Cloud processing
- Never upload silently.
- Before upload, disclose operation, media sent, purpose/provider and retention summary; never imply a hidden fee.
- Require explicit user action.
- Use TLS and short-lived scoped tokens.
- Keep provider keys on backend only.
- Delete temporary uploads/outputs according to documented retention; provide deletion controls.

## Local storage
- Keep drafts and temporary files in app-private storage.
- Publish exports to MediaStore only after successful render.
- Preserve originals unless user explicitly replaces them.
- Remove sensitive GPS EXIF from shared exports by default.

## Logging and analytics
- Never log media bytes, face landmarks, access tokens or sensitive prompts.
- Use task IDs and coarse performance metrics.
- Disclose analytics and provide controls where required.

## Release security checklist
- Dependency and license review.
- Network security configuration review.
- No secrets in APK, source, workflow output or crash logs.
- Release signing key stored outside repository.
- Backend rate limits, abuse controls, quota enforcement and idempotency.
- Privacy policy, terms, data deletion and support process reviewed before public launch.
