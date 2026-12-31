<div dir="rtl">

# AdsFly

**یک API مشترک برای تبلیغات اندروید با AdMob، تپسل و Yandex**

[English](README.md) · [مثال های کامل](docs/examples/README.md) · [راهنمای جامع](docs/INTEGRATION.md) · [رفع خطا](docs/TROUBLESHOOTING.md)

نسخه **1.0.1** با Yandex SDK **8.8.1** برای انتشار آماده می شود. تا زمان انتشار در Maven Central از نسخه منتشر شده **1.0.0** استفاده کنید؛ مثال های نصب زیر برای بعد از انتشار 1.0.1 هستند. کتابخانه بنر، Native، تبلیغ بین صفحه ای و جایزه ای را پشتیبانی می کند. می توانید یک سرویس مشخص را انتخاب کنید یا اجازه بدهید سرویس ها به ترتیب اولویت امتحان شوند.

## نصب

در `settings.gradle.kts` پروژه، مخازن زیر را در بخش دریافت وابستگی ها داشته باشید. مخزن Yandex برای بسته کامل یا ماژول Yandex لازم است.

<div dir="ltr">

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

</div>

### پنج ماژول مستقل

در `build.gradle.kts` ماژول اپ، هر کدام از این پنج ماژول را که لازم دارید اضافه کنید:

| ماژول | وابستگی |
| --- | --- |
| Core | `implementation("io.github.shabanshaban:adsfly-core:1.0.1")` |
| AdMob | `implementation("io.github.shabanshaban:adsfly-admob:1.0.1")` |
| Tapsell | `implementation("io.github.shabanshaban:adsfly-tapsell:1.0.1")` |
| Yandex | `implementation("io.github.shabanshaban:adsfly-yandex:1.0.1")` |
| UMP | `implementation("io.github.shabanshaban:adsfly-ump:1.0.1")` |

با اضافه کردن هر ماژول سرویس یا UMP، **Core خودکار دریافت می شود**. ماژول های AdMob، تپسل، Yandex و UMP به یکدیگر وابسته نیستند؛ هر کدام Core و وابستگی های خودش را دریافت می کند. Core را هم می توانید به تنهایی اضافه کنید.

مثلا برای **فقط تپسل**:

<div dir="ltr">

```kotlin
dependencies {
    implementation("io.github.shabanshaban:adsfly-tapsell:1.0.1")
}
```

</div>

در Application از `TapsellConfig` استفاده کنید و نتیجه جریان رضایت اپ خودتان را منتقل کنید. اگر ابزار Google UMP را می خواهید، `adsfly-ump` را هم جدا اضافه کنید.

مثلا برای **AdMob و Google UMP** که در راهنمای شروع سریع استفاده شده اند:

<div dir="ltr">

```kotlin
dependencies {
    implementation("io.github.shabanshaban:adsfly-admob:1.0.1")
    implementation("io.github.shabanshaban:adsfly-ump:1.0.1")
}
```

</div>

### بسته کامل اختیاری

`adsfly` فقط بسته تجمیعی همان پنج ماژول است. برای دریافت همه سرویس ها با یک خط:

<div dir="ltr">

```kotlin
dependencies {
    implementation("io.github.shabanshaban:adsfly:1.0.1")
}
```

</div>

برای نصب انتخابی از شناسه ماژول ها استفاده کنید؛ بسته `adsfly` همه آنها را وارد پروژه می کند. نسخه ماژول های انتخابی را یکسان نگه دارید.

