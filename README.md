<h1 align="center">AdsFly</h1>

<p align="center"><strong>One Kotlin API for Android ads.</strong><br>AdMob, Tapsell and Yandex. Banner, native, interstitial and rewarded.</p>

<p align="center">
  <a href="https://central.sonatype.com/artifact/io.github.shabanshaban/adsfly/1.0.0"><img src="https://img.shields.io/badge/Maven_Central-1.0.0-2f81f7" alt="Maven Central 1.0.0"></a>
  <a href="https://github.com/shabanshaban/AdsFly/actions/workflows/verify-publication.yml"><img src="https://github.com/shabanshaban/AdsFly/actions/workflows/verify-publication.yml/badge.svg?branch=master" alt="Publication and example builds"></a>
  <a href="#requirements"><img src="https://img.shields.io/badge/Android-API_24%2B-3ddc84" alt="Android API 24 and above"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-Apache_2.0-2f81f7" alt="Apache 2.0 license"></a>
</p>

<p align="center">
  <a href="#installation">Installation</a> ·
  <a href="#quick-start">Quick start</a> ·
  <a href="docs/examples/README.md">Complete examples</a> ·
  <a href="docs/INTEGRATION.md">Integration guide</a> ·
  <a href="README.fa.md">راهنمای فارسی</a>
</p>

---

AdsFly puts three advertising networks behind the same interfaces. Configure your placements once, then request a specific network or use an ordered waterfall. Provider adapters handle SDK-specific loading and asset binding; your app controls placement, consent, audience and rewards.

**Release status:** the master branch prepares `1.0.1` (Yandex SDK `8.8.1`). Until Central Portal publishes it, use the already published `1.0.0` (Yandex SDK `8.8.0`). The installation examples below target `1.0.1` after publication.

**Five independent modules:** Core · AdMob · Tapsell · Yandex · UMP. The optional `adsfly` bundle combines them.

```kotlin
implementation("io.github.shabanshaban:adsfly:1.0.1")
```

## What you can build

| Format | AdMob | Tapsell | Yandex | Entry point |
| --- | :---: | :---: | :---: | --- |
| Adaptive and fixed banners | ✓ | ✓ | ✓ | `showBanner` |
| Native ads | ✓ | ✓ | ✓ | `showNative` |
| Interstitials | ✓ | ✓ | ✓ | `loadInterstitial` → `show` |
| Rewarded ads | ✓ | ✓ | ✓ | `loadRewarded` → `show` |

Tapsell's current banner integration uses 320 × 50 for `Adaptive` and supports three fixed sizes. See [provider size differences](docs/INTEGRATION.md#banners).

- **Choose your routing:** priority-based fallback, one provider, or a per-request placement ID.
- **Use Android Views or Compose:** dedicated `ViewGroup` hosts; no screen-layout XML is required.
- **Own the lifecycle:** cancellable handles, automatic view-ad cleanup and explicit full-screen ownership.
- **Keep policy explicit:** consent eligibility, personalization preferences, audience settings and Google UMP integration.
- **Ship only what you need:** one bundle or separate provider artifacts.
- **Handle events consistently:** load errors, impressions, clicks, dismissals and rewards on the main thread.

## Installation

### 1. Add the repositories

