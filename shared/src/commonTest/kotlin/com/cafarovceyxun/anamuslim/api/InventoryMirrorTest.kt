package com.cafarovceyxun.anamuslim.api

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Paths here must match `tools/inventory/mirror.py`, which fills the `inventory` bucket. */
class InventoryMirrorTest {
    private val root = "https://anamuslim.cafarovceyxun.com/storage/v1/object/public/inventory/"

    @Test
    fun atlasAndTimingsResolveToOurCopy() {
        assertEquals(
            root + "alfaazplus/atlas/uthmani/6x.zip",
            resolveInventoryUrl("ghraw://AlfaazPlus/QuranAppInventory/master/atlas/uthmani/6x.zip"),
        )
        assertEquals(
            root + "alfaazplus/wbw_timings/wbw_a1.json.gz",
            resolveInventoryUrl("ghraw://AlfaazPlus/QuranAppInventory/master/wbw_timings/wbw_a1.json.gz"),
        )
    }

    @Test
    fun otherInventoryPathsAreNotMirrored() {
        listOf(
            "AlfaazPlus/QuranAppInventory/master/fonts/x.ttf",
            "AlfaazPlus/QuranAppInventory/master/atlas/../secret",
            "cafarovceyxun/AnaMuslim/main/inventory/prayer/cities.json",
        ).forEach { assertNull(InventoryMirror.mirrorForInventoryPath(it), it) }
    }

    @Test
    fun wbwChapterAudioRoundTripsToTheRelease() {
        val url = InventoryMirror.wbwChapterAudioUrl(2)
        assertEquals(root + "wbw_a1/v1/002.webm", url)
        assertEquals(
            "https://github.com/dabatase/wbw_a1/releases/download/v1/002.webm",
            InventoryMirror.originalFor(url),
        )
    }

    @Test
    fun onlyOurCopiesHaveAnOriginal() {
        assertNull(InventoryMirror.originalFor("https://raw.githubusercontent.com/a/b/c/d"))
        assertNull(InventoryMirror.originalFor(root.replace("/inventory/", "/wbw/") + "x.json"))
        val atlas = InventoryMirror.mirrorForInventoryPath("AlfaazPlus/QuranAppInventory/master/atlas/dk_indopak_v2/6x.zip")
        assertNotNull(atlas)
        assertTrue(atlas.startsWith(root))
    }
}
