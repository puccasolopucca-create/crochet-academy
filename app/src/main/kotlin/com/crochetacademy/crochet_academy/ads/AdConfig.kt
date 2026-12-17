package com.crochetacademy.crochet_academy.ads

import com.crochetacademy.crochet_academy.BuildConfig

object AdConfig {
    /**
     * Google's published sample app id. It is not this app's production id.
     * Debug builds may use it only while official test ads are explicitly enabled.
     */
    const val GOOGLE_TEST_APP_ID = "ca-app-pub-3940256099942544~3347511713"

    /**
     * Google's published adaptive banner sample unit.
     */
    const val GOOGLE_TEST_ADAPTIVE_BANNER = "ca-app-pub-3940256099942544/9214589741"

    val adsEnabled: Boolean = BuildConfig.ADS_ENABLED

    fun appId(): String = BuildConfig.ADMOB_APP_ID.trim()

    fun useOfficialTestAds(): Boolean = BuildConfig.DEBUG && BuildConfig.USE_OFFICIAL_TEST_ADS

    fun debugGeographyName(): String = if (BuildConfig.DEBUG) BuildConfig.ADMOB_DEBUG_GEOGRAPHY.trim() else ""

    fun debugTestDevices(): List<String> {
        if (!BuildConfig.DEBUG) return emptyList()
        return BuildConfig.ADMOB_DEBUG_TEST_DEVICES.split(',')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }

    fun unitId(placement: AdPlacement): String? {
        if (!adsEnabled) return null
        val configured = when (placement) {
            AdPlacement.HOME -> BuildConfig.ADMOB_BANNER_HOME
            AdPlacement.LEARN -> BuildConfig.ADMOB_BANNER_LEARN
            AdPlacement.PATTERNS -> BuildConfig.ADMOB_BANNER_PATTERNS
        }.trim()
        if (configured.isNotEmpty()) {
            if (!BuildConfig.DEBUG && configured == GOOGLE_TEST_ADAPTIVE_BANNER) return null
            return configured
        }
        return if (useOfficialTestAds()) GOOGLE_TEST_ADAPTIVE_BANNER else null
    }

    fun manifestAppIdForDebug(): String? = if (useOfficialTestAds() && appId().isEmpty()) GOOGLE_TEST_APP_ID else appId().ifEmpty { null }
}
