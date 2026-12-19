package com.example.ui.ads

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import androidx.compose.runtime.staticCompositionLocalOf
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean

val LocalAdMobManager = staticCompositionLocalOf<AdMobManager?> { null }

/**
 * Manages Google UMP consent, MobileAds SDK initialization, and frequency-capped
 * lesson-completion interstitial ads.
 *
 * Intentionally excludes App Open ads and Rewarded "Double Stars" ads.
 */
class AdMobManager(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val mainHandler = Handler(Looper.getMainLooper())

    private val isMobileAdsInitialized = AtomicBoolean(false)
    private val isConsentFlowRunning = AtomicBoolean(false)
    private val isLoadingInterstitial = AtomicBoolean(false)

    private val _isAdsSdkReady = MutableStateFlow(false)
    val isAdsSdkReady: StateFlow<Boolean> = _isAdsSdkReady.asStateFlow()

    private var interstitialAd: InterstitialAd? = null
    private var lastInterstitialShownElapsedMs: Long = 0L

    // Per-session counters
    private var sessionCompletedCount: Int = 0
    private var drillsSinceLastInterstitial: Int = 0
    private var majorMilestonePending: Boolean = false

    fun requestConsentAndInitialize(activity: Activity) {
        if (isMobileAdsInitialized.get()) {
            preloadInterstitial()
            return
        }
        if (!isConsentFlowRunning.compareAndSet(false, true)) return

        val consentInfo: ConsentInformation = UserMessagingPlatform.getConsentInformation(activity)
        val params = ConsentRequestParameters.Builder().build()

        consentInfo.requestConsentInfoUpdate(
            activity,
            params,
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { loadAndShowError ->
                    isConsentFlowRunning.set(false)
                    if (loadAndShowError != null) {
                        Log.w(TAG, "UMP consent form warning: ${loadAndShowError.errorCode}: ${loadAndShowError.message}")
                    }
                    if (consentInfo.canRequestAds()) {
                        initializeMobileAdsSdk()
                    } else if (AdConfig.useTestAds) {
                        // Allow test ads during development when no EEA consent message is published
                        initializeMobileAdsSdk()
                    }
                }
            },
            { requestError ->
                isConsentFlowRunning.set(false)
                Log.w(TAG, "UMP consent update failed: ${requestError.errorCode}: ${requestError.message}")
                if (consentInfo.canRequestAds() || AdConfig.useTestAds) {
                    initializeMobileAdsSdk()
                }
            }
        )

        // If consent was already obtained in an earlier session, start immediately.
        if (consentInfo.canRequestAds()) {
            initializeMobileAdsSdk()
        }
    }

    private fun initializeMobileAdsSdk() {
        if (!isMobileAdsInitialized.compareAndSet(false, true)) return
        MobileAds.initialize(appContext) {
            Log.d(TAG, "AdMob initialized (useTestAds=${AdConfig.useTestAds}, appId=${AdConfig.appId()})")
            _isAdsSdkReady.value = true
            preloadInterstitial()
        }
    }

    fun preloadInterstitial() {
        if (!_isAdsSdkReady.value) return
        if (interstitialAd != null) return
        if (!isLoadingInterstitial.compareAndSet(false, true)) return

        val adUnitId = AdConfig.interstitialUnitId()
        val request = AdRequest.Builder().build()

        mainHandler.post {
            InterstitialAd.load(
                appContext,
                adUnitId,
                request,
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        isLoadingInterstitial.set(false)
                        interstitialAd = ad
                        Log.d(TAG, "Interstitial preloaded ($adUnitId)")
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        isLoadingInterstitial.set(false)
                        interstitialAd = null
                        Log.w(TAG, "Interstitial failed to load: ${error.code} - ${error.message}")
                    }
                }
            )
        }
    }

    /**
     * Records a completed/passed lesson WITHOUT showing an ad immediately so learners
     * can review their word-level pronunciation feedback undisturbed.
     *
     * @param isMajorMilestone true for long Paragraphs (60-80s) or Conversation Level completions,
     *                         false for shorter Grammar/Daily Sentence/Tongue Twister drills.
     */
    fun recordLessonCompleted(isMajorMilestone: Boolean) {
        val lifetime = prefs.getInt(KEY_LIFETIME_COMPLETED, 0) + 1
        prefs.edit().putInt(KEY_LIFETIME_COMPLETED, lifetime).apply()

        sessionCompletedCount++
        if (isMajorMilestone) {
            majorMilestonePending = true
        } else {
            drillsSinceLastInterstitial++
        }
    }

    private fun isInterstitialEligible(): Boolean {
        val lifetime = prefs.getInt(KEY_LIFETIME_COMPLETED, 0)
        // New-user grace period: first 3 lessons ever are always ad-free
        if (lifetime < AdConfig.MIN_LIFETIME_LESSONS_BEFORE_FIRST_AD) return false
        // Never show on the user's very first completed lesson of the session
        if (sessionCompletedCount < AdConfig.MIN_SESSION_LESSONS_BEFORE_FIRST_AD) return false

        // Enforce minimum 3-minute global cooldown between interstitials
        val nowElapsed = SystemClock.elapsedRealtime()
        if (lastInterstitialShownElapsedMs > 0L &&
            (nowElapsed - lastInterstitialShownElapsedMs) < AdConfig.INTERSTITIAL_COOLDOWN_MS
        ) {
            return false
        }

        return majorMilestonePending || drillsSinceLastInterstitial >= AdConfig.DRILLS_BETWEEN_INTERSTITIALS
    }

    /**
     * Shows a preloaded interstitial ONLY at a natural pause (Next Lesson / Finish to Map)
     * when frequency caps and cooldowns allow. Stops audio/TTS/mic via [onBeforeShow] first
     * and always invokes [onContinue] reliably afterwards.
     */
    fun showInterstitialIfEligible(
        activity: Activity?,
        onBeforeShow: () -> Unit,
        onContinue: () -> Unit
    ) {
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            onContinue()
            return
        }

        val readyAd = interstitialAd
        if (!isInterstitialEligible() || readyAd == null) {
            preloadInterstitial()
            onContinue()
            return
        }

        // Reset counters upfront & detach reference so it can't show twice
        interstitialAd = null
        val continued = AtomicBoolean(false)
        val safeContinue: () -> Unit = {
            if (continued.compareAndSet(false, true)) {
                mainHandler.post { onContinue() }
            }
        }

        readyAd.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                lastInterstitialShownElapsedMs = SystemClock.elapsedRealtime()
                drillsSinceLastInterstitial = 0
                majorMilestonePending = false
            }

            override fun onAdDismissedFullScreenContent() {
                preloadInterstitial()
                safeContinue()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                Log.w(TAG, "Interstitial failed to show: ${adError.code} - ${adError.message}")
                preloadInterstitial()
                safeContinue()
            }
        }

        onBeforeShow()
        readyAd.show(activity)
    }

    fun release() {
        interstitialAd?.fullScreenContentCallback = null
        interstitialAd = null
    }

    companion object {
        private const val TAG = "AdMobManager"
        private const val PREFS_NAME = "easyspeaking_ad_prefs"
        private const val KEY_LIFETIME_COMPLETED = "lifetime_lessons_completed"
    }
}
