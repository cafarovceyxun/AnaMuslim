package com.cafarovceyxun.anamuslim.utils.app

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.pm.PackageInfoCompat
import com.cafarovceyxun.anamuslim.utils.AppLogger
import java.io.File
import java.io.RandomAccessFile
import java.security.MessageDigest
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate

/** [ApkInspector] on `PackageManager.getPackageArchiveInfo` plus a look at the APK signing block. */
class AndroidApkInspector(private val context: Context) : ApkInspector {
    override val isAvailable = true

    override fun inspect(path: String): ApkInfo? = try {
        val file = File(path)
        @Suppress("DEPRECATION")
        val flags = if (Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES
        else PackageManager.GET_SIGNATURES
        val info = context.packageManager.getPackageArchiveInfo(path, flags)
        if (info == null) null else {
            @Suppress("DEPRECATION")
            val signatures = if (Build.VERSION.SDK_INT >= 28) {
                info.signingInfo?.let { if (it.hasMultipleSigners()) it.apkContentsSigners else it.signingCertificateHistory }
            } else info.signatures
            val certs = signatures.orEmpty().map { it.toByteArray() }
            val factory = CertificateFactory.getInstance("X.509")
            val debug = certs.any { bytes ->
                val cert = factory.generateCertificate(bytes.inputStream()) as X509Certificate
                cert.subjectX500Principal.name.contains("CN=Android Debug")
            }
            // Signing history lists the original key first; the current signer is the last one.
            val signers = if (Build.VERSION.SDK_INT >= 28 && info.signingInfo?.hasMultipleSigners() != true) {
                listOfNotNull(certs.lastOrNull()).map(::sha256Hex)
            } else certs.map(::sha256Hex)
            ApkInfo(
                packageName = info.packageName,
                versionCode = PackageInfoCompat.getLongVersionCode(info),
                versionName = info.versionName.orEmpty(),
                minSdk = if (Build.VERSION.SDK_INT >= 24) info.applicationInfo?.minSdkVersion ?: 24 else 24,
                signerSha256 = signers,
                isDebugSigned = debug,
                hasV2PlusSignature = hasSigningBlock(file),
                sha256 = fileSha256(file),
                size = file.length(),
            )
        }
    } catch (e: Exception) {
        AppLogger.saveError(e, "AndroidApkInspector")
        null
    }

    private fun sha256Hex(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    private fun fileSha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered(64 * 1024).use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    /**
     * v2/v3 signatures live in the "APK Signing Block", which ends with the magic `APK Sig Block 42`
     * right before the ZIP central directory. Its offset is in the End Of Central Directory record.
     */
    private fun hasSigningBlock(file: File): Boolean = RandomAccessFile(file, "r").use { raf ->
        val length = raf.length()
        val tailSize = minOf(length, 0xFFFFL + 22).toInt()
        val tail = ByteArray(tailSize)
        raf.seek(length - tailSize)
        raf.readFully(tail)
        var eocd = -1
        for (i in tailSize - 22 downTo 0) {
            if (tail[i] == 0x50.toByte() && tail[i + 1] == 0x4b.toByte() && tail[i + 2] == 0x05.toByte() && tail[i + 3] == 0x06.toByte()) {
                eocd = i; break
            }
        }
        if (eocd < 0) return@use false
        fun u32(at: Int) = (tail[at].toLong() and 0xff) or ((tail[at + 1].toLong() and 0xff) shl 8) or
            ((tail[at + 2].toLong() and 0xff) shl 16) or ((tail[at + 3].toLong() and 0xff) shl 24)
        val centralDirOffset = u32(eocd + 16)
        if (centralDirOffset < 16 || centralDirOffset > length) return@use false
        val magic = ByteArray(16)
        raf.seek(centralDirOffset - 16)
        raf.readFully(magic)
        magic.decodeToString() == "APK Sig Block 42"
    }
}
