package com.crochetacademy.crochet_academy.ads

enum class AdPlacement {
    HOME,
    LEARN,
    PATTERNS,
}

sealed interface AdState {
    data object Disabled : AdState

    data object ConsentRequired : AdState

    data object Loading : AdState

    data object Loaded : AdState

    data object NoFill : AdState

    data class Failed(val message: String) : AdState
}

data class ConsentSnapshot(
    val canRequestAds: Boolean = false,
    val consentStatus: Int = ConsentCodes.UNKNOWN,
    val privacyOptionsRequired: Boolean = false,
    val errorMessage: String? = null,
)

object ConsentCodes {
    const val UNKNOWN = 0
    const val NOT_REQUIRED = 1
    const val REQUIRED = 2
    const val OBTAINED = 3
}

object AdRequestCodes {
    const val NO_FILL = 3
}
