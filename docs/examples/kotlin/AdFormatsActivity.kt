package dev.adsfly.examples

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.farad.xadsfly.AdHandle
import com.farad.xadsfly.AdLoadListener
import com.farad.xadsfly.AdNetwork
import com.farad.xadsfly.AdViewListener
import com.farad.xadsfly.AdsConsent
import com.farad.xadsfly.AdsError
import com.farad.xadsfly.AdsFly
import com.farad.xadsfly.FullScreenAdListener
import com.farad.xadsfly.GoogleUmpConsentManager
import com.farad.xadsfly.InterstitialAdHandle
import com.farad.xadsfly.NativeAdLayout
import com.farad.xadsfly.RewardedAdHandle
import com.farad.xadsfly.RewardedAdListener

/** All four formats, explicit load/show buttons, errors and Activity cleanup. */
class AdFormatsActivity : ComponentActivity() {
    private var banner: AdHandle? = null
    private var native: AdHandle? = null
    private var interstitialRequest: AdHandle? = null
    private var rewardedRequest: AdHandle? = null
    private var interstitial: InterstitialAdHandle? = null
    private var rewarded: RewardedAdHandle? = null
    private var rewardsEarned = 0
    private var adsAllowed = false

    private lateinit var status: TextView
    private lateinit var bannerHost: FrameLayout
    private lateinit var nativeHost: FrameLayout
    private lateinit var showInterstitial: Button
    private lateinit var showRewarded: Button
    private lateinit var privacy: Button
    private val requestButtons = mutableListOf<Button>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        rewardsEarned = savedInstanceState?.getInt("demoRewards", 0) ?: 0
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val padding = (12 * resources.displayMetrics.density).toInt()
            setPadding(padding, padding, padding, padding)
        }
        val scroll = ScrollView(this).apply { addView(column) }
        ViewCompat.setOnApplyWindowInsetsListener(scroll) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        status = TextView(this).apply { text = "Checking ad eligibility…" }
        column.addView(status)
        privacy = Button(this).apply {
            text = "Privacy options"
            visibility = View.GONE
            setOnClickListener {
                GoogleUmpConsentManager.showPrivacyOptions(this@AdFormatsActivity, ::onConsent)
            }
        }
        column.addView(privacy)

        fun requestButton(label: String, action: () -> Unit) {
            val button = Button(this).apply {
                text = label
                isEnabled = false
                setOnClickListener { if (adsAllowed) action() }
            }
            requestButtons += button
            column.addView(button, LinearLayout.LayoutParams(-1, -2))
        }
        bannerHost = FrameLayout(this)
        requestButton("Load adaptive banner") { loadBanner() }
        column.addView(bannerHost, LinearLayout.LayoutParams(-1, -2))

        nativeHost = FrameLayout(this)
        requestButton("Load built-in native card") { loadNative(NativeAdLayout.Media) }
        requestButton("Load custom native card") { loadNative(customMediaLayout()) }
        column.addView(nativeHost, LinearLayout.LayoutParams(-1, -2))

        requestButton("Load interstitial") { loadInterstitial() }
        showInterstitial = Button(this).apply {
            text = "Show loaded interstitial"
            isEnabled = false
            setOnClickListener {
                val ad = interstitial ?: return@setOnClickListener
                interstitial = null
                isEnabled = false
                ad.show(this@AdFormatsActivity, object : FullScreenAdListener {
                    override fun onDismissed(network: AdNetwork) {
                        interstitialRequest = null
                        status.text = "Interstitial dismissed. Load another before showing again."
                    }

                    override fun onShowFailed(error: AdsError) {
                        interstitialRequest = null
                        report(error)
                    }
                })
            }
        }
        column.addView(showInterstitial)

        requestButton("Load rewarded ad") { loadRewarded() }
        showRewarded = Button(this).apply {
            text = "Show loaded rewarded ad"
            isEnabled = false
            setOnClickListener {
                val ad = rewarded ?: return@setOnClickListener
                rewarded = null
                isEnabled = false
                ad.show(this@AdFormatsActivity, object : RewardedAdListener {
                    override fun onRewarded(network: AdNetwork) {
                        // Grant a reward here only. This counter is a demonstration, not a wallet.
                        rewardsEarned += 1
                        status.text = "Reward confirmed by ${network.id}. Demo rewards: $rewardsEarned"
                    }

                    override fun onDismissed(network: AdNetwork) {
                        rewardedRequest = null
                        status.text = "Rewarded ad dismissed. Demo rewards: $rewardsEarned"
                    }

                    override fun onShowFailed(error: AdsError) {
                        rewardedRequest = null
                        report(error)
                    }
                })
            }
        }
        column.addView(showRewarded)
        setContentView(scroll)
        GoogleUmpConsentManager.request(this, exampleAudience, ::onConsent)
    }

    private fun onConsent(consent: AdsConsent) {
        AdsFly.applyConsent(consent)
        if (isFinishing || isDestroyed) return
        clearAds()
        adsAllowed = consent.canRequestAds
        requestButtons.forEach { it.isEnabled = adsAllowed }
        privacy.visibility = if (GoogleUmpConsentManager.isPrivacyOptionsRequired(this)) View.VISIBLE else View.GONE
        status.text = if (adsAllowed) "Ready. Choose an ad format." else "Ads are not eligible. Check UMP setup and privacy choices."
    }

    private fun loadBanner() {
        banner?.destroy()
        status.text = "Loading banner…"
        banner = AdsFly.showBanner(this, bannerHost, lifecycleOwner = this, listener = viewEvents("Banner"))
    }

    private fun loadNative(layout: NativeAdLayout) {
        native?.destroy()
        status.text = "Loading native ad…"
        native = AdsFly.showNative(this, nativeHost, lifecycleOwner = this, layout = layout, listener = viewEvents("Native"))
    }

    private fun loadInterstitial() {
        interstitialRequest?.destroy()
        interstitial = null
        showInterstitial.isEnabled = false
        status.text = "Loading interstitial…"
        interstitialRequest = AdsFly.loadInterstitial(listener = object : AdLoadListener<InterstitialAdHandle> {
            override fun onLoaded(ad: InterstitialAdHandle) {
                interstitial = ad
                showInterstitial.isEnabled = true
                status.text = "Interstitial ready. Tap Show at an appropriate transition."
            }

            override fun onLoadFailed(error: AdsError) {
                interstitialRequest = null
                report(error)
            }
        })
    }

    private fun loadRewarded() {
        rewardedRequest?.destroy()
        rewarded = null
        showRewarded.isEnabled = false
        status.text = "Loading rewarded ad…"
        rewardedRequest = AdsFly.loadRewarded(listener = object : AdLoadListener<RewardedAdHandle> {
            override fun onLoaded(ad: RewardedAdHandle) {
                rewarded = ad
                showRewarded.isEnabled = true
                status.text = "Rewarded ad ready. Tap Show to opt in."
            }

            override fun onLoadFailed(error: AdsError) {
                rewardedRequest = null
                report(error)
            }
        })
    }

    private fun viewEvents(format: String) = object : AdViewListener {
        override fun onLoaded(network: AdNetwork) {
            status.text = "$format loaded from ${network.id}"
        }

        override fun onLoadFailed(error: AdsError) = report(error)
    }

    private fun report(error: AdsError) {
        status.text = "${error.code}: ${error.message} (${error.network?.id ?: "no provider"})"
    }

    private fun clearAds() {
        banner?.destroy()
        native?.destroy()
        interstitialRequest?.destroy()
        rewardedRequest?.destroy()
        banner = null
        native = null
        interstitialRequest = null
        rewardedRequest = null
        interstitial = null
        rewarded = null
        showInterstitial.isEnabled = false
        showRewarded.isEnabled = false
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("demoRewards", rewardsEarned)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        clearAds()
        super.onDestroy()
    }
}
