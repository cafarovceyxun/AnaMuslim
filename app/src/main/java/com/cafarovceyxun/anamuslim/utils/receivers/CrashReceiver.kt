package com.cafarovceyxun.anamuslim.utils.receivers

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.cafarovceyxun.anamuslim.R
import com.cafarovceyxun.anamuslim.api.ApiConfig
import com.cafarovceyxun.anamuslim.utils.extensions.copyToClipboard
import com.cafarovceyxun.anamuslim.utils.sharedPrefs.SPLog

class CrashReceiver : BroadcastReceiver() {
    companion object {
        const val CRASH_ACTION_COPY_LOG = "quranapp.action.crash.COPY_LOG"
        const val CRASH_ACTION_CREATE_ISSUE = "quranapp.action.crash.CREATE_ISSUE"
        const val NOTIFICATION_ID_CRASH = 1012
    }

    override fun onReceive(context: Context, intent: Intent?) {
        ContextCompat.getSystemService(context, NotificationManager::class.java)?.cancel(NOTIFICATION_ID_CRASH)

        if (intent?.action == CRASH_ACTION_COPY_LOG || intent?.action == CRASH_ACTION_CREATE_ISSUE) {
            // The component that reports crashes must not become one: no log text → nothing to copy.
            val log = intent.getStringExtra(Intent.EXTRA_TEXT) ?: return
            context.copyToClipboard(log)
            SPLog.removeLastCrashLogFilename(context)
        }

        when (intent?.action) {
            CRASH_ACTION_COPY_LOG -> {
                Toast.makeText(context, R.string.copiedToClipboard, Toast.LENGTH_LONG).show()
            }

            CRASH_ACTION_CREATE_ISSUE -> {
                Toast.makeText(context, R.string.pasteCrashLogGithubIssue, Toast.LENGTH_LONG).show()

                val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(ApiConfig.GITHUB_ISSUES_BUG_REPORT_URL))
                browserIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                context.startActivity(browserIntent)
            }
        }
    }
}
