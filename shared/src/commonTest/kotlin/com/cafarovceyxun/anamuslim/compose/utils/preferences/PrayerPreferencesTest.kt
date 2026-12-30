package com.cafarovceyxun.anamuslim.compose.utils.preferences

import com.cafarovceyxun.anamuslim.utils.prayer.AdhanSound
import com.cafarovceyxun.anamuslim.utils.prayer.AdhkarSlot
import com.cafarovceyxun.anamuslim.utils.prayer.DayMark
import com.cafarovceyxun.anamuslim.utils.prayer.FajrAlert
import com.cafarovceyxun.anamuslim.utils.prayer.GeoPoint
import com.cafarovceyxun.anamuslim.utils.prayer.Prayer
import com.cafarovceyxun.anamuslim.utils.prayer.PrayerParams
import com.cafarovceyxun.anamuslim.utils.prayer.PrayerSettings
import com.cafarovceyxun.anamuslim.utils.prayer.SavedPlace
import kotlinx.coroutines.test.runTest
import kotlin.math.abs
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * ⚠️ [TestDataStore] proses üzrə **tək** store-dur (öz KDoc-unda yazılıb), ona görə hər test
 * asılı olduğu dəyəri özü yazır — təmiz store fərz edilmir.
 */
class PrayerPreferencesTest {

    @BeforeTest
    fun setUp() = TestDataStore.ensureInitialized()

    // region — serializasiya (saf, store lazım deyil)

    @Test
    fun blankNotifyMeansTheFiveDailyPrayers() {
        val parsed = PrayerPreferences.parseNotify("")

        assertEquals(PrayerPreferences.DEFAULT_NOTIFY, parsed)
        assertTrue(Prayer.SUNRISE !in parsed, "Günəş default olaraq xatırladılmır")
    }

    @Test
    fun notifyRoundTripsThroughTheSingleLine() {
        val chosen = setOf(Prayer.FAJR, Prayer.MAGHRIB, Prayer.SUNRISE)
        val raw = PrayerPreferences.serializeNotify(chosen)

        assertEquals(chosen, PrayerPreferences.parseNotify(raw))
    }

    @Test
    fun anUnlistedPrayerFallsBackToItsDefault() {
        // `home.layout` naxışı: yalnız Fəcr söndürülüb, qalanları sadalanmayıb → default qalır.
        val parsed = PrayerPreferences.parseNotify("!fajr")

        assertTrue(Prayer.FAJR !in parsed)
        assertTrue(Prayer.DHUHR in parsed, "sadalanmayan vaxt defaultunu saxlayır")
        assertTrue(Prayer.SUNRISE !in parsed, "Günəşin defaultu sönülüdür")
    }

    @Test
    fun notifyIgnoresGarbageTokens() {
        val parsed = PrayerPreferences.parseNotify("fajr,,belə-namaz-yoxdur, !isha ,")

        assertTrue(Prayer.FAJR in parsed)
        assertTrue(Prayer.ISHA !in parsed)
        assertTrue(Prayer.DHUHR in parsed)
    }

    @Test
    fun offsetsRoundTripAndDropZeroes() {
        val offsets = mapOf(Prayer.FAJR to -5, Prayer.ISHA to 12)
        val raw = PrayerPreferences.serializeOffsets(offsets)

        assertEquals("-5,0,0,0,0,12", raw)
        assertEquals(offsets, PrayerPreferences.parseOffsets(raw))
        assertEquals(emptyMap(), PrayerPreferences.parseOffsets(""))
    }

    @Test
    fun offsetsAreClampedToTheAllowedRange() {
        val raw = PrayerPreferences.serializeOffsets(mapOf(Prayer.FAJR to 900))
        val parsed = PrayerPreferences.parseOffsets(raw)

        assertEquals(PrayerParams.OFFSET_RANGE.last, parsed[Prayer.FAJR])
    }

