@file:OptIn(ExperimentalForeignApi::class)

package com.cafarovceyxun.anamuslim.utils.supabase

import com.cafarovceyxun.anamuslim.utils.AppLogger
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.convert
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.value
import platform.CoreFoundation.CFDictionaryAddValue
import platform.CoreFoundation.CFDictionaryCreateMutable
import platform.CoreFoundation.CFMutableDictionaryRef
import platform.CoreFoundation.CFRelease
import platform.CoreFoundation.CFStringRef
import platform.CoreFoundation.CFTypeRef
import platform.CoreFoundation.CFTypeRefVar
import platform.CoreFoundation.kCFBooleanTrue
import platform.CoreFoundation.kCFTypeDictionaryKeyCallBacks
import platform.CoreFoundation.kCFTypeDictionaryValueCallBacks
import platform.Foundation.CFBridgingRelease
import platform.Foundation.CFBridgingRetain
import platform.Foundation.NSData
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.create
import platform.Security.SecItemAdd
import platform.Security.SecItemCopyMatching
import platform.Security.SecItemDelete
import platform.Security.errSecItemNotFound
import platform.Security.errSecSuccess
import platform.Security.kSecAttrAccessible
import platform.Security.kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly
import platform.Security.kSecAttrAccount
import platform.Security.kSecAttrService
import platform.Security.kSecClass
import platform.Security.kSecClassGenericPassword
import platform.Security.kSecMatchLimit
import platform.Security.kSecMatchLimitOne
import platform.Security.kSecReturnData
import platform.Security.kSecValueData

/**
 * One generic-password Keychain item. `AfterFirstUnlockThisDeviceOnly`: readable by background
 * work after the first unlock, and never copied into an iCloud/iTunes backup or onto a new phone —
 * unlike `NSUserDefaults`, where supabase-kt kept it before.
 */
internal actual object SecureSessionStore {
    private const val SERVICE = "com.cafarovceyxun.anamuslim.auth"
    private const val ACCOUNT = "supabase-session"

    private fun itemQuery(): CFMutableDictionaryRef? {
        val query = CFDictionaryCreateMutable(
            null,
            0,
            kCFTypeDictionaryKeyCallBacks.ptr,
            kCFTypeDictionaryValueCallBacks.ptr,
        )
        CFDictionaryAddValue(query, kSecClass, kSecClassGenericPassword)
        query.putObject(kSecAttrService, SERVICE)
        query.putObject(kSecAttrAccount, ACCOUNT)
        return query
    }

    /** Adds a Kotlin/ObjC object; the dictionary retains its own reference. */
    private fun CFMutableDictionaryRef?.putObject(key: CFStringRef?, value: Any) {
        val ref: CFTypeRef? = CFBridgingRetain(value)
        CFDictionaryAddValue(this, key, ref)
        CFRelease(ref)
    }

    actual fun read(): String? = memScoped {
        val query = itemQuery()
        CFDictionaryAddValue(query, kSecReturnData, kCFBooleanTrue)
        CFDictionaryAddValue(query, kSecMatchLimit, kSecMatchLimitOne)

        val result = alloc<CFTypeRefVar>()
        val status = SecItemCopyMatching(query, result.ptr)
        CFRelease(query)

        if (status != errSecSuccess) {
            if (status != errSecItemNotFound) {
                AppLogger.saveError(IllegalStateException("Keychain read: $status"), "SecureSessionStore")
            }
            return@memScoped null
        }
        val data = CFBridgingRelease(result.value) as? NSData ?: return@memScoped null
        NSString.create(data = data, encoding = NSUTF8StringEncoding)?.toString()
    }

    actual fun write(value: String): Boolean {
        delete()

        val query = itemQuery()
        query.putObject(kSecValueData, value.encodeToByteArray().toNSData())
        CFDictionaryAddValue(query, kSecAttrAccessible, kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly)
        val status = SecItemAdd(query, null)
        CFRelease(query)

        if (status != errSecSuccess) {
            AppLogger.saveError(IllegalStateException("Keychain write: $status"), "SecureSessionStore")
        }
        return status == errSecSuccess
    }

    actual fun delete() {
        val query = itemQuery()
        SecItemDelete(query)
        CFRelease(query)
    }

    private fun ByteArray.toNSData(): NSData =
        if (isEmpty()) NSData() else usePinned { NSData.create(bytes = it.addressOf(0), length = size.convert()) }
}
