package dev.adsfly.examples

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.farad.xadsfly.AdHandle
import com.farad.xadsfly.AdNetwork
import com.farad.xadsfly.AdViewListener
import com.farad.xadsfly.AdsConsent
import com.farad.xadsfly.AdsError
import com.farad.xadsfly.AdsFly
import com.farad.xadsfly.GoogleUmpConsentManager

/** Complete banner example. Requires AdsExampleApplication and the manifest App ID. */
class BannerActivity : ComponentActivity() {
    private var banner: AdHandle? = null
    private lateinit var bannerHost: FrameLayout
    private lateinit var status: TextView
    private lateinit var privacy: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        status = TextView(this).apply {
            text = "Checking ad eligibility…"
            gravity = Gravity.CENTER
        }
        privacy = Button(this).apply {
            text = "Privacy options"
            visibility = View.GONE
            setOnClickListener {
                GoogleUmpConsentManager.showPrivacyOptions(this@BannerActivity, ::onConsent)
            }
        }
        bannerHost = FrameLayout(this)
        root.addView(status, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(privacy, LinearLayout.LayoutParams(-1, -2))
        root.addView(bannerHost, LinearLayout.LayoutParams(-1, -2))
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        setContentView(root)

        GoogleUmpConsentManager.request(this, exampleAudience, ::onConsent)
    }

    private fun onConsent(consent: AdsConsent) {
        AdsFly.applyConsent(consent)
        if (isFinishing || isDestroyed) return

        banner?.destroy()
        banner = null
        privacy.visibility = if (GoogleUmpConsentManager.isPrivacyOptionsRequired(this)) {
            View.VISIBLE
        } else {
            View.GONE
        }
        if (!consent.canRequestAds) {
            status.text = "Ads are not eligible. Check UMP setup and your privacy choices."
            return
        }

        status.text = "Loading test banner…"
        banner = AdsFly.showBanner(
            activity = this,
            host = bannerHost,
            lifecycleOwner = this,
            listener = object : AdViewListener {
                override fun onLoaded(network: AdNetwork) {
                    status.text = "Banner loaded from ${network.id}"
                }

                override fun onLoadFailed(error: AdsError) {
                    status.text = "${error.code}: ${error.message}"
                }
            },
        )
    }

    override fun onDestroy() {
        banner?.destroy()
        super.onDestroy()
    }
}
