# Complete Kotlin examples

[Installation](../../README.md#installation) · [Integration guide](../INTEGRATION.md) · [فارسی](../../README.fa.md)

These sources use the public **AdsFly 1.0.0** API and public test ad units. They are compiled as part of the [independent consumer](../../verification/consumer/build.gradle.kts); that project resolves AdsFly from Maven artifacts, not `project(...)` dependencies.

## Pick a screen

Every screen uses the shared [AdsExampleApplication.kt](kotlin/AdsExampleApplication.kt). Its default configuration enables AdMob with placements for all four formats. Copy the shared Application plus the files listed for your screen:

| Example | Additional files | What it demonstrates |
| --- | --- | --- |
| [BannerActivity](kotlin/BannerActivity.kt) | None | Bottom banner, window insets, UMP, privacy options and error text |
| [AdFormatsActivity](kotlin/AdFormatsActivity.kt) | [CustomNativeLayout.kt](kotlin/CustomNativeLayout.kt) | Banner/native, explicit full-screen load/show buttons, rewards, cancellation and cleanup |
| [ComposeActivity](kotlin/ComposeActivity.kt) | Compose dependencies | `AndroidView`, `DisposableEffect`, current callbacks and slot recreation after consent changes |
| [BannerFragment](kotlin/BannerFragment.kt) | AndroidX Fragment | `viewLifecycleOwner`, asynchronous callback guards and `onDestroyView` |

All files use package `dev.adsfly.examples`. You may keep it or rename it consistently with your app. If your app already has an Application class, merge the initialization into its `onCreate`; do not add a second Application.

## Setup

1. Configure the [repositories and AdsFly dependency](../../README.md#installation).
2. Copy `AdsExampleApplication.kt` and your chosen example files into your app's Kotlin source directory.
3. Merge [AndroidManifest.xml](AndroidManifest.xml) into your app. Replace `YOUR_ADMOB_APP_ID` with your **own App ID**, then configure its Privacy & messaging messages for UMP.
4. Use your chosen Activity as the launcher, or integrate it into your existing navigation. The manifest template initially names `BannerActivity`; change that entry to `AdFormatsActivity` or `ComposeActivity` to launch those examples.
5. Run the app. A screen first refreshes eligibility, then exposes its ad controls or reports why requests are not eligible. Keep the demo ad unit IDs while testing.

The View examples use AndroidX Activity/Core. A minimal non-Compose app can add:

```kotlin
implementation("androidx.activity:activity:1.13.0")
implementation("androidx.core:core-ktx:1.19.1")
```

For the Fragment example, also include AndroidX Fragment; the consumer verification uses:

```kotlin
implementation("androidx.fragment:fragment-ktx:1.9.1")
```

Host `BannerFragment` through your existing Fragment navigation or a `FragmentContainerView` in a `FragmentActivity`/`AppCompatActivity`. The Fragment itself does not need a manifest entry. Its hosting Activity owns the surrounding screen layout and insets.

### Compose setup

Use a Compose-enabled app. For the versions used by this repository, the relevant Kotlin DSL configuration is:

```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.10"
}

android {
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation("io.github.shabanshaban:adsfly:1.0.0")
    implementation("androidx.core:core-ktx:1.19.1")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation(platform("androidx.compose:compose-bom:2026.02.01"))
    implementation("androidx.compose.material3:material3")
}
```

Keep these versions aligned with your app's Kotlin/Compose toolchain; this snippet shows the repository's tested combination, not a requirement to duplicate plugin declarations in an already configured app.

## Try all three networks

1. Copy [ProviderConfigurations.kt](kotlin/ProviderConfigurations.kt).
2. In the Application, replace `providers = listOf(...)` with `providers = demoWaterfallProviders()`.
3. Add Tapsell's application-key metadata and keep the Yandex repository from the [multi-network guide](../INTEGRATION.md#multiple-networks).
4. Restart the app process after changing its initial configuration.

The supplied list uses priorities `0`, `1`, `2` for AdMob, Tapsell and Yandex. To test one provider even when the first demo placement fills successfully, pass `AdSource.Provider(AdNetwork.TAPSELL)` or another configured provider to a request. Default routing does not deliberately fail the first provider to demonstrate fallback.

## Try native video

The shared Application uses a non-video AdMob native placement so both built-in layouts are easy to try. For video, use `NativeAdLayout.Media` and a [video test placement](../INTEGRATION.md#public-test-placements). For example, override an AdMob native request with:

```kotlin
source = AdSource.Custom(AdNetwork.ADMOB, "ca-app-pub-3940256099942544/1044960115")
```

The custom card's media area must meet the provider's size requirements. Its Yandex-video host needs at least 324 dp of content width, including the example card's padding. [Native layout details](../INTEGRATION.md#native-layouts).

## What the verification proves

The CI consumer compiles these actual `.kt` files against the generated Maven AARs. This checks public API usage, imports, Android/Compose integration and resource packaging. It does **not** run an emulator or assert that an advertising network returns fill for a device, region, account or consent decision. Test the chosen screen on a device with your App ID and the public demo placements before integrating its flow into a release.

The small reward counter in `AdFormatsActivity` is a UI demonstration. Your app supplies the real reward amount, persistence and redemption behavior.
