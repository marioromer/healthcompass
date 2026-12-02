package com.healthcompass

import android.os.Bundle
import android.text.InputType
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.MealType
import androidx.health.connect.client.records.NutritionRecord
import androidx.health.connect.client.records.metadata.Metadata
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import androidx.health.connect.client.units.grams
import androidx.health.connect.client.units.kilocalories
import androidx.lifecycle.lifecycleScope
import com.healthcompass.nutrition.parseNutrientAmount
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * Minimaler Machbarkeitstest: schreibt eine Mahlzeit als NutritionRecord nach Health Connect.
 * Ziel: prüfen, ob Samsung Health den Eintrag im Ernährungstagebuch anzeigt.
 */
class MainActivity : ComponentActivity() {

    private val permissions = setOf(
        HealthPermission.getWritePermission(NutritionRecord::class),
        HealthPermission.getReadPermission(NutritionRecord::class),
    )

    private val mealTypes = listOf(
        "Frühstück" to MealType.MEAL_TYPE_BREAKFAST,
        "Mittagessen" to MealType.MEAL_TYPE_LUNCH,
        "Abendessen" to MealType.MEAL_TYPE_DINNER,
        "Snack" to MealType.MEAL_TYPE_SNACK,
    )

    private lateinit var log: TextView
    private lateinit var name: EditText
    private lateinit var kcal: EditText
    private lateinit var protein: EditText
    private lateinit var fat: EditText
    private lateinit var carbs: EditText
    private lateinit var mealSpinner: Spinner

    private val requestPermissions =
        registerForActivityResult(PermissionController.createRequestPermissionResultContract()) { granted ->
            append(if (granted.containsAll(permissions)) "✅ Berechtigungen erteilt" else "⚠️ Nicht alle Berechtigungen erteilt: $granted")
        }

    private val client: HealthConnectClient? by lazy {
        if (HealthConnectClient.getSdkStatus(this) == HealthConnectClient.SDK_AVAILABLE)
            HealthConnectClient.getOrCreate(this) else null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(buildUi())

        val status = HealthConnectClient.getSdkStatus(this)
        append(
            when (status) {
                HealthConnectClient.SDK_AVAILABLE -> "Health Connect verfügbar."
                HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> "Health Connect muss aktualisiert werden (Play Store)."
                else -> "❌ Health Connect nicht verfügbar (Status $status)."
            }
        )
    }

    private fun buildUi(): ScrollView {
        val pad = (16 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad * 2, pad, pad)
        }
        fun field(hint: String, value: String, numeric: Boolean = true) = EditText(this).apply {
            this.hint = hint
            setText(value)
            inputType = if (numeric) InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL else InputType.TYPE_CLASS_TEXT
            root.addView(TextView(this@MainActivity).apply { text = hint })
            root.addView(this, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        }
        fun button(label: String, action: () -> Unit) = root.addView(
            Button(this).apply { text = label; setOnClickListener { action() } },
            LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT),
        )

        root.addView(TextView(this).apply { text = "HealthCompass – Test"; textSize = 22f })

        name = field("Name der Mahlzeit", "Test Cookidoo-Rezept", numeric = false)
        kcal = field("Kalorien (kcal)", "650")
        protein = field("Eiweiß (g)", "40")
        fat = field("Fett (g)", "20")
        carbs = field("Kohlenhydrate (g)", "70")

        root.addView(TextView(this).apply { text = "Mahlzeit" })
        mealSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, mealTypes.map { it.first })
            setSelection(2)
        }
        root.addView(mealSpinner)

        button("1. Berechtigungen anfragen") { requestPermissions.launch(permissions) }
        button("2. Mahlzeit eintragen") { insertMeal() }
        button("3. Ernährungseinträge der letzten 2 Tage anzeigen") { readMeals() }
        button("Meine Testeinträge löschen") { deleteOwnMeals() }

        log = TextView(this).apply { setPadding(0, pad, 0, 0); setTextIsSelectable(true) }
        root.addView(log)
        return ScrollView(this).apply { addView(root) }
    }

    private fun append(msg: String) {
        log.append("• $msg\n")
    }

    private fun EditText.num() = parseNutrientAmount(text.toString())

    private fun withClient(block: suspend (HealthConnectClient) -> Unit) {
        val c = client ?: return append("❌ Health Connect nicht verfügbar.")
        lifecycleScope.launch {
            try {
                block(c)
            } catch (e: Exception) {
                append("❌ Fehler: ${e.javaClass.simpleName}: ${e.message}")
            }
        }
    }

    private fun insertMeal() = withClient { c ->
        val end = Instant.now()
        val start = end.minus(1, ChronoUnit.MINUTES)
        val offset = ZoneId.systemDefault().rules.getOffset(end)
        val record = NutritionRecord(
            name = name.text.toString(),
            mealType = mealTypes[mealSpinner.selectedItemPosition].second,
            energy = kcal.num().kilocalories,
            protein = protein.num().grams,
            totalFat = fat.num().grams,
            totalCarbohydrate = carbs.num().grams,
            startTime = start,
            startZoneOffset = offset,
            endTime = end,
            endZoneOffset = offset,
            metadata = Metadata.manualEntry(),
        )
        val ids = c.insertRecords(listOf(record)).recordIdsList
        append("✅ Eingetragen: ${record.name} (${kcal.num()} kcal), ID ${ids.firstOrNull()}")
        append("→ Jetzt in Samsung Health unter Ernährung nachsehen.")
    }

    private fun readMeals() = withClient { c ->
        val records = c.readRecords(
            ReadRecordsRequest(
                NutritionRecord::class,
                TimeRangeFilter.after(Instant.now().minus(2, ChronoUnit.DAYS)),
            )
        ).records
        val fmt = DateTimeFormatter.ofPattern("dd.MM. HH:mm").withZone(ZoneId.systemDefault())
        append("${records.size} Ernährungseinträge in Health Connect:")
        records.forEach {
            append("  ${fmt.format(it.startTime)} | ${it.name ?: "(ohne Name)"} | ${it.energy?.inKilocalories?.toInt()} kcal | Quelle: ${it.metadata.dataOrigin.packageName}")
        }
    }

    private fun deleteOwnMeals() = withClient { c ->
        val own = c.readRecords(
            ReadRecordsRequest(NutritionRecord::class, TimeRangeFilter.after(Instant.now().minus(30, ChronoUnit.DAYS)))
        ).records.filter { it.metadata.dataOrigin.packageName == packageName }
        if (own.isEmpty()) return@withClient append("Keine eigenen Einträge gefunden.")
        c.deleteRecords(NutritionRecord::class, own.map { it.metadata.id }, emptyList())
        append("🗑️ ${own.size} eigene Testeinträge gelöscht.")
    }
}
