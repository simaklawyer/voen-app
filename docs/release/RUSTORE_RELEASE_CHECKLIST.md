# ВоенПраво — подготовка к релизу в RuStore

## Текущее состояние

- Android package: `com.simak.voenapp`
- Display name: `ВоенПраво`
- Initial release version: `1.0.0` / `versionCode 1`
- `minSdk 26`, `targetSdk 35`, `compileSdk 35`
- Yandex Mobile Ads SDK: `com.yandex.android:mobileads:8.8.0`
- Ad formats: App Open Ad and adaptive inline banner.
- Debug builds use official Yandex demo placements for both formats.
- Release builds use App Open placement `R-M-20648571-2` and banner placement `R-M-20648571-1` by default; Gradle properties or environment variables can override these IDs.
- Release signing is enabled only when all four signing environment variables are supplied.

## Yandex Advertising Network

1. Register ВоенПраво in the Yandex Advertising Network cabinet.
2. Create an App Open Ad placement and copy its ad unit ID.
3. Add a GitHub Actions repository secret named `YANDEX_APP_OPEN_AD_UNIT_ID`.
4. Never ship the demo placement ID in a production build.
5. Test ad loading, display, dismissal, no-fill/network failure, rotation, process recreation and returning from background on physical devices.

### Frequency safeguards implemented

- The first two app launches do not show ads.
- At least four hours between impressions.
- A warm return only qualifies after at least two minutes in background.
- A late ad response is not shown after the initial eight-second launch window.
- A failed load does not trigger an immediate retry loop.

### Privacy state

Until a real privacy notice and consent flow are supplied and reviewed, the app initializes Yandex Mobile Ads with user consent set to false and location tracking disabled. This setting does not replace the developer's disclosure duties or a privacy policy. The app allows users to enter personal information into local drafts and case notes, and includes an advertising SDK. Under RuStore's current rules, prepare a Russian-language privacy policy, make it available in the app and on the store listing, describe local storage and the Yandex SDK's data processing, and implement any consent required by the applicable legal basis. Do not silently switch consent to true.

## Release signing

Create and preserve a dedicated release keystore. Keep an offline backup. Loss of this key can prevent future updates from being installed over the existing release.

Configure these GitHub Actions repository secrets:

- `RELEASE_KEYSTORE_BASE64` — Base64-encoded keystore file.
- `RELEASE_STORE_PASSWORD` — keystore password.
- `RELEASE_KEY_ALIAS` — key alias.
- `RELEASE_KEY_PASSWORD` — key password.

The CI workflow decodes the keystore into the ephemeral runner and signs release APK/AAB outputs. If these secrets are absent, release outputs are unsigned candidates and must not be uploaded to RuStore.

For an AAB upload, RuStore requires the app signature and upload-key certificate to be supplied separately in the console.

## RuStore listing materials

Prepare before moderation:

- Unique app name, category and age rating.
- Short description (maximum 80 characters).
- Detailed description (maximum 4,000 characters; ensure the first 2,000 characters communicate the key value).
- At least one developer contact: email, VK group or website.
- Store icon: 512 × 512 px PNG/JPG, maximum 3 MB, full opaque background.
- At least three phone screenshots (PNG/JPG, each maximum 3 MB; recommended 16:9, maximum 2160 × 3840 px).
- Privacy policy URL and accurate data-safety / permissions declarations.
- "What's new?" text for the submitted version.

## Final pre-publication QA

- Install the signed release APK on a clean device and upgrade over a prior build signed with the same key.
- Test on Android 8.0+ (minSdk 26), different screen sizes and both navigation modes.
- Verify every screen, bottom navigation, search, article links, document export, local case/notes persistence, calculators and contacts.
- Verify offline behavior and empty/error states.
- Verify no personal drafts or case data are included in Android backup.
- Verify Yandex SDK integration in Logcat and check that test placement is not used in release.
- Review all legal materials and verify source links, dates, amounts and current legislation.
- Complete RuStore moderation metadata and submit only a signed artifact.

## Still required from the app owner

- Yandex App Open placement ID.
- Release keystore (or confirmation that one should be created) and its four signing values, supplied securely as repository secrets, never committed to Git.
- Public privacy-policy URL and the legal entity/person details that will be shown in the store.
- Developer contact email or VK group / website.
- Final RuStore category and age rating.
