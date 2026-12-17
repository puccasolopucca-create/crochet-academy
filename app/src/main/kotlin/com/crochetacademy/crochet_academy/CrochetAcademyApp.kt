package com.crochetacademy.crochet_academy

import android.app.Application
import com.crochetacademy.crochet_academy.ads.AdMobManager
import com.crochetacademy.crochet_academy.ads.ConsentManager

class CrochetAcademyApp : Application() {
    lateinit var consentManager: ConsentManager
        private set
    lateinit var adMobManager: AdMobManager
        private set

    override fun onCreate() {
        super.onCreate()
        consentManager = ConsentManager(this)
        adMobManager = AdMobManager(this, consentManager)
    }
}