In your project's **`settings.gradle.kts`**, add these to `dependencyResolutionManagement.repositories`. The Yandex repository is needed when using the bundle or the Yandex adapter.

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://ads.maven.yandex.net/") {
            content {
                includeGroup("com.yandex.android")
                includeGroupAndSubgroups("com.yandex.ads")
            }
        }
    }
}
```

### 2. Add a dependency

AdsFly has **five independent modules**. In your app module's `build.gradle.kts`, add the ones your app needs:

| Module | Dependency | Includes |
| --- | --- | --- |
| Core | `implementation("io.github.shabanshaban:adsfly-core:1.0.1")` | Shared API, routing and lifecycle management |
| AdMob | `implementation("io.github.shabanshaban:adsfly-admob:1.0.1")` | AdMob adapter + core |
| Tapsell | `implementation("io.github.shabanshaban:adsfly-tapsell:1.0.1")` | Tapsell adapter + core |
| Yandex | `implementation("io.github.shabanshaban:adsfly-yandex:1.0.1")` | Yandex adapter + core |
| UMP | `implementation("io.github.shabanshaban:adsfly-ump:1.0.1")` | Google UMP consent manager + core |

Every integration module includes **core automatically**. AdMob, Tapsell, Yandex and UMP have no dependencies on the other AdsFly integration modules. Core can also be installed on its own.

For **Tapsell only**:

```kotlin
dependencies {
    implementation("io.github.shabanshaban:adsfly-tapsell:1.0.1")
}
```

Configure `TapsellConfig` in your Application and use your app's consent flow. Add `adsfly-ump` separately if you choose `GoogleUmpConsentManager`.

For **AdMob + UMP**, as used by the quick start:

```kotlin
dependencies {
    implementation("io.github.shabanshaban:adsfly-admob:1.0.1")
    implementation("io.github.shabanshaban:adsfly-ump:1.0.1")
}
```

Use the same version for all AdsFly artifacts, and include only provider classes available in your selected modules.

#### Optional all-in-one bundle

The `adsfly` artifact combines the same five modules for apps that want all providers and UMP:

```kotlin
dependencies {
    implementation("io.github.shabanshaban:adsfly:1.0.1")
}
```

Choosing this bundle adds all five modules. Individual installations use the module dependencies above.

<details>
<summary>Groovy syntax for the bundle</summary>

```groovy
dependencies {
    implementation 'io.github.shabanshaban:adsfly:1.0.1'
}
```

</details>

### Requirements

- **Android API 24+**; Kotlin examples use AndroidX `ComponentActivity`.
- Use a `compileSdk` compatible with the included AndroidX and provider SDKs. This release and its examples are verified with **compileSdk 37, AGP 9.5.3, Gradle 9.6.0 and JDK 25**.
- The View examples use AndroidX Activity and Core. Most Android Studio templates already include them. If needed, add `androidx.activity:activity:1.13.0` and `androidx.core:core-ktx:1.19.1` to your app.
- The Compose example additionally uses your app's Compose setup; AdsFly itself exposes Android View hosts.

<details>
<summary>Provider SDK versions in AdsFly 1.0.1</summary>

| Integration | SDK version |
| --- | --- |
| Google Mobile Ads **Next-Gen** | `1.7.0` |
| Tapsell | `1.4.0` |
| Yandex Mobile Ads | `8.8.1` |
| Google UMP | `4.0.0` |

See the [version catalog](gradle/libs.versions.toml) and each provider's integration requirements when resolving SDK-version conflicts.

</details>

## Quick start

This path shows an **AdMob test banner**, using UMP to obtain current ad-request eligibility. Start with one provider, then add the others with the [multi-network setup](docs/INTEGRATION.md#multiple-networks).

### 1. Configure the manifest

Merge this into your app's manifest. Replace `YOUR_ADMOB_APP_ID` with **your own AdMob application ID**, and configure its Privacy & messaging settings for UMP. Ad unit IDs in the Kotlin examples remain Google's public test IDs.

```xml
<application
    android:name="dev.adsfly.examples.AdsExampleApplication">

    <meta-data
        android:name="com.google.android.gms.ads.APPLICATION_ID"
        android:value="YOUR_ADMOB_APP_ID" />

    <activity
        android:name="dev.adsfly.examples.BannerActivity"
        android:exported="true">
        <intent-filter>
            <action android:name="android.intent.action.MAIN" />
            <category android:name="android.intent.category.LAUNCHER" />
        </intent-filter>
    </activity>
</application>
```

Keep your existing `Application` and launcher if you already have them: merge the initialization below into your application and adapt the example Activity. [Complete example manifest](docs/examples/AndroidManifest.xml).

### 2. Initialize once

Create [AdsExampleApplication.kt](docs/examples/kotlin/AdsExampleApplication.kt). Choose the appropriate audience **before** initializing providers.

```kotlin
package dev.adsfly.examples

import android.app.Application
import com.farad.xadsfly.AdMobConfig
import com.farad.xadsfly.AdsAudience
import com.farad.xadsfly.AdsConfig
import com.farad.xadsfly.AdsFly

// Choose the audience appropriate to your app before initializing any provider.
val exampleAudience = AdsAudience.GENERAL

/** Merge this initialization into your existing Application if you already have one. */
class AdsExampleApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AdsFly.initialize(
            context = this,
            config = AdsConfig(
                audience = exampleAudience,
                providers = listOf(
                    AdMobConfig(
                        priority = 0,
                        bannerId = "ca-app-pub-3940256099942544/9214589741",
                        nativeId = "ca-app-pub-3940256099942544/2247696110",
                        interstitialId = "ca-app-pub-3940256099942544/1033173712",
                        rewardedId = "ca-app-pub-3940256099942544/5224354917",
                    ),
                ),
            ),
        )
        // Provider initialization waits until applyConsent permits requests.
    }
}
```

The first valid configuration is kept for the app process. Repeated `initialize` calls do not replace providers or placement IDs. Providers start only after consent permits requests.

### 3. Show the banner

Use [BannerActivity.kt](docs/examples/kotlin/BannerActivity.kt). It creates a bottom banner host in code, handles window insets, refreshes UMP, exposes privacy options when required and reports errors on screen.

<details>
<summary><strong>Complete BannerActivity — expand to copy</strong></summary>

```kotlin
package dev.adsfly.examples

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.farad.xadsfly.AdHandle
import com.farad.xadsfly.AdNetwork
import com.farad.xadsfly.AdViewListener
import com.farad.xadsfly.AdsConsent
import com.farad.xadsfly.AdsError
import com.farad.xadsfly.AdsFly
import com.farad.xadsfly.GoogleUmpConsentManager

