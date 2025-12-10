package com.apcacademy

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class for APC Academy.
 * Annotated with @HiltAndroidApp to enable Hilt dependency injection.
 */
@HiltAndroidApp
class APCApp : Application()
