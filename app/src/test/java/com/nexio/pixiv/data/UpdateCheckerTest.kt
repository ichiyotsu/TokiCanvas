package com.nexio.pixiv.data

import java.io.ByteArrayOutputStream
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateCheckerTest {
    private val digest = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"
    private fun release(n: Int): String {
        val url = "${ReleasePage.BASE}/download/preview-Test.$n/TokiCanvasTest.$n.apk"
        return """{"tag_name":"preview-Test.$n","body":"New features","draft":false,"prerelease":true,
            "assets":[{"name":"src.zip"},{"state":"uploaded","name":"TokiCanvasTest.$n.apk","size":3,
            "browser_download_url":"$url","digest":"sha256:$digest"}]}"""
    }

    @Test fun comparesTestNumbersAndRejectsOtherChannels() {
        assertTrue(UpdateChecker.isNewer("preview-Test.10", "Test.9"))
        assertFalse(UpdateChecker.isNewer("preview-Test.6", "Test.6"))
        assertFalse(UpdateChecker.isNewer("preview-Test.5", "Test.6"))
        assertFalse(UpdateChecker.isNewer("v1.7.0.1", "Test.6"))
        assertFalse(UpdateChecker.isNewer("preview-Test.999999999999999", "Test.6"))
    }

    @Test fun numericPreviewSelectionSkipsStableAndDraft() {
        val stable = release(999).replace("preview-Test.999", "v1.0.0").replace("prerelease\":true","prerelease\":false")
        val draft = release(90).replace("draft\":false","draft\":true")
        val newest = UpdateChecker.parseList("[${release(9)},$stable,$draft,${release(10)}]")
        assertEquals("Test.10", newest.version)
        assertEquals(10, newest.versionCode)
        assertTrue(newest.asset != null)
        val broken = release(11).replace(digest, "bad")
        assertNull(UpdateChecker.parseList("[${release(10)},$broken]").asset)
    }

    @Test fun releaseAndApkMustMatchTheProjectAndDigest() {
        val sample = release(7)
        val update = UpdateChecker.parseRelease(sample)
        assertEquals("Test.7", update.version)
        assertEquals("New features", update.notes)
        assertEquals(UpdateAsset("${ReleasePage.BASE}/download/preview-Test.7/TokiCanvasTest.7.apk", 3, digest), update.asset)
        for (invalid in listOf(sample.replace("github.com", "github.invalid"),
            sample.replace("TokiCanvasTest.7.apk","TokiCanvasTest.6.apk"), sample.replace(digest,"bad"),
            sample.replace(":3,",":0,"), sample.replace("ichiyotsu","other"),
            sample.replace("\"digest\":\"sha256:$digest\"","\"digest\":null"))) {
            assertNull(UpdateChecker.parseRelease(invalid).asset)
        }
    }

    @Test fun redirectsRemainOnGitHubOverHttps() {
        assertTrue(UpdateInstaller.allowed("${ReleasePage.BASE}/download/preview-Test.7/TokiCanvasTest.7.apk".toHttpUrl()))
        assertTrue(UpdateInstaller.allowed("https://release-assets.githubusercontent.com/download?sig=example".toHttpUrl()))
        for (invalid in listOf("http://github.com", "https://github.com.invalid", "https://github.com:444", "https://user@github.com"))
            assertFalse(UpdateInstaller.allowed(invalid.toHttpUrl()))
    }

    @Test fun rejectsTruncatedOversizedCorruptAndUnhashedTransfers() {
        val asset = requireNotNull(UpdateChecker.parseRelease(release(7)).asset)
        val output = ByteArrayOutputStream()
        var received = 0L
        UpdateInstaller.copyVerified("abc".byteInputStream(), output, asset) { received = it }
        assertEquals(3L, received)
        assertEquals("abc", output.toString())
        for (invalid in listOf("", "ab", "abcx", "xyz")) {
            val result = runCatching { UpdateInstaller.copyVerified(invalid.byteInputStream(), output, asset) {} }
            assertTrue(result.exceptionOrNull() is InvalidUpdate)
        }
        assertTrue(runCatching { UpdateInstaller.copyVerified("abc".byteInputStream(), output, asset.copy(sha256 = null)) {} }.exceptionOrNull() is InvalidUpdate)
    }
}
