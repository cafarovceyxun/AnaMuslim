package com.cafarovceyxun.anamuslim.utils.reader.atlas

import com.cafarovceyxun.anamuslim.utils.univ.AppFileSystem
import okio.ByteString.Companion.decodeHex
import okio.IOException
import okio.Path
import okio.buffer
import okio.use

/**
 * On-disk layout of imported atlas bundles, derived from [AppFileSystem] — the shared counterpart
 * of the Android `AtlasManager` directory helpers, with the same file names so an already-imported
 * Android install keeps working.
 */
object AtlasFiles {

    private const val DIR_NAME = "atlas"

    /** The fixed `IEND` chunk every PNG ends with: zero length, type, CRC. */
    private val PNG_END = "0000000049454e44ae426082".decodeHex()

    fun rootDir(): Path = AppFileSystem.makeAndGetAppResourceDir(DIR_NAME)

    /** One texture page (`atlas.json` `textures[]` entry). */
    fun textureFile(bundleKey: String, textureIndex: Int): Path =
        rootDir() / "${bundleKey}_tex$textureIndex.png"

    /** Whether [path] is a PNG written to its very end — a cut-off copy has no `IEND` chunk. */
    fun isCompletePng(path: Path): Boolean {
        val size = AppFileSystem.size(path) ?: return false
        if (size < PNG_END.size) return false

        return try {
            AppFileSystem.fileSystem.openReadOnly(path).use { file ->
                file.source(size - PNG_END.size).buffer().use { it.readByteString() == PNG_END }
            }
        } catch (_: IOException) {
            false
        }
    }

    fun tempFile(name: String): Path = rootDir() / name

    /** Drops every texture page of [bundleKey] (import replaces them wholesale). */
    fun deleteTextures(bundleKey: String) {
        AppFileSystem.delete(rootDir() / "$bundleKey.png")

        AppFileSystem.list(rootDir())
            .filter { it.name.startsWith("${bundleKey}_tex") }
            .forEach { AppFileSystem.delete(it) }
    }
}
