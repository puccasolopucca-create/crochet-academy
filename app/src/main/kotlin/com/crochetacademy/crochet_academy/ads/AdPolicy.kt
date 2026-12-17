package com.crochetacademy.crochet_academy.ads

object AdPolicy {
    fun allowAdRequest(adsEnabled: Boolean, canRequestAds: Boolean, hasUnitId: Boolean): Boolean =
        adsEnabled && canRequestAds && hasUnitId

    fun placementForRoute(route: String?): AdPlacement? {
        val root = route.orEmpty().substringBefore("?").substringBefore("/")
        return when (root) {
            "home" -> AdPlacement.HOME
            "learn" -> AdPlacement.LEARN
            "patterns" -> AdPlacement.PATTERNS
            else -> null
        }
    }

    fun failureState(errorCode: Int, message: String): AdState =
        if (errorCode == AdRequestCodes.NO_FILL) AdState.NoFill else AdState.Failed(message)

    fun privacyOptionsAction(required: Boolean): PrivacyOptionsAction =
        if (required) PrivacyOptionsAction.OPEN_FORM else PrivacyOptionsAction.EXPLAIN_UNAVAILABLE
}

enum class PrivacyOptionsAction {
    OPEN_FORM,
    EXPLAIN_UNAVAILABLE,
}

class AdLoadCoordinator {
    private val states = mutableMapOf<AdPlacement, AdState>()
    private val started = mutableSetOf<AdPlacement>()

    fun state(placement: AdPlacement): AdState = states[placement] ?: AdState.Disabled

    fun prepare(placement: AdPlacement, adsEnabled: Boolean, canRequestAds: Boolean, hasUnitId: Boolean): AdState {
        if (!adsEnabled || !hasUnitId || !canRequestAds) {
            started.remove(placement)
        } else if (placement in started) {
            return state(placement)
        }
        val next = when {
            !adsEnabled || !hasUnitId -> AdState.Disabled
            !canRequestAds -> AdState.ConsentRequired
            else -> AdState.Loading
        }
        states[placement] = next
        return next
    }

    fun markStarted(placement: AdPlacement): Boolean {
        if (state(placement) !is AdState.Loading) return false
        if (placement in started) return false
        started += placement
        return true
    }

    fun complete(placement: AdPlacement, state: AdState) {
        started += placement
        states[placement] = state
    }
}
