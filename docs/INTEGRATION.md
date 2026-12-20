# AdsFly integration guide

[README](../README.md) · [Complete examples](examples/README.md) · [Troubleshooting](TROUBLESHOOTING.md) · [فارسی](../README.fa.md)

This guide targets **AdsFly 1.0.0**. Public AdsFly types used below are in `com.farad.xadsfly`; Maven coordinates use `io.github.shabanshaban`. Code fragments that use `this`, `bannerHost` or `nativeHost` belong inside your Activity. The linked example files include complete imports, views and lifecycle methods.

## Configuration

Call `AdsFly.initialize(applicationContext, config)` from your `Application.onCreate`. The first valid configuration wins for the life of the process. Configure each network at most once.

| Setting | Meaning |
| --- | --- |
| `audience` | `AdsAudience.CHILD`, `TEEN` or `GENERAL`; choose before starting ad SDKs |
| `providers` | One configuration per network included in your app's dependencies |
| `priority` | Lower values run first in `AdSource.Default` |
| `isActive` | Exclude a network from the initial configuration when false |
| `bannerId`, `nativeId`, `interstitialId`, `rewardedId` | Default placement for that format; null/blank IDs are skipped by the default waterfall |
| `logger` | Optional `AdsLogger`; defaults to `AdsLogger.NoOp` |

Built-in provider configurations are immutable. Replacing the list in your app or repeating `initialize` does not replace the active configuration. Keep app-wide eligibility changes separate: use `applyConsent`, `applyAudience` or `setAdsEnabled`.

## Multiple networks

Use the bundle dependency, or include each adapter you reference. Copy [ProviderConfigurations.kt](examples/kotlin/ProviderConfigurations.kt) and replace the providers list in your Application with:

```kotlin
AdsFly.initialize(
    context = this,
    config = AdsConfig(
        audience = exampleAudience,
        providers = demoWaterfallProviders(),
    ),
)
```

The complete function uses public test placements:

```kotlin
package dev.adsfly.examples

import com.farad.xadsfly.AdMobConfig
import com.farad.xadsfly.AdProviderConfig
import com.farad.xadsfly.TapsellConfig
import com.farad.xadsfly.YandexConfig

/**
 * Replace the Application's providers list with this function to try all three networks.
 * Add the Tapsell application-key metadata shown in the integration guide first.
 * These are public demo placements, not production inventory.
 */
fun demoWaterfallProviders(): List<AdProviderConfig> = listOf(
    AdMobConfig(
        priority = 0,
        bannerId = "ca-app-pub-3940256099942544/9214589741",
        nativeId = "ca-app-pub-3940256099942544/2247696110",
        interstitialId = "ca-app-pub-3940256099942544/1033173712",
        rewardedId = "ca-app-pub-3940256099942544/5224354917",
    ),
    TapsellConfig(
        priority = 1,
        bannerId = "e3d5999c-5990-4e31-8ce9-642ce040a7f4",
        nativeId = "d217e3e6-0070-4120-925d-5d39d0298893",
        interstitialId = "b3972749-f62a-475a-9ff2-cfc9e2a40f87",
        rewardedId = "1d710cc7-5e96-46ac-a3e9-8463300333e6",
    ),
    YandexConfig(
        priority = 2,
        bannerId = "demo-banner-yandex",
        nativeId = "demo-native-app-yandex",
        interstitialId = "demo-interstitial-yandex",
        rewardedId = "demo-rewarded-yandex",
    ),
)
```

With that configuration, `AdSource.Default` tries AdMob, then Tapsell, then Yandex when earlier attempts fail. The **entire default request has one 20-second budget**, including provider readiness and layout work. It is not a separate 20 seconds per network.

### Manifest metadata

Merge entries for the providers you enable into your existing `<application>`:

```xml
<meta-data
    android:name="com.google.android.gms.ads.APPLICATION_ID"
    android:value="YOUR_ADMOB_APP_ID" />
<meta-data
    android:name="ir.tapsell.mediation.APPLICATION_KEY"
    android:value="YOUR_TAPSELL_APP_KEY" />
```

