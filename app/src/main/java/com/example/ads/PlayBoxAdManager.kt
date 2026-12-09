package com.example.ads

import android.app.Activity
import android.content.Context
import android.os.SystemClock
import com.example.core.network.ConnectivityMonitor
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Offline-first Google AdMob + UMP consent coordinator.
 *
 * Guarantees:
 * 1. Zero ad SDK initialization or ad requests while offline.
 * 2. Never interrupts active audio or video playback.
 * 3. Interstitials strictly follow a minimum 3-minute cooldown and only show at natural exits.
 * 4. Official Google Mobile Ads test unit IDs are used until store release IDs are configured.
 */
class PlayBoxAdManager(
  private val context: Context,
  private val connectivityMonitor: ConnectivityMonitor,
) {
  private val _canRequestAds = MutableStateFlow(false)
  val canRequestAds: StateFlow<Boolean> = _canRequestAds.asStateFlow()

  private val _isPrivacyOptionsRequired = MutableStateFlow(false)
  val isPrivacyOptionsRequired: StateFlow<Boolean> = _isPrivacyOptionsRequired.asStateFlow()

  private val _nativeAd = MutableStateFlow<NativeAd?>(null)
  val nativeAd: StateFlow<NativeAd?> = _nativeAd.asStateFlow()

  private val _isRewardedReady = MutableStateFlow(false)
  val isRewardedReady: StateFlow<Boolean> = _isRewardedReady.asStateFlow()

  private var mobileAdsInitialized = false
  private var isLoadingNative = false
  private var isLoadingInterstitial = false
  private var isLoadingRewarded = false

  private var interstitialAd: InterstitialAd? = null
  private var rewardedAd: RewardedAd? = null
  private var lastInterstitialShownElapsedMs: Long = 0L

  fun initializeConsentAndAds(activity: Activity) {
    if (!connectivityMonitor.isOnline.value) return

    val consentInfo = UserMessagingPlatform.getConsentInformation(activity)
    _canRequestAds.value = consentInfo.canRequestAds()
    _isPrivacyOptionsRequired.value =
      consentInfo.privacyOptionsRequirementStatus ==
        ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED

    val params = ConsentRequestParameters.Builder().build()
    consentInfo.requestConsentInfoUpdate(
      activity,
      params,
      {
        UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { _ ->
          val canRequest = consentInfo.canRequestAds()
          _canRequestAds.value = canRequest
          _isPrivacyOptionsRequired.value =
            consentInfo.privacyOptionsRequirementStatus ==
              ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
          if (canRequest) {
            initializeMobileAdsAndPreload()
          }
        }
      },
      {
        // UMP failure offline/network blip must never block local playback
        if (consentInfo.canRequestAds()) {
          _canRequestAds.value = true
          initializeMobileAdsAndPreload()
        }
      },
    )

    if (consentInfo.canRequestAds()) {
      initializeMobileAdsAndPreload()
    }
  }

  fun showPrivacyOptionsForm(activity: Activity, onDismissed: () -> Unit = {}) {
    if (!connectivityMonitor.isOnline.value) {
      onDismissed()
      return
    }
    UserMessagingPlatform.showPrivacyOptionsForm(activity) { _ ->
      val consentInfo = UserMessagingPlatform.getConsentInformation(activity)
      _canRequestAds.value = consentInfo.canRequestAds()
      _isPrivacyOptionsRequired.value =
        consentInfo.privacyOptionsRequirementStatus ==
          ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
      onDismissed()
    }
  }

  fun onNetworkBecameAvailable() {
    if (_canRequestAds.value && connectivityMonitor.isOnline.value) {
      initializeMobileAdsAndPreload()
    }
  }

  private fun initializeMobileAdsAndPreload() {
    if (!connectivityMonitor.isOnline.value || !_canRequestAds.value) return
    if (!mobileAdsInitialized) {
      mobileAdsInitialized = true
      MobileAds.initialize(context.applicationContext) {
        preloadAllAds()
      }
    } else {
      preloadAllAds()
    }
  }

  fun preloadAllAds() {
    if (!connectivityMonitor.isOnline.value || !_canRequestAds.value || !mobileAdsInitialized) {
      return
    }
    loadNativeAdIfNeeded()
    loadInterstitialIfNeeded()
    loadRewardedIfNeeded()
  }

  private fun loadNativeAdIfNeeded() {
    if (!connectivityMonitor.isOnline.value || _nativeAd.value != null || isLoadingNative) return
    isLoadingNative = true
    val loader =
      AdLoader.Builder(context, TEST_NATIVE_AD_UNIT_ID)
        .forNativeAd { ad ->
          isLoadingNative = false
          _nativeAd.value?.destroy()
          _nativeAd.value = ad
        }
        .withAdListener(
          object : AdListener() {
            override fun onAdFailedToLoad(adError: LoadAdError) {
              isLoadingNative = false
            }
          }
        )
        .withNativeAdOptions(NativeAdOptions.Builder().build())
        .build()
    loader.loadAd(AdRequest.Builder().build())
  }

  private fun loadInterstitialIfNeeded() {
    if (!connectivityMonitor.isOnline.value || interstitialAd != null || isLoadingInterstitial) return
    isLoadingInterstitial = true
    InterstitialAd.load(
      context,
      TEST_INTERSTITIAL_AD_UNIT_ID,
      AdRequest.Builder().build(),
      object : InterstitialAdLoadCallback() {
        override fun onAdLoaded(ad: InterstitialAd) {
          isLoadingInterstitial = false
          interstitialAd = ad
        }

        override fun onAdFailedToLoad(error: LoadAdError) {
          isLoadingInterstitial = false
          interstitialAd = null
        }
      },
    )
  }

  private fun loadRewardedIfNeeded() {
    if (!connectivityMonitor.isOnline.value || rewardedAd != null || isLoadingRewarded) return
    isLoadingRewarded = true
    RewardedAd.load(
      context,
      TEST_REWARDED_AD_UNIT_ID,
      AdRequest.Builder().build(),
      object : RewardedAdLoadCallback() {
        override fun onAdLoaded(ad: RewardedAd) {
          isLoadingRewarded = false
          rewardedAd = ad
          _isRewardedReady.value = true
        }

        override fun onAdFailedToLoad(error: LoadAdError) {
          isLoadingRewarded = false
          rewardedAd = null
          _isRewardedReady.value = false
        }
      },
    )
  }

  /**
   * Shows a non-disruptive interstitial only if:
   * - Device is online
   * - User consent allows ads
   * - Audio playback is NOT currently active
   * - At least [INTERSTITIAL_COOLDOWN_MS] has elapsed since the previous interstitial
   */
  fun maybeShowInterstitialOnNaturalExit(
    activity: Activity?,
    isAudioPlaying: Boolean,
  ): Boolean {
    if (activity == null || !connectivityMonitor.isOnline.value || !_canRequestAds.value) {
      return false
    }
    if (isAudioPlaying) return false

    val now = SystemClock.elapsedRealtime()
    if (lastInterstitialShownElapsedMs != 0L &&
      now - lastInterstitialShownElapsedMs < INTERSTITIAL_COOLDOWN_MS
    ) {
      return false
    }

    val ad = interstitialAd ?: run {
      loadInterstitialIfNeeded()
      return false
    }

    interstitialAd = null
    ad.fullScreenContentCallback =
      object : FullScreenContentCallback() {
        override fun onAdDismissedFullScreenContent() {
          loadInterstitialIfNeeded()
        }

        override fun onAdFailedToShowFullScreenContent(adError: AdError) {
          loadInterstitialIfNeeded()
        }
      }
    lastInterstitialShownElapsedMs = now
    ad.show(activity)
    return true
  }

  fun showRewardedForStudioAccents(
    activity: Activity?,
    isMediaPlaying: Boolean,
    onRewardEarned: () -> Unit,
    onUnavailable: () -> Unit,
  ) {
    if (activity == null || !connectivityMonitor.isOnline.value || !_canRequestAds.value || isMediaPlaying) {
      onUnavailable()
      return
    }
    val ad = rewardedAd
    if (ad == null) {
      loadRewardedIfNeeded()
      onUnavailable()
      return
    }
    rewardedAd = null
    _isRewardedReady.value = false
    ad.fullScreenContentCallback =
      object : FullScreenContentCallback() {
        override fun onAdDismissedFullScreenContent() {
          loadRewardedIfNeeded()
        }

        override fun onAdFailedToShowFullScreenContent(adError: AdError) {
          loadRewardedIfNeeded()
        }
      }
    ad.show(activity) { _ ->
      onRewardEarned()
    }
  }

  fun release() {
    _nativeAd.value?.destroy()
    _nativeAd.value = null
    interstitialAd = null
    rewardedAd = null
    _isRewardedReady.value = false
  }

  companion object {
    private const val INTERSTITIAL_COOLDOWN_MS = 180_000L

    // Official Google Mobile Ads Test Unit IDs
    const val TEST_NATIVE_AD_UNIT_ID = "ca-app-pub-3940256099942544/2247696110"
    const val TEST_INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
    const val TEST_REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"
  }
}
