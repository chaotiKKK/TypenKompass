package de.typenkompass.app

import de.typenkompass.app.data.Clarity
import de.typenkompass.app.data.Confidence
import de.typenkompass.app.data.Construct
import de.typenkompass.app.data.ItemBank
import de.typenkompass.app.data.PreferenceAxis
import de.typenkompass.app.data.Quality
import de.typenkompass.app.domain.Scoring
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class ScoringTest {

    /** Builds raw answers (1..5) that produce [keyedValue] after reverse-keying for the selected item. */
    private fun answersFor(keyedValue: (de.typenkompass.app.data.Item) -> Int): List<Int> =
        ItemBank.items.map { item ->
            val target = keyedValue(item).coerceIn(1, 5)
            if (item.keyed == 1) target else 6 - target
        }

    private fun score(
        answers: List<Int>,
        durationSeconds: Int = 600
    ) = Scoring.score(
        answers = answers,
        durationSeconds = durationSeconds,
        id = "test-id",
        completedAt = 1_700_000_000_000L
    )

    @Test
    fun `consistency index behaves as documented`() {
        assertEquals(1.0, Scoring.consistencyIndex(listOf(4, 4, 4, 4)), 1e-9)
        assertEquals(0.0, Scoring.consistencyIndex(listOf(1, 5, 1, 5)), 1e-9)
        assertEquals(0.75, Scoring.consistencyIndex(listOf(4, 5, 4, 5)), 1e-9)
        assertEquals(0.0, Scoring.consistencyIndex(emptyList()), 1e-9)
    }

    @Test
    fun `all strongly keyed answers produce ENTJ with high confidence and good quality`() {
        val result = score(answersFor { 5 })

        assertEquals("ENTJ", result.typeCode)
        assertEquals("T", result.stabilityCode)
        assertEquals("ENTJ-T", result.fullTypeLabel)
        assertEquals(100.0, result.dimensionScores.getValue("energy"), 1e-9)
        assertEquals(100.0, result.dimensionScores.getValue("information"), 1e-9)
        assertEquals(100.0, result.dimensionScores.getValue("decisions"), 1e-9)
        assertEquals(100.0, result.dimensionScores.getValue("lifestyle"), 1e-9)
        assertEquals(0.0, result.bigFive.getValue("stability"), 1e-9)
        assertEquals(1.0, result.meanConsistency, 1e-9)
        assertTrue(result.topProbability > 0.75)
        assertEquals("ENTJ", result.topTypes.first().code)
        assertEquals(Confidence.HOCH, result.confidence)
        assertEquals(Quality.GUT, result.quality)
        assertEquals(listOf("Keine auffälligen Antwortmuster erkannt."), result.flags)
        assertEquals(90, result.answersCount)
        assertEquals("test-id", result.id)
    }

    @Test
    fun `opposite keying mirrors percentages and flips type`() {
        val result = score(answersFor { 1 })

        assertEquals("ISFP", result.typeCode)
        assertEquals("A", result.stabilityCode)
        assertEquals("ISFP-A", result.fullTypeLabel)
        result.dimensionScores.values.forEach { assertEquals(0.0, it, 1e-9) }
        result.bigFive.filterKeys { it != "stability" }.values.forEach { assertEquals(0.0, it, 1e-9) }
        assertEquals(100.0, result.bigFive.getValue("stability"), 1e-9)
        assertEquals(1.0, result.meanConsistency, 1e-9)
        assertEquals("ISFP", result.topTypes.first().code)
        assertEquals(Confidence.HOCH, result.confidence)
        assertEquals(Quality.GUT, result.quality)
    }

    @Test
    fun `INFJ pattern is coded correctly and keeps a balanced stability label`() {
        val result = score(
            answersFor { item ->
                when (item.construct) {
                    Construct.ENERGY -> 1
                    Construct.INFORMATION -> 5
                    Construct.DECISIONS -> 1
                    Construct.LIFESTYLE -> 5
                    else -> 3
                }
            }
        )

        assertEquals("INFJ", result.typeCode)
        assertEquals("A/T", result.stabilityCode)
        assertEquals("INFJ · A/T", result.fullTypeLabel)
        assertEquals(0.0, result.dimensionScores.getValue("energy"), 1e-9)
        assertEquals(100.0, result.dimensionScores.getValue("information"), 1e-9)
        assertEquals(0.0, result.dimensionScores.getValue("decisions"), 1e-9)
        assertEquals(100.0, result.dimensionScores.getValue("lifestyle"), 1e-9)
        assertEquals(50.0, result.bigFive.getValue("stability"), 1e-9)
        assertEquals("INFJ", result.topTypes.first().code)
        assertTrue(result.topProbability > 0.75)
        assertEquals(Confidence.HOCH, result.confidence)
        assertEquals(1.0, result.consistencies.getValue("openness"), 1e-9)
        assertEquals(0, result.flags.count { it.contains("Skalen") })
    }

    @Test
    fun `neutral answers sit at the midpoint and flag low confidence`() {
        val result = score(answersFor { 3 })

        result.dimensionScores.values.forEach { assertEquals(50.0, it, 1e-9) }
        assertEquals(50.0, result.bigFive.getValue("stability"), 1e-9)
        assertEquals("ENTJ", result.typeCode)
        assertEquals("A/T", result.stabilityCode)
        assertEquals(Confidence.NIEDRIG, result.confidence)
        assertEquals(16, result.topTypes.size)
        assertEquals("ENTJ", result.topTypes.first().code)
        result.topTypes.forEach { assertEquals(0.0625, it.probability, 1e-9) }
        assertTrue(result.flags.any { it.contains("nahe der Mitte") })
        assertTrue(result.flags.any { it.contains("identische Antworten") })
        assertEquals(Quality.EINGESCHRAENKT, result.quality)
        assertEquals(1.0, result.modeShare, 1e-9)
    }

    @Test
    fun `moderately strong answers give medium confidence`() {
        val result = score(answersFor { 4 })

        assertEquals(75.0, result.dimensionScores.getValue("energy"), 1e-9)
        assertEquals("ENTJ", result.typeCode)
        assertEquals("T", result.stabilityCode)
        assertEquals("ENTJ-T", result.fullTypeLabel)
        assertEquals(0.414, result.topProbability, 0.002)
        assertEquals(Confidence.MITTEL, result.confidence)
        assertEquals(Quality.GUT, result.quality)
        assertFalse(result.flags.any { it.contains("identische Antworten") })
        assertTrue(result.flags.any { it.contains("Keine auffälligen") })
    }

    @Test
    fun `same raw answer on every item is detected as straight-lining`() {
        val result = score(List(ItemBank.totalCount) { 3 })

        assertEquals(1.0, result.modeShare, 1e-9)
        assertTrue(result.flags.any { it.contains("identische Antworten") })
        assertEquals(Quality.EINGESCHRAENKT, result.quality)
        assertEquals(1.0, result.meanConsistency, 1e-9)
    }

    @Test
    fun `fast completion is flagged and lowers quality`() {
        val result = score(answersFor { 5 }, durationSeconds = 60)

        assertTrue(result.flags.any { it.contains("Sehr schnell") })
        assertEquals(Quality.AKZEPTABEL, result.quality)
        assertEquals(Confidence.HOCH, result.confidence)
    }

    @Test
    fun `inconsistent alternating answers lower consistency and quality`() {
        val answers = ItemBank.items.indices.map { index -> if (index % 2 == 0) 1 else 5 }
        val result = score(answers)

        assertTrue(result.meanConsistency < 0.6)
        assertEquals(Quality.EINGESCHRAENKT, result.quality)
        assertTrue(result.flags.any { it.contains("Skalen weichen") })
        assertEquals(1.0, result.topTypes.sumOf { it.probability }, 1e-9)
    }

    @Test
    fun `stability label reflects emotional stability thresholds`() {
        val calm = score(
            answersFor { item -> if (item.construct == Construct.REACTIVITY) 2 else 3 }
        )
        assertEquals(75.0, calm.bigFive.getValue("stability"), 1e-9)
        assertEquals("A", calm.stabilityCode)
        assertEquals("Gelassen (A)", calm.stabilityLabel)

        val reactive = score(
            answersFor { item -> if (item.construct == Construct.REACTIVITY) 5 else 3 }
        )
        assertEquals(0.0, reactive.bigFive.getValue("stability"), 1e-9)
        assertEquals("T", reactive.stabilityCode)
        assertEquals("Reaktiv (T)", reactive.stabilityLabel)
    }

    @Test
    fun `type probabilities sum to one and cover all 16 codes`() {
        val neutral = Scoring.typeProbabilities(
            mapOf(
                "energy" to 50.0,
                "information" to 50.0,
                "decisions" to 50.0,
                "lifestyle" to 50.0
            )
        )
        assertEquals(16, neutral.map { it.code }.toSet().size)
        assertEquals(1.0, neutral.sumOf { it.probability }, 1e-9)

        val strong = Scoring.typeProbabilities(
            mapOf(
                "energy" to 100.0,
                "information" to 100.0,
                "decisions" to 100.0,
                "lifestyle" to 100.0
            )
        )
        assertEquals("ENTJ", strong.first().code)
        assertEquals(1.0, strong.sumOf { it.probability }, 1e-9)
        assertTrue(strong.zipWithNext().all { (a, b) -> a.probability >= b.probability })

        val infj = Scoring.typeProbabilities(
            mapOf(
                "energy" to 10.0,
                "information" to 90.0,
                "decisions" to 10.0,
                "lifestyle" to 90.0
            )
        )
        assertEquals("INFJ", infj.first().code)
        assertEquals(1.0, infj.sumOf { it.probability }, 1e-9)
        assertEquals(0.667, infj.first().probability, 0.003)
    }

    @Test
    fun `scoring rejects missing or out-of-range answers`() {
        var failed = false
        try {
            score(List(89) { 3 })
        } catch (_: IllegalArgumentException) {
            failed = true
        }
        assertTrue(failed)

        failed = false
        try {
            score(List(90) { if (it == 0) 6 else 3 })
        } catch (_: IllegalArgumentException) {
            failed = true
        }
        assertTrue(failed)
    }

    @Test
    fun `axis clarity and chosen pole helpers use documented thresholds`() {
        assertEquals(Clarity.KLAR, PreferenceAxis.ENERGY.clarity(68.0))
        assertEquals(Clarity.KLAR, PreferenceAxis.ENERGY.clarity(32.0))
        assertEquals(Clarity.MODERAT, PreferenceAxis.ENERGY.clarity(57.0))
        assertEquals(Clarity.MODERAT, PreferenceAxis.ENERGY.clarity(43.0))
        assertEquals(Clarity.KNAPP, PreferenceAxis.ENERGY.clarity(56.9))
        assertEquals(Clarity.KNAPP, PreferenceAxis.ENERGY.clarity(50.0))

        assertEquals("E", PreferenceAxis.ENERGY.chosenCode(50.0))
        assertEquals("I", PreferenceAxis.ENERGY.chosenCode(49.9))
        assertEquals("Extraversion", PreferenceAxis.ENERGY.chosenName(60.0))
        assertEquals("Introversion", PreferenceAxis.ENERGY.chosenName(40.0))
        assertEquals("N", PreferenceAxis.INFORMATION.chosenCode(80.0))
        assertEquals("S", PreferenceAxis.INFORMATION.chosenCode(20.0))
        assertEquals("T", PreferenceAxis.DECISIONS.chosenCode(80.0))
        assertEquals("F", PreferenceAxis.DECISIONS.chosenCode(20.0))
        assertEquals("J", PreferenceAxis.LIFESTYLE.chosenCode(80.0))
        assertEquals("P", PreferenceAxis.LIFESTYLE.chosenCode(20.0))
        assertFalse(PreferenceAxis.ENERGY.leftDescription.isBlank())
    }
}
