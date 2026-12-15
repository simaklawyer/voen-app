package com.simak.voenapp.ads

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AppOpenAdPolicyTest {

    @Test
    fun firstLaunchDoesNotShowAdImmediatelyAfterInstall() {
        assertFalse(policy(launchCount = 1, isColdStart = true))
    }

    @Test
    fun thirdColdLaunchMayShowAdWithinSplashWindow() {
        assertFalse(policy(launchCount = 2, isColdStart = true))
        assertTrue(policy(launchCount = 3, isColdStart = true))
    }

    @Test
    fun lateLoadedAdIsNotShownAfterSplashWindow() {
        assertFalse(policy(elapsedForegroundMs = AppOpenAdPolicy.MAX_LAUNCH_AD_DELAY_MS + 1))
    }

    @Test
    fun impressionsAreSeparatedByAtLeastFourHours() {
        assertFalse(
            policy(
                lastImpressionAtMs = NOW - AppOpenAdPolicy.MIN_IMPRESSION_INTERVAL_MS + 1
            )
        )
        assertTrue(
            policy(
                lastImpressionAtMs = NOW - AppOpenAdPolicy.MIN_IMPRESSION_INTERVAL_MS
            )
        )
    }

    @Test
    fun warmReturnRequiresTwoMinutesInBackground() {
        assertFalse(
            policy(
                isColdStart = false,
                lastBackgroundAtMs = NOW - AppOpenAdPolicy.MIN_BACKGROUND_DURATION_MS + 1
            )
        )
        assertTrue(
            policy(
                isColdStart = false,
                lastBackgroundAtMs = NOW - AppOpenAdPolicy.MIN_BACKGROUND_DURATION_MS
            )
        )
    }

    private fun policy(
        launchCount: Int = 3,
        isColdStart: Boolean = true,
        elapsedForegroundMs: Long = 1_000L,
        lastImpressionAtMs: Long = 0L,
        lastBackgroundAtMs: Long = 0L
    ) = AppOpenAdPolicy.shouldShow(
        launchCount = launchCount,
        isColdStart = isColdStart,
        nowMs = NOW,
        elapsedForegroundMs = elapsedForegroundMs,
        lastImpressionAtMs = lastImpressionAtMs,
        lastBackgroundAtMs = lastBackgroundAtMs
    )

    private companion object {
        const val NOW = 20_000_000_000L
    }
}
