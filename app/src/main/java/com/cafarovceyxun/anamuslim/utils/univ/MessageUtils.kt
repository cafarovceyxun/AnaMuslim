package com.cafarovceyxun.anamuslim.utils.univ

import android.content.Context
import android.os.Build
import android.widget.Toast
import com.cafarovceyxun.anamuslim.R
import java.lang.ref.WeakReference

/**
 * Toast helpers only. The dialog helpers that used to live here (`popMessage`,
 * `showConfirmationDialog`, `popNoInternetMessage`) were replaced by the shared Compose dialogs
 * ([com.cafarovceyxun.anamuslim.compose.components.dialogs.MessageDialog] and
 * `TranslationConfirmDialog`) and had no callers left.
 */
object MessageUtils {
    private var toast: WeakReference<Toast>? = null
    fun showRemovableToast(context: Context, msgRes: Int, duration: Int) {
        showRemovableToast(context, context.getString(msgRes), duration)
    }

    fun showRemovableToast(context: Context?, msg: CharSequence?, duration: Int) {
        try {
            toast?.get()?.cancel()
        } catch (ignored: Exception) {
        }
        // Hold the new toast in a local: wrapped straight into a WeakReference, nothing kept it
        // reachable, so a GC before `get()` turned `toast!!.get()!!` into a crash.
        val newToast = Toast.makeText(context, msg, duration)
        toast = WeakReference(newToast)
        newToast.show()
    }

    fun popNoInternetToast(ctx: Context) {
        showRemovableToast(ctx, R.string.strMsgNoInternetLong, Toast.LENGTH_LONG)
    }

    fun showClipboardMessage(context: Context, text: String) {
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
            showRemovableToast(context = context, msg = text, duration = Toast.LENGTH_SHORT)
        }
    }
}
