package com.healthcompass.nutrition

import org.junit.Assert.assertEquals
import org.junit.Test

class NumberParsingTest {

    @Test
    fun `liest Dezimalkomma`() {
        assertEquals(12.5, parseNutrientAmount("12,5"), 0.0)
    }

    @Test
    fun `liest Dezimalpunkt und ignoriert Leerraum am Rand`() {
        assertEquals(650.0, parseNutrientAmount(" 650.0 "), 0.0)
    }

    @Test
    fun `leere oder ungueltige Eingabe ergibt null`() {
        assertEquals(0.0, parseNutrientAmount(""), 0.0)
        assertEquals(0.0, parseNutrientAmount("viel"), 0.0)
    }
}
