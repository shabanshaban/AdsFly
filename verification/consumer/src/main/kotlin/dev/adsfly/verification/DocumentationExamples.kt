package dev.adsfly.verification

import dev.adsfly.examples.AdFormatsActivity
import dev.adsfly.examples.AdsExampleApplication
import dev.adsfly.examples.BannerActivity
import dev.adsfly.examples.BannerFragment
import dev.adsfly.examples.ComposeActivity

/** Compilation fails if the documentation source directory is not wired into this app. */
internal val documentationExampleClasses: List<Class<*>> = listOf(
    AdsExampleApplication::class.java,
    BannerActivity::class.java,
    AdFormatsActivity::class.java,
    BannerFragment::class.java,
    ComposeActivity::class.java,
)
