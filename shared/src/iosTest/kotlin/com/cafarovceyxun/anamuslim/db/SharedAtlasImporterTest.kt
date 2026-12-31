package com.cafarovceyxun.anamuslim.db

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.cafarovceyxun.anamuslim.utils.reader.atlas.AtlasFiles
import com.cafarovceyxun.anamuslim.utils.reader.atlas.SharedAtlasImporter
import com.cafarovceyxun.anamuslim.utils.univ.AppFileSystem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import okio.ByteString.Companion.decodeBase64
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The first open of a fresh install asks for the Quran font from several places at once. These
 * imports used to share one temporary file without a lock and break each other.
 */
class SharedAtlasImporterTest {

    private val key = "test_atlas"
    private val texture get() = AtlasFiles.textureFile(key, 0)

    private fun db() = Room.inMemoryDatabaseBuilder<ExternalQuranDatabase>()
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.Default)
        .build()

    @AfterTest
    fun cleanUp() = AtlasFiles.deleteTextures(key)

    @Test
    fun parallelCallersShareOneImport() = runBlocking {
        val db = db()
        var reads = 0 // only touched under the importer's lock

        val rows = List(8) {
            async(Dispatchers.Default) {
                SharedAtlasImporter.ensureImported(key, db) {
                    reads++
                    delay(20)
                    zip
                }
            }
        }.awaitAll()

        rows.forEach { assertNotNull(it) }
        assertEquals(1, reads)
        assertEquals(2, db.atlasWordShapeDao().countShapesForBundle(key))
        assertTrue(AtlasFiles.isCompletePng(texture))
        assertTrue(!AppFileSystem.exists(AtlasFiles.tempFile("${key}_import.zip")))

        db.close()
    }

    /** What the old race left behind: the row says "imported", the texture is gone or cut off. */
    @Test
    fun damagedTextureIsImportedAgain() = runBlocking {
        val db = db()
        assertNotNull(SharedAtlasImporter.ensureImported(key, db) { zip })
        val whole = AppFileSystem.readBytes(texture)

        val damages = listOf<() -> Unit>(
            { AppFileSystem.delete(texture) },
            { AppFileSystem.write(texture) { it.write(whole, 0, whole.size / 2) } },
        )
        for (damage in damages) {
            damage()
            assertNull(SharedAtlasImporter.findUsableBundle(key, db))
            assertNotNull(SharedAtlasImporter.ensureImported(key, db) { zip })
            assertTrue(whole.contentEquals(AppFileSystem.readBytes(texture)))
            assertEquals(2, db.atlasWordShapeDao().countShapesForBundle(key))
        }

        db.close()
    }

    /** A failed re-import must not leave the old row published over missing files. */
    @Test
    fun failedImportIsRetriedNextTime() = runBlocking {
        val db = db()

        assertNull(SharedAtlasImporter.ensureImported(key, db) { ByteArray(10) })
        assertNull(db.atlasWordShapeDao().getBundleByKey(key))
        assertNotNull(SharedAtlasImporter.ensureImported(key, db) { zip })

        db.close()
    }

    private companion object {
        /** meta.json + atlas.json + layout.json (two words) + a 1x1 atlas_0.png. */
        val zip: ByteArray = (
            "UEsDBBQAAAAIAAAAIQCFjGMkkwAAAOkAAAAJAAAAbWV0YS5qc29uVY3BDsIgEER/pdmzaaqHJvZXjCEYVkApkEJTKum/u0g1" +
            "MXuZ2Zm3m+GprYChgcVNgkmzesV4NDzAoYG7s5GyvJE2fHXzx/0htacNlkXttI/gLBQm6BcGCi6Zohua0ulTIbzHkdzxfCJT" +
            "/w27qDitI6Y4T98D9BMTyY6SRYuoCk5aoZYq7kaPXOLvEutabyVsV5o3UEsDBBQAAAAIAAAAIQA9xS+5TgAAAFoAAAAKAAAA" +
            "YXRsYXMuanNvbqtWKihIzVWyUjC0NNJRUCpJrSgpLUotBgpEVytl5qWkVgCZBkCZ8syUkgyQOiA7IzUzPaMEysnMTUxPBbKV" +
            "EktyEovjDfQK8tKVamNrAVBLAwQUAAAACAAAACEAXVNgxkUAAAB3AAAACwAAAGxheW91dC5qc29uq1ZKyU8uzU3NKylWslKo" +
            "VjIAkyWpFSVAhlK5gZKOglJ6TmVBBkg6ulopHUgZAMUqEoEMw9rYWiDbEFWPITY9hsh6amsBUEsDBBQAAAAIAAAAIQAT6WEm" +
            "PQAAAEMAAAALAAAAYXRsYXNfMC5wbmfrDPBz5+WS4mJgYOD19HAJAtKMIMwBJBis6maHAikuTxfHkIo5yT/4GRgZGRk2WnwT" +
            "Acl6uvq5rHNKaAIAUEsBAhQDFAAAAAgAAAAhAIWMYySTAAAA6QAAAAkAAAAAAAAAAAAAAIABAAAAAG1ldGEuanNvblBLAQIU" +
            "AxQAAAAIAAAAIQA9xS+5TgAAAFoAAAAKAAAAAAAAAAAAAACAAboAAABhdGxhcy5qc29uUEsBAhQDFAAAAAgAAAAhAF1TYMZF" +
            "AAAAdwAAAAsAAAAAAAAAAAAAAIABMAEAAGxheW91dC5qc29uUEsBAhQDFAAAAAgAAAAhABPpYSY9AAAAQwAAAAsAAAAAAAAA" +
            "AAAAAIABngEAAGF0bGFzXzAucG5nUEsFBgAAAAAEAAQA4QAAAAQCAAAAAA=="
            ).decodeBase64()!!.toByteArray()
    }
}
