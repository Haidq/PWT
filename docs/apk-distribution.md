# APK Distribution

PWT is distributed via APK sideloading — no Play Store deployment.
This document covers the APK signing and distribution process.

## Release Keystore

### Generate a Release Keystore

```bash
keytool -genkey -v \
  -keystore release.keystore \
  -alias pwt-release \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -storepass <keystore-password> \
  -keypass <key-password>
```

This generates a `release.keystore` file valid for ~27 years.

### Store in CI/CD

1. Base64-encode the keystore:
   ```bash
   base64 -w0 release.keystore > release.keystore.b64
   ```

2. Add to GitHub Secrets:
   - `KEYSTORE_BASE64` — base64-encoded keystore content
   - `KEYSTORE_PASSWORD` — keystore password
   - `KEY_ALIAS` — key alias (default: `pwt-release`)
   - `KEY_PASSWORD` — key password

The CI pipeline decodes and uses the keystore during `assembleRelease`.

### Local Release Build

```bash
cd pwt-android
./gradlew assembleRelease -Pandroid.injected.signing.store.file=release.keystore \
  -Pandroid.injected.signing.store.password=<password> \
  -Pandroid.injected.signing.key.alias=pwt-release \
  -Pandroid.injected.signing.key.password=<key-password>
```

## Version Manifest

A `version-manifest.json` is maintained at `deploy/version-manifest.json`:

```json
{
  "versionCode": 1,
  "versionName": "1.0.0",
  "downloadUrl": "https://pwt.internal.example.com/releases/pwt-v1.0.0.apk",
  "releaseNotes": "Initial release"
}
```

Update this file with each release:
- Increment `versionCode` (integer) and `versionName` (semver)
- Update `downloadUrl` to point to the new APK location
- Add release notes summarizing changes

## Distribution Channels

For MVP, distribute the APK through:
1. **Company internal file share** — upload signed APK with version manifest
2. **Direct link** — provide the download URL to users
3. **CI artifacts** — download from GitHub Actions build artifacts

Users install by opening the APK link on their Android device and accepting
the sideloading permission prompt.

## Version Updates

1. Build new signed APK via CI or locally
2. Upload to distribution location
3. Update `version-manifest.json`
4. Notify users of the new version (in-app update check is a future enhancement)