    @Test
    fun offsetsSurviveATruncatedLine() {
        // Köhnə versiyadan qalan qısa sətir (məsələn Günəş əlavə olunmazdan əvvəl) partlamamalıdır.
        val parsed = PrayerPreferences.parseOffsets("3,4")

        assertEquals(3, parsed[Prayer.FAJR])
        assertEquals(4, parsed[Prayer.SUNRISE])
        assertNull(parsed[Prayer.ISHA])
    }

    @Test
    fun remindersRoundTripAndDropZeroes() {
        val reminders = mapOf(Prayer.FAJR to 20, Prayer.DHUHR to 5)
        val raw = PrayerPreferences.serializeReminders(reminders)

        assertEquals("20,0,5,0,0,0", raw)
        assertEquals(reminders, PrayerPreferences.parseReminders(raw))
        assertEquals(emptyMap(), PrayerPreferences.parseReminders(""))
    }

    @Test
    fun remindersAreClampedAndNeverNegative() {
        val parsed = PrayerPreferences.parseReminders("-10,0,900,0,0,0")

        // Mənfi xəbərdarlıq mənasızdır (vaxtdan SONRA çalardı) — sıfır kimi atılır.
        assertNull(parsed[Prayer.FAJR])
        assertEquals(PrayerSettings.REMINDER_RANGE.last, parsed[Prayer.DHUHR])
    }

    @Test
    fun savedPlacesRoundTripThroughTheSingleLine() {
        val places = listOf(
            SavedPlace("Gasteiz / Vitoria", GeoPoint(42.85, -2.673, 525.0)),
            SavedPlace("Halle (Saale)", GeoPoint(51.482, 11.979, 87.0)),
        )

        val parsed = PrayerPreferences.parsePlaces(PrayerPreferences.serializePlaces(places))

        assertEquals(places.map { it.name }, parsed.map { it.name })
        // Ayırıcılar idarəedici simvollardır (U+001F/U+001E), ona görə vergül, tire, `/` və
        // mötərizəli adlar sətri pozmur — bu, real şəhər adlarıdır.
        assertTrue(abs(parsed[0].point.longitude + 2.673) < 1e-9)
        assertEquals(87.0, parsed[1].point.elevationMeters)
    }

    @Test
    fun savedPlacesDropDuplicateSpotsAndRespectTheLimit() {
        // Eyni şəhərdə alınmış iki GPS mövqeyi (≈100 m fərq) siyahını doldurmamalıdır.
        val nearby = listOf(
            SavedPlace("Bakı", GeoPoint(40.3781, 49.8921)),
            SavedPlace("Bakı (yenidən)", GeoPoint(40.3779, 49.8923)),
        )
        assertEquals(1, PrayerPreferences.parsePlaces(PrayerPreferences.serializePlaces(nearby)).size)

        val many = (0 until PrayerPreferences.SAVED_PLACES_LIMIT + 4).map {
            SavedPlace("Şəhər $it", GeoPoint(40.0 + it, 49.0))
        }
        assertEquals(
            PrayerPreferences.SAVED_PLACES_LIMIT,
            PrayerPreferences.parsePlaces(PrayerPreferences.serializePlaces(many)).size,
        )
    }

    @Test
    fun savedPlacesSkipMalformedRecords() {
        val raw = listOf(
            "Yaxşı\u001F40.0\u001F49.0\u001F12.0",
            "SütunAz\u001F40.0",
            "PozuqEnlik\u001Ffilan\u001F49.0\u001F0",
            "\u001F40.0\u001F49.0\u001F0",
        ).joinToString("\u001E")

        val parsed = PrayerPreferences.parsePlaces(raw)

        assertEquals(1, parsed.size)
        assertEquals("Yaxşı", parsed.single().name)
        assertTrue(PrayerPreferences.parsePlaces("").isEmpty())
    }

    // endregion

    // region — store

