package com.crochetacademy.crochet_academy.ads

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.crochetacademy.crochet_academy.R
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

val LocalAdMobManager = staticCompositionLocalOf<AdMobManager?> { null }
val LocalConsentManager = staticCompositionLocalOf<ConsentManager?> { null }

@Composable
fun ProvideAdvertising(
    adMobManager: AdMobManager,
    consentManager: ConsentManager,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalAdMobManager provides adMobManager,
        LocalConsentManager provides consentManager,
        content = content,
    )
}

@Composable
fun BannerAdSlot(placement: AdPlacement, modifier: Modifier = Modifier) {
    val manager = LocalAdMobManager.current ?: return
    val consent = LocalConsentManager.current ?: return
    if (!AdConfig.adsEnabled) return
    val snapshot by consent.snapshot.collectAsState()
    val state by manager.state(placement).collectAsState()
    LaunchedEffect(placement, snapshot.canRequestAds) { manager.refresh(placement) }
    val visible = state is AdState.Loading || state is AdState.Loaded
    if (!visible) return
    val label = stringResource(
        if (AdConfig.useOfficialTestAds()) R.string.debug_test_ad_label else R.string.advertisement_label,
    )
    Column(
        modifier
            .fillMaxWidth()
            .padding(top = 24.dp, bottom = 8.dp)
            .semantics { contentDescription = label },
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
        )
        BannerAdView(placement = placement, manager = manager)
    }
}

@Composable
private fun BannerAdView(placement: AdPlacement, manager: AdMobManager) {
    val unitId = AdConfig.unitId(placement) ?: return
    val windowSize = LocalWindowInfo.current.containerSize
    val widthDp = with(LocalDensity.current) {
        (windowSize.width.toDp() - 32.dp).value.toInt()
    }.coerceAtLeast(1)
    val landscape = windowSize.width > windowSize.height
    AndroidView(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        factory = { context ->
            AdView(context).apply {
                adUnitId = unitId
                setAdSize(
                    if (landscape) {
                        AdSize.getLargeLandscapeAnchoredAdaptiveBannerAdSize(context, widthDp)
                    } else {
                        AdSize.getLargePortraitAnchoredAdaptiveBannerAdSize(context, widthDp)
                    },
                )
                adListener = object : AdListener() {
                    override fun onAdLoaded() {
                        manager.onLoaded(placement)
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        manager.onFailed(placement, error.code, error.message)
                    }
                }
            }
        },
        update = { adView ->
            if (manager.beginLoad(placement)) {
                runCatching { adView.loadAd(AdRequest.Builder().build()) }
                    .onFailure { manager.onFailed(placement, AdRequest.ERROR_CODE_INTERNAL_ERROR, it.message.orEmpty()) }
            }
        },
        onRelease = { adView -> adView.destroy() },
    )
}
