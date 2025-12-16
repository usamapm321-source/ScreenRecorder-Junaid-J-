package com.example.screenrecorder.Utils.Extension

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Environment
import android.os.StatFs
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.FrameLayout
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import com.example.screenrecorder.Models.StorageInfo
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import java.util.Locale

fun Activity.setupEdgeToEdge(
    rootView: View, lightStatusBar: Boolean = false, lightNavBar: Boolean = false
) {
    ViewCompat.setOnApplyWindowInsetsListener(rootView) { v, insets ->
        val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
        insets
    }

    WindowCompat.getInsetsController(window, window.decorView).let { controller ->
        controller.isAppearanceLightStatusBars = lightStatusBar
        controller.isAppearanceLightNavigationBars = lightNavBar
    }
}

fun FragmentActivity.showDialogFragment(dialog: DialogFragment, tag: String) {
    if (!isFinishing && !isDestroyed && supportFragmentManager.findFragmentByTag(tag) == null) {
        dialog.show(supportFragmentManager, tag)
    }
}

fun FragmentActivity.showBottomSheetDialogFragment(
    dialog: BottomSheetDialogFragment, tag: String
) {
    if (!isFinishing && !isDestroyed && supportFragmentManager.findFragmentByTag(tag) == null) {
        dialog.show(supportFragmentManager, tag)
    }
}

fun Fragment.showDialogFragment(
    dialog: DialogFragment,
    tag: String
) {
    if (!isAdded) return

    val fm = parentFragmentManager
    if (fm.findFragmentByTag(tag) == null) {
        dialog.show(fm, tag)
    }
}

fun Fragment.showBottomSheetDialogFragment(
    dialog: BottomSheetDialogFragment,
    tag: String
) {
    if (!isAdded) return

    val fm = parentFragmentManager
    if (fm.findFragmentByTag(tag) == null) {
        dialog.show(fm, tag)
    }
}




fun View.setDebouncedClickListenerWithDisable(
    delay: Long = 2000L, action: (View) -> Unit
) {
    setOnClickListener { view ->
        view.isEnabled = false
        action(view)

        view.postDelayed({
            view.isEnabled = true
        }, delay)
    }
}

