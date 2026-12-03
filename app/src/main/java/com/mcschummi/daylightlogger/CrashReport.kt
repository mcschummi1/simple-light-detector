package com.mcschummi.daylightlogger

import android.content.Context
import android.os.Build
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter

/**
 * Crash report storage.
 *
 * Every uncaught exception (and every startup error we catch ourselves) is
 * written to app-internal storage as crash_report.txt. On the next launch
 * MainActivity switches to a RECOVERY SCREEN built in pure code (no layout
 * inflation, no camera, no resources beyond strings) that shows the report
 * and offers a Share button - so a crash on a device the developer cannot
 * reach (e.g. Galaxy S24) can still be diagnosed from the user's side.
 */
object CrashReport {

    private fun file(context: Context): File =
        File(context.filesDir, "crash_report.txt")

    /** Build the human-readable report text and store it. Never throws. */
    fun save(context: Context, throwable: Throwable) {
        try {
            val sw = StringWriter()
            throwable.printStackTrace(PrintWriter(sw))
            val report = buildString {
                appendLine("Daylight Logger crash report")
                appendLine("time: ${DeviceProfile.timestamp_ISO8601(System.currentTimeMillis())}")
                appendLine("device: ${Build.MANUFACTURER} ${Build.MODEL} (${Build.DEVICE})")
                appendLine("android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
                appendLine("app version: ${BuildConfig.VERSION_NAME} (versionCode ${BuildConfig.VERSION_CODE})")
                appendLine("thread: ${Thread.currentThread().name}")
                appendLine()
                appendLine(sw.toString())
            }
            file(context).writeText(report)
        } catch (_: Exception) {
            // The reporter must never be the reason for a crash.
        }
    }

    /** The saved report, or null if there is none (or it is unreadable). */
    fun load(context: Context): String? = try {
        val f = file(context)
        if (f.exists()) f.readText().takeIf { it.isNotBlank() } else null
    } catch (_: Exception) { null }

    fun clear(context: Context) {
        try { file(context).delete() } catch (_: Exception) {}
    }
}
