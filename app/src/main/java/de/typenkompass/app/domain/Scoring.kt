package de.typenkompass.app.domain

import de.typenkompass.app.data.Confidence
import de.typenkompass.app.data.Construct
import de.typenkompass.app.data.Item
import de.typenkompass.app.data.ItemBank
import de.typenkompass.app.data.PreferenceAxis
import de.typenkompass.app.data.Quality
import de.typenkompass.app.data.TestResult
import de.typenkompass.app.data.TypeLikelihood
import java.util.UUID
import kotlin.math.abs
import kotlin.math.exp

/**
 * Pure scoring logic. It has no Android dependencies and is covered by JVM unit tests.
 *
 * Important honesty note: this app does NOT claim a population reliability coefficient from a single
 * respondent. It reports a transparent within-person consistency index instead.
 */
object Scoring {

    const val TYPE_SLOPE = 2.8
    const val FAST_COMPLETION_SECONDS = 180
    const val STRAIGHTLINE_FLAG = 0.75
    const val STRAIGHTLINE_DISQUALIFY = 0.80
    const val KNOWN_CLARITY_MARGIN = 7.0

    private fun sigmoid(x: Double): Double = 1.0 / (1.0 + exp(-x))

    /**
     * Within-person consistency for one scale after reverse-keying (0..1).
     * A value of 1 means all keyed answers were identical; 0 means maximal dispersion.
     * This is a heuristic response-quality indicator, not Cronbach's alpha and not a population reliability.
     */
    fun consistencyIndex(keyedValues: List<Int>): Double {
        if (keyedValues.isEmpty()) return 0.0
        val mean = keyedValues.average()
        val meanAbsDeviation = keyedValues.sumOf { abs(it - mean) } / keyedValues.size
        return (1.0 - meanAbsDeviation / 2.0).coerceIn(0.0, 1.0)
    }

