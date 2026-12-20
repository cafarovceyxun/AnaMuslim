package com.cafarovceyxun.anamuslim.utils.app

import android.app.Activity
import android.app.Application
import android.content.Intent
import android.os.Bundle
import com.cafarovceyxun.anamuslim.activities.ActivityApkRetired

/**
 * Closes the app in the last APK handed out outside Play: whichever of our activities is opened —
 * the launcher icon, a deep link, a widget, a notification — [ActivityApkRetired] replaces it.
 *
 * It has to be an APK of its own because the ones already installed cannot open Play: on the
 * `android_apk` channel their update button downloads the next APK and nothing else.
 *
 * Hooked to the activity lifecycle rather than to `MainActivity`, which is only one of several
 * exported entry points. Registered in `QuranApp` only when `BuildConfig.APK_RETIRED` is set.
 */
object RetiredApk : Application.ActivityLifecycleCallbacks {

    private const val OWN_CLASSES = "com.cafarovceyxun.anamuslim."

    fun install(app: Application) = app.registerActivityLifecycleCallbacks(this)

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
        // Library activities (Glance's trampoline, for one) are left alone: they show nothing.
        if (activity is ActivityApkRetired || !activity.javaClass.name.startsWith(OWN_CLASSES)) return

        activity.startActivity(
            Intent(activity, ActivityApkRetired::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
        activity.finish()
    }

    override fun onActivityStarted(activity: Activity) = Unit
    override fun onActivityResumed(activity: Activity) = Unit
    override fun onActivityPaused(activity: Activity) = Unit
    override fun onActivityStopped(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
    override fun onActivityDestroyed(activity: Activity) = Unit
}
