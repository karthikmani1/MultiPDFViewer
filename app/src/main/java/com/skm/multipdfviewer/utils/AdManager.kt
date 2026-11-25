package com.skm.multipdfviewer.utils

import android.app.Activity
import android.os.Build
import android.os.SystemClock
import android.util.DisplayMetrics
import android.util.Log
import android.widget.FrameLayout
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import com.skm.multipdfviewer.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

object AdManager {

    private const val TAG = "AdManager"

    // Automatically uses Google Test IDs in debug and Real AdMob IDs in release
    private val BANNER_AD_UNIT_ID = BuildConfig.BANNER_AD_UNIT_ID
    private val INTERSTITIAL_AD_UNIT_ID = BuildConfig.INTERSTITIAL_AD_UNIT_ID

    private val isMobileAdsInitialized = AtomicBoolean(false)
    private var interstitialAd: InterstitialAd? = null
    private var isInterstitialLoading = false

    // 2-minute cooldown between interstitials (matches your AdMob frequency cap)
    private const val INTERSTITIAL_COOLDOWN_MS = 2 * 60 * 1000L
    private var lastInterstitialShownTime = 0L

    /**
     * Call once in NewMainActivity.onCreate().
     * Handles UMP consent, initializes MobileAds, loads the banner, and preloads the first interstitial.
     */
    fun initializeWithConsent(activity: Activity, onReadyToLoadAds: () -> Unit) {
        val params = ConsentRequestParameters.Builder().build()
        val consentInformation = UserMessagingPlatform.getConsentInformation(activity)

        consentInformation.requestConsentInfoUpdate(
            activity,
            params,
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) {
                    if (consentInformation.canRequestAds()) {
                        initializeSdk(activity, onReadyToLoadAds)
                    }
                }
            },
            {
                if (consentInformation.canRequestAds()) {
                    initializeSdk(activity, onReadyToLoadAds)
                }
            }
        )

        if (consentInformation.canRequestAds()) {
            initializeSdk(activity, onReadyToLoadAds)
        }
    }

    private fun initializeSdk(activity: Activity, onReady: () -> Unit) {
        if (!isMobileAdsInitialized.getAndSet(true)) {
            CoroutineScope(Dispatchers.IO).launch {
                MobileAds.initialize(activity.applicationContext) {
                    activity.runOnUiThread {
                        preloadInterstitial(activity)
                        onReady()
                    }
                }
            }
        } else {
            if (interstitialAd == null) preloadInterstitial(activity)
            onReady()
        }
    }

    // =========================================================================
    // 1. ANCHORED ADAPTIVE BANNER (For NewMainActivity)
    // =========================================================================
    fun loadAdaptiveBanner(activity: Activity, adContainer: FrameLayout): AdView {
        val adView = AdView(activity).apply {
            adUnitId = BANNER_AD_UNIT_ID
            setAdSize(getAdaptiveBannerSize(activity, adContainer))

            Log.d(TAG, "Requesting BANNER_AD_UNIT_ID: $BANNER_AD_UNIT_ID")
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            )
            adListener = object : com.google.android.gms.ads.AdListener() {
                override fun onAdLoaded() {
                    Log.d(TAG, "Banner loaded successfully on ${android.os.Build.MODEL}")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.e(TAG, "Banner failed on ${android.os.Build.MODEL}: code=${error.code}, msg=${error.message}")
                }
            }
        }
        adContainer.removeAllViews()
        adContainer.addView(adView)
        adView.loadAd(AdRequest.Builder().build())
        return adView
    }

    private fun getAdaptiveBannerSize(activity: Activity, adContainer: FrameLayout): AdSize {
        val displayMetrics = DisplayMetrics()
        @Suppress("DEPRECATION")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = activity.windowManager.currentWindowMetrics.bounds
            displayMetrics.widthPixels = bounds.width()
            displayMetrics.density = activity.resources.displayMetrics.density
        } else {
            activity.windowManager.defaultDisplay.getMetrics(displayMetrics)
        }

        var adWidthPixels = adContainer.width.toFloat()
        if (adWidthPixels == 0f) {
            adWidthPixels = displayMetrics.widthPixels.toFloat()
        }
        val adWidth = (adWidthPixels / displayMetrics.density).toInt()
        return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(activity, adWidth)
    }

    // =========================================================================
    // 2. EXIT INTERSTITIAL AD (For PDFViewActivity)
    // =========================================================================
    fun preloadInterstitial(activity: Activity) {
        if (interstitialAd != null || isInterstitialLoading) return
        if (!UserMessagingPlatform.getConsentInformation(activity).canRequestAds()) return

        isInterstitialLoading = true
        val adRequest = AdRequest.Builder().build()

        Log.d(TAG, "Requesting Interstitial with ID: $INTERSTITIAL_AD_UNIT_ID")

        InterstitialAd.load(
            activity.applicationContext,
            INTERSTITIAL_AD_UNIT_ID,
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    Log.d(TAG, "Interstitial ad loaded")
                    interstitialAd = ad
                    isInterstitialLoading = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.d(TAG, "Interstitial failed to load: ${error.message}")
                    interstitialAd = null
                    isInterstitialLoading = false
                }
            }
        )
    }

    /**
     * Call when the user exits PDFViewActivity (back arrow or system back button).
     * Always invokes [onComplete] (e.g., finish()) whether the ad shows, fails, or is on cooldown.
     */
    fun showInterstitialOnExit(activity: Activity, onComplete: () -> Unit) {
        val now = SystemClock.elapsedRealtime()
        val isCooldownOver = (now - lastInterstitialShownTime) >= INTERSTITIAL_COOLDOWN_MS
        val currentAd = interstitialAd

        if (currentAd != null && isCooldownOver && !activity.isFinishing) {
            currentAd.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdShowedFullScreenContent() {
                    lastInterstitialShownTime = SystemClock.elapsedRealtime()
                    interstitialAd = null
                }

                override fun onAdDismissedFullScreenContent() {
                    preloadInterstitial(activity)
                    onComplete()
                }

                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    interstitialAd = null
                    preloadInterstitial(activity)
                    onComplete()
                }
            }
            currentAd.show(activity)
        } else {
            // Preload for next time if needed, and exit immediately
            if (currentAd == null) preloadInterstitial(activity)
            onComplete()
        }
    }
}
