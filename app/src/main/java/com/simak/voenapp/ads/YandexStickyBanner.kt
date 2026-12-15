package com.simak.voenapp.ads

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.simak.voenapp.BuildConfig
import com.simak.voenapp.VoenApplication
import com.yandex.mobile.ads.compose.Banner
import com.yandex.mobile.ads.compose.BannerSize
import com.yandex.mobile.ads.compose.rememberBannerAdState
import com.yandex.mobile.ads.common.AdRequest

/**
 * Adaptive sticky banner for the primary navigation destinations.
 *
 * The SDK measures the banner height for the available width. The parent
 * Scaffold therefore reserves the actual rendered height and the banner
 * never covers navigation controls or screen content.
 */
@Composable
fun YandexStickyBanner(modifier: Modifier = Modifier) {
    val application = LocalContext.current.applicationContext as VoenApplication
    val bannerRequestsAllowed by application.appOpenAdManager.bannerRequestsAllowed.collectAsState()

    if (!BuildConfig.YANDEX_ADS_ENABLED || !bannerRequestsAllowed) return

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val bannerState = rememberBannerAdState(
            adSize = BannerSize.Inline(width = maxWidth, maxHeight = 60.dp)
        )

        LaunchedEffect(bannerState) {
            bannerState.loadAd(
                AdRequest.Builder(BuildConfig.YANDEX_BANNER_AD_UNIT_ID).build()
            )
        }

        Banner(
            state = bannerState,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
