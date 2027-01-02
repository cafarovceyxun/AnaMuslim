package com.cafarovceyxun.anamuslim.activities

import androidx.navigationevent.findViewTreeNavigationEventDispatcherOwner
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

/**
 * `NavHost` dispatcher-i pəncərənin kök görünüşündən götürür; AppCompat onu oraya yazmırsa ayarlar
 * ekranı açılan kimi çökür (bax docs/DEVELOPMENT.md).
 */
@RunWith(AndroidJUnit4::class)
class NavigationDispatcherTest {
    @Test
    fun settingsWindowProvidesNavigationEventDispatcher() {
        ActivityScenario.launch(ActivitySettings::class.java).use { scenario ->
            scenario.onActivity { activity ->
                assertNotNull(activity.window.decorView.findViewTreeNavigationEventDispatcherOwner())
            }
        }
    }
}
