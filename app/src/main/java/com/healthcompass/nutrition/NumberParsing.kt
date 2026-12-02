package com.healthcompass.nutrition

/**
 * Liest eine Nährwert-Eingabe als Zahl. Akzeptiert Dezimalkomma und Dezimalpunkt sowie Leerraum
 * am Rand; leere oder ungültige Eingaben ergeben 0.0.
 */
fun parseNutrientAmount(text: String): Double =
    text.trim().replace(',', '.').toDoubleOrNull() ?: 0.0
