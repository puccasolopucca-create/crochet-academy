package com.crochetacademy.crochet_academy.ads

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdPolicyTest {
    @Test
    fun adRequestIsBlockedWhenAdsAreDisabled() {
        assertFalse(AdPolicy.allowAdRequest(adsEnabled = false, canRequestAds = true, hasUnitId = true))
    }

    @Test
    fun adRequestIsBlockedWhenConsentIsUnavailable() {
        assertFalse(AdPolicy.allowAdRequest(adsEnabled = true, canRequestAds = false, hasUnitId = true))
        val coordinator = AdLoadCoordinator()
        val state = coordinator.prepare(AdPlacement.HOME, adsEnabled = true, canRequestAds = false, hasUnitId = true)
        assertTrue(state is AdState.ConsentRequired)
        assertFalse(coordinator.markStarted(AdPlacement.HOME))
    }

    @Test
    fun adRequestIsBlockedWhenConsentIsRequiredAndNotGranted() {
        assertEquals(ConsentCodes.REQUIRED, 2)
        assertFalse(AdPolicy.allowAdRequest(adsEnabled = true, canRequestAds = false, hasUnitId = true))
    }

    @Test
    fun adRequestIsAllowedOnlyAfterConsentAndConfiguration() {
        assertTrue(AdPolicy.allowAdRequest(adsEnabled = true, canRequestAds = true, hasUnitId = true))
        assertFalse(AdPolicy.allowAdRequest(adsEnabled = true, canRequestAds = true, hasUnitId = false))
        assertEquals(ConsentCodes.OBTAINED, 3)
        assertEquals(ConsentCodes.NOT_REQUIRED, 1)
    }

    @Test
    fun privacyOptionsOpenOnlyWhenRequired() {
        assertEquals(PrivacyOptionsAction.OPEN_FORM, AdPolicy.privacyOptionsAction(required = true))
        assertEquals(PrivacyOptionsAction.EXPLAIN_UNAVAILABLE, AdPolicy.privacyOptionsAction(required = false))
    }

    @Test
    fun bannerLoadDoesNotRepeatAndFailureDoesNotThrow() {
        val coordinator = AdLoadCoordinator()
        assertTrue(coordinator.prepare(AdPlacement.LEARN, true, true, true) is AdState.Loading)
        assertTrue(coordinator.markStarted(AdPlacement.LEARN))
        assertFalse(coordinator.markStarted(AdPlacement.LEARN))
        coordinator.complete(AdPlacement.LEARN, AdPolicy.failureState(AdRequestCodes.NO_FILL, "no fill"))
        assertTrue(coordinator.state(AdPlacement.LEARN) is AdState.NoFill)
        coordinator.complete(AdPlacement.PATTERNS, AdPolicy.failureState(2, "network"))
        assertTrue(coordinator.state(AdPlacement.PATTERNS) is AdState.Failed)
    }

    @Test
    fun lostConsentStopsAStartedPlacementUntilConsentReturns() {
        val coordinator = AdLoadCoordinator()
        assertTrue(coordinator.prepare(AdPlacement.HOME, true, true, true) is AdState.Loading)
        assertTrue(coordinator.markStarted(AdPlacement.HOME))
        assertTrue(coordinator.prepare(AdPlacement.HOME, true, false, true) is AdState.ConsentRequired)
        assertFalse(coordinator.markStarted(AdPlacement.HOME))
        assertTrue(coordinator.prepare(AdPlacement.HOME, true, true, true) is AdState.Loading)
        assertTrue(coordinator.markStarted(AdPlacement.HOME))
        assertFalse(coordinator.markStarted(AdPlacement.HOME))
    }

    @Test
    fun savedProfileAndLessonRoutesDoNotReceiveAds() {
        assertEquals(AdPlacement.HOME, AdPolicy.placementForRoute("home"))
        assertEquals(AdPlacement.LEARN, AdPolicy.placementForRoute("learn?level=beginner"))
        assertEquals(AdPlacement.PATTERNS, AdPolicy.placementForRoute("patterns?category=bags"))
        assertEquals(null, AdPolicy.placementForRoute("saved"))
        assertEquals(null, AdPolicy.placementForRoute("profile"))
        assertEquals(null, AdPolicy.placementForRoute("lesson/chain-stitch"))
        assertEquals(null, AdPolicy.placementForRoute("pattern/cedar-fox"))
        assertEquals(null, AdPolicy.placementForRoute("settings"))
    }

    @Test
    fun debugBuildUsesTheOfficialTestBannerAndNoProductionId() {
        assertEquals("ca-app-pub-3940256099942544/9214589741", AdConfig.GOOGLE_TEST_ADAPTIVE_BANNER)
        assertTrue(AdConfig.adsEnabled)
        assertTrue(AdConfig.useOfficialTestAds())
        assertEquals("EEA", AdConfig.debugGeographyName())
        assertTrue(AdConfig.appId().isEmpty())
        assertEquals(AdConfig.GOOGLE_TEST_ADAPTIVE_BANNER, AdConfig.unitId(AdPlacement.HOME))
        assertEquals(AdConfig.GOOGLE_TEST_ADAPTIVE_BANNER, AdConfig.unitId(AdPlacement.LEARN))
        assertEquals(AdConfig.GOOGLE_TEST_ADAPTIVE_BANNER, AdConfig.unitId(AdPlacement.PATTERNS))
        assertFalse(AdConfig.debugTestDevices().isEmpty())
    }
}
