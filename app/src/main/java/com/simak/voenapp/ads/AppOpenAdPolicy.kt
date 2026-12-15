package com.simak.voenapp.ads

internal object AppOpenAdPolicy {
    const val MIN_LAUNCHES_BEFORE_AD = 3
    const val MIN_IMPRESSION_INTERVAL_MS = 4L * 60L * 60L * 1000L
    const val MIN_BACKGROUND_DURATION_MS = 2L * 60L * 1000L
    const val MAX_LAUNCH_AD_DELAY_MS = 8L * 1000L

    fun shouldShow(
        launchCount: Int,
        isColdStart: Boolean,
        nowMs: Long,
        elapsedForegroundMs: Long,
        lastImpressionAtMs: Long,
        lastBackgroundAtMs: Long
    ): Boolean {
        if (launchCount < MIN_LAUNCHES_BEFORE_AD) return false
        if (elapsedForegroundMs !in 0..MAX_LAUNCH_AD_DELAY_MS) return false
        if (lastImpressionAtMs > 0L &&
            nowMs - lastImpressionAtMs < MIN_IMPRESSION_INTERVAL_MS
        ) return false
        if (!isColdStart &&
            (lastBackgroundAtMs <= 0L || nowMs - lastBackgroundAtMs < MIN_BACKGROUND_DURATION_MS)
        ) return false
        return true
    }
}
