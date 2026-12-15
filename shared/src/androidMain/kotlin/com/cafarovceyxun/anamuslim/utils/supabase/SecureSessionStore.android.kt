package com.cafarovceyxun.anamuslim.utils.supabase

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.cafarovceyxun.anamuslim.utils.AndroidPlatformContext
import com.cafarovceyxun.anamuslim.utils.AppLogger
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * AES-256-GCM with a non-exportable Android Keystore key; the ciphertext (IV first) sits in its own
 * preferences file. That file is not in `backup_rules.xml` / `data_extraction_rules.xml`, and a
 * restored copy could not be decrypted anyway — the key never leaves this device.
 */
internal actual object SecureSessionStore {
    private const val KEYSTORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "anamuslim_auth_session"
    private const val PREFS = "auth_session_secure"
    private const val ENTRY = "session"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val IV_SIZE = 12
    private const val TAG_BITS = 128

    private fun prefs() =
        AndroidPlatformContext.context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun key(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }

        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE).run {
            init(
                KeyGenParameterSpec.Builder(
                    KEY_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
                )
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build()
            )
            generateKey()
        }
    }

    actual fun read(): String? {
        val stored = prefs().getString(ENTRY, null) ?: return null
        return try {
            val bytes = Base64.decode(stored, Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(
                Cipher.DECRYPT_MODE,
                key(),
                GCMParameterSpec(TAG_BITS, bytes, 0, IV_SIZE),
            )
            String(cipher.doFinal(bytes, IV_SIZE, bytes.size - IV_SIZE), Charsets.UTF_8)
        } catch (e: Exception) {
            // Key lost (e.g. after a device restore) or data damaged: the admin signs in again.
            AppLogger.saveError(e, "SecureSessionStore.read")
            delete()
            null
        }
    }

    actual fun write(value: String): Boolean = try {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val encrypted = cipher.iv + cipher.doFinal(value.toByteArray(Charsets.UTF_8))
        prefs().edit().putString(ENTRY, Base64.encodeToString(encrypted, Base64.NO_WRAP)).commit()
    } catch (e: Exception) {
        AppLogger.saveError(e, "SecureSessionStore.write")
        false
    }

    actual fun delete() {
        prefs().edit().remove(ENTRY).commit()
    }
}
