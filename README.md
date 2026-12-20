# AdsFly

A modular Android advertising library with AdMob, Tapsell, Yandex and Google UMP integrations.

This repository is a fork of [alirezaseilsepor/AdsFly](https://github.com/alirezaseilsepor/AdsFly). The original source and commit history are retained.

## Maven Central preparation

Publication is being prepared under the `io.github.shabanshaban` namespace. The coordinates below are planned and are **not published yet**. The namespace has been verified and this fork is licensed under Apache-2.0. Signing and a successful publication build must be completed before the first release.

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

## License

[Apache License 2.0](LICENSE).

## Publication verification

The `Verify Maven publication` workflow builds and publishes all modules to Maven Local, checks their artifacts and metadata, then builds an independent Android app using only the published bundle dependency. It uploads to Central Portal only on a manual run with the upload option enabled and publication secrets configured; release remains manual in the Portal.
