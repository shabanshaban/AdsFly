package dev.adsfly.examples

import android.app.Activity
import android.os.Bundle
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.LifecycleOwner
import com.farad.xadsfly.AdNetwork
import com.farad.xadsfly.AdSource
import com.farad.xadsfly.AdViewListener
import com.farad.xadsfly.AdsConsent
import com.farad.xadsfly.AdsError
import com.farad.xadsfly.AdsFly
import com.farad.xadsfly.GoogleUmpConsentManager
import com.farad.xadsfly.NativeAdLayout

/** Requires a Compose-enabled app plus AdsExampleApplication and manifest setup. */
class ComposeActivity : ComponentActivity() {
    private var adsAllowed by mutableStateOf(false)
    private var privacyRequired by mutableStateOf(false)
    private var consentRevision by mutableIntStateOf(0)
    private var status by mutableStateOf("Checking ad eligibility…")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Column(
                    Modifier.fillMaxSize().systemBarsPadding()
                        .verticalScroll(rememberScrollState()).padding(8.dp),
                ) {
                    Text("AdsFly / Compose", style = MaterialTheme.typography.headlineSmall)
                    Text(status)
                    if (privacyRequired) {
                        OutlinedButton(onClick = {
                            GoogleUmpConsentManager.showPrivacyOptions(this@ComposeActivity, ::onConsent)
                        }) { Text("Privacy options") }
                    }
                    // Recreate the slots after privacy changes invalidate existing handles.
                    key(consentRevision) {
                        if (adsAllowed) {
                            ExampleAdSlot(
                                activity = this@ComposeActivity,
                                owner = this@ComposeActivity,
                                native = false,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                                onStatus = { status = it },
                            )
                            ExampleAdSlot(
                                activity = this@ComposeActivity,
                                owner = this@ComposeActivity,
                                native = true,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 320.dp),
                                onStatus = { status = it },
                            )
                        }
                    }
                }
            }
        }
        GoogleUmpConsentManager.request(this, exampleAudience, ::onConsent)
    }

    private fun onConsent(consent: AdsConsent) {
        AdsFly.applyConsent(consent)
        if (isFinishing || isDestroyed) return
        adsAllowed = consent.canRequestAds
        privacyRequired = GoogleUmpConsentManager.isPrivacyOptionsRequired(this)
        consentRevision += 1
        status = if (adsAllowed) "Loading test ads…" else "Ads are not eligible. Check UMP setup and privacy choices."
    }
}

/** An app-side Compose wrapper, not an extra API shipped in the AdsFly artifact. */
@Composable
fun ExampleAdSlot(
    activity: Activity,
    owner: LifecycleOwner,
    native: Boolean,
    modifier: Modifier = Modifier,
    source: AdSource = AdSource.Default,
    onStatus: (String) -> Unit = {},
) {
    var host by remember { mutableStateOf<FrameLayout?>(null) }
    val latestStatus by rememberUpdatedState(onStatus)
    AndroidView(
        factory = { context ->
            FrameLayout(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                )
            }.also { host = it }
        },
        modifier = modifier,
    )
    DisposableEffect(activity, owner, host, native, source) {
        val listener = object : AdViewListener {
            override fun onLoaded(network: AdNetwork) {
                latestStatus("${if (native) "Native" else "Banner"} loaded from ${network.id}")
            }

            override fun onLoadFailed(error: AdsError) {
                latestStatus("${error.code}: ${error.message}")
            }
        }
        val handle = host?.let { container ->
            if (native) {
                AdsFly.showNative(activity, container, owner, NativeAdLayout.Media, source, listener)
            } else {
                AdsFly.showBanner(activity, container, lifecycleOwner = owner, source = source, listener = listener)
            }
        }
        onDispose { handle?.destroy() }
    }
}
