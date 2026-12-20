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
