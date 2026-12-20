# انتشار AdsFly در Maven Central

هدف: پس از انتشار نسخه 1.0.0، هر پروژه بتواند همه بخش های کتابخانه را با این خط دریافت کند:

```kotlin
implementation("io.github.shabanshaban:adsfly:1.0.0")
```

این شناسه پیشنهادی است و هنوز منتشر نشده است. namespace بالا بر اساس حساب GitHub مالک همین مخزن است. اگر مالکیت انتشار باید برای تیم بماند، پیش از اولین انتشار، GROUP را به namespace دامنه یا سازمان خودتان تغییر دهید و همان را در نمونه ها استفاده کنید. namespace انتشار لازم نیست با package کدهای Kotlin یکسان باشد.

## ۱. دریافت شاخه آماده انتشار

تنظیمات در شاخه build/maven-central مخزن زیر قرار دارد:

https://github.com/shabanshaban/AdsFly/tree/build/maven-central

پس از Clone مخزن، این شاخه را انتخاب کنید:

```bash
git switch build/maven-central
```

تنظیمات انتشار به پنج ماژول فعلی اضافه شده است. ماژول جدید adsfly همه آنها را با api به پروژه مصرف کننده می دهد. app نمونه منتشر نمی شود.

## ۲. ساخت حساب و تایید namespace

مالک انتشار وارد https://central.sonatype.com شود. با ورود از طریق حساب GitHub فعلی، namespace پیشنهادی io.github.shabanshaban را در بخش Namespaces بررسی و تایید کند. اگر namespace دیگری انتخاب شد، مقدار GROUP در gradle.properties اصلی و نمونه های استفاده را عوض کنید.

راهنمای رسمی: https://central.sonatype.org/register/namespace/

## ۳. مجوز انتشار عمومی

طبق تصمیم مالک مخزن، این نسخه با مجوز Apache-2.0 آماده انتشار عمومی شده است. متن کامل در LICENSE و اطلاعات مجوز در POM تنظیم شده اند. این مجوز استفاده، تغییر و استفاده تجاری را با رعایت شرایط خودش مجاز می کند.

## ۴. تست روی سیستم برنامه نویس

از JDK و Android SDK سازگار با نسخه های فعلی همین پروژه استفاده کنید. نسخه های فعلی مخزن: Gradle 9.6.0، AGP 9.5.3، compileSdk 37 و minSdk 24. نسخه های فعلی کتابخانه ها در این بسته تغییر نکرده اند. پلاگین انتشار com.vanniktech.maven.publish نسخه 0.37.0 اضافه شده است؛ سازگاری آن با AGP فعلی باید در Build واقعی تایید شود.

روی ویندوز، در ریشه پروژه:

```powershell
.\gradlew.bat :adsfly:assembleRelease
.\gradlew.bat publishToMavenLocal -PsignAllPublications=false -PmavenCentralPublishing=false
```

روی macOS/Linux همان دستورها را با ./gradlew اجرا کنید.

POM های تولید شده را در build/publications هر ماژول بررسی کنید. ارجاع ماژول های سرویس به core باید با artifactId برابر adsfly-core و GROUP و VERSION_NAME یکسان منتشر شود. POM ماژول adsfly باید به هر پنج ماژول زیر ارجاع بدهد؛ هیچ dependency نباید نسخه unspecified داشته باشد.

| ماژول پروژه | artifactId منتشر شده |
| --- | --- |
| adsfly | adsfly |
| xAdsFly-core | adsfly-core |
| xAdsFly-admob | adsfly-admob |
| xAdsFly-tapsell | adsfly-tapsell |
| xAdsFly-yandex | adsfly-yandex |
| xAdsFly-ump | adsfly-ump |

پلاگین انتشار خروجی release، سورس و JAR مستندات را مدیریت می کند. در این تنظیمات JAR مستندات ممکن است خالی باشد؛ برای مستندات کامل Kotlin می توانید بعدا Dokka را تنظیم کنید.

## ۵. تست در یک پروژه مستقل

در settings.gradle.kts پروژه مصرف کننده این مخزن ها را تنظیم کنید. mavenLocal فقط برای تست قبل از انتشار است؛ بعد از انتشار آن را حذف کنید. دو مخزن اضافی از تنظیمات وابستگی های همین پروژه گرفته شده اند و دانلود واقعی SDK ها هم باید تست شود.

