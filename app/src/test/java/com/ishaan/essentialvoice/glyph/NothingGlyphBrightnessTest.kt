package com.ishaan.essentialvoice.glyph

import com.ishaan.essentialvoice.Prefs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NothingGlyphBrightnessTest {

    @Test
    fun normalizeAcceptsLowMedHighAliases() {
        assertEquals(Prefs.GLYPH_BRIGHTNESS_MIN, Prefs.normalizeGlyphBrightness("low"))
        assertEquals(Prefs.GLYPH_BRIGHTNESS_MIN, Prefs.normalizeGlyphBrightness("min"))
        assertEquals(Prefs.GLYPH_BRIGHTNESS_MED, Prefs.normalizeGlyphBrightness("medium"))
        assertEquals(Prefs.GLYPH_BRIGHTNESS_MED, Prefs.normalizeGlyphBrightness("med"))
        assertEquals(Prefs.GLYPH_BRIGHTNESS_MAX, Prefs.normalizeGlyphBrightness("high"))
        assertEquals(Prefs.GLYPH_BRIGHTNESS_MAX, Prefs.normalizeGlyphBrightness("max"))
        assertEquals(Prefs.GLYPH_BRIGHTNESS_MAX, Prefs.normalizeGlyphBrightness(null))
    }

    @Test
    fun labelsMatchLowMediumHigh() {
        assertEquals("Low", Prefs.glyphBrightnessLabel(Prefs.GLYPH_BRIGHTNESS_MIN))
        assertEquals("Medium", Prefs.glyphBrightnessLabel(Prefs.GLYPH_BRIGHTNESS_MED))
        assertEquals("High", Prefs.glyphBrightnessLabel(Prefs.GLYPH_BRIGHTNESS_MAX))
    }

    @Test
    fun brightnessProfilesScaleStrictlyFromLowToHigh() {
        val low = NothingGlyphController.profileFor(Prefs.GLYPH_BRIGHTNESS_MIN)
        val med = NothingGlyphController.profileFor(Prefs.GLYPH_BRIGHTNESS_MED)
        val high = NothingGlyphController.profileFor(Prefs.GLYPH_BRIGHTNESS_MAX)

        assertTrue(low.dim < low.activeBase && low.activeBase < low.default && low.default < low.max)
        assertTrue(med.dim < med.activeBase && med.activeBase < med.default && med.default < med.max)
        assertTrue(high.dim < high.activeBase && high.activeBase < high.default && high.default < high.max)

        assertTrue(low.max < med.max && med.max < high.max)
        assertTrue(low.activeBase < med.activeBase && med.activeBase < high.activeBase)
        assertTrue(low.default < med.default && med.default < high.default)
        assertTrue(low.dim < med.dim && med.dim < high.dim)
        assertTrue(high.activeBase > med.max)
        assertTrue(high.max <= NothingGlyphController.MAX_BRIGHTNESS)
    }

    @Test
    fun normalSpeechInHighModeExceedsMediumMax() {
        val high = NothingGlyphController.profileFor(Prefs.GLYPH_BRIGHTNESS_MAX)
        val med = NothingGlyphController.profileFor(Prefs.GLYPH_BRIGHTNESS_MED)
        val speech = NothingGlyphController.computeVoiceResponse(
            rawLevel = 0.12f,
            prevSmoothed = 0f,
            profile = high,
        )
        assertTrue(speech.brightness > med.max)
        assertTrue(speech.brightness >= 3200)
        assertTrue(speech.litArcCount >= 10)
    }
}
