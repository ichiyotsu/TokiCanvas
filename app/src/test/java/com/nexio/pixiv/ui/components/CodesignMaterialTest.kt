package com.nexio.pixiv.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class CodesignMaterialTest {
    @Test fun visualizationTiersMatchContract() {
        assertEquals(CodesignMaterial(8, 0.2125f), codesignMaterial("liquid"))
        assertEquals(CodesignMaterial(16, 0.425f), codesignMaterial("best"))
        assertEquals(CodesignMaterial(24, 0.6375f), codesignMaterial("balanced"))
        assertEquals(CodesignMaterial(0, 1f), codesignMaterial("none"))
    }
    @Test fun invalidTierDefaultsToFiftyPercent() {
        assertEquals(codesignMaterial("best"), codesignMaterial("invalid"))
    }
}
