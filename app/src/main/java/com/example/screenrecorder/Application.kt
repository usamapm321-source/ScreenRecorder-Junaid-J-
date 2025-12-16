package com.example.screenrecorder

import android.app.Activity
import android.app.Application
import android.os.Build
import android.os.Bundle
import android.view.WindowInsets
import android.view.WindowInsetsController
import androidx.annotation.RequiresApi

class Application : Application() {

    override fun onCreate() {
        super.onCreate()

//        FirebaseApp.initializeApp(this)

//        RemoteConfigForGpsNavigation().fetchAllRemoteConfigs()

        hideAddInsets(this@Application)

    }

    private fun hideAddInsets(application: Application) {
        if (Build.VERSION.SDK_INT < 36) {
            return
        }
        application.registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}

            @RequiresApi(Build.VERSION_CODES.R)
            override fun onActivityStarted(activity: Activity) {
                applyAndroid15Properties(activity)
            }

            @RequiresApi(Build.VERSION_CODES.R)
            override fun onActivityResumed(activity: Activity) {
                applyAndroid15Properties(activity)

            }

            override fun onActivityPaused(activity: Activity) {}
            override fun onActivityStopped(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
        })
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private fun applyAndroid15Properties(activity: Activity) {
        if (activity.javaClass.name != "com.google.android.gms.ads.AdActivity") {
            return
        }
        val controller = activity.window.insetsController
        controller?.hide(WindowInsets.Type.systemBars())
        controller?.systemBarsBehavior = WindowInsetsController.BEHAVIOR_DEFAULT
    }
}