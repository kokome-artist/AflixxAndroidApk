package com.example

import android.content.Context
import android.content.pm.ActivityInfo
import android.content.res.Configuration

/**
 * Checks if the current device is a mobile phone (handset)
 * where the screen width is less than 600dp.
 */
fun isMobileDevice(context: Context): Boolean {
    val configuration = context.resources.configuration
    val sw = configuration.smallestScreenWidthDp
    return if (sw > 0) {
        sw < 600
    } else {
        val screenLayoutSize = configuration.screenLayout and Configuration.SCREENLAYOUT_SIZE_MASK
        screenLayoutSize < Configuration.SCREENLAYOUT_SIZE_LARGE
    }
}