/** Complete banner example. Requires AdsExampleApplication and the manifest App ID. */
class BannerActivity : ComponentActivity() {
    private var banner: AdHandle? = null
    private lateinit var bannerHost: FrameLayout
    private lateinit var status: TextView
    private lateinit var privacy: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        status = TextView(this).apply {
            text = "Checking ad eligibility…"
            gravity = Gravity.CENTER
        }
        privacy = Button(this).apply {
            text = "Privacy options"
            visibility = View.GONE
            setOnClickListener {
                GoogleUmpConsentManager.showPrivacyOptions(this@BannerActivity, ::onConsent)
            }
        }
        bannerHost = FrameLayout(this)
        root.addView(status, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(privacy, LinearLayout.LayoutParams(-1, -2))
        root.addView(bannerHost, LinearLayout.LayoutParams(-1, -2))
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        setContentView(root)

        GoogleUmpConsentManager.request(this, exampleAudience, ::onConsent)
    }

    private fun onConsent(consent: AdsConsent) {
        AdsFly.applyConsent(consent)
        if (isFinishing || isDestroyed) return

        banner?.destroy()
        banner = null
        privacy.visibility = if (GoogleUmpConsentManager.isPrivacyOptionsRequired(this)) {
            View.VISIBLE
        } else {
            View.GONE
        }
        if (!consent.canRequestAds) {
            status.text = "Ads are not eligible. Check UMP setup and your privacy choices."
            return
        }

        status.text = "Loading test banner…"
        banner = AdsFly.showBanner(
            activity = this,
            host = bannerHost,
            lifecycleOwner = this,
            listener = object : AdViewListener {
                override fun onLoaded(network: AdNetwork) {
                    status.text = "Banner loaded from ${network.id}"
                }

                override fun onLoadFailed(error: AdsError) {
                    status.text = "${error.code}: ${error.message}"
                }
            },
        )
    }

