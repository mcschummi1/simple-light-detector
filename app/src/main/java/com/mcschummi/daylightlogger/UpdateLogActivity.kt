package com.mcschummi.daylightlogger

import android.content.Intent
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/**
 * UPDATE LOG - shows every released version with its notes and a button that
 * opens the GitHub release page, so you can always re-download an OLDER APK
 * and go back to a previous version (a downgrade needs the old app to be
 * uninstalled first; updates install over without uninstalling).
 */
class UpdateLogActivity : AppCompatActivity() {

    private data class Entry(val version: String, val date: String, val notes: String)

    private val entries = listOf(
        Entry(
            "v0.3.2", "2026-11",
            "- RECOVERY MODE: after a crash, the next launch shows the full " +
                "error report with a Share button BEFORE anything else - even " +
                "if the normal screen is what crashed\n" +
                "- Crash handler now installed at the earliest possible moment\n" +
                "- onCreate/onResume fully guarded: startup errors are shown " +
                "on screen instead of the app silently disappearing"
        ),
        Entry(
            "v0.3.1", "2026-11",
            "- FIX: replaced java.time with SimpleDateFormat - the old code " +
                "crashed with NoClassDefFoundError on Android 7/8 (API 24/25)\n" +
                "- FIX (S24): crash catcher - if the app crashes, the full error " +
                "report is saved and offered for sharing at the next launch, so " +
                "problems on devices we cannot debug can be diagnosed\n" +
                "- Hardened camera startup for modern HALs: session capability " +
                "check before every session build, automatic reader-only " +
                "fallback if the preview combination is refused, per-frame " +
                "error guards - a camera quirk can no longer kill the app"
        ),
        Entry(
            "v0.3.0", "2026-11",
            "- Open-Meteo weather context: cloud cover, UV index, temperature " +
                "(Timisoara), with exponential-backoff retries and instant " +
                "retry when Wi-Fi returns; CSV fallback 'Pending' while offline\n" +
                "- Exact CSV schema with calibration_k and capture_status " +
                "(Normal / Auto-Mode / Forced-Save)\n" +
                "- In-app update log + older-version downloads (this screen)"
        ),
        Entry(
            "v0.2.0", "2026-11",
            "- Predictive 10 s state machine aligned to exact clock marks\n" +
                "- Hybrid auto-manual exposure with per-frame driver " +
                "verification and Auto-Mode fallback\n" +
                "- Luma histogram dialer (blown highlight / crushed shadow " +
                "correction, pre-calculated headstart settings)\n" +
                "- 20 s overtime safety net with Forced-Save flag"
        ),
        Entry(
            "v0.1.0", "2026-11",
            "- First release: EV100/lux/PPFD/DLI camera logger for the " +
                "Galaxy J3 (2017)\n" +
                "- Live camera display, view check (wall detection), center " +
                "AE metering, foreground service, 24 h logging, CSV export"
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_update_log)

        val container = findViewById<LinearLayout>(R.id.updateLogContainer)
        entries.forEach { entry -> container.addView(cardFor(entry)) }
    }

    private fun cardFor(entry: Entry): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }
        box.addView(TextView(this).apply {
            text = "${entry.version}   (${entry.date})"
            textSize = 17f
            setTypeface(typeface, Typeface.BOLD)
        })
        box.addView(TextView(this).apply {
            text = entry.notes
            textSize = 13f
            setTextColor(0xFF616161.toInt())
            setPadding(0, dp(4), 0, dp(8))
        })
        box.addView(Button(this@UpdateLogActivity).apply {
            text = getString(R.string.update_log_open_release, entry.version)
            setOnClickListener {
                startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse(
                            "https://github.com/mcschummi1/simple-light-detector/releases/tag/${entry.version}"
                        )
                    )
                )
            }
        })
        return box
    }

    private fun dp(n: Int): Int = (n * resources.displayMetrics.density).toInt()
}
