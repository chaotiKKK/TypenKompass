package de.typenkompass.app

import de.typenkompass.app.data.Construct
import de.typenkompass.app.data.ItemBank
import de.typenkompass.app.data.KeyValueStore
import de.typenkompass.app.data.TestResult
import de.typenkompass.app.domain.Scoring

internal class InMemoryKeyValueStore : KeyValueStore {
    val data = mutableMapOf<String, String>()

    override fun getString(key: String): String? = data[key]

    override fun putString(key: String, value: String) {
        data[key] = value
    }

    override fun remove(key: String) {
        data.remove(key)
    }
}

/** Builds raw answers (1..5) whose keyed value matches [preferences]. */
internal fun answersForPattern(
    preferences: Map<Construct, Int> = emptyMap(),
    neutral: Int = 3
): List<Int> = ItemBank.items.map { item ->
    val target = (preferences[item.construct] ?: neutral).coerceIn(1, 5)
    if (item.keyed == 1) target else 6 - target
}

internal fun sampleResult(
    id: String = "result-1",
    completedAt: Long = 1_700_000_000_000L,
    durationSeconds: Int = 600,
    answers: List<Int> = answersForPattern(
        mapOf(
            Construct.ENERGY to 1,
            Construct.INFORMATION to 5,
            Construct.DECISIONS to 1,
            Construct.LIFESTYLE to 5
        )
    )
): TestResult = Scoring.score(
    answers = answers,
    durationSeconds = durationSeconds,
    completedAt = completedAt,
    id = id
)
