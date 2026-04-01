package com.nemo.videoplayer

import android.app.Application
import com.google.android.gms.ads.MobileAds
import dagger.hilt.android.HiltAndroidApp

/**
 * Nemo Video Player Application class.
 * Entry point for Hilt dependency injection and global initialization.
 */
@HiltAndroidApp
class NemoApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // Initialize AdMob SDK
        MobileAds.initialize(this) {}
    }
}
