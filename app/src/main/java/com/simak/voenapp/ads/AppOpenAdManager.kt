package com.simak.voenapp.ads

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.os.SystemClock
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.simak.voenapp.BuildConfig
import com.yandex.mobile.ads.appopenad.AppOpenAd
import com.yandex.mobile.ads.appopenad.AppOpenAdEventListener
import com.yandex.mobile.ads.appopenad.AppOpenAdLoadListener
import com.yandex.mobile.ads.appopenad.AppOpenAdLoader
import com.yandex.mobile.ads.common.AdError
import com.yandex.mobile.ads.common.AdRequest
import com.yandex.mobile.ads.common.AdRequestError
import com.yandex.mobile.ads.common.ImpressionData
import java.lang.ref.WeakReference

/**
 * App Open ads are deliberately frequency-capped:
 * - no ads during the first two app launches;
 * - at least four hours between impressions;
 * - on warm foreground returns, the app must have been in background for two minutes;
 * - a late ad load is never shown after the launch screen window has passed.
 */
class AppOpenAdManager(application: Application) :
    AppOpenAdLoadListener,
    Application.ActivityLifecycleCallbacks {

    private val appContext: Context = application.applicationContext
    private val preferences: SharedPreferences =
        appContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
    private val loader = AppOpenAdLoader(application)

    private var currentActivity = WeakReference<Activity>(null)
    private var appOpenAd: AppOpenAd? = null
    private var isLoading = false
    private var isInitialized = false
    private var isColdStart = true
    private var foregroundStartedAt = 0L
    private var hasShownInThisForeground = false
    private var launchCount = 0

    private val processObserver = object : DefaultLifecycleObserver {
        override fun onStart(owner: LifecycleOwner) {
            onAppForegrounded()
        }

        override fun onStop(owner: LifecycleOwner) {
            preferences.edit().putLong(KEY_LAST_BACKGROUND_AT, System.currentTimeMillis()).apply()
        }
    }

    fun initialize() {
        if (isInitialized || !BuildConfig.YANDEX_ADS_ENABLED) return
        isInitialized = true
        launchCount = preferences.getInt(KEY_LAUNCH_COUNT, 0) + 1
        preferences.edit().putInt(KEY_LAUNCH_COUNT, launchCount).apply()

        ProcessLifecycleOwner.get().lifecycle.addObserver(processObserver)
        (appContext as? Application)?.registerActivityLifecycleCallbacks(this)
        loadAppOpenAd()
    }

    private fun onAppForegrounded() {
        foregroundStartedAt = SystemClock.elapsedRealtime()
        hasShownInThisForeground = false
        maybeShowLoadedAd()
        if (appOpenAd == null) loadAppOpenAd()
        isColdStart = false
    }

    private fun loadAppOpenAd() {
        if (!BuildConfig.YANDEX_ADS_ENABLED || isLoading || appOpenAd != null) return
        isLoading = true
        val request = AdRequest.Builder(BuildConfig.YANDEX_APP_OPEN_AD_UNIT_ID).build()
        loader.loadAd(request, this)
    }

    override fun onAdLoaded(ad: AppOpenAd) {
        isLoading = false
        appOpenAd = ad
        // If the launch splash is still visible, show now. Never interrupt a user
        // who has already moved into the app because the network was slow.
        maybeShowLoadedAd()
    }

    override fun onAdFailedToLoad(error: AdRequestError) {
        isLoading = false
        appOpenAd = null
        // No immediate retry loop. A later foreground event may trigger one new request.
    }

    private fun maybeShowLoadedAd() {
        val ad = appOpenAd ?: return
        val activity = currentActivity.get() ?: return
        if (activity.isFinishing || activity.isDestroyed || hasShownInThisForeground) return

        val now = System.currentTimeMillis()
        val elapsedForeground = SystemClock.elapsedRealtime() - foregroundStartedAt
        if (foregroundStartedAt == 0L || elapsedForeground > MAX_LAUNCH_AD_DELAY_MS) return
        if (launchCount < MIN_LAUNCHES_BEFORE_AD) return

        val lastImpression = preferences.getLong(KEY_LAST_IMPRESSION_AT, 0L)
        if (lastImpression > 0L && now - lastImpression < MIN_IMPRESSION_INTERVAL_MS) return

        if (!isColdStart) {
            val backgroundAt = preferences.getLong(KEY_LAST_BACKGROUND_AT, 0L)
            if (backgroundAt == 0L || now - backgroundAt < MIN_BACKGROUND_DURATION_MS) return
        }

        hasShownInThisForeground = true
        preferences.edit().putLong(KEY_LAST_IMPRESSION_AT, now).apply()
        ad.setAdEventListener(object : AppOpenAdEventListener {
            override fun onAdShown() = Unit

            override fun onAdFailedToShow(adError: AdError) {
                clearAd()
                loadAppOpenAd()
            }

            override fun onAdDismissed() {
                clearAd()
                loadAppOpenAd()
            }

            override fun onAdClicked() = Unit

            override fun onAdImpression(impressionData: ImpressionData?) = Unit
        })
        ad.show(activity)
    }

    private fun clearAd() {
        appOpenAd?.setAdEventListener(null)
        appOpenAd = null
    }

    override fun onActivityStarted(activity: Activity) {
        currentActivity = WeakReference(activity)
    }

    override fun onActivityResumed(activity: Activity) {
        currentActivity = WeakReference(activity)
    }

    override fun onActivityDestroyed(activity: Activity) {
        if (currentActivity.get() === activity) currentActivity.clear()
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: android.os.Bundle?) = Unit
    override fun onActivityPaused(activity: Activity) = Unit
    override fun onActivityStopped(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: android.os.Bundle) = Unit

    private companion object {
        const val PREFERENCES_NAME = "yandex_app_open_ads"
        const val KEY_LAUNCH_COUNT = "launch_count"
        const val KEY_LAST_IMPRESSION_AT = "last_impression_at"
        const val KEY_LAST_BACKGROUND_AT = "last_background_at"
        const val MIN_LAUNCHES_BEFORE_AD = 3
        const val MIN_IMPRESSION_INTERVAL_MS = 4L * 60L * 60L * 1000L
        const val MIN_BACKGROUND_DURATION_MS = 2L * 60L * 1000L
        const val MAX_LAUNCH_AD_DELAY_MS = 8L * 1000L
    }
}
