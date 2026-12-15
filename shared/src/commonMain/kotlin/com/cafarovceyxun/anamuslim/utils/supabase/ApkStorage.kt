package com.cafarovceyxun.anamuslim.utils.supabase

import com.cafarovceyxun.anamuslim.api.NetworkClient
import com.cafarovceyxun.anamuslim.utils.univ.AppFileSystem
import io.github.jan.supabase.auth.auth
import io.ktor.client.plugins.timeout
import io.ktor.client.request.delete
import io.ktor.client.request.head
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.content.OutgoingContent
import io.ktor.http.isSuccess
import io.ktor.utils.io.ByteWriteChannel
import io.ktor.utils.io.writeFully
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import okio.HashingSource
import okio.Path.Companion.toPath
import okio.buffer
import okio.use

/**
 * Where the APKs handed out outside Play live: the public `apk` Storage bucket (read by anyone,
 * written by the admin only).
 *
 * Each file is named after its versionCode (`anamuslim-<n>.apk`, enforced by `app_builds`) and is
 * never replaced once its build is published — the row in `app_builds` carries its size and SHA-256,
 * which the installing device checks. The fixed name also matters to the 2026.11.15 `direct` build,
 * which predates `app_builds` and looks the file up by number.
 */
object ApkStorage {
    const val BUCKET = "apk"

    fun fileName(versionCode: Long): String = "anamuslim-$versionCode.apk"

    /** Upload/delete address — used with the signed-in admin's token. */
    private fun objectUrl(name: String): String =
        "${SupabaseProvider.restUrl}/storage/v1/object/$BUCKET/$name"

    /** The address anyone can download from. */
    fun publicUrl(name: String): String =
        "${SupabaseProvider.restUrl}/storage/v1/object/public/$BUCKET/$name"

    private const val APK_MIME = "application/vnd.android.package-archive"
    private const val CHUNK_SIZE = 64 * 1024

    // ~130 MB over a mobile network can take minutes; the shared client's timeouts are for small calls.
    private const val UPLOAD_TIMEOUT_MS = 60L * 60 * 1000
    private const val SOCKET_TIMEOUT_MS = 5L * 60 * 1000

    private fun token(): String =
        SupabaseProvider.client.auth.currentSessionOrNull()?.accessToken ?: error("not signed in")

    /**
     * Streams the file at [localPath] up as [name] — the APK is never held in memory. [onProgress] gets
     * 0..1 after each 64 KB (the caller throttles). Returns the SHA-256 of the bytes actually sent, so
     * the caller can compare it with what it inspected before.
     *
     * `x-upsert` only replaces the file of an unfinished earlier attempt: the caller checks first that
     * no build with this number exists (a published file must never change under installs).
     */
    suspend fun upload(localPath: String, name: String, onProgress: (Float) -> Unit): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val path = localPath.toPath()
                val total = AppFileSystem.size(path) ?: error("file not found")
                var sentSha256: String? = null

                val content = object : OutgoingContent.WriteChannelContent() {
                    override val contentLength: Long = total
                    override val contentType: ContentType = ContentType.parse(APK_MIME)

                    override suspend fun writeTo(channel: ByteWriteChannel) {
                        val buffer = ByteArray(CHUNK_SIZE)
                        var sent = 0L
                        val hashing = HashingSource.sha256(AppFileSystem.fileSystem.source(path))
                        hashing.buffer().use { source ->
                            while (true) {
                                val read = source.read(buffer)
                                if (read == -1) break
                                channel.writeFully(buffer, 0, read)
                                sent += read
                                if (total > 0) onProgress((sent.toDouble() / total).toFloat().coerceIn(0f, 1f))
                            }
                        }
                        if (sent == total) sentSha256 = hashing.hash.hex()
                        channel.flush()
                    }
                }

                val response = NetworkClient.client.post(objectUrl(name)) {
                    header(HttpHeaders.Authorization, "Bearer ${token()}")
                    header("apikey", SupabaseProvider.anonKey)
                    header("x-upsert", "true")
                    // The name carries the version and a published file never changes.
                    header(HttpHeaders.CacheControl, "max-age=604800")
                    timeout {
                        requestTimeoutMillis = UPLOAD_TIMEOUT_MS
                        socketTimeoutMillis = SOCKET_TIMEOUT_MS
                    }
                    setBody(content)
                }
                if (!response.status.isSuccess()) {
                    error("upload failed: ${response.status.value} ${response.bodyAsText().take(300)}")
                }
                Result.success(sentSha256 ?: error("file changed while it was being sent"))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    /** Removes a draft's file. */
    suspend fun delete(name: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = NetworkClient.client.delete(objectUrl(name)) {
                header(HttpHeaders.Authorization, "Bearer ${token()}")
                header("apikey", SupabaseProvider.anonKey)
            }
            // 400/404: already gone — the goal is reached either way.
            if (!response.status.isSuccess() && response.status.value !in setOf(400, 404)) {
                error("delete failed: ${response.status.value} ${response.bodyAsText().take(300)}")
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** Whether the public file is there — checked before a build is published. */
    suspend fun exists(name: String): Boolean = withContext(Dispatchers.IO) {
        try {
            NetworkClient.client.head(publicUrl(name)).status.isSuccess()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }
}
