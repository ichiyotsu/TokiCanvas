package com.nexio.pixiv.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReleasePageTest {
    @Test fun releaseLinksOnlyUseOurPreviewChannel() {
        val valid = "${ReleasePage.BASE}/tag/preview-Test.7"
        assertEquals("preview-Test.7", ReleasePage.tag(valid))
        assertEquals("preview-Test.7", ReleasePage.tag("/ichiyotsu/TokiCanvas/releases/tag/preview-Test.7"))
        for (invalid in listOf(null, "$valid-rc1", "$valid?next=a", "$valid/extra",
            valid.replace("ichiyotsu", "other"), valid.replace("https:", "http:"),
            "${ReleasePage.BASE}/tag/v1.0.0", "${ReleasePage.BASE}/tag/Test.7")) {
            assertNull(ReleasePage.tag(invalid))
        }
    }
}
