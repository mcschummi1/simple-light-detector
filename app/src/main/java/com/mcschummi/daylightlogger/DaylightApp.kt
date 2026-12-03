package com.mcschummi.daylightlogger

import android.app.Application
import android.content.Context

/**
 * Crash catcher, installed as early as Android allows (attachBaseContext
 * happens BEFORE Application.onCreate and before any Activity code, so even
 * a crash in the first milliseconds gets captured).
 *
 * When the app crashes, the full error report is saved to app storage and the
 * normal system crash handling continues. On the next launch the app shows a
 * RECOVERY SCREEN with the report and a Share button (MainActivity), so the
 * user can send the error text instead of hooking up adb logcat.
 */
class DaylightApp : Application() {

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                CrashReport.save(this, throwable)
            } catch (_: Exception) {
                // Never let the reporter itself crash - just crash normally.
            }
            defaultHandler?.uncaughtException(thread, throwable)
        }
    }
}
