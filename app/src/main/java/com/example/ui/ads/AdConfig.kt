package com.example.ui.ads

import com.example.BuildConfig

enum class MapBannerPlacement {
    GRAMMAR,
    CONVERSATION,
    DAILY_SENTENCES,
    PARAGRAPH,
    TONGUE_TWISTER
}

/**
 * Central AdMob configuration holding both Google Test IDs and Actual Production IDs.
 *
 * Switching mode:
 * - Automatic (default): `FORCE_TEST_ADS = null` -> uses `BuildConfig.USE_TEST_ADS`
 *   (debug builds automatically use Test IDs, release builds automatically use Actual IDs).
 * - Manual override: change `FORCE_TEST_ADS` to `true` (always Test IDs) or `false` (always Actual IDs).
 *
 * Note: The AndroidManifest `com.google.android.gms.ads.APPLICATION_ID` is also automatically
 * switched between TEST_APP_ID (debug) and ACTUAL_APP_ID (release) in `app/build.gradle.kts`.
 */
object AdConfig {

    /**
     * Quick single-line switch flag:
     * - `null`  = Auto (Debug -> Test IDs, Release -> Actual IDs)
     * - `true`  = Force Google Test IDs
     * - `false` = Force Actual Production IDs
     */
    val FORCE_TEST_ADS: Boolean? = null

    val useTestAds: Boolean
        get() = FORCE_TEST_ADS ?: BuildConfig.USE_TEST_ADS

    // App IDs (kept in sync with manifestPlaceholders["ADMOB_APP_ID"] in app/build.gradle.kts)
    const val TEST_APP_ID = "ca-app-pub-3940256099942544~3347511713"
    const val ACTUAL_APP_ID = "ca-app-pub-5943335596528693~7170100771"

    // Google official Test Ad Unit IDs
    const val TEST_BANNER_ID = "ca-app-pub-3940256099942544/9214589741"
    const val TEST_INTERSTITIAL_ID = "ca-app-pub-3940256099942544/1033173712"

    // Actual Production Ad Unit IDs
    const val ACTUAL_GRAMMAR_MAP_BANNER_ID = "ca-app-pub-5943335596528693/1468374076"
    const val ACTUAL_CONVERSATION_MAP_BANNER_ID = "ca-app-pub-5943335596528693/4963253187"
    const val ACTUAL_DAILY_SENTENCES_MAP_BANNER_ID = "ca-app-pub-5943335596528693/1024008172"
    const val ACTUAL_PARAGRAPH_MAP_BANNER_ID = "ca-app-pub-5943335596528693/8389005641"
    const val ACTUAL_TONGUE_TWISTER_MAP_BANNER_ID = "ca-app-pub-5943335596528693/6375893850"
    const val ACTUAL_LESSON_COMPLETION_INTERSTITIAL_ID = "ca-app-pub-5943335596528693/4184844789"

    // Frequency capping & grace period policy
    const val MIN_LIFETIME_LESSONS_BEFORE_FIRST_AD = 3
    const val MIN_SESSION_LESSONS_BEFORE_FIRST_AD = 2
    const val DRILLS_BETWEEN_INTERSTITIALS = 4
    const val INTERSTITIAL_COOLDOWN_MS = 3L * 60L * 1000L // 3 minutes

    fun appId(): String = if (useTestAds) TEST_APP_ID else ACTUAL_APP_ID

    fun bannerUnitId(placement: MapBannerPlacement): String {
        if (useTestAds) return TEST_BANNER_ID
        return when (placement) {
            MapBannerPlacement.GRAMMAR -> ACTUAL_GRAMMAR_MAP_BANNER_ID
            MapBannerPlacement.CONVERSATION -> ACTUAL_CONVERSATION_MAP_BANNER_ID
            MapBannerPlacement.DAILY_SENTENCES -> ACTUAL_DAILY_SENTENCES_MAP_BANNER_ID
            MapBannerPlacement.PARAGRAPH -> ACTUAL_PARAGRAPH_MAP_BANNER_ID
            MapBannerPlacement.TONGUE_TWISTER -> ACTUAL_TONGUE_TWISTER_MAP_BANNER_ID
        }
    }

    fun interstitialUnitId(): String {
        return if (useTestAds) TEST_INTERSTITIAL_ID else ACTUAL_LESSON_COMPLETION_INTERSTITIAL_ID
    }
}
