package xyz.yuuki.novafin

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StyleTest {
    @Test
    fun liquidGlassIsTheDefaultWhereItCanBeDrawn() {
        assertTrue(usesGlass(null, 33))
        assertFalse(usesGlass(null, 32))
    }

    @Test
    fun aPickedStyleStaysButOldAndroidsAreAlwaysClassic() {
        assertFalse(usesGlass(STYLE_CLASSIC, 37))
        assertTrue(usesGlass(STYLE_GLASS, 37))
        // Restored from a newer phone's backup.
        assertFalse(usesGlass(STYLE_GLASS, 30))
    }
}
