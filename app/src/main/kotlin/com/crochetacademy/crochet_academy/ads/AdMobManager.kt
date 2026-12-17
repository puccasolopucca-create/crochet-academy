package com.crochetacademy.crochet_academy.ads

import android.app.Application
import android.content.pm.PackageManager
import com.google.android.gms.ads.AgeRestrictedTreatment
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AdMobManager(
    private val application: Application,
    private val consentManager: ConsentManager,
) {
    private val coordinator = AdLoadCoordinator()
    private val states = AdPlacement.entries.associateWith { MutableStateFlow(coordinator.state(it)) }
    private var initialized = false

    fun state(placement: AdPlacement): StateFlow<AdState> = states.getValue(placement)

    fun refresh(placement: AdPlacement) {
        val hasUnit = !AdConfig.unitId(placement).isNullOrBlank()
        val next = coordinator.prepare(
            placement = placement,
            adsEnabled = AdConfig.adsEnabled,
            canRequestAds = consentManager.canRequestAds(),
            hasUnitId = hasUnit,
        )
        states.getValue(placement).value = next
        if (next is AdState.Loading) {
            ensureInitialized()
        }
    }

    fun beginLoad(placement: AdPlacement): Boolean {
        refresh(placement)
        return coordinator.markStarted(placement)
    }

    fun onLoaded(placement: AdPlacement) {
        coordinator.complete(placement, AdState.Loaded)
        states.getValue(placement).value = AdState.Loaded
    }

    fun onFailed(placement: AdPlacement, errorCode: Int, message: String) {
        val state = AdPolicy.failureState(errorCode, message)
        coordinator.complete(placement, state)
        states.getValue(placement).value = state
    }

    private fun ensureInitialized() {
        if (initialized) return
        val manifestId = manifestAppId()
        if (manifestId.isNullOrBlank()) return
        if (!com.crochetacademy.crochet_academy.BuildConfig.DEBUG && manifestId == AdConfig.GOOGLE_TEST_APP_ID) return
        MobileAds.setRequestConfiguration(
            RequestConfiguration.Builder()
                .setAgeRestrictedTreatment(AgeRestrictedTreatment.UNSPECIFIED)
                .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_PG)
                .build(),
        )
        MobileAds.initialize(application)
        initialized = true
    }

    private fun manifestAppId(): String? = runCatching {
        val info = application.packageManager.getApplicationInfo(
            application.packageName,
            PackageManager.GET_META_DATA,
        )
        info.metaData?.getString("com.google.android.gms.ads.APPLICATION_ID")
    }.getOrNull()
}