    fun score(
        answers: List<Int>,
        durationSeconds: Int,
        items: List<Item> = ItemBank.items,
        completedAt: Long = System.currentTimeMillis(),
        id: String = UUID.randomUUID().toString()
    ): TestResult {
        require(answers.size == items.size) {
            "Expected ${items.size} answers, got ${answers.size}."
        }
        require(answers.all { it in ItemBank.LIKERT_MIN..ItemBank.LIKERT_MAX }) {
            "Every answer must be between ${ItemBank.LIKERT_MIN} and ${ItemBank.LIKERT_MAX}."
        }

        val keyedAnswers = items.mapIndexed { index, item ->
            if (item.keyed >= 0) answers[index] else 6 - answers[index]
        }
        val indicesByConstruct = items.indices.groupBy { items[it].construct }
        require(Construct.entries.all { indicesByConstruct.containsKey(it) }) {
            "The item set must cover all nine scales."
        }

        val percentByConstruct = mutableMapOf<Construct, Double>()
        val consistencyByConstruct = mutableMapOf<Construct, Double>()
        Construct.entries.forEach { construct ->
            val keyedValues = indicesByConstruct.getValue(construct).map { keyedAnswers[it] }
            val mean = keyedValues.average()
            percentByConstruct[construct] = (((mean - 1.0) / 4.0) * 100.0).coerceIn(0.0, 100.0)
            consistencyByConstruct[construct] = consistencyIndex(keyedValues)
        }

        val dimensionScores = mapOf(
            "energy" to percentByConstruct.getValue(Construct.ENERGY),
            "information" to percentByConstruct.getValue(Construct.INFORMATION),
            "decisions" to percentByConstruct.getValue(Construct.DECISIONS),
            "lifestyle" to percentByConstruct.getValue(Construct.LIFESTYLE)
        )

        val stability = 100.0 - percentByConstruct.getValue(Construct.REACTIVITY)
        val bigFive = mapOf(
            "openness" to percentByConstruct.getValue(Construct.OPENNESS),
            "conscientiousness" to percentByConstruct.getValue(Construct.CONSCIENTIOUSNESS),
            "extraversion" to percentByConstruct.getValue(Construct.EXTRAVERSION),
            "agreeableness" to percentByConstruct.getValue(Construct.AGREEABLENESS),
            "stability" to stability
        )

        val typeCode = typeCodeFor(dimensionScores)
        val stabilityCode = when {
            stability >= 55.0 -> "A"
            stability <= 45.0 -> "T"
            else -> "A/T"
        }

        val topTypes = typeProbabilities(dimensionScores)
        val topProbability = topTypes.first().probability
        val confidence = when {
            topProbability >= 0.60 -> Confidence.HOCH
            topProbability >= 0.35 -> Confidence.MITTEL
            else -> Confidence.NIEDRIG
        }

        val consistencies = Construct.entries.associate { it.key to consistencyByConstruct.getValue(it) }
        val meanConsistency = consistencies.values.average()
        val modeShare = answers.groupingBy { it }.eachCount().values.maxOrNull()?.toDouble()
            ?.div(answers.size) ?: 0.0
        val nearMidCount = dimensionScores.values.count { abs(it - 50.0) < KNOWN_CLARITY_MARGIN }
        val lowConsistencyCount = consistencies.values.count { it < 0.50 }

        val flags = buildList {
            if (durationSeconds < FAST_COMPLETION_SECONDS) {
                add("Sehr schnell ausgefüllt – nimm dir beim nächsten Mal mehr Zeit für die Aussagen.")
            }
            if (modeShare >= STRAIGHTLINE_FLAG) {
                add("Viele identische Antworten – prüfe, ob du die Aussagen bewusst unterschieden hast.")
            }
            if (lowConsistencyCount >= 2) {
                add("In $lowConsistencyCount von 9 Skalen weichen deine Antworten stärker voneinander ab.")
            }
            if (nearMidCount >= 2) {
                add("Mehrere Achsen liegen nahe der Mitte – dein Typ ist weniger eindeutig.")
            }
            if (isEmpty()) {
                add("Keine auffälligen Antwortmuster erkannt.")
            }
        }

        val quality = when {
            meanConsistency >= 0.72 &&
                durationSeconds >= FAST_COMPLETION_SECONDS &&
                modeShare < STRAIGHTLINE_FLAG -> Quality.GUT

            meanConsistency >= 0.55 && modeShare < STRAIGHTLINE_DISQUALIFY -> Quality.AKZEPTABEL
            else -> Quality.EINGESCHRAENKT
        }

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
            answersCount = answers.size
        )
    }

    /**
     * Model-based proximity of all 16 type codes to the four axis percentages.
     * It is a transparent logistic heuristic, not a population probability or a clinical classification.
     */
    fun typeProbabilities(dimensionScores: Map<String, Double>): List<TypeLikelihood> {
        val axes = PreferenceAxis.entries.map { it to dimensionScores.getValue(it.key) }
        val choices = axes.map { (axis, _) -> listOf(axis.leftCode, axis.rightCode) }
        val raw = mutableListOf<TypeLikelihood>()
        for (a in choices[0]) {
            for (b in choices[1]) {
                for (c in choices[2]) {
                    for (d in choices[3]) {
                        val letters = listOf(a, b, c, d)
                        var likelihood = 1.0
                        for (axisIndex in axes.indices) {
                            val (axis, percent) = axes[axisIndex]
                            val normalized = ((percent - 50.0) / 50.0).coerceIn(-1.0, 1.0)
                            val sign = if (letters[axisIndex] == axis.rightCode) 1.0 else -1.0
                            likelihood *= sigmoid(TYPE_SLOPE * sign * normalized)
                        }
                        raw += TypeLikelihood(letters.joinToString(""), likelihood)
                    }
                }
            }
        }
        val total = raw.sumOf { it.probability }
        val chosenType = typeCodeFor(dimensionScores)
        // Exact ties (for example all axes at 50 percent) put the deterministic type code first.
        return raw
            .map { it.copy(probability = it.probability / total) }
            .sortedWith(
                compareByDescending<TypeLikelihood> { it.probability }
                    .thenBy { if (it.code == chosenType) 0 else 1 }
                    .thenBy { it.code }
            )
    }

    /** Deterministic four-letter code from the four axis percentages. */
    fun typeCodeFor(dimensionScores: Map<String, Double>): String =
        PreferenceAxis.entries.joinToString("") { axis ->
            axis.chosenCode(dimensionScores.getValue(axis.key))
        }
}