- **AdMob:** use the App ID containing `~`, not an ad unit ID containing `/`. The UMP manager also reads this metadata. AdsFly forwards the ID to GMA Next-Gen initialization.
- **Tapsell:** use your application key. The public key used by the provider's own sample is `76798342-99a7-4a5f-bf5a-60a088d5dcfb`; it is suitable for the demo zones above. A Gradle manifest placeholder can supply the production value.
- **Yandex:** AdsFly's adapter does not require an application-key metadata entry. Supply placement IDs and keep the Yandex Maven repository configured.

The library declares `android.permission.INTERNET`. Inspect your merged manifest when integrating into an existing app.

### Public test placements

| Format | AdMob | Tapsell mediation | Yandex |
| --- | --- | --- | --- |
| Adaptive banner | `ca-app-pub-3940256099942544/9214589741` | `e3d5999c-5990-4e31-8ce9-642ce040a7f4` | `demo-banner-yandex` |
| Fixed banner | `ca-app-pub-3940256099942544/6300978111` | Same banner zone | Same banner demo |
| Native, non-video | `ca-app-pub-3940256099942544/2247696110` | `d217e3e6-0070-4120-925d-5d39d0298893` | `demo-native-app-yandex` |
| Native, video | `ca-app-pub-3940256099942544/1044960115` | `f3fb937a-bb3d-4e54-8d4c-2f4aa963c74c` | `demo-native-video-yandex` |
| Interstitial | `ca-app-pub-3940256099942544/1033173712` | `b3972749-f62a-475a-9ff2-cfc9e2a40f87` | `demo-interstitial-yandex` |
| Rewarded | `ca-app-pub-3940256099942544/5224354917` | `1d710cc7-5e96-46ac-a3e9-8463300333e6` | `demo-rewarded-yandex` |

These placements are for development. Replace demo placements with your own inventory for a production integration. Test placement selection does not supply a production consent decision.

