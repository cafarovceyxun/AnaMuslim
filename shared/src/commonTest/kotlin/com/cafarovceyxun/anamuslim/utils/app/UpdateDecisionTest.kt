package com.cafarovceyxun.anamuslim.utils.app

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class UpdateDecisionTest {
    private fun apk(code: Long, rollout: Int = 100, status: String = ReleaseBuild.STATUS_PUBLISHED, minSdk: Int = 24) =
        ReleaseBuild(
            id = code, platform = "android_apk", version_code = code, version_name = "v$code",
            apk_path = "anamuslim-$code.apk", apk_size = 10, apk_sha256 = "a".repeat(64),
            min_sdk = minSdk, status = status, rollout_percent = rollout,
        )

    private fun store(code: Long, status: String = ReleaseBuild.STATUS_PUBLISHED) =
        ReleaseBuild(id = code, platform = "ios", version_code = code, version_name = "v$code", status = status)

    private fun snap(vararg builds: ReleaseBuild, min: Long = 0) =
        UpdateSnapshot(channel = "x", releases = builds.toList(), policy = UpdatePolicy(min_supported_version_code = min))

    private fun decideApk(current: Long, snapshot: UpdateSnapshot, bucket: Int = 50, sdk: Int = 34) =
        decideUpdate(current, snapshot, bucket, isApkChannel = true, sdkInt = sdk)

    @Test
    fun noNewerBuildMeansNone() {
        assertEquals(UpdateDecision.NONE, decideApk(200, snap(apk(100), apk(200))))
    }

    @Test
    fun newestBuildInsideRolloutIsOffered() {
        val d = decideApk(100, snap(apk(200), apk(300)))
        assertEquals(AppUpdateStatus.AVAILABLE, d.status)
        assertEquals(300, d.release?.version_code)
    }

    @Test
    fun bucketOutsideRolloutFallsBackToPreviousBuild() {
        // 300 reaches buckets 0..9 only; bucket 50 gets the fully rolled-out 200.
        val d = decideApk(100, snap(apk(200), apk(300, rollout = 10)), bucket = 50)
        assertEquals(200, d.release?.version_code)
        val inside = decideApk(100, snap(apk(200), apk(300, rollout = 10)), bucket = 9)
        assertEquals(300, inside.release?.version_code)
    }

    @Test
    fun onlyPartialRolloutOutsideBucketIsNone() {
        assertEquals(UpdateDecision.NONE, decideApk(100, snap(apk(300, rollout = 10)), bucket = 10))
    }

    @Test
    fun draftsAndHaltedAreIgnored() {
        val d = decideApk(
            100,
            snap(apk(400, status = ReleaseBuild.STATUS_DRAFT), apk(300, status = ReleaseBuild.STATUS_HALTED), apk(200)),
        )
        assertEquals(200, d.release?.version_code)
    }

    @Test
    fun requiredIgnoresRollout() {
        val d = decideApk(100, snap(apk(300, rollout = 1), min = 300), bucket = 99)
        assertEquals(AppUpdateStatus.REQUIRED, d.status)
        assertEquals(300, d.release?.version_code)
    }

    @Test
    fun minimumWithoutReachingBuildNeverBlocks() {
        // A minimum nothing published reaches: offer what exists, never a dead-end block.
        val d = decideApk(100, snap(apk(200), min = 500))
        assertEquals(AppUpdateStatus.AVAILABLE, d.status)
    }

    @Test
    fun apkChannelRespectsMinSdkAndFile() {
        assertEquals(UpdateDecision.NONE, decideApk(100, snap(apk(200, minSdk = 35)), sdk = 34))
        val noFile = apk(200).copy(apk_path = null)
        assertEquals(UpdateDecision.NONE, decideApk(100, snap(noFile)))
    }

    @Test
    fun storeChannelNeedsNoFile() {
        val d = decideUpdate(70, snap(store(74), min = 74), 0, isApkChannel = false, sdkInt = Int.MAX_VALUE)
        assertEquals(AppUpdateStatus.REQUIRED, d.status)
    }

    @Test
    fun unknownCurrentVersionIsNone() {
        assertEquals(UpdateDecision.NONE, decideApk(0, snap(apk(200))))
    }

    @Test
    fun policyGuard() {
        assertNull(policyRejection(0, emptyList()))
        assertNotNull(policyRejection(300, listOf(apk(200), apk(300, status = ReleaseBuild.STATUS_DRAFT))))
        assertNull(policyRejection(300, listOf(apk(300, rollout = 5))))
    }

    private val signer = "b".repeat(64)
    private fun info(code: Long, pkg: String = RELEASE_PACKAGE, debug: Boolean = false, v2: Boolean = true, signers: List<String> = listOf(signer)) =
        ApkInfo(pkg, code, "n", 24, signers, debug, v2, "c".repeat(64), 10)

    @Test
    fun apkValidation() {
        val published = listOf(apk(200).copy(signer_sha256 = signer))
        assertNull(apkRejection(info(300), published))
        assertNotNull(apkRejection(info(300, pkg = "$RELEASE_PACKAGE.test"), published))
        assertNotNull(apkRejection(info(300, debug = true), published))
        assertNotNull(apkRejection(info(300, v2 = false), published))
        assertNotNull(apkRejection(info(200), published))
        assertNotNull(apkRejection(info(300, signers = listOf("d".repeat(64))), published))
        // A draft's higher number also blocks reuse of that number.
        assertNotNull(apkRejection(info(300), published + apk(300, status = ReleaseBuild.STATUS_DRAFT)))
        // First APK ever: no signer to compare with.
        assertNull(apkRejection(info(300, signers = listOf("d".repeat(64))), emptyList()))
    }
}
