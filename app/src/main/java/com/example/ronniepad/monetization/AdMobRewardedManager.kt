package com.example.ronniepad.monetization

import android.app.Activity
import android.content.Context
import android.util.Log
import com.example.ronniepad.R
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface AdLoadState {
    data object Idle : AdLoadState
    data object Loading : AdLoadState
    data object Ready : AdLoadState
    data class Unavailable(val reason: String) : AdLoadState
}

class AdMobRewardedManager(private val appContext: Context) {
    private val adUnitId = appContext.getString(R.string.admob_rewarded_ad_unit_id)
    private var rewardedAd: RewardedAd? = null
    private var initialized = false

    private val _adState = MutableStateFlow<AdLoadState>(AdLoadState.Idle)
    val adState = _adState.asStateFlow()

    fun initializeAndPreload() {
        if (!initialized) {
            initialized = true
            try {
                MobileAds.initialize(appContext) {
                    loadAd()
                }
            } catch (e: Exception) {
                Log.w(TAG, "MobileAds init error: ${e.message}")
                _adState.value = AdLoadState.Unavailable("Anuncios no disponibles sin conexión.")
            }
        } else if (rewardedAd == null && _adState.value !is AdLoadState.Loading) {
            loadAd()
        }
    }

    fun loadAd() {
        if (rewardedAd != null || _adState.value is AdLoadState.Loading) return
        _adState.value = AdLoadState.Loading
        val request = AdRequest.Builder().build()
        RewardedAd.load(
            appContext,
            adUnitId,
            request,
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    _adState.value = AdLoadState.Ready
                    Log.d(TAG, "RewardedAd ready")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                    _adState.value = AdLoadState.Unavailable(
                        "Anuncio no disponible ahora (${error.message}). Revisa tu conexión."
                    )
                    Log.w(TAG, "RewardedAd failed: ${error.message}")
                }
            }
        )
    }

    fun showRewardedAd(
        activity: Activity,
        onRewardEarned: () -> Unit,
        onUnavailable: (String) -> Unit
    ) {
        val ad = rewardedAd
        if (ad == null) {
            loadAd()
            onUnavailable("Cargando anuncio opcional... Intenta de nuevo en unos segundos.")
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                rewardedAd = null
                _adState.value = AdLoadState.Idle
                onUnavailable("No se pudo mostrar el anuncio: ${adError.message}")
                loadAd()
            }

            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                _adState.value = AdLoadState.Idle
                loadAd()
            }
        }
        ad.show(activity) {
            onRewardEarned()
        }
    }

    private companion object {
        const val TAG = "AdMobRewarded"
    }
}