    @Test
    fun anglesAreClampedWhenWritten() = runTest {
        PrayerPreferences.setAngles(fajrAngle = 3.0, ishaAngle = 40.0)

        val params = PrayerPreferences.getParams()
        assertTrue(abs(params.fajrAngle - PrayerParams.ANGLE_RANGE.start) < 1e-9, "${params.fajrAngle}")
        assertTrue(
            abs(params.ishaAngle - PrayerParams.ANGLE_RANGE.endInclusive) < 1e-9,
            "${params.ishaAngle}",
        )
    }


    @Test
    fun soundsRoundTripAndDefaultsStayOutOfTheString() {
        val chosen = mapOf(Prayer.FAJR to AdhanSound.SILENT, Prayer.ISHA to AdhanSound.DEFAULT)
        val raw = PrayerPreferences.serializeSounds(chosen)

        // Defolt yazılmır — sətir qısa qalsın və defolt sonradan dəyişsə istifadəçi yenisini alsın.
        assertEquals("fajr=silent", raw)
        assertEquals(mapOf(Prayer.FAJR to AdhanSound.SILENT), PrayerPreferences.parseSounds(raw))
        assertEquals(AdhanSound.DEFAULT, PrayerSettings().soundOf(Prayer.DHUHR))
    }

    /**
     * «Sistem səsi» artıq defolt DEYİL ([AdhanSound.DEFAULT] = `CALL`), ona görə onu seçmək **real
     * seçimdir və yazılmalıdır**.
     *
     * Bu test qəsdən ayrıdır: serializer yalnız [AdhanSound.DEFAULT]-u atır, `SYSTEM_DEFAULT`-u yox.
     * İkisi qarışdırılsaydı istifadəçi «Sistem səsi» seçər, seçim yazılmaz, `soundOf` isə defolta —
     * yəni çağırışa — qayıdardı; nə kompilyator, nə də başqa test bunu tutmazdı.
     */
    @Test
    fun explicitSystemDefaultIsStoredBecauseItIsNoLongerTheDefault() {
        val raw = PrayerPreferences.serializeSounds(mapOf(Prayer.ISHA to AdhanSound.SYSTEM_DEFAULT))

        assertEquals("isha=default", raw)
        assertEquals(
            mapOf(Prayer.ISHA to AdhanSound.SYSTEM_DEFAULT),
            PrayerPreferences.parseSounds(raw),
        )
    }

    /** Defolt səsin öz faylı var — platforma qatı onu kanala/bundle-a bağlaya bilməlidir. */
    @Test
    fun defaultSoundShipsItsOwnFile() {
        assertTrue(AdhanSound.DEFAULT.isCustom, "${AdhanSound.DEFAULT}")
        assertEquals("prayer_call", AdhanSound.DEFAULT.androidRawName)
        assertEquals("prayer_call.caf", AdhanSound.DEFAULT.iosFileName)
    }

    @Test
    fun unknownSoundOrPrayerIsDroppedRatherThanBreakingTheRest() {
        val parsed = PrayerPreferences.parseSounds("fajr=silent,asr=gone,nonsense=silent")

        assertEquals(mapOf(Prayer.FAJR to AdhanSound.SILENT), parsed)
    }

    @Test
    fun lunarOffsetIsClampedToTwoDaysInBothDirections() = runTest {
        PrayerPreferences.setLunarOffset(-5)
        assertEquals(-2, PrayerPreferences.getLunarOffset())

        PrayerPreferences.setLunarOffset(9)
        assertEquals(2, PrayerPreferences.getLunarOffset())

        PrayerPreferences.setLunarOffset(1)
        assertEquals(1, PrayerPreferences.getSettings().lunarOffsetDays)

        // Növbəti testlər təmiz store gözləyir — bu, faylın başındakı qaydadır.
        PrayerPreferences.setLunarOffset(0)
    }

