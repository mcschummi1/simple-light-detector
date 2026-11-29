package com.mcschummi.daylightlogger

import android.app.Application
import android.content.Context
import android.os.Build
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter

/**
 * Crash catcher.
 *
 * When the app crashes (for example on a device the developer cannot debug,
 * like the Galaxy S24), the default behaviour is: app closes, nothing is
 * saved, and nobody knows why. This Application class installs a handler that
 * FIRST writes the full error report to app storage (crash_report.txt) and
 * THEN lets the normal system crash handling continue.
 *
 * On the next launch MainActivity sees the file and offers to share the
 * report, so the user can just send the error text instead of hooking up
 * adb logcat.
 */
class DaylightApp : Application() {

    companion object {
        /** Where the last crash report lives (app-internal storage). */
        fun crashFile(context: Context): File =
            File(context.filesDir, "crash_report.txt")
    }

    override fun onCreate() {
        super.onCreate()
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                val sw = StringWriter()
                throwable.printStackTrace(PrintWriter(sw))
                val report = buildString {
                    appendLine("Daylight Logger crash report")
                    appendLine("time: ${DeviceProfile.timestamp_ISO8601(System.currentTimeMillis())}")
                    appendLine("device: ${Build.MANUFACTURER} ${Build.MODEL} (${Build.DEVICE})")
                    appendLine("android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
                    appendLine("app version: ${BuildConfig.VERSION_NAME} (versionCode ${BuildConfig.VERSION_CODE})")
                    appendLine("thread: ${thread.name}")
                    appendLine()
                    appendLine(sw.toString())
                }
                crashFile(this).writeText(report)
            } catch (_: Exception) {
                // Never let the reporter itself crash - just crash normally.
            }
            defaultHandler?.uncaughtException(thread, throwable)
        }
    }
}
