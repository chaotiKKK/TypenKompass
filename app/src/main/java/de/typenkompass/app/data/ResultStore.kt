package de.typenkompass.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** Minimal storage seam so persistence can be tested without Android framework classes. */
interface KeyValueStore {
    fun getString(key: String): String?
    fun putString(key: String, value: String)
    fun remove(key: String)
}

private const val PREFS_NAME = "typenkompass_store"

private class SharedPreferencesStore(context: Context) : KeyValueStore {
    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun getString(key: String): String? = prefs.getString(key, null)

    override fun putString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    override fun remove(key: String) {
        prefs.edit().remove(key).apply()
    }
}

/**
 * Local-only persistence using SharedPreferences and JSON. Nothing leaves the device.
 * All reads validate their input: corrupt history entries are dropped, corrupt active sessions
 * are ignored instead of being silently rewritten or crashing.
 */
class ResultStore(private val storage: KeyValueStore) {

    constructor(context: Context) : this(SharedPreferencesStore(context))

    fun loadHistory(): List<TestResult> {
        val raw = storage.getString(KEY_HISTORY) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    runCatching { resultFromJson(obj) }.getOrNull()?.let { add(it) }
                }
            }
                .sortedByDescending { it.completedAt }
                .distinctBy { it.id }
                .take(MAX_HISTORY)
        } catch (_: JSONException) {
            emptyList()
        }
    }

    fun saveResult(result: TestResult) {
        val updated = (listOf(result) + loadHistory().filterNot { it.id == result.id }).take(MAX_HISTORY)
        writeHistory(updated)
    }

    fun deleteResult(id: String) {
        writeHistory(loadHistory().filterNot { it.id == id })
    }

    fun clearHistory() {
        storage.remove(KEY_HISTORY)
    }

    fun historyAsJson(): String = historyArray(loadHistory()).toString(2)

    fun loadActive(itemCount: Int): ActiveSession? {
        if (itemCount <= 0) return null
        val raw = storage.getString(KEY_ACTIVE) ?: return null
        return try {
            val obj = JSONObject(raw)
            val answersArray = obj.optJSONArray("answers") ?: return null
            if (answersArray.length() != itemCount) return null
            val answers = ArrayList<Int>(itemCount)
            for (index in 0 until itemCount) {
                val value = answersArray.opt(index)
                if (value !is Int || value !in 0..5) return null
                answers.add(value)
            }
            if (answers.none { it in 1..5 }) return null
            val startedAt = (obj.opt("startedAt") as? Number)?.toLong() ?: return null
            if (startedAt <= 0L) return null

            // Keep the stored reading position (for example while reviewing) when it is valid.
            // Missing or damaged positions fall back to the first unanswered question.
            val firstOpen = answers.indexOfFirst { it !in 1..5 }
                .takeIf { it >= 0 } ?: answers.lastIndex
            val storedIndex = (obj.opt("currentIndex") as? Int)
                ?.takeIf { it in answers.indices } ?: firstOpen
            ActiveSession(answers, storedIndex, startedAt)
        } catch (_: JSONException) {
            null
        }
    }

    fun saveActive(session: ActiveSession) {
        val obj = JSONObject()
            .put("answers", JSONArray(session.answers))
            .put("currentIndex", session.currentIndex)
            .put("startedAt", session.startedAt)
        storage.putString(KEY_ACTIVE, obj.toString())
    }

    fun clearActive() {
        storage.remove(KEY_ACTIVE)
    }

    private fun writeHistory(results: List<TestResult>) {
        storage.putString(KEY_HISTORY, historyArray(results).toString())
    }

    private fun historyArray(results: List<TestResult>): JSONArray {
        val array = JSONArray()
        results.forEach { array.put(resultToJson(it)) }
        return array
    }

    private fun resultToJson(result: TestResult): JSONObject {
        val obj = JSONObject()
            .put("id", result.id)
            .put("completedAt", result.completedAt)
            .put("durationSeconds", result.durationSeconds)
            .put("typeCode", result.typeCode)
            .put("stabilityCode", result.stabilityCode)
            .put("dimensionScores", mapToJson(result.dimensionScores))
            .put("bigFive", mapToJson(result.bigFive))
            .put("consistencies", mapToJson(result.consistencies))
            .put("meanConsistency", result.meanConsistency)
            .put("confidence", result.confidence.name)
            .put("quality", result.quality.name)
            .put("flags", JSONArray(result.flags))
            .put("modeShare", result.modeShare)
            .put("answersCount", result.answersCount)
        val topArray = JSONArray()
        result.topTypes.forEach { top ->
            topArray.put(JSONObject().put("code", top.code).put("probability", top.probability))
        }
        obj.put("topTypes", topArray)
        return obj
    }

    private fun resultFromJson(obj: JSONObject): TestResult {
        val id = obj.getString("id").also { require(it.isNotBlank()) { "Blank result id" } }
        val completedAt = obj.getLong("completedAt").also { require(it > 0L) { "Invalid completion time" } }
        val durationSeconds = obj.getInt("durationSeconds").also { require(it >= 0) { "Invalid duration" } }
        val typeCode = obj.getString("typeCode").also {
            require(it in TypeProfiles.all) { "Unknown type code: $it" }
        }
        val stabilityCode = obj.getString("stabilityCode").also {
            require(it in STABILITY_CODES) { "Unknown stability code: $it" }
        }
        val dimensionScores = requireScoreMap(
            obj,
            "dimensionScores",
            PreferenceAxis.entries.map { it.key },
            0.0..100.0
        )
        val bigFive = requireScoreMap(
            obj,
            "bigFive",
            BigFiveTrait.entries.map { it.key },
            0.0..100.0
        )
        val consistencies = requireScoreMap(
            obj,
            "consistencies",
            Construct.entries.map { it.key },
            0.0..1.0
        )
        val meanConsistency = obj.getDouble("meanConsistency").also {
            require(it.isFinite() && it in 0.0..1.0) { "Invalid mean consistency" }
        }
        val confidence = enumValueOrNull<Confidence>(obj.getString("confidence"))
            ?: throw JSONException("Unknown confidence")
        val quality = enumValueOrNull<Quality>(obj.getString("quality"))
            ?: throw JSONException("Unknown quality")

        val topArray = obj.getJSONArray("topTypes")
        val topTypes = buildList {
            for (i in 0 until topArray.length()) {
                val top = topArray.getJSONObject(i)
                val code = top.getString("code")
                require(code in TypeProfiles.all) { "Unknown top type: $code" }
                val probability = top.getDouble("probability")
                require(probability.isFinite() && probability in 0.0..1.0) { "Invalid probability" }
                add(TypeLikelihood(code, probability))
            }
        }
        require(
            topTypes.isNotEmpty() && topTypes.map { it.code }.distinct().size == topTypes.size
        ) { "Invalid top types" }

        val flagsArray = obj.getJSONArray("flags")
        val flags = buildList {
            for (i in 0 until flagsArray.length()) add(flagsArray.getString(i))
        }
        val modeShare = obj.getDouble("modeShare").also {
            require(it.isFinite() && it in 0.0..1.0) { "Invalid mode share" }
        }
        val answersCount = obj.getInt("answersCount").also { require(it > 0) { "Invalid answer count" } }

        return TestResult(
            id = id,
            completedAt = completedAt,
            durationSeconds = durationSeconds,
            typeCode = typeCode,
            stabilityCode = stabilityCode,
            dimensionScores = dimensionScores,
            bigFive = bigFive,
            consistencies = consistencies,
            meanConsistency = meanConsistency,
            topTypes = topTypes,
            confidence = confidence,
            quality = quality,
            flags = flags,
            modeShare = modeShare,
            answersCount = answersCount
        )
    }

    private fun requireScoreMap(
        obj: JSONObject,
        field: String,
        keys: List<String>,
        range: ClosedFloatingPointRange<Double>
    ): Map<String, Double> {
        val mapObj = obj.getJSONObject(field)
        return keys.associateWith { key ->
            val value = mapObj.getDouble(key)
            require(value.isFinite() && value in range) { "$field.$key out of range: $value" }
            value
        }
    }

    private fun mapToJson(map: Map<String, Double>): JSONObject {
        val obj = JSONObject()
        map.forEach { (key, value) -> obj.put(key, value) }
        return obj
    }

    private inline fun <reified T : Enum<T>> enumValueOrNull(name: String): T? =
        enumValues<T>().firstOrNull { it.name == name }

    companion object {
        internal const val KEY_HISTORY = "history_v1"
        internal const val KEY_ACTIVE = "active_v1"
        const val MAX_HISTORY = 50
        private val STABILITY_CODES = setOf("A", "T", "A/T")
    }
}
