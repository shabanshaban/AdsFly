# AdsFly

A modular Android advertising library with AdMob, Tapsell, Yandex and Google UMP integrations.

This repository is a fork of [alirezaseilsepor/AdsFly](https://github.com/alirezaseilsepor/AdsFly). The original source and commit history are retained.

## Maven Central preparation

Publication is being prepared under the `io.github.shabanshaban` namespace. The coordinates below are planned and are **not published yet**. The namespace, project license, signing and a successful Android build must be completed before the first release.

After publication, add the bundle to your app:

```kotlin
dependencies {
    implementation("io.github.shabanshaban:adsfly:1.0.0")
}
```

The bundle includes every provider. For apps using a single provider, depend on that module instead:

```kotlin
implementation("io.github.shabanshaban:adsfly-admob:1.0.0")
```

| Artifact | Includes |
| --- | --- |
| `adsfly` | Core, all three ad providers and UMP |
| `adsfly-core` | Common interfaces and runtime |
| `adsfly-admob` | AdMob adapter and core |
| `adsfly-tapsell` | Tapsell adapter and core |
| `adsfly-yandex` | Yandex adapter and core |
| `adsfly-ump` | Google UMP consent integration and core |

Current library minimum SDK: 24. Provider SDKs can require additional Maven repositories; repository settings, initialization notes and local verification steps are in the [Persian publishing guide](docs/PUBLISHING_FA.md).

Publishing uses the Central Portal and artifact signing. Automatic release is disabled so the publisher can review the deployment before releasing it.
