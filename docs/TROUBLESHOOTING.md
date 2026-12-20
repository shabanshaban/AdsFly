# Troubleshooting AdsFly

[README](../README.md) · [Integration guide](INTEGRATION.md) · [Complete examples](examples/README.md)

Start with one provider and its public test placement. Enable an `AdsLogger` in the initial configuration, then add other providers after the first integration works. All public callbacks are delivered on the main thread.

## Error codes

| Code | What to check |
| --- | --- |
| `INVALID_CONFIG` | One config per network; required manifest metadata; custom native asset views |
| `NOT_INITIALIZED` | Register your Application and call `AdsFly.initialize` before requesting ads |
| `CONSENT_REQUIRED` | Refresh consent and forward the result with `applyConsent`; eligibility must permit requests |
| `MISSING_AD_ID` | The selected provider's configured ID or per-request custom ID must be nonblank |
| `INVALID_SIZE` | Measured host width, fixed banner dimensions, and native-media minimum sizes |
| `NO_FILL` | The SDK supplied no creative; verify placement/account/test setup and continue your app flow |
| `NETWORK_ERROR` | Device connectivity and access to the provider's endpoints |
| `TIMEOUT` | Default routing's total 20-second budget, layout readiness, or an adapter's initialization timeout |
| `LOAD_FAILED` | Provider availability or all waterfall attempts failing; inspect provider-specific logger messages |
| `SHOW_FAILED` | Single-use handle state, Activity availability, or a provider display failure |
| `AD_EXPIRED` | Load a new full-screen ad; loaded handles expire after 30 minutes |
| `AUDIENCE_CHANGED` | A previously loaded handle was invalidated by an audience update; request again |
| `ADS_DISABLED` | Your app disabled ads; enable them only as appropriate and create fresh requests |
| `UNKNOWN` | Inspect the diagnostic message and reproduce with one provider/test placement |

An `AdSource.Default` request may finish with `LOAD_FAILED` even when an earlier provider reported a more specific error. Use the logger to inspect each attempt, or isolate a provider with `AdSource.Provider(...)`.

## I cannot import AdsFly

Use:

```kotlin
import com.farad.xadsfly.AdsFly
```

The Maven group `io.github.shabanshaban` is the publication coordinate, not the Kotlin package. Import provider configuration types from `com.farad.xadsfly` too.

## Gradle cannot find a dependency

