package com.cafarovceyxun.anamuslim.utils.supabase

import com.cafarovceyxun.anamuslim.utils.AppLogger
import io.github.jan.supabase.auth.SessionManager
import io.github.jan.supabase.auth.SettingsSessionManager
import io.github.jan.supabase.auth.user.UserSession
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import kotlin.coroutines.cancellation.CancellationException

/**
 * Platform storage for the signed-in admin's session: Android Keystore-encrypted preferences,
 * iOS Keychain (this device only, after first unlock). Returns `false` / `null` on any failure.
 */
internal expect object SecureSessionStore {
    fun read(): String?
    fun write(value: String): Boolean
    fun delete()
}

/**
 * Keeps the Supabase session out of plain preferences.
 *
 * supabase-kt's default stores the access + refresh token as plain JSON — `SharedPreferences` on
 * Android, `NSUserDefaults` on iOS, which goes into device and iCloud backups. The only signed-in
 * user is the admin, and the refresh token is their admin rights for as long as it lives.
 *
 * A session saved by the old default is moved over on first load and deleted from there, so the
 * admin stays signed in across the update. If the secure write fails, the old copy is kept and
 * used rather than signing them out.
 */
class SecureSessionManager : SessionManager {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }
    private val legacy by lazy { SettingsSessionManager() }
    private val mutex = Mutex()

    override suspend fun saveSession(session: UserSession) {
        if (!SecureSessionStore.write(json.encodeToString(UserSession.serializer(), session))) {
            AppLogger.saveError(IllegalStateException("secure session write failed"), TAG)
        }
    }

    /** Throws when there is none — the library's contract; it calls this via `loadSessionOrNull`. */
    override suspend fun loadSession(): UserSession =
        loadOrNull() ?: throw IllegalStateException("No session stored")

    private suspend fun loadOrNull(): UserSession? = mutex.withLock {
        SecureSessionStore.read()?.let { stored ->
            val session = try {
                json.decodeFromString(UserSession.serializer(), stored)
            } catch (e: Exception) {
                AppLogger.saveError(e, "$TAG.decode")
                null
            }
            if (session == null) SecureSessionStore.delete()
            return@withLock session
        }

        val old = legacy.loadSessionOrNull() ?: return@withLock null

        if (SecureSessionStore.write(json.encodeToString(UserSession.serializer(), old))) {
            legacy.deleteSession()
        }
        old
    }

    override suspend fun deleteSession() {
        SecureSessionStore.delete()
        // A legacy copy that was never moved must not sign the admin back in after a logout.
        try {
            legacy.deleteSession()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AppLogger.saveError(e, "$TAG.deleteLegacy")
        }
    }

    private companion object {
        const val TAG = "SecureSessionManager"
    }
}