    override fun onDestroy() {
        banner?.destroy()
        super.onDestroy()
    }
}
```

</details>

The actual ad request is:

```kotlin
banner = AdsFly.showBanner(
    activity = this,
    host = bannerHost,
    lifecycleOwner = this,
)
```

`bannerHost` is a dedicated `FrameLayout`. AdsFly measures it after layout and manages the ad views inside it. Passing the Activity as `lifecycleOwner` releases the view ad when the Activity is destroyed.

**No ad yet?** An AdMob App ID contains `~`; an ad unit ID contains `/`. UMP needs your configured application ID. If eligibility remains false, the example shows that state instead of forcing ad requests. See [troubleshooting](docs/TROUBLESHOOTING.md).

## Choose an example

All Kotlin sources are in [docs/examples/kotlin](docs/examples/kotlin). They are compiled by the independent consumer build against AdsFly's Maven artifacts.

| I want to… | Open this |
| --- | --- |
| Show a bottom banner without layout XML | [BannerActivity.kt](docs/examples/kotlin/BannerActivity.kt) |
| Load and show all four formats with buttons | [AdFormatsActivity.kt](docs/examples/kotlin/AdFormatsActivity.kt) |
| Use Compose with disposal and consent changes | [ComposeActivity.kt](docs/examples/kotlin/ComposeActivity.kt) |
| Attach a banner to a Fragment's view lifecycle | [BannerFragment.kt](docs/examples/kotlin/BannerFragment.kt) |
| Use all three providers in a waterfall | [ProviderConfigurations.kt](docs/examples/kotlin/ProviderConfigurations.kt) |
| Build a custom native card in Kotlin | [CustomNativeLayout.kt](docs/examples/kotlin/CustomNativeLayout.kt) |
| Copy the required files and run an example | [Examples setup](docs/examples/README.md) |

For Native, interstitial and rewarded examples, the same Application configuration already supplies the required test placements.

### Native ads

Inside an eligible Activity, use a dedicated host and choose a built-in layout:

```kotlin
native = AdsFly.showNative(
    activity = this,
    host = nativeHost,
    lifecycleOwner = this,
    layout = NativeAdLayout.Media,
)
```

`Compact` is for non-video placements; `Media` supports image/video assets. [Custom layouts and per-network layouts](docs/INTEGRATION.md#native-layouts).

### Interstitial and rewarded ads

Full-screen ads have two steps: **load**, then **show the handle received by `onLoaded`**. Keep the returned `AdHandle` so you can cancel pending loads in `onDestroy`.

```kotlin
interstitialRequest = AdsFly.loadInterstitial(
    listener = object : AdLoadListener<InterstitialAdHandle> {
        override fun onLoaded(ad: InterstitialAdHandle) {
            // At an appropriate transition in your app:
            ad.show(this@AdFormatsActivity, object : FullScreenAdListener {
                override fun onDismissed(network: AdNetwork) {
                    // Continue the user flow.
                }

                override fun onShowFailed(error: AdsError) {
                    // Continue without the ad and report the error.
                }
            })
        }

        override fun onLoadFailed(error: AdsError) {
            // Continue without the ad and report the error.
        }
    },
)
```

This fragment belongs inside your Activity; the [complete example](docs/examples/kotlin/AdFormatsActivity.kt) includes fields, imports, separate load/show buttons, failure handling and cleanup.

For rewarded ads use `AdLoadListener<RewardedAdHandle>` and `RewardedAdListener`. **Grant rewards only in `onRewarded`**, not when the ad closes. A loaded full-screen handle is single-use and expires after 30 minutes. [Complete full-screen guide](docs/INTEGRATION.md#full-screen-ads).

## Routing and fallback

| Source | Behavior |
| --- | --- |
| `AdSource.Default` | Try eligible providers by ascending `priority`; one 20-second budget for the whole request |
| `AdSource.Provider(AdNetwork.YANDEX)` | Use the configured Yandex placement; no cross-network fallback |
| `AdSource.Custom(AdNetwork.ADMOB, "YOUR_AD_UNIT_ID")` | Override one request's placement; provider must still be configured and active |

```kotlin
AdsFly.showBanner(
    activity = this,
    host = bannerHost,
    lifecycleOwner = this,
    source = AdSource.Provider(AdNetwork.YANDEX),
)
```

Lower priority values run first. A provider needs an ID for the requested format to participate in the default waterfall. This is client-side ordered fallback; configure SDK-side mediation separately where applicable. [Configuration and test placements](docs/INTEGRATION.md#multiple-networks).

## Consent, audience and ad-free users

Refresh your consent source at app launch, then forward its result:

```kotlin
GoogleUmpConsentManager.request(activity, audience) { consent ->
    AdsFly.applyConsent(consent)
    if (consent.canRequestAds) {
        // Make fresh ad requests here.
    }
}
```

`canRequestAds` controls eligibility. `personalizedAds` is a separate, nullable preference; UMP does not turn eligibility into an explicit personalization grant.

```kotlin
AdsFly.setAdsEnabled(false) // For an ad-free purchase, for example.
AdsFly.setAdsEnabled(true)  // Make new requests after re-enabling.
```

Changing consent or audience invalidates existing view ads and unshown full-screen ads. Disabling ads cancels pending requests and removes view ads; an already showing full-screen ad may finish. [Consent, privacy options and audience policies](docs/INTEGRATION.md#consent-and-audience).

## Documentation

| Guide | Topics |
| --- | --- |
| [Integration guide](docs/INTEGRATION.md) | Providers, metadata, banner sizes, native layouts, full-screen ownership, Compose, Fragments, consent and logging |
| [Complete examples](docs/examples/README.md) | Required files, launcher setup, Compose dependencies and Activity choices |
| [Troubleshooting](docs/TROUBLESHOOTING.md) | Error codes, missing IDs, sizing, no fill, timeouts and dependency resolution |
| [راهنمای فارسی](README.fa.md) | نصب، شروع سریع، مثال ها و نکات استفاده |
| [Publishing guide / راهنمای انتشار](docs/PUBLISHING_FA.md) | Maintainer workflow, signing, Maven Central and future versions |

## Build the repository sample

The original Compose sample app supports provider selection, ordering and all four formats. Open the project in Android Studio with the [tested toolchain](#requirements), then run `app` or:

```bash
./gradlew :app:assembleDebug
```

The sample's direct consent grant is for its controlled demo. For an app integration, use the eligibility flow in the quick start. The [independent consumer](verification/consumer) also compiles the documentation examples using Maven-published artifacts rather than project dependencies.

## Contributing and support

Found a bug? [Open an issue](https://github.com/shabanshaban/AdsFly/issues/new) with the AdsFly version, provider, format, `AdsError.code`, relevant logs and a small reproduction using test placements. Contributions should include updated examples or documentation where the public API changes.

## License and credits

[Apache License 2.0](LICENSE). This repository is a fork of [alirezaseilsepor/AdsFly](https://github.com/alirezaseilsepor/AdsFly); original source history is retained. AdMob, Tapsell and Yandex are their respective owners' products and trademarks. Their SDKs retain their own terms and licenses.