Provider references: [Google test ads](https://developers.google.com/admob/android/next-gen/test-ads), [Tapsell demo App ID](https://github.com/tapsellorg/TapsellMediation-AndroidSample/blob/master/build.gradle.kts), [Tapsell demo zones](https://github.com/tapsellorg/TapsellMediation-AndroidSample/blob/master/shared/src/main/java/ir/tapsell/shared/TapsellKeyProvider.kt), [Yandex demo units](https://ads.yandex.com/helpcenter/en/dev/android/demo-blocks).

## Request sources

Every ad-loading method accepts a `source`:

```kotlin
val waterfall = AdSource.Default
val yandexOnly = AdSource.Provider(AdNetwork.YANDEX)
val oneOffPlacement = AdSource.Custom(AdNetwork.ADMOB, "YOUR_AD_UNIT_ID")
```

`Provider` and `Custom` use one active, configured provider and do not fall back to another network. `Custom` changes only the ID for that request; it does not initialize an unconfigured provider. The core's 20-second waterfall deadline applies to `Default`; single-provider calls use the adapter/SDK's own timing behavior.

## Banners

Create a dedicated `FrameLayout` or other `ViewGroup` in your screen. Give it usable width and place it where the banner should appear. [BannerActivity](examples/kotlin/BannerActivity.kt) creates a bottom slot in Kotlin and applies system-bar insets.

```kotlin
private var banner: AdHandle? = null

private fun showBanner() {
    banner?.destroy()
    banner = AdsFly.showBanner(
        activity = this,
        host = bannerHost,
        lifecycleOwner = this,
        size = AdBannerSize.Adaptive,
        source = AdSource.Default,
        listener = object : AdViewListener {
            override fun onLoaded(network: AdNetwork) {
                // The banner is bound to the host.
            }
            override fun onLoadFailed(error: AdsError) {
                // Report the error or collapse your ad slot.
            }
            override fun onImpression(network: AdNetwork) = Unit
            override fun onClicked(network: AdNetwork) = Unit
        },
    )
}
```

The SDK waits for layout before measuring a banner host. Do not keep the host `GONE` while waiting for an ad, and do not overlay navigation controls on it. `wrap_content` height is supported; a fixed height must allow the requested creative to fit.

| Size | Dimensions in dp |
| --- | --- |
| `AdBannerSize.Adaptive` | Based on measured width and any fixed host height |
| `AdBannerSize.Fixed.STANDARD` | 320 × 50 |
| `AdBannerSize.Fixed.LARGE` | 320 × 100 |
| `AdBannerSize.Fixed.MEDIUM_RECTANGLE` | 300 × 250 |
| `AdBannerSize.Fixed.FULL_BANNER` | 468 × 60 |
| `AdBannerSize.Fixed.LEADERBOARD` | 728 × 90 |

A fixed size must fit the actual host. A 728-dp leaderboard is not appropriate for a narrow phone slot.

**Tapsell size differences:** its current adapter uses a fixed 320 × 50 banner for `Adaptive`. It supports `STANDARD`, `LARGE` and `MEDIUM_RECTANGLE`; `FULL_BANNER` and `LEADERBOARD` return `INVALID_SIZE`. An adaptive Tapsell slot still needs at least 320 × 50 dp available.

For Google's fixed-size demo placement:

```kotlin
banner = AdsFly.showBanner(
    activity = this,
    host = bannerHost,
    lifecycleOwner = this,
    size = AdBannerSize.Fixed.STANDARD,
    source = AdSource.Custom(
        AdNetwork.ADMOB,
        "ca-app-pub-3940256099942544/6300978111",
    ),
)
```

## Native layouts

Native ads use a dedicated host and asset views. AdsFly supplies built-in layouts and binds provider-specific media and disclosure views.

```kotlin
native = AdsFly.showNative(
    activity = this,
    host = nativeHost,
    lifecycleOwner = this,
    layout = NativeAdLayout.Media,
)
```

| Layout | Use |
| --- | --- |
| `NativeAdLayout.Compact` | Compact, non-video placements; use a non-video Tapsell zone |
| `NativeAdLayout.Media` | Larger layout for images and video |
| `NativeAdLayout.Custom` | Your own asset views, created for each request |
| `NativeAdLayout.ByNetwork` | Select a layout per provider, with a default |

### Per-network layouts

```kotlin
val layouts = NativeAdLayout.ByNetwork(
    defaultLayout = NativeAdLayout.Media,
    overrides = mapOf(AdNetwork.TAPSELL to NativeAdLayout.Compact),
)
native = AdsFly.showNative(this, nativeHost, lifecycleOwner = this, layout = layouts)
```

Match each network's configured native ID to its layout. For example, the compact Tapsell override must use the non-video demo zone, not the video zone.

### Custom native card

Copy [CustomNativeLayout.kt](examples/kotlin/CustomNativeLayout.kt), then:

```kotlin
native = AdsFly.showNative(
    activity = this,
    host = nativeHost,
    lifecycleOwner = this,
    layout = customMediaLayout(),
)
```

The example returns `NativeAdViews` with a title, attribution, body, icon, empty media container and Android `Button` CTA. It does not attach the root to `parent`; AdsFly and the provider own that step.

| Requirement | Details |
| --- | --- |
| Attribution | Keep the title and sponsored/Ad disclosure visible |
| AdMob | Visible CTA, visible icon when supplied, reserved top-end AdChoices space; video media at least 120 × 120 dp |
| Yandex | Empty, visible media container; video media at least 300 × 160 dp; visible supplied app-install icon |
| Tapsell | A CTA must be an Android `Button`; media containers must be empty and visible |
| Layout sizing | Ensure the measured media width/height fit the creative; avoid clipping the card in a short fixed-height host |

The custom example uses 180-dp media height and 12-dp horizontal padding per side. Its host therefore needs at least **324 dp of content width** for Yandex video. Use a suitable non-video placement/layout when that space is unavailable. Leave asset click handling and provider disclosures to the SDK.

## Full-screen ads

Use [AdFormatsActivity](examples/kotlin/AdFormatsActivity.kt) for complete load/show controls, reward callbacks, failure reporting and cleanup. It keeps two references per format:

| Reference | Purpose |
| --- | --- |
| Returned `AdHandle` | Cancel a pending request and release resources on screen destruction |
| `InterstitialAdHandle` or `RewardedAdHandle` from `onLoaded` | Show the loaded ad at the appropriate point in your flow |

The load callback receives the same underlying handle. Keep a strong reference while you own the request.

### Interstitial

Inside an Activity, after eligibility is granted:

```kotlin
private var interstitialRequest: AdHandle? = null
private var loadedInterstitial: InterstitialAdHandle? = null

private fun preloadInterstitial() {
    interstitialRequest?.destroy()
    loadedInterstitial = null
    interstitialRequest = AdsFly.loadInterstitial(
        listener = object : AdLoadListener<InterstitialAdHandle> {
            override fun onLoaded(ad: InterstitialAdHandle) {
                loadedInterstitial = ad
            }
            override fun onLoadFailed(error: AdsError) {
                interstitialRequest = null
                // Continue your app flow without an ad.
            }
        },
    )
}

private fun showLoadedInterstitial() {
    val activity = this
    val ad = loadedInterstitial ?: return
    loadedInterstitial = null
    ad.show(activity, object : FullScreenAdListener {
        override fun onDismissed(network: AdNetwork) {
            interstitialRequest = null
        }
        override fun onShowFailed(error: AdsError) {
            interstitialRequest = null
        }
    })
}
```

### Rewarded

```kotlin
private var rewardedRequest: AdHandle? = null
private var loadedRewarded: RewardedAdHandle? = null

private fun preloadRewarded() {
    rewardedRequest?.destroy()
    loadedRewarded = null
    rewardedRequest = AdsFly.loadRewarded(
        listener = object : AdLoadListener<RewardedAdHandle> {
            override fun onLoaded(ad: RewardedAdHandle) {
                loadedRewarded = ad
            }
            override fun onLoadFailed(error: AdsError) {
                rewardedRequest = null
            }
        },
    )
}

private fun showLoadedRewarded() {
    val activity = this
    val ad = loadedRewarded ?: return
    loadedRewarded = null
    ad.show(activity, object : RewardedAdListener {
        override fun onRewarded(network: AdNetwork) {
            // Grant the reward chosen by your app here.
        }
        override fun onDismissed(network: AdNetwork) {
            rewardedRequest = null
        }
        override fun onShowFailed(error: AdsError) {
            rewardedRequest = null
        }
    })
}
```

`onRewarded` is provider-confirmed and delivered at most once per show. Its public payload is the network; your app chooses and persists reward type/amount. Dismissal alone is not a reward event.

A loaded full-screen ad can be shown **once, within 30 minutes**. Load another after dismissal, failure or expiry. Showing with a finishing/destroyed Activity fails. Destroy requests you no longer need:

```kotlin
override fun onDestroy() {
    interstitialRequest?.destroy()
    rewardedRequest?.destroy()
    super.onDestroy()
}
```

## Lifecycle and Fragments

Pass the lifecycle that owns the **view**, not a longer-lived screen or process. For a Fragment:

```kotlin
banner = AdsFly.showBanner(
    activity = requireActivity(),
    host = bannerHost,
    lifecycleOwner = viewLifecycleOwner,
)
```

See [BannerFragment.kt](examples/kotlin/BannerFragment.kt) for a complete Fragment with UMP, privacy options, view-lifecycle guards and `onDestroyView` cleanup. Your hosting Activity should handle its screen insets.

- `AdHandle.destroy()` is idempotent and cancels pending work. Cancelled requests do not deliver a final load callback.
- View handles also release when their host detaches. Create a fresh request when a slot is recreated or reattached; do not move a live ad host between unrelated parents.
- Keep each host dedicated to its ad. AdsFly owns the child views it adds, not your surrounding screen layout.
- Full-screen loads have no lifecycle-owner parameter; retain and destroy their returned handles explicitly.

## Compose

Copy [ComposeActivity.kt](examples/kotlin/ComposeActivity.kt) into a Compose-enabled app. Its `ExampleAdSlot` is an **app-side wrapper** around `AndroidView` and `DisposableEffect`; it is included as example source, not a separate library API.

The wrapper creates a `FrameLayout` with `wrap_content` height, makes a request when the host exists, and calls `destroy` on disposal. The Compose layout uses a minimum height rather than a short fixed cap. `rememberUpdatedState` keeps callbacks current without reloading on each recomposition. A consent revision key recreates slots after privacy changes invalidate old ads.

Use `DisposableEffect` or equivalent ownership for your own wrappers. Avoid loading from a composable's body or from every `AndroidView.update` call. If a scrolling/recycling container detaches a host, recreate the request when that slot becomes active again.

## Consent and audience

`AdsFly.initialize` configures providers; it does not grant permission to request ads. Refresh your consent source at app launch before making requests.

### Google UMP

The `adsfly` bundle includes `adsfly-ump`. With individual modules, add `adsfly-ump` separately. Configure your own AdMob application's Privacy & messaging settings and manifest App ID.

```kotlin
GoogleUmpConsentManager.request(activity, audience) { consent ->
    AdsFly.applyConsent(consent)
    if (consent.canRequestAds) {
        // Create fresh view/full-screen requests for this screen.
    }
}
```

The manager refreshes UMP and shows its required form. It reports `AdsConsent(canRequestAds = ...)` with personalization unspecified. It is an integration bridge; your app still configures the consent messages and applicable providers.

After refresh, expose a privacy-settings entry point when required:

```kotlin
val showPrivacyButton = GoogleUmpConsentManager.isPrivacyOptionsRequired(context)

// On the user's privacy-button click:
GoogleUmpConsentManager.showPrivacyOptions(activity) { updatedConsent ->
    AdsFly.applyConsent(updatedConsent)
    if (updatedConsent.canRequestAds) {
        // Replace invalidated handles with fresh requests.
    }
}
```

The complete Activity and Fragment examples wire this entry point and guard against callbacks after screen destruction. [Google UMP setup](https://developers.google.com/admob/android/next-gen/privacy).

### Another consent source

Forward the result of your actual consent flow as `AdsConsent`. The fields are independent:

| Field | Meaning |
| --- | --- |
| `canRequestAds = false` | Block requests, including non-personalized requests |
| `canRequestAds = true` | The app's current consent source permits requests |
| `personalizedAds = false` | Explicit non-personalized preference |
| `personalizedAds = true` | Explicit personalized preference |
| `personalizedAds = null` | No explicit preference was supplied; do not interpret this as an explicit grant |

Do not derive `personalizedAds = true` solely from `canRequestAds = true`.

### Audience changes

Choose `CHILD`, `TEEN` or `GENERAL` in `AdsConfig` before requesting ads. If the app's audience changes later:

```kotlin
AdsFly.applyAudience(AdsAudience.CHILD)
```

AdsFly applies the supported provider request policies and makes personalization false for non-general audiences. Changed audience/consent decisions invalidate existing view handles and unshown full-screen ads. Refresh the appropriate consent flow and create new requests; an audience flag alone does not configure your app's full privacy experience.

## Ad-free users

```kotlin
AdsFly.setAdsEnabled(false)
```

This cancels pending requests, removes view ads and releases unshown full-screen ads. An already showing full-screen ad may finish. When enabling again, previous handles stay released:

```kotlin
AdsFly.setAdsEnabled(true)
// If current consent allows ads, make fresh requests.
```

## Logging and error handling

All public ad callbacks are delivered on the main thread. Keep callbacks and logger implementations fast.

```kotlin
val logger = AdsLogger { level, message, error ->
    android.util.Log.d(
        "AdsFly",
        "[$level] $message${error?.let { " [${it.code}]" }.orEmpty()}",
        error?.cause,
    )
}
// Supply logger = logger in your initial AdsConfig.
```

`AdsError` exposes `code`, `message`, optional `network`, and an optional provider-safe `cause`. With `AdSource.Default`, the final error can be a general `LOAD_FAILED`; the logger contains individual provider attempts. Use a single-provider source when isolating one integration.

See the [error-code table and diagnostic steps](TROUBLESHOOTING.md).