```kotlin
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenLocal() // فقط برای تست محلی
        maven {
            url = uri("https://maven.myket.ir")
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx\\..*")
                includeGroupAndSubgroups("ir.tapsell")
                includeGroupAndSubgroups("org.chromium.net")
            }
        }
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

در build.gradle.kts ماژول اپ:

```kotlin
dependencies {
    implementation("io.github.shabanshaban:adsfly:1.0.0")
}
```

اگر فقط یک سرویس لازم است، به جای خط بالا مثلا این را اضافه کنید؛ core به صورت خودکار دریافت می شود:

```kotlin
implementation("io.github.shabanshaban:adsfly-admob:1.0.0")
```

adsfly همه SDK ها را وارد وابستگی های اپ می کند. برای اپی که فقط یک شبکه تبلیغاتی دارد، ماژول همان شبکه مناسب تر است. مقداردهی اولیه کتابخانه، شناسه های تبلیغاتی و تنظیمات لازم SDK ها همچنان طبق کد نمونه انجام می شود.

## بررسی خودکار و بارگذاری از GitHub Actions

گردش کار Verify Maven publication با تغییر شاخه build/maven-central یا master اجرا می شود. ابتدا شش خروجی را بدون امضا در Maven Local می سازد، POM و Gradle Module Metadata و وابستگی های بین ماژول ها را بررسی می کند و سپس یک اپ مستقل را با یک dependency به adsfly می سازد. این اپ از پروژه های داخلی وابستگی نمی گیرد؛ ورودی آن فقط خروجی منتشر شده در Maven Local است. این بررسی به توکن انتشار یا کلید امضا نیاز ندارد.

پس از آماده شدن کلید امضا و توکن Central، این چهار Repository Secret را در GitHub تنظیم کنید:

| Secret | مقدار |
| --- | --- |
| MAVEN_CENTRAL_USERNAME | username توکن Central Portal |
| MAVEN_CENTRAL_PASSWORD | password توکن Central Portal |
| SIGNING_KEY | کلید خصوصی GPG به شکل ASCII-armored، با تمام خط ها |
| SIGNING_PASSWORD | رمز کلید، در صورتی که کلید رمز دارد |

کلید عمومی GPG باید مطابق راهنمای Sonatype در keyserver در دسترس باشد. Secret ها را در کد، issue، PR یا پیام چت قرار ندهید.

پس از Merge شدن workflow، در Actions گردش کار Verify Maven publication را باز کنید و Run workflow را بزنید. با فعال کردن گزینه Upload a signed deployment، پس از موفق شدن بررسی ها، خروجی امضا شده در Central Portal بارگذاری می شود. انتشار نهایی همچنان با Publish در Portal انجام می شود؛ اجرای عادی workflow فقط بررسی است.

## ۶. توکن انتشار و امضای GPG

در Central Portal، بخش حساب، یک User Token بسازید. username/password توکن با رمز ورود به سایت فرق دارد.

کلید GPG امضا را طبق راهنمای رسمی بسازید و کلید عمومی آن را در keyserver قابل دسترس منتشر کنید:

https://central.sonatype.org/publish/requirements/gpg/

کلید خصوصی و توکن را فقط روی سیستم مالک انتشار یا Secret های CI نگه دارید. برای نمونه، کلید خصوصی را به یک فایل خارج از پوشه پروژه export کنید و این تنظیمات را در فایل شخصی Gradle قرار دهید؛ روی ویندوز معمولا C:/Users/YOUR_USER/.gradle/gradle.properties است:

```properties
mavenCentralUsername=TOKEN_USERNAME
mavenCentralPassword=TOKEN_PASSWORD
signing.keyId=LAST_8_HEX_OF_KEY_ID
signing.password=KEY_PASSPHRASE
signing.secretKeyRingFile=C:/Users/YOUR_USER/.gradle/adsfly-signing.gpg
```

نام کاربر، مسیر فایل و مقادیر نمونه باید با اطلاعات واقعی همان سیستم جایگزین شوند. فایل کلید باید export باینری secret key مناسب Gradle باشد. راه دیگر، متغیرهای signingInMemoryKey طبق مستندات پلاگین است.

راهنمای توکن: https://central.sonatype.org/publish/generate-portal-token/

## ۷. بارگذاری و انتشار

بعد از موفق شدن Build و تست مصرف کننده، دستور زیر را بدون گزینه های غیرفعال کردن امضا اجرا کنید:

```powershell
.\gradlew.bat publishToMavenCentral
```

این دستور خروجی ها را برای اعتبارسنجی در Portal بارگذاری می کند. در تنظیمات این بسته انتشار خودکار خاموش است. مالک پس از دیدن نتیجه موفق اعتبارسنجی در https://central.sonatype.com/publishing/deployments روی Publish بزند. پس از در دسترس شدن فایل ها، یک پروژه مستقل را بدون mavenLocal دوباره Build کنید تا دریافت از Maven Central هم تایید شود.

برای نسخه بعد، VERSION_NAME را مثلا به 1.0.1 تغییر دهید و همین مراحل را تکرار کنید. نسخه منتشر شده در Central قابل جایگزینی نیست.

## وضعیت آماده سازی

نتیجه Build و بررسی خروجی واقعی در گردش کار Verify Maven publication در GitHub Actions ثبت می شود. امضا و بارگذاری نیازمند Secret های مالک انتشار است. تا پیش از Publish در Central Portal، کتابخانه در Maven Central منتشر نشده است.

منابع:

- https://developer.android.com/build/publish-library/upload-library
- https://central.sonatype.org/publish/requirements/
- https://vanniktech.github.io/gradle-maven-publish-plugin/central/
- https://vanniktech.github.io/gradle-maven-publish-plugin/changelog/
