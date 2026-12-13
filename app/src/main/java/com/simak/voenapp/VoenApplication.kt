package com.simak.voenapp

import android.app.Application
import com.simak.voenapp.ads.AppOpenAdManager
import com.yandex.mobile.ads.common.YandexAds

class VoenApplication : Application() {

    lateinit var appOpenAdManager: AppOpenAdManager
        private set

    override fun onCreate() {
        super.onCreate()

        // Until an explicit privacy-consent screen is connected, do not allow
        // Yandex Mobile Ads to process GDPR personal data or device location.
        YandexAds.setUserConsent(false)
        YandexAds.setLocationTracking(false)
        YandexAds.setAgeRestricted(false)
        if (BuildConfig.DEBUG) {
            YandexAds.enableLogging(true)
        }

        appOpenAdManager = AppOpenAdManager(this)
        YandexAds.initialize(this) {
            appOpenAdManager.initialize()
        }
    }
}
