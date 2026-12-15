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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * App Open ads are frequency-capped:
 * - no ad on the first launch after installation;
 * - at least four hours between impressions;
 * - warm foreground returns require two minutes in background;
 * - an ad that loads too late is discarded for this foreground event.
 */
class AppOpenAdManager(application: Application) :
    AppOpenAdLoadListener,
    Application.ActivityLifecycleCallbacks {

    private val appContext: Context = application.applicationContext
    private val preferences: SharedPreferences =
        appContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
    // Construct the SDK loader lazily; YandexAds.initialize() completes first.
    private val loader by lazy { AppOpenAdLoader(application) }

    private var currentActivity = WeakReference<Activity>(null)
    private var appOpenAd: AppOpenAd? = null
    private var isLoading = false
    private var isInitialized = false
    private var hasSeenForeground = false
    private var isProcessForegrounded = false
    private var isCurrentActivityResumed = false
    private var currentForegroundIsColdStart = true
    private var foregroundStartedAt = 0L
    private var hasShownInThisForeground = false
    private var launchCount = 0

    // The first banner request waits until the initial App Open request either
    // fails, is suppressed by policy, or is dismissed after being shown.
    private val _bannerRequestsAllowed = MutableStateFlow(false)
    val bannerRequestsAllowed: StateFlow<Boolean> = _bannerRequestsAllowed

    private val processObserver = object : DefaultLifecycleObserver {
        override fun onStart(owner: LifecycleOwner) {
            onAppForegrounded()
        }

        override fun onStop(owner: LifecycleOwner) {
            isProcessForegrounded = false
            isCurrentActivityResumed = false
            foregroundStartedAt = 0L
            preferences.edit().putLong(KEY_LAST_BACKGROUND_AT, System.currentTimeMillis()).apply()
        }
    }

    init {
        // Register before the first Activity starts so SDK initialization does not
        // cause us to miss the first foreground lifecycle event.
        ProcessLifecycleOwner.get().lifecycle.addObserver(processObserver)
        application.registerActivityLifecycleCallbacks(this)
    }

    fun initialize() {
        if (isInitialized) return
        isInitialized = true
        if (!BuildConfig.YANDEX_ADS_ENABLED) {
            _bannerRequestsAllowed.value = true
            return
        }
        loadAppOpenAd()
    }

    private fun onAppForegrounded() {
        launchCount = preferences.getInt(KEY_LAUNCH_COUNT, 0) + 1
        preferences.edit().putInt(KEY_LAUNCH_COUNT, launchCount).apply()
        isProcessForegrounded = true
        foregroundStartedAt = SystemClock.elapsedRealtime()
        hasShownInThisForeground = false
        currentForegroundIsColdStart = !hasSeenForeground
        hasSeenForeground = true

        // ProcessLifecycleOwner can start before Activity.onResume(). Only try
        // here when Activity callbacks have already confirmed a resumed Activity;
        // otherwise onActivityResumed() will make the attempt.
        if (isCurrentActivityResumed) maybeShowLoadedAd()
        if (appOpenAd == null) loadAppOpenAd()
    }

    private fun loadAppOpenAd() {
        if (!isInitialized || !BuildConfig.YANDEX_ADS_ENABLED || isLoading || appOpenAd != null) return
        isLoading = true
        val request = AdRequest.Builder(BuildConfig.YANDEX_APP_OPEN_AD_UNIT_ID).build()
        loader.loadAd(request, this)
    }

    override fun onAdLoaded(ad: AppOpenAd) {
        isLoading = false
        appOpenAd = ad
        // If the branded welcome screen is still visible, show now. Never interrupt
        // a user who has already entered the app because the network was slow.
        maybeShowLoadedAd()
    }

    override fun onAdFailedToLoad(error: AdRequestError) {
        isLoading = false
        appOpenAd = null
        _bannerRequestsAllowed.value = true
        // No immediate retry loop. A later foreground event may trigger a new request.
    }

    private fun maybeShowLoadedAd() {
        val ad = appOpenAd ?: return
        if (!isProcessForegrounded || !isCurrentActivityResumed) return

        val activity = currentActivity.get() ?: return
        if (activity.isFinishing || activity.isDestroyed || hasShownInThisForeground) {
            _bannerRequestsAllowed.value = true
            return
        }
        if (foregroundStartedAt == 0L) return

        val now = System.currentTimeMillis()
        val elapsedForeground = SystemClock.elapsedRealtime() - foregroundStartedAt
        if (elapsedForeground > AppOpenAdPolicy.MAX_LAUNCH_AD_DELAY_MS) {
            // Discard a late creative instead of showing it on a later screen or return.
            _bannerRequestsAllowed.value = true
            clearAd()
            return
        }
        val lastImpression = preferences.getLong(KEY_LAST_IMPRESSION_AT, 0L)
        val backgroundAt = preferences.getLong(KEY_LAST_BACKGROUND_AT, 0L)
        if (!AppOpenAdPolicy.shouldShow(
                launchCount = launchCount,
                isColdStart = currentForegroundIsColdStart,
                nowMs = now,
                elapsedForegroundMs = elapsedForeground,
                lastImpressionAtMs = lastImpression,
                lastBackgroundAtMs = backgroundAt
            )
        ) {
            _bannerRequestsAllowed.value = true
            return
        }

        // Block duplicate attempts in this foreground, but persist the cooldown only
        // from onAdImpression(), after the SDK confirms an actual impression.
        hasShownInThisForeground = true
        ad.setAdEventListener(object : AppOpenAdEventListener {
            override fun onAdShown() = Unit

            override fun onAdFailedToShow(adError: AdError) {
                _bannerRequestsAllowed.value = true
                clearAd()
                loadAppOpenAd()
            }

            override fun onAdDismissed() {
                _bannerRequestsAllowed.value = true
                clearAd()
                loadAppOpenAd()
            }

            override fun onAdClicked() = Unit

            override fun onAdImpression(impressionData: ImpressionData?) {
                preferences.edit()
                    .putLong(KEY_LAST_IMPRESSION_AT, System.currentTimeMillis())
                    .apply()
            }
        })
        ad.show(activity)
    }

    private fun clearAd() {
        appOpenAd?.setAdEventListener(null)
        appOpenAd = null
    }

    // Keep currentActivity tied to onResume, never merely to onStart.
    override fun onActivityStarted(activity: Activity) = Unit

    override fun onActivityResumed(activity: Activity) {
        currentActivity = WeakReference(activity)
        isCurrentActivityResumed = true
        maybeShowLoadedAd()
        // If the initial request completed before Activity.onResume(), resolve
        // the gate only after the App Open policy has had a chance to run.
        if (isProcessForegrounded && appOpenAd != null && !hasShownInThisForeground) {
            _bannerRequestsAllowed.value = true
        }
    }

    override fun onActivityPaused(activity: Activity) {
        if (currentActivity.get() === activity) {
            isCurrentActivityResumed = false
        }
    }

    override fun onActivityDestroyed(activity: Activity) {
        if (currentActivity.get() === activity) {
            currentActivity.clear()
            isCurrentActivityResumed = false
        }
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: android.os.Bundle?) = Unit
    override fun onActivityStopped(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: android.os.Bundle) = Unit

    private companion object {
        const val PREFERENCES_NAME = "yandex_app_open_ads"
        const val KEY_LAUNCH_COUNT = "launch_count"
        const val KEY_LAST_IMPRESSION_AT = "last_impression_at"
        const val KEY_LAST_BACKGROUND_AT = "last_background_at"
    }
}
