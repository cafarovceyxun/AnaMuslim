package com.cafarovceyxun.anamuslim.views.prayer

import android.graphics.Bitmap
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.cafarovceyxun.anamuslim.compose.components.prayer.SkyWidgetLabel
import com.cafarovceyxun.anamuslim.compose.components.prayer.SkyWidgetState
import com.cafarovceyxun.anamuslim.compose.components.prayer.skyTextScale
import com.cafarovceyxun.anamuslim.utils.prayer.Prayer
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * Vidcetin şəklini cihazın həqiqi şrifti ilə çəkir və `files/sky-widget/`-ə yazır:
 * `adb exec-out run-as com.cafarovceyxun.anamuslim.test cat files/sky-widget/<ad>.png > a.png`.
 *
 * Heç bir ölçüdə və yazı əmsalında çökməməlidir; düzülüşə isə gözlə baxılır.
 */
@RunWith(AndroidJUnit4::class)
class SkyWidgetRenderTest {

    private val minute = 60_000L
    private val midnight = 1_798_574_400_000L

    private fun at(hour: Int, min: Int) = midnight + (hour * 60 + min) * minute

    private fun state(now: Long, summer: Boolean, next: Prayer): SkyWidgetState {
        val names = listOf("Fəcr", "Günəş", "Zöhr", "Əsr", "Məğrib", "İşa")
        val winterTimes = listOf(6 to 55, 8 to 4, 12 to 43, 15 to 12, 17 to 21, 18 to 30)
        val summerTimes = listOf(4 to 1, 5 to 14, 12 to 42, 16 to 36, 20 to 9, 21 to 23)
        val clocks = if (summer) summerTimes else winterTimes
        val marks = if (summer) {
            listOf(Triple("Duha", 5, 29), Triple("Gecə yarısı", 24, 5), Triple("Son üçdə bir", 25, 24))
        } else {
            listOf(Triple("Duha", 8, 19), Triple("Gecə yarısı", 24, 8), Triple("Son üçdə bir", 26, 24))
        }

        fun clock(hour: Int, min: Int) = "%02d:%02d".format(java.util.Locale.ROOT, hour % 24, min)

        val (nextHour, nextMinute) = clocks[next.ordinal]
        return SkyWidgetState(
            now = now,
            times = Prayer.entries.map {
                val (hour, min) = clocks[it.ordinal]
                SkyWidgetLabel(names[it.ordinal], clock(hour, min), at(hour, min), it, it == next)
            },
            marks = marks.map { (name, hour, min) -> SkyWidgetLabel(name, clock(hour, min), at(hour, min), null) },
            upcoming = (0..2).map {
                val prayer = Prayer.entries[(next.ordinal + it) % Prayer.entries.size]
                val (hour, min) = clocks[prayer.ordinal]
                SkyWidgetLabel(names[prayer.ordinal], clock(hour, min), at(hour, min), prayer)
            },
            nextName = names[next.ordinal],
            nextClock = clock(nextHour, nextMinute),
            nextAtMillis = at(nextHour, nextMinute),
            place = "Bakı",
            east = "Məşriq",
            west = "Məğrib",
        )
    }

    @Test
    fun rendersAtEverySize() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val folder = File(context.filesDir, "sky-widget").apply { mkdirs() }
        val states = mapOf(
            "qis-gunduz" to state(at(14, 0), summer = false, next = Prayer.ASR),
            "yay-gece" to state(at(23, 0), summer = true, next = Prayer.FAJR),
        )
        val sizes = listOf(200 to 100, 227 to 106, 227 to 232, 312 to 200, 312 to 300, 400 to 360, 475 to 218)

        for ((name, state) in states) for ((width, height) in sizes) for (scale in listOf(1f, 1.5f)) {
            val size = DpSize(width.dp, height.dp)
            val bitmap = renderSky(context, state, size, skyTextScale(size, scale), 1f, countdownOnRight = false)
            assertTrue(bitmap.width > 0 && bitmap.byteCount < 6_000_000)

            File(folder, "$name-${width}x$height-$scale.png").outputStream().use {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
        }
    }
}
