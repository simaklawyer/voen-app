# Yandex Mobile Ads integration

## Application and placements

- Yandex Advertising Network application identifier: `20648571`.
- App Open placement: `R-M-20648571-2`.
- Banner placement: `R-M-20648571-1`.
- SDK: `com.yandex.android:mobileads:8.8.0`.
- Jetpack Compose extension: `com.yandex.android:mobileads-compose:8.8.0`.

The numeric application identifier is already part of both placement identifiers. The Android SDK requests ads using the full placement ID; no separate numeric application-ID field is required in the app code.

## Build variants

Debug uses Yandex demo placements so development and QA requests do not use the production placements:

- App Open: `demo-appopenad-yandex`.
- Sticky banner: `demo-banner-yandex`.

Release uses the supplied production placement IDs by default. They can be overridden with Gradle properties or environment variables:

- `YANDEX_APP_OPEN_AD_UNIT_ID`
- `YANDEX_BANNER_AD_UNIT_ID`

The App Open slot is initialized from `VoenApplication` after Yandex Mobile Ads SDK initialization. The first two foreground sessions after installation are kept ad-free; App Open becomes eligible from the third foreground session. It applies a four-hour impression cooldown, requires a two-minute background interval on warm returns, and discards a creative that loads more than eight seconds after foregrounding. Session count is persisted on each ProcessLifecycleOwner foreground event, not only on process creation.

The adaptive inline banner is displayed above the bottom navigation on the four primary tabs with a maximum height of 60 dp (`BannerSize.Inline(width, maxHeight)`). Its measured height is reserved by Material 3 `Scaffold`; it does not overlay the app's buttons or reading content. It is not shown on onboarding or secondary reading/editing screens.

## Privacy and consent

The current application configuration explicitly sets Yandex user consent to `false` and location tracking to `false` before SDK initialization. This conservative setting is preserved. Do not enable data processing or location collection without implementing the applicable user-consent flow and reviewing the relevant legal requirements for the app's distribution territories.

## Verification

1. Build and install the Debug variant; it should request only Yandex demo placements.
2. In Logcat, filter for `Yandex Ads` and `YandexAds`.
3. Confirm SDK integration and initialization messages, then check the sticky banner integration diagnostics.
4. Verify App Open behavior against the existing frequency policy, including cold launch, quick background return, and cooldown.
5. Verify the banner remains above navigation controls, does not overlap content, and adapts to narrow/rotated screens.
6. Build Release and inspect the generated `BuildConfig` values before release packaging. Do not publish a Debug build or an unsigned Release artifact.
7. Confirm actual ad serving in the Yandex Advertising Network dashboard after installing a Release build from a test distribution channel.

## Operational notes

- The SDK documentation advises against issuing App Open and banner requests simultaneously during initial app startup. The App Open request begins in the Application lifecycle; the banner is composed only on the primary app tabs after the welcome/onboarding flow, using a 60 dp maximum inline height. Check real-device logs and network timing during QA.
- A successful Gradle build confirms dependency and API compilation, not that the ad server will return a live creative. Fill rate depends on placement configuration, geography, traffic, and account status.
- The app currently has no release signing key configured. Yandex integration does not change the separate signing requirement for a store-ready release.