    @Test
    fun locationIsWrittenAndClearedAtomically() = runTest {
        PrayerPreferences.setLocation(
            point = GeoPoint(40.4093, 49.8671),
            placeName = "Bakı",
            mode = PrayerPreferences.MODE_MANUAL,
            atMillis = 1_788_220_800_000L,
        )

        val point = PrayerPreferences.getPoint()
        assertTrue(point != null && abs(point.latitude - 40.4093) < 1e-9)
        assertEquals(PrayerPreferences.MODE_MANUAL, PrayerPreferences.getLocationMode())
        assertEquals(1_788_220_800_000L, PrayerPreferences.getLocationUpdatedAt())

        PrayerPreferences.clearLocation()
        assertNull(PrayerPreferences.getPoint(), "bayraq düşəndə koordinat oxunmur")
    }

    @Test
    fun settingsReflectEveryStoredPiece() = runTest {
        PrayerPreferences.setEnabled(true)
        PrayerPreferences.setAngles(12.0, 15.0)
        PrayerPreferences.setNotify(setOf(Prayer.FAJR, Prayer.MAGHRIB))
        PrayerPreferences.setOffsets(mapOf(Prayer.MAGHRIB to 2))
        PrayerPreferences.setLocation(GeoPoint(41.0, 29.0), "İstanbul", PrayerPreferences.MODE_GPS, 1L)

        val settings = PrayerPreferences.getSettings()

        assertTrue(settings.enabled)
        assertTrue(settings.canSchedule)
        assertEquals("İstanbul", settings.placeName)
        assertEquals(setOf(Prayer.FAJR, Prayer.MAGHRIB), settings.notify)
        assertEquals(2, settings.params.offsetOf(Prayer.MAGHRIB))
        assertTrue(abs(settings.params.ishaAngle - 15.0) < 1e-9)
    }

    @Test
    fun settingsCannotScheduleWithoutALocation() = runTest {
        PrayerPreferences.setEnabled(true)
        PrayerPreferences.setNotify(setOf(Prayer.FAJR))
        PrayerPreferences.clearLocation()

        assertTrue(!PrayerPreferences.getSettings().canSchedule, "yer yoxdursa plan qurulmur")
    }

    @Test
    fun markDeliveredStoresTheKeyAndPrunesOldOnes() = runTest {
        val now = 1_788_220_800_000L // 2026-09-01

        PrayerPreferences.markDelivered("2026-07-01#FAJR", now)
        PrayerPreferences.markDelivered("2026-09-01#DHUHR", now)

        val delivered = PrayerPreferences.getDelivered()
        assertTrue("2026-09-01#DHUHR" in delivered)
        assertTrue("2026-07-01#FAJR" !in delivered, "köhnə açar təmizlənməlidir")
    }

    // endregion

    // region — səhər/axşam zikri

    @Test
    fun blankAdhkarMeansBothRemindersAreOn() {
        assertEquals(AdhkarSlot.entries.toSet(), PrayerPreferences.parseAdhkar(""))
        assertEquals(PrayerPreferences.DEFAULT_ADHKAR, PrayerPreferences.parseAdhkar(""))
    }

    @Test
    fun adhkarRoundTripsAndKeepsUnlistedSlotsAtTheirDefault() {
        val chosen = setOf(AdhkarSlot.EVENING)
        val raw = PrayerPreferences.serializeAdhkar(chosen)

        // Söndürmə açıq yazılır, ona görə round-trip dəqiqdir.
        assertEquals(chosen, PrayerPreferences.parseAdhkar(raw))
        assertEquals(setOf(AdhkarSlot.MORNING), PrayerPreferences.parseAdhkar("!evening"))
        // Sadalanmayan yuva defoltunu saxlayır, defolt isə açıqdır.
        assertEquals(AdhkarSlot.entries.toSet(), PrayerPreferences.parseAdhkar("morning"))
    }

    @Test
    fun bothSlotsDefaultToThirtyMinutesBeforeTheirAnchor() {
        AdhkarSlot.entries.forEach { slot ->
            assertEquals(30, slot.defaultOffsetMinutes, slot.name)
        }
    }