1. Put `mavenCentral()` and `google()` in **dependency-resolution repositories**, not only in `pluginManagement`.
2. For the bundle/Yandex adapter, add the [Yandex repository](../README.md#installation).
3. Use the exact coordinates `io.github.shabanshaban:adsfly:1.0.0` and consistent versions for individual modules.
4. Check connectivity to the repository in the error. A timeout to a regional mirror can stop resolution before a later repository is tried; prefer official repositories where accessible.
5. If Gradle cached an earlier failed download, retry once with:

```bash
./gradlew :app:assembleDebug --refresh-dependencies
```

For SDK version conflicts, inspect the resolved graph before changing versions:

```bash
./gradlew :app:dependencies --configuration debugRuntimeClasspath
./gradlew :app:dependencyInsight --configuration debugRuntimeClasspath --dependency ads-mobile-sdk
```

Replace `app` if your application module has another name. AdMob integration in this release uses Google Mobile Ads **Next-Gen**, not the legacy API; compare your existing SDK dependencies with the [release's version table](../README.md#requirements).

## The screen says ads are not eligible

The quick-start screens use Google UMP. Confirm that:

- You supplied your **own AdMob application ID** and configured the applicable Privacy & messaging messages.
- `GoogleUmpConsentManager.request(...)` completes and its result is forwarded to `AdsFly.applyConsent(...)`.
- You request ads only when the result's `canRequestAds` is true.
- Your current audience matches the audience passed to the consent flow.

Google's public test ad unit IDs identify test inventory; they do not configure your publisher account or produce a consent decision. `personalizedAds = false` also does not make a request eligible when `canRequestAds` is false.

[UMP setup reference](https://developers.google.com/admob/android/next-gen/privacy).

## App ID, ad unit ID or Tapsell key?

| Value | Example shape | Where it belongs |
| --- | --- | --- |
| AdMob application ID | `ca-app-pub-…~…` | `com.google.android.gms.ads.APPLICATION_ID` manifest metadata |
| AdMob ad unit ID | `ca-app-pub-…/…` | Matching format field in `AdMobConfig` or `AdSource.Custom` |
| Tapsell application key | Provider application key | `ir.tapsell.mediation.APPLICATION_KEY` manifest metadata |
| Tapsell zone ID | Placement UUID | Matching format field in `TapsellConfig` or `AdSource.Custom` |
| Yandex placement ID | Production placement or a documented `demo-…-yandex` ID | Matching format field in `YandexConfig` or `AdSource.Custom` |

## The waterfall never tries my second network

The default source stops at the first successful load. With test placements, the first provider often fills. To test the second provider, request it explicitly. Also check that it is active, included in your dependencies and supplied with an ID for that format.

`AdSource.Provider` and `AdSource.Custom` intentionally use only their named provider. The default request's 20-second deadline is shared across attempts; an earlier slow SDK can consume that budget.

## Changing configuration has no effect

The first valid configuration is retained for the process. Edit the initial Application setup and restart the app process to change placement IDs, provider order or the active-provider list. For runtime policy/eligibility changes use `applyConsent`, `applyAudience` and `setAdsEnabled`.

## A banner is blank or returns INVALID_SIZE

Use a dedicated, attached host with usable width. The library measures the host after layout. A `GONE` host, zero available width or a fixed size larger than the host can prevent loading or consume the default request deadline.

Allow `wrap_content` height for an adaptive banner, or reserve enough height for the requested size. Keep system/navigation bars outside the ad slot. Start with [BannerActivity](examples/kotlin/BannerActivity.kt), which handles the bottom placement and insets.

The current Tapsell adapter uses 320 × 50 for `Adaptive` and rejects `FULL_BANNER`/`LEADERBOARD`. A narrower slot cannot fit that Tapsell banner. AdMob's adaptive height is chosen by its SDK; allow the selected size rather than assuming the same short fixed height for every provider.

## Native images work but video fails

Use `NativeAdLayout.Media` for video. `Compact` is for non-video zones. A custom AdMob video container needs at least **120 × 120 dp**; Yandex video needs **300 × 160 dp**, measured after all padding and margins.

Keep media containers empty and visible for provider SDK views. Tapsell's CTA must be an Android `Button`. Do not clip the card's title, attribution, media, CTA or SDK disclosure controls. The [custom example](examples/kotlin/CustomNativeLayout.kt) documents its additional host-width requirement.

## A full-screen ad will not show twice

Loaded interstitial/rewarded handles are single-use and expire after 30 minutes. Clear your loaded reference when showing, then load another for the next opportunity. Do not show with a finishing or destroyed Activity. Handle `onShowFailed` as well as load failure.

## Rewarded closed, but no reward was reported

Closing the ad is not a reward event. Grant your app's reward only when `RewardedAdListener.onRewarded(network)` is delivered. The provider may not confirm a reward for an incomplete viewing session. See [AdFormatsActivity](examples/kotlin/AdFormatsActivity.kt).

## Ads disappeared after privacy, audience or premium changes

This is expected when existing handles become ineligible. Create fresh requests after current consent allows ads and after any re-enable action. Enabling ads does not resurrect destroyed handles. The Compose example uses a consent revision key to recreate its slots.

## A cancelled request never calls onLoadFailed

`destroy()` cancels the request and suppresses further load delivery. Update your own loading state when cancelling, rather than waiting for a failure callback. Use `viewLifecycleOwner` for Fragment view ads and retain full-screen request handles until you release them.

## What to include in an issue

Include the AdsFly version, provider and format, Android/API level, AGP/Kotlin versions, selected `AdSource`, `AdsError.code`, provider log messages and a small reproduction using public test placements. Mention whether it reproduces in the [complete example](examples/README.md). Keep publication credentials, signing material and unrelated account data out of logs and issues.
