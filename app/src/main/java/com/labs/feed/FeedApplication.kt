package com.labs.feed

import android.app.Application
import com.pluto.Pluto
import com.pluto.plugins.exceptions.ANRException
import com.pluto.plugins.exceptions.PlutoExceptions
import com.pluto.plugins.exceptions.PlutoExceptionsPlugin
import com.pluto.plugins.layoutinspector.PlutoLayoutInspectorPlugin
import com.pluto.plugins.network.PlutoNetworkPlugin
import com.pluto.plugins.preferences.PlutoSharePreferencesPlugin
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

@HiltAndroidApp
class FeedApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        if (BuildConfig.DEBUG) {
            Pluto.Installer(this)
                .addPlugin(PlutoExceptionsPlugin())
                .addPlugin(PlutoNetworkPlugin())
                .addPlugin(PlutoSharePreferencesPlugin())
                .addPlugin(PlutoLayoutInspectorPlugin())
                .install()

            Pluto.showNotch(true)
            PlutoExceptions.mainThreadResponseThreshold = 55000
            PlutoExceptions.setExceptionHandler { thread: Thread, throwable: Throwable? ->
                Timber.tag("Feed Post")
                    .e(throwable, "uncaught exception handled on thread: " + thread.name)
            }
            PlutoExceptions.setANRHandler { thread: Thread, throwable: ANRException? ->
                Timber.tag("Feed Post")
                    .e(throwable, "unhandled ANR handled on thread: " + thread.name)
            }
        }
    }
}