fun Context.hasLocationPermission(): Boolean {
    val fine = ContextCompat.checkSelfPermission(
        this, Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    val coarse = ContextCompat.checkSelfPermission(
        this, Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    return fine && coarse
}

fun Context.isGpsEnabled(): Boolean {
    val lm = getSystemService(Context.LOCATION_SERVICE) as LocationManager
    return lm.isProviderEnabled(LocationManager.GPS_PROVIDER) || lm.isProviderEnabled(
        LocationManager.NETWORK_PROVIDER
    )
}

fun Context.hideKeyboard(view: View) {
    val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    imm.hideSoftInputFromWindow(view.windowToken, 0)
}

fun Context.isInternetAvailable(): Boolean {
    val connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = connectivityManager.activeNetwork ?: return false
    val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false

    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) && capabilities.hasCapability(
        NetworkCapabilities.NET_CAPABILITY_VALIDATED
    )
}

//    fun Context.setAppOpenAdShowing(showOpenAd: Boolean) {
//        AdsConstants.isAppOpenAdShowing = showOpenAd
//    }
//
//    fun Context.setInterstitialAdShowing(showInterstitialAd: Boolean) {
//        AdsConstants.isInterstitialShowing = showInterstitialAd
//    }
//
//    // Extension properties for getting state
//    val Context.isAppOpenAdShowing: Boolean
//        get() = AdsConstants.isAppOpenAdShowing
//
//    val Context.isInterstitialAdShowing: Boolean
//        get() = AdsConstants.isInterstitialShowing
//
//
//    fun Activity.navigateToNewActivity(destination: Class<out Activity>) {
//        val intent = Intent(this, destination)
//        startActivity(intent)
//    }
//
//    fun Activity.showInterstitialAndFinish(
//        remoteConfig: Int
//    ) {
//        InterstitialManager.show(
//            activity = this,
//            adUnitId = interstitial,
//            isAppPurchased = isAppPurchased,
//            remoteConfig = remoteConfig,
//            isInternetConnected = this.isInternetAvailable()
//        ) {
//            finish()
//        }
//    }
//
//    fun Activity.showInterstitialAndNavigate(
//        remoteConfig: Int, destination: Class<out Activity>
//    ) {
//        InterstitialManager.show(
//            activity = this,
//            adUnitId = interstitial,
//            isAppPurchased = isAppPurchased,
//            remoteConfig = remoteConfig,
//            isInternetConnected = this.isInternetAvailable()
//        ) {
//            val intent = Intent(this, destination)
//            startActivity(intent)
//            finish()
//        }
//    }
//
//    @SuppressLint("LogNotTimber")
//    fun loadBannerOrNative(
//        activity: Activity,
//        remoteConfig: Int,
//        bannerId: String,
//        collapsibleBannerPosition: String,
//        nativeId: String,
//        nativeStyle: Int,
//        nativeBackgroundColor: String,
//        nativeButtonColor: String,
//        nativeSpacing: Boolean,
//        textView: TextView,
//        appPurchased: Boolean,
//        adContainer: FrameLayout,
//        TAG: String? = "loadBannerOrNativeDebugging"
//    ) {
//        when (remoteConfig) {
//            1 -> {
//                adContainer.applyMinHeight(1)
//                AdmobBannerAd.showBannerAd(
//                    context = activity,
//                    adUnit = bannerId,
//                    adType = BANNER_AD_TYPE.ADAPTIVE,
//                    onAdLoaded = { adView ->
//                        adContainer.removeAllViews()
//                        adContainer.addView(adView)
//                        adContainer.visibility = View.VISIBLE
//                    },
//                    onFailedToLoad = {
//                        adContainer.visibility = View.GONE
//                    },
//                    appIsPurchased = {
//                        adContainer.visibility = View.GONE
//                        textView.visibility = View.GONE
//                    })
//            }
//
//            2 -> {
//                adContainer.applyMinHeight(1)
//                AdmobBannerAd.showBannerAd(
//                    context = activity,
//                    adUnit = bannerId,
//                    adType = BANNER_AD_TYPE.COLLAPSIBLE,
//                    collapsiblePosition = collapsibleBannerPosition,
//                    onAdLoaded = { adView ->
//                        adContainer.removeAllViews()
//                        adContainer.addView(adView)
//                        textView.visibility = View.GONE
//                        adContainer.visibility = View.VISIBLE
//                    },
//                    onFailedToLoad = {
//                        adContainer.visibility = View.GONE
//                        textView.visibility = View.GONE
//                    },
//                    appIsPurchased = {
//                        adContainer.visibility = View.GONE
//                        textView.visibility = View.GONE
//                    })
//            }
//
//            3 -> {
//                if (nativeSpacing) {
//                    adContainer.applyHorizontalMargin(1)
//                }
//                AdmobNativeAds.loadNativeAds(
//                    activity = activity,
//                    textView = textView,
//                    adsPlaceHolder = adContainer,
//                    adUnit = nativeId,
//                    adEnable = true,
//                    isAppPurchased = appPurchased,
//                    nativeType = NativeType.WITHOUT_MEDIA_TOP,
//                    isInternetConnected = activity.isInternetAvailable(),
//                    nativeStyle = nativeStyle,
//                    nativeBackgroundColor = nativeBackgroundColor,
//                    nativeButtonColor = nativeButtonColor,
//                    callBack = object : NativeCallBack {
//                        override fun onAdFailedToLoad(adError: AdError) {
//                            adContainer.visibility = View.GONE
//                            textView.visibility = View.GONE
//                        }
//
//                        override fun onAdLoaded() {
//                            adContainer.visibility = View.VISIBLE
//                            textView.visibility = View.GONE
//                        }
//
//                        override fun onAdImpression() {
//                            Log.d(TAG, "onAdImpression: ")
//                        }
//
//                        override fun onPreloaded() {
//                            Log.d(TAG, "onPreloaded: ")
//                        }
//
//                        override fun onAdClicked() {
//                            Log.d(TAG, "onAdClicked: ")
//                        }
//
//                        override fun onAdClosed() {
//                            Log.d(TAG, "onAdClosed: ")
//                        }
//
//                        override fun onAdOpened() {
//                            Log.d(TAG, "onAdOpened: ")
//                        }
//
//                        override fun onAdSwipeGestureClicked() {
//                            Log.d(TAG, "onAdSwipeGestureClicked: ")
//                        }
//                    })
//            }
//
//            4 -> {
//                if (nativeSpacing) {
//                    adContainer.applyHorizontalMargin(1)
//                }
//                AdmobNativeAds.loadNativeAds(
//                    activity = activity,
//                    textView = textView,
//                    adsPlaceHolder = adContainer,
//                    adUnit = nativeId,
//                    adEnable = true,
//                    isAppPurchased = appPurchased,
//                    nativeType = NativeType.WITHOUT_MEDIA_BOTTOM,
//                    isInternetConnected = activity.isInternetAvailable(),
//                    nativeStyle = nativeStyle,
//                    nativeBackgroundColor = nativeBackgroundColor,
//                    nativeButtonColor = nativeButtonColor,
//                    callBack = object : NativeCallBack {
//                        override fun onAdFailedToLoad(adError: AdError) {
//                            adContainer.visibility = View.GONE
//                            textView.visibility = View.GONE
//                        }
//
//                        override fun onAdLoaded() {
//                            adContainer.visibility = View.VISIBLE
//                            textView.visibility = View.GONE
//                        }
//
//                        override fun onAdImpression() {
//                            Log.d(TAG, "onAdImpression: ")
//                        }
//
//                        override fun onPreloaded() {
//                            Log.d(TAG, "onPreloaded: ")
//                        }
//
//                        override fun onAdClicked() {
//                            Log.d(TAG, "onAdClicked: ")
//                        }
//
//                        override fun onAdClosed() {
//                            Log.d(TAG, "onAdClosed: ")
//                        }
//
//                        override fun onAdOpened() {
//                            Log.d(TAG, "onAdOpened: ")
//                        }
//
//                        override fun onAdSwipeGestureClicked() {
//                            Log.d(TAG, "onAdSwipeGestureClicked: ")
//                        }
//                    })
//            }
//
//            5 -> {
//                if (nativeSpacing) {
//                    adContainer.applyHorizontalMargin(1)
//                }
//                AdmobNativeAds.loadNativeAds(
//                    activity = activity,
//                    textView = textView,
//                    adsPlaceHolder = adContainer,
//                    adUnit = nativeId,
//                    adEnable = true,
//                    isAppPurchased = appPurchased,
//                    nativeType = NativeType.WITH_MEDIA_TOP,
//                    isInternetConnected = activity.isInternetAvailable(),
//                    nativeStyle = nativeStyle,
//                    nativeBackgroundColor = nativeBackgroundColor,
//                    nativeButtonColor = nativeButtonColor,
//                    callBack = object : NativeCallBack {
//                        override fun onAdFailedToLoad(adError: AdError) {
//                            adContainer.visibility = View.GONE
//                            textView.visibility = View.GONE
//                        }
//
//                        override fun onAdLoaded() {
//                            adContainer.visibility = View.VISIBLE
//                            textView.visibility = View.GONE
//                        }
//
//                        override fun onAdImpression() {
//                            Log.d(TAG, "onAdImpression: ")
//                        }
//
//                        override fun onPreloaded() {
//                            Log.d(TAG, "onPreloaded: ")
//                        }
//
//                        override fun onAdClicked() {
//                            Log.d(TAG, "onAdClicked: ")
//                        }
//
//                        override fun onAdClosed() {
//                            Log.d(TAG, "onAdClosed: ")
//                        }
//
//                        override fun onAdOpened() {
//                            Log.d(TAG, "onAdOpened: ")
//                        }
//
//                        override fun onAdSwipeGestureClicked() {
//                            Log.d(TAG, "onAdSwipeGestureClicked: ")
//                        }
//                    })
//            }
//
//            6 -> {
//                if (nativeSpacing) {
//                    adContainer.applyHorizontalMargin(1)
//                }
//                AdmobNativeAds.loadNativeAds(
//                    activity = activity,
//                    textView = textView,
//                    adsPlaceHolder = adContainer,
//                    adUnit = nativeId,
//                    adEnable = true,
//                    isAppPurchased = appPurchased,
//                    nativeType = NativeType.WITH_MEDIA_BOTTOM,
//                    isInternetConnected = activity.isInternetAvailable(),
//                    nativeStyle = nativeStyle,
//                    nativeBackgroundColor = nativeBackgroundColor,
//                    nativeButtonColor = nativeButtonColor,
//                    callBack = object : NativeCallBack {
//                        override fun onAdFailedToLoad(adError: AdError) {
//                            adContainer.visibility = View.GONE
//                            textView.visibility = View.GONE
//                        }
//
//                        override fun onAdLoaded() {
//                            adContainer.visibility = View.VISIBLE
//                            textView.visibility = View.GONE
//                        }
//
//                        override fun onAdImpression() {
//                            Log.d(TAG, "onAdImpression: ")
//                        }
//
//                        override fun onPreloaded() {
//                            Log.d(TAG, "onPreloaded: ")
//                        }
//
//                        override fun onAdClicked() {
//                            Log.d(TAG, "onAdClicked: ")
//                        }
//
//                        override fun onAdClosed() {
//                            Log.d(TAG, "onAdClosed: ")
//                        }
//
//                        override fun onAdOpened() {
//                            Log.d(TAG, "onAdOpened: ")
//                        }
//
//                        override fun onAdSwipeGestureClicked() {
//                            Log.d(TAG, "onAdSwipeGestureClicked: ")
//                        }
//                    })
//            }
//
//            else -> adContainer.visibility = View.GONE
//        }
//    }

fun FrameLayout.applyMinHeight(type: Int) {
    val res = this.resources
    val minHeightValue = when (type) {
        1 -> res.getDimensionPixelSize(com.intuit.sdp.R.dimen._50sdp)
        2 -> res.getDimensionPixelSize(com.intuit.sdp.R.dimen._80sdp)
        3 -> res.getDimensionPixelSize(com.intuit.sdp.R.dimen._100sdp)
        4 -> res.getDimensionPixelSize(com.intuit.sdp.R.dimen._100sdp)
        5 -> res.getDimensionPixelSize(com.intuit.sdp.R.dimen._180sdp)
        6 -> res.getDimensionPixelSize(com.intuit.sdp.R.dimen._180sdp)
        else -> res.getDimensionPixelSize(com.intuit.sdp.R.dimen._1sdp)
    }

    this.minimumHeight = minHeightValue
}

fun FrameLayout.applyHorizontalMargin(type: Int) {
    val res = this.resources
    val marginValue = when (type) {
        1 -> res.getDimensionPixelSize(com.intuit.sdp.R.dimen._15sdp)
        2 -> res.getDimensionPixelSize(com.intuit.sdp.R.dimen._12sdp)
        3 -> res.getDimensionPixelSize(com.intuit.sdp.R.dimen._16sdp)
        4 -> res.getDimensionPixelSize(com.intuit.sdp.R.dimen._20sdp)
        5 -> res.getDimensionPixelSize(com.intuit.sdp.R.dimen._24sdp)
        else -> res.getDimensionPixelSize(com.intuit.sdp.R.dimen._4sdp)
    }

    val params = this.layoutParams as? ViewGroup.MarginLayoutParams
    params?.let {
        it.leftMargin = marginValue
        it.rightMargin = marginValue
        this.layoutParams = it
    }
}

fun ConstraintLayout.applyMinHeight(type: Int) {
    val res = this.resources
    val minHeightValue = when (type) {
        1 -> res.getDimensionPixelSize(com.intuit.sdp.R.dimen._50sdp)
        2 -> res.getDimensionPixelSize(com.intuit.sdp.R.dimen._80sdp)
        3 -> res.getDimensionPixelSize(com.intuit.sdp.R.dimen._100sdp)
        4 -> res.getDimensionPixelSize(com.intuit.sdp.R.dimen._120sdp)
        5 -> res.getDimensionPixelSize(com.intuit.sdp.R.dimen._180sdp)
        6 -> res.getDimensionPixelSize(com.intuit.sdp.R.dimen._180sdp)
        else -> res.getDimensionPixelSize(com.intuit.sdp.R.dimen._1sdp)
    }

    this.minimumHeight = minHeightValue
}

fun formatSize(bytes: Long): String {
    val kb = 1024L
    val mb = kb * 1024
    val gb = mb * 1024

    return when {
        bytes >= gb -> String.format(Locale.getDefault(), "%.2f GB", bytes.toDouble() / gb)
        bytes >= mb -> String.format(Locale.getDefault(), "%.2f MB", bytes.toDouble() / mb)
        bytes >= kb -> String.format(Locale.getDefault(), "%.2f KB", bytes.toDouble() / kb)
        else -> "$bytes Bytes"
    }
}

fun getStorageInfo(): StorageInfo {
    val statFs = StatFs(Environment.getExternalStorageDirectory().path)

    val total = statFs.totalBytes
    val free = statFs.availableBytes
    val used = total - free
    val usedPercentage = (used.toFloat() / total.toFloat()) * 100f

    return StorageInfo(
        totalBytes = total, usedBytes = used, freeBytes = free, percentage = usedPercentage
    )
}