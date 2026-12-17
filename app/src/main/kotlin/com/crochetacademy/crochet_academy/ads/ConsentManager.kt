package com.crochetacademy.crochet_academy.ads

import android.app.Activity
import android.app.Application
import com.google.android.ump.ConsentDebugSettings
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.FormError
import com.google.android.ump.UserMessagingPlatform
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.concurrent.atomic.AtomicBoolean

class ConsentManager(application: Application) {
    private val consentInformation = UserMessagingPlatform.getConsentInformation(application)
    private val started = AtomicBoolean(false)
    private val _snapshot = MutableStateFlow(readSnapshot(errorMessage = null))
    val snapshot: StateFlow<ConsentSnapshot> = _snapshot

    fun requestOnLaunch(activity: Activity) {
        if (!started.compareAndSet(false, true)) return
        val parameters = ConsentRequestParameters.Builder()
            .setTagForUnderAgeOfConsent(false)
            .apply { debugSettings(activity)?.let(::setConsentDebugSettings) }
            .build()
        consentInformation.requestConsentInfoUpdate(
            activity,
            parameters,
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { error ->
                    publish(error)
                }
            },
            { error -> publish(error) },
        )
    }

    fun canRequestAds(): Boolean = _snapshot.value.canRequestAds

    fun showPrivacyOptions(activity: Activity) {
        if (AdPolicy.privacyOptionsAction(_snapshot.value.privacyOptionsRequired) != PrivacyOptionsAction.OPEN_FORM) {
            return
        }
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { error -> publish(error) }
    }

    private fun debugSettings(activity: Activity): ConsentDebugSettings? {
        val geography = debugGeography()
        val devices = AdConfig.debugTestDevices()
        if (geography == null && devices.isEmpty()) return null
        return ConsentDebugSettings.Builder(activity).apply {
            geography?.let(::setDebugGeography)
            devices.forEach(::addTestDeviceHashedId)
        }.build()
    }

    private fun debugGeography(): Int? = when (AdConfig.debugGeographyName().uppercase()) {
        "EEA" -> ConsentDebugSettings.DebugGeography.DEBUG_GEOGRAPHY_EEA
        "REGULATED_US" -> ConsentDebugSettings.DebugGeography.DEBUG_GEOGRAPHY_REGULATED_US_STATE
        "NOT_EEA", "OTHER" -> ConsentDebugSettings.DebugGeography.DEBUG_GEOGRAPHY_OTHER
        else -> null
    }

    private fun publish(error: FormError?) {
        _snapshot.value = readSnapshot(error?.message)
    }

    private fun readSnapshot(errorMessage: String?): ConsentSnapshot {
        val canRequest = runCatching { consentInformation.canRequestAds() }.getOrDefault(false)
        val status = runCatching { consentInformation.consentStatus }.getOrDefault(ConsentCodes.UNKNOWN)
        val privacy = runCatching { consentInformation.privacyOptionsRequirementStatus }.getOrNull()
        return ConsentSnapshot(
            canRequestAds = canRequest,
            consentStatus = status,
            privacyOptionsRequired = privacy == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED,
            errorMessage = errorMessage,
        )
    }
}
