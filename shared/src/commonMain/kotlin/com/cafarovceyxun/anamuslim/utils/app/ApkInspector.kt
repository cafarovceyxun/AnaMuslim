package com.cafarovceyxun.anamuslim.utils.app

/**
 * What the admin panel reads out of a picked APK before it is uploaded — the file itself, not a
 * number typed into a form (a form can be rebuilt by the system picker and fall back to stale values,
 * which is how an APK once went up under the previous release's name).
 */
data class ApkInfo(
    val packageName: String,
    val versionCode: Long,
    val versionName: String,
    val minSdk: Int,
    /** SHA-256 of the signing certificate(s), lowercase hex; more than one only for multi-signer APKs. */
    val signerSha256: List<String>,
    /** Signed with the SDK's debug key (`CN=Android Debug`). */
    val isDebugSigned: Boolean,
    /** Has an APK Signature Scheme v2/v3 block — Android 11+ refuses to update from v1-only APKs. */
    val hasV2PlusSignature: Boolean,
    val sha256: String,
    val size: Long,
)

/**
 * Reads an [ApkInfo] from a local file. Only Android can parse an APK ([isAvailable]); iOS shows the
 * APK tab without the upload — the store channels work the same on both.
 */
interface ApkInspector {
    val isAvailable: Boolean

    /** Null when the file is not a readable APK. Blocking I/O — call off the main thread. */
    fun inspect(path: String): ApkInfo?
}

object ApkInspectorProvider {
    var inspector: ApkInspector = object : ApkInspector {
        override val isAvailable = false
        override fun inspect(path: String): ApkInfo? = null
    }
        private set

    fun setProvider(value: ApkInspector) {
        inspector = value
    }
}

/** The package the APK channel ships. A `.test` debug build is never a release. */
const val RELEASE_PACKAGE = "com.cafarovceyxun.anamuslim"

/**
 * Why [info] must not become a new APK release, or null when it may — pure, so it is unit-tested.
 * [existing] is every `android_apk` row (any status); the signer is compared with the newest published
 * one, since an update signed with another key is refused by every device that has the old one.
 */
fun apkRejection(info: ApkInfo, existing: List<ReleaseBuild>): String? {
    if (info.packageName != RELEASE_PACKAGE) return "Paket adı ${info.packageName} — $RELEASE_PACKAGE olmalıdır."
    if (info.isDebugSigned) return "APK debug açarı ilə imzalanıb — `direct` release build-i seçin."
    if (!info.hasV2PlusSignature) return "APK-da v2/v3 imzası yoxdur — Android 11+ onu yeniləmə kimi qəbul etmir."
    if (info.signerSha256.size != 1) return "APK-nın ${info.signerSha256.size} imzalayanı var — bir olmalıdır."
    val max = existing.maxOfOrNull { it.version_code } ?: 0L
    if (info.versionCode <= max) return "versionCode ${info.versionCode} artıq var və ya köhnədir (ən böyüyü $max)."
    val lastSigner = existing
        .filter { it.status == ReleaseBuild.STATUS_PUBLISHED && !it.signer_sha256.isNullOrBlank() }
        .maxByOrNull { it.version_code }
        ?.signer_sha256
    if (lastSigner != null && lastSigner != info.signerSha256.single()) {
        return "İmza açarı son dərc olunmuş APK-dan fərqlidir (${info.signerSha256.single().take(8)}… ≠ ${lastSigner.take(8)}…) — cihazlar yeniləməni rədd edər."
    }
    return null
}