    @Test
    fun adhkarOffsetsKeepZeroAndFallBackToTheSlotDefault() {
        // `0` real dəyərdir («gün çıxan an»), ona görə sətirdə qalmalıdır.
        val raw = PrayerPreferences.serializeAdhkarOffsets(mapOf(AdhkarSlot.MORNING to 0))
        val parsed = PrayerPreferences.parseAdhkarOffsets(raw)

        assertEquals(0, parsed[AdhkarSlot.MORNING])
        assertEquals(
            AdhkarSlot.EVENING.defaultOffsetMinutes,
            parsed[AdhkarSlot.EVENING],
            "yazılmamış yuva öz defoltunu alır",
        )
        // Boş sətir = heç nə yazılmayıb → model defoltları işlədir.
        assertTrue(PrayerPreferences.parseAdhkarOffsets("").isEmpty())
    }

    @Test
    fun adhkarOffsetsAreClampedAndGarbageIsIgnored() {
        val parsed = PrayerPreferences.parseAdhkarOffsets("999,zibil")

        assertEquals(AdhkarSlot.OFFSET_RANGE.last, parsed[AdhkarSlot.MORNING])
        assertNull(parsed[AdhkarSlot.EVENING], "oxunmayan sahə defolta düşür")
    }

    @Test
    fun storedAdhkarReachesTheSettings() = runTest {
        PrayerPreferences.setEnabled(false)
        PrayerPreferences.setNotify(emptySet())
        PrayerPreferences.setLocation(GeoPoint(40.4093, 49.8671), "Bakı", PrayerPreferences.MODE_MANUAL, 1L)
        PrayerPreferences.setAdhkar(setOf(AdhkarSlot.MORNING))
        PrayerPreferences.setAdhkarOffset(AdhkarSlot.MORNING, -15)

        val settings = PrayerPreferences.getSettings()

        assertEquals(setOf(AdhkarSlot.MORNING), settings.adhkar)
        assertEquals(-15, settings.adhkarOffsetOf(AdhkarSlot.MORNING))
        assertTrue(!settings.canSchedule, "namaz bildirişləri sönülüdür")
        assertTrue(settings.canScheduleAdhkar, "zikr öz açarı ilə işləyir")
        assertTrue(settings.canScheduleAny)

        // Tək yuvanı yazmaq digərini sətirdən silmir.
        assertEquals(
            AdhkarSlot.EVENING.defaultOffsetMinutes,
            PrayerPreferences.getSettings().adhkarOffsetOf(AdhkarSlot.EVENING),
        )

        PrayerPreferences.setAdhkar(emptySet())
    }

    // endregion

    @Test
    fun dayMarksRoundTripAndAreOffByDefault() {
        assertEquals(emptySet(), PrayerPreferences.parseDayMarks(""))

        val marks = setOf(DayMark.DUHA, DayMark.LAST_THIRD)
        assertEquals(marks, PrayerPreferences.parseDayMarks(PrayerPreferences.serializeDayMarks(marks)))
        assertEquals(setOf(DayMark.MIDNIGHT), PrayerPreferences.parseDayMarks("midnight, naməlum"))
    }

    @Test
    fun fajrAlertsRoundTripAndAreOffByDefault() {
        assertEquals(emptySet(), PrayerPreferences.parseFajrAlerts(""))
        assertEquals(emptyMap(), PrayerPreferences.parseFajrAlertMinutes(""))

        val alerts = FajrAlert.entries.toSet()
        assertEquals(alerts, PrayerPreferences.parseFajrAlerts(PrayerPreferences.serializeFajrAlerts(alerts)))

        val minutes = mapOf(FajrAlert.TAHAJJUD to 75)
        assertEquals(
            minutes,
            PrayerPreferences.parseFajrAlertMinutes(PrayerPreferences.serializeFajrAlertMinutes(minutes)),
        )
        assertEquals(
            mapOf(FajrAlert.TAHAJJUD to 180, FajrAlert.FAJR_NEAR to 1),
            PrayerPreferences.parseFajrAlertMinutes("tahajjud=999, fajr_near=0, naməlum=5, tahajjud"),
        )
    }
}