حداقل نسخه اندروید **API 24** است. مثال ها با compileSdk 37، AGP 9.5.3، Gradle 9.6.0 و JDK 25 بررسی می شوند. مثال های View از AndroidX Activity و Core استفاده می کنند؛ مثال Compose به تنظیمات Compose اپ شما نیاز دارد. [جزئیات ابزارها و ماژول ها](README.md#requirements).

در تپسل، حالت `Adaptive` فعلا بنر ثابت ۳۲۰ در ۵۰ است. اندازه های `FULL_BANNER` و `LEADERBOARD` در این اتصال پشتیبانی نمی شوند. [جزئیات اندازه بنرها](docs/INTEGRATION.md#banners).

پکیج import کدها `com.farad.xadsfly` است؛ نام گروه Maven، پکیج Kotlin را تغییر نمی دهد.

## شروع سریع: بنر پایین صفحه بدون XML رابط کاربری

### ۱. تنظیم Manifest

شناسه اپ AdMob خودتان را در Manifest ثبت کنید. این شناسه دارای `~` است. شناسه جایگاه تبلیغ که در تنظیمات Kotlin استفاده می شود، دارای `/` است.

<div dir="ltr">

```xml
<meta-data
    android:name="com.google.android.gms.ads.APPLICATION_ID"
    android:value="YOUR_ADMOB_APP_ID" />
```

</div>

این تگ داخل `application` قرار می گیرد. تنظیمات Privacy & messaging همان اپ را برای UMP آماده کنید. [Manifest کامل نمونه](docs/examples/AndroidManifest.xml) نام Application و Activity نمونه را هم مشخص کرده است. اگر از قبل Application یا صفحه شروع دارید، کد را با همان ساختار ادغام کنید.

### ۲. مقداردهی اولیه در Application

فایل [AdsExampleApplication.kt](docs/examples/kotlin/AdsExampleApplication.kt) را اضافه کنید یا فراخوانی `initialize` را به `onCreate` کلاس Application فعلی خودتان منتقل کنید. شناسه های جایگاه در این مثال، شناسه تست عمومی گوگل هستند.

<div dir="ltr">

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

</div>

مخاطب اپ را متناسب با کاربردش انتخاب کنید: `CHILD`، `TEEN` یا `GENERAL`. اولین تنظیمات معتبر تا پایان همان پردازش اپ نگه داشته می شود؛ فراخوانی دوباره `initialize` جایگاه ها یا ترتیب سرویس ها را عوض نمی کند.

### ۳. نمایش بنر

فایل کامل [BannerActivity.kt](docs/examples/kotlin/BannerActivity.kt) را اضافه کنید. این مثال:

- رابط را با Kotlin می سازد و برای چیدمان صفحه XML لازم ندارد.
- یک جای مخصوص بنر پایین صفحه ایجاد می کند و فاصله نوارهای سیستم را رعایت می کند.
- وضعیت رضایت کاربر را از UMP می گیرد و فقط در صورت مجاز بودن درخواست می دهد.
- دکمه تنظیمات حریم خصوصی را در صورت نیاز نمایش می دهد.
- خطا و نام سرویس پاسخ دهنده را روی صفحه نشان می دهد و منابع را آزاد می کند.

فراخوانی اصلی بنر، داخل Activity نمونه، همین است:

<div dir="ltr">

```kotlin
banner = AdsFly.showBanner(
    activity = this,
    host = bannerHost,
    lifecycleOwner = this,
)
```

</div>

`bannerHost` یک `FrameLayout` مخصوص تبلیغ است. بنر به صورت خودکار عرض آن را بعد از چیدمان اندازه می گیرد. ارسال `lifecycleOwner` باعث آزاد شدن تبلیغ با پایان عمر صفحه می شود.

اگر نمونه می گوید درخواست تبلیغ مجاز نیست، تنظیمات UMP و App ID خودتان را بررسی کنید. شناسه تست جایگاه، جایگزین تصمیم رضایت کاربر یا تنظیمات حساب شما نیست.

## مثال مناسب را انتخاب کنید

| نیاز | فایل کامل |
| --- | --- |
| بنر پایین Activity | [BannerActivity.kt](docs/examples/kotlin/BannerActivity.kt) |
| هر چهار فرمت با دکمه بارگذاری و نمایش | [AdFormatsActivity.kt](docs/examples/kotlin/AdFormatsActivity.kt) |
| استفاده در Compose | [ComposeActivity.kt](docs/examples/kotlin/ComposeActivity.kt) |
| استفاده در Fragment | [BannerFragment.kt](docs/examples/kotlin/BannerFragment.kt) |
| تنظیم هر سه سرویس و اولویت آنها | [ProviderConfigurations.kt](docs/examples/kotlin/ProviderConfigurations.kt) |
| طراحی Native سفارشی با Kotlin | [CustomNativeLayout.kt](docs/examples/kotlin/CustomNativeLayout.kt) |

فهرست فایل های لازم برای هر نمونه و وابستگی های AndroidX در [راهنمای اجرای مثال ها](docs/examples/README.md) آمده است. فایل های Kotlin نمونه در پروژه مصرف کننده مستقل کامپایل می شوند.

## انتخاب سرویس و اولویت

| روش | رفتار |
| --- | --- |
| `AdSource.Default` | امتحان سرویس های فعال به ترتیب `priority`؛ عدد کوچک تر زودتر |
| `AdSource.Provider(AdNetwork.TAPSELL)` | فقط تپسل، با جایگاه ثبت شده در تنظیمات |
| `AdSource.Custom(AdNetwork.ADMOB, "YOUR_AD_UNIT_ID")` | فقط AdMob، با جایگاه مخصوص همان درخواست |

برای استفاده از سرویس های دیگر، ابتدا تنظیمات آنها را به فهرست `providers` اضافه کنید. در صورت فعال کردن تپسل، مقدار `ir.tapsell.mediation.APPLICATION_KEY` هم در Manifest لازم است. [تنظیم چند سرویس و شناسه های تست](docs/INTEGRATION.md#multiple-networks).

مهلت ۲۰ ثانیه مربوط به کل درخواست `Default` است، نه ۲۰ ثانیه برای هر سرویس. درخواست مستقیم به یک سرویس به سرویس دیگری منتقل نمی شود.

## Native، بین صفحه ای و جایزه ای

برای Native، `Compact` مخصوص جایگاه بدون ویدیو است و `Media` تصویر یا ویدیو را پشتیبانی می کند. در طراحی سفارشی، عنوان، برچسب تبلیغ و کنترل های لازم سرویس باید فضای قابل نمایش داشته باشند. [جزئیات Native](docs/INTEGRATION.md#native-layouts).

در تبلیغ بین صفحه ای و جایزه ای، ابتدا `loadInterstitial` یا `loadRewarded` را صدا بزنید. متد `show` روی handle دریافت شده در `onLoaded` اجرا می شود. هر handle فقط یک بار و تا ۳۰ دقیقه پس از بارگذاری قابل نمایش است.

**جایزه را فقط در `onRewarded` بدهید.** بسته شدن تبلیغ به تنهایی به معنی تایید جایزه نیست. [مثال کامل چهار فرمت](docs/examples/kotlin/AdFormatsActivity.kt) دکمه های جداگانه و مدیریت خطا دارد.

## رضایت کاربر، مخاطب و کاربران بدون تبلیغ

`initialize` اجازه درخواست تبلیغ صادر نمی کند. نتیجه جریان رضایت واقعی اپ را با `AdsFly.applyConsent` منتقل کنید. `canRequestAds` اجازه درخواست است و `personalizedAds` انتخاب جداگانه شخصی سازی است؛ مقدار نامشخص آن را به معنی موافقت با شخصی سازی در نظر نگیرید.

برای کاربر بدون تبلیغ:

<div dir="ltr">

```kotlin
AdsFly.setAdsEnabled(false)
```

</div>

برای فعال کردن دوباره:

<div dir="ltr">

```kotlin
AdsFly.setAdsEnabled(true)
// Make fresh requests when current consent permits ads.
```

</div>

با تغییر رضایت یا مخاطب، تبلیغ های نمایشی و تبلیغ های تمام صفحه ای که هنوز نشان داده نشده اند، باطل می شوند. پس از تغییر، درخواست تازه بسازید. برای Fragment از `viewLifecycleOwner` استفاده کنید و درخواست های تمام صفحه را در پایان عمر صفحه `destroy` کنید.

## اگر تبلیغ نمایش داده نشد

از [جدول خطاها و راهنمای رفع مشکل](docs/TROUBLESHOOTING.md) شروع کنید. شناسه جایگاه، تنظیمات Manifest، وضعیت رضایت، اندازه host، فعال بودن سرویس و پیام های `AdsLogger` را بررسی کنید. برای جدا کردن مشکل یک شبکه، ابتدا همان شبکه را با شناسه تست خودش درخواست بدهید.

## مجوز و منبع اصلی

مجوز پروژه [Apache-2.0](LICENSE) است. این مخزن فورک [alirezaseilsepor/AdsFly](https://github.com/alirezaseilsepor/AdsFly) است و تاریخچه کد اصلی حفظ شده است. برای انتشار نسخه های بعدی، [راهنمای نگهدارنده](docs/PUBLISHING_FA.md) را ببینید.

</div>
