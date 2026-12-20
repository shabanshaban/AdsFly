package dev.adsfly.examples

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import com.farad.xadsfly.AdHandle
import com.farad.xadsfly.AdNetwork
import com.farad.xadsfly.AdViewListener
import com.farad.xadsfly.AdsConsent
import com.farad.xadsfly.AdsError
import com.farad.xadsfly.AdsFly
import com.farad.xadsfly.GoogleUmpConsentManager
import java.lang.ref.WeakReference

/** Requires AndroidX Fragment and the shared Application/manifest setup. */
class BannerFragment : Fragment() {
    private var banner: AdHandle? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        LinearLayout(inflater.context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = ViewGroup.LayoutParams(-1, -2)
            addView(TextView(context).apply {
                tag = "status"
                text = "Checking ad eligibility…"
            })
            addView(Button(context).apply {
                tag = "privacy"
                text = "Privacy options"
                visibility = View.GONE
            })
            addView(FrameLayout(context).apply { tag = "banner" }, LinearLayout.LayoutParams(-1, -2))
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val owner = viewLifecycleOwner
        val screenActivity = requireActivity()
        val weakRoot = WeakReference(view)
        val onResult: (AdsConsent) -> Unit = result@{ consent ->
            AdsFly.applyConsent(consent)
            val root = weakRoot.get() ?: return@result
            if (owner.lifecycle.currentState == Lifecycle.State.DESTROYED) return@result
            val status = root.findViewWithTag<TextView>("status")
            root.findViewWithTag<Button>("privacy").visibility =
                if (GoogleUmpConsentManager.isPrivacyOptionsRequired(screenActivity)) View.VISIBLE else View.GONE
            banner?.destroy()
            banner = null
            if (!consent.canRequestAds) {
                status.text = "Ads are not eligible. Check UMP setup and privacy choices."
                return@result
            }
            status.text = "Loading test banner…"
            banner = AdsFly.showBanner(
                activity = screenActivity,
                host = root.findViewWithTag<FrameLayout>("banner"),
                lifecycleOwner = owner,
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
        view.findViewWithTag<Button>("privacy").setOnClickListener {
            GoogleUmpConsentManager.showPrivacyOptions(screenActivity, onResult)
        }
        GoogleUmpConsentManager.request(screenActivity, exampleAudience, onResult)
    }

    override fun onDestroyView() {
        banner?.destroy()
        banner = null
        super.onDestroyView()
    }
}
