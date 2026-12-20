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
