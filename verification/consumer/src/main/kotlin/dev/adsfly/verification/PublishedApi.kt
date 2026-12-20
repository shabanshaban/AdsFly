package dev.adsfly.verification

import com.farad.xadsfly.AdMobConfig
import com.farad.xadsfly.AdsFly
import com.farad.xadsfly.GoogleUmpConsentManager
import com.farad.xadsfly.TapsellConfig
import com.farad.xadsfly.YandexConfig

// This build has no project dependencies: every type must come from Maven Local.
internal val publishedApiTypes = listOf(
    AdsFly::class,
    AdMobConfig::class,
    TapsellConfig::class,
    YandexConfig::class,
    GoogleUmpConsentManager::class,
)
