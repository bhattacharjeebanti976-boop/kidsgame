package com.latencybustersstudio.candyslide

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import java.util.concurrent.atomic.AtomicBoolean

/** Central place for all AdMob logic: banner is in AdBanner.kt, full-screen ads are here. */
object AdManager {
    private const val TAG = "AdManager"
    private val initialized = AtomicBoolean(false)
    private var interstitial: InterstitialAd? = null
    private var rewarded: RewardedAd? = null
    private var levelsSinceInterstitial = 0

    /** Show an interstitial every N completed levels (don't annoy players: 3 is a good start). */
    private const val INTERSTITIAL_EVERY = 3

    fun initialize(context: Context) {
        if (!initialized.compareAndSet(false, true)) return
        MobileAds.initialize(context.applicationContext) {
            loadInterstitial(context.applicationContext)
            loadRewarded(context.applicationContext)
        }
    }

    val isReady get() = initialized.get()

    private fun loadInterstitial(ctx: Context) {
        InterstitialAd.load(ctx, BuildConfig.INTERSTITIAL_ID, AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) { interstitial = ad }
                override fun onAdFailedToLoad(e: LoadAdError) { interstitial = null; Log.w(TAG, e.message) }
            })
    }

    private fun loadRewarded(ctx: Context) {
        RewardedAd.load(ctx, BuildConfig.REWARDED_ID, AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) { rewarded = ad }
                override fun onAdFailedToLoad(e: LoadAdError) { rewarded = null; Log.w(TAG, e.message) }
            })
    }

    val rewardedAvailable get() = rewarded != null

    /** Call after each completed level. Shows an interstitial every few levels, then runs [next]. */
    fun onLevelCompleted(activity: Activity, next: () -> Unit) {
        levelsSinceInterstitial++
        val ad = interstitial
        if (ad != null && levelsSinceInterstitial >= INTERSTITIAL_EVERY) {
            levelsSinceInterstitial = 0
            interstitial = null
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() { loadInterstitial(activity.applicationContext); next() }
                override fun onAdFailedToShowFullScreenContent(e: AdError) { loadInterstitial(activity.applicationContext); next() }
            }
            ad.show(activity)
        } else next()
    }

    /** Shows a rewarded video. [onReward] runs only if the user watched enough to earn it. */
    fun showRewarded(activity: Activity, onReward: () -> Unit, onUnavailable: () -> Unit) {
        val ad = rewarded
        if (ad == null) { loadRewarded(activity.applicationContext); onUnavailable(); return }
        rewarded = null
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() { loadRewarded(activity.applicationContext) }
            override fun onAdFailedToShowFullScreenContent(e: AdError) { loadRewarded(activity.applicationContext) }
        }
        ad.show(activity) { onReward() }
    }
}
