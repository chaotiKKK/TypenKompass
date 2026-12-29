package de.typenkompass.app.data

enum class Confidence(val label: String, val explanation: String) {
    HOCH(
        label = "Hoch",
        explanation = "Deine Antworten zeigen in eine klare Richtung. Mehrere Achsen stützen denselben Typ."
    ),
    MITTEL(
        label = "Mittel",
        explanation = "Dein Profil ist erkennbar, aber nicht in jeder Hinsicht eindeutig."
    ),
    NIEDRIG(
        label = "Niedrig",
        explanation = "Mehrere Typen liegen nah beieinander. Lies die Alternativen bewusst mit."
    )
}

enum class Quality(val label: String) {
    GUT("Gut"),
    AKZEPTABEL("Akzeptabel"),
    EINGESCHRAENKT("Eingeschränkt")
}

enum class Clarity(val label: String) {
    KLAR("Klar"),
    MODERAT("Moderat"),
    KNAPP("Knapp")
}

data class TypeLikelihood(
    val code: String,
    val probability: Double
)

data class TestResult(
    val id: String,
    val completedAt: Long,
    val durationSeconds: Int,
    val typeCode: String,
    val stabilityCode: String,
    /** Percent toward E, N, T and J. */
    val dimensionScores: Map<String, Double>,
    /** Percent for openness, conscientiousness, extraversion, agreeableness and emotional stability. */
    val bigFive: Map<String, Double>,
    /** Within-person consistency index (0..1) for each of the nine scales, keyed by construct.key. */
    val consistencies: Map<String, Double>,
    val meanConsistency: Double,
    val topTypes: List<TypeLikelihood>,
    val confidence: Confidence,
    val quality: Quality,
    val flags: List<String>,
    val modeShare: Double,
    val answersCount: Int
) {
    val topProbability: Double get() = topTypes.firstOrNull()?.probability ?: 0.0

    val fullTypeLabel: String
        get() = when (stabilityCode) {
            "A/T" -> "$typeCode · A/T"
            else -> "$typeCode-$stabilityCode"
        }

    val stabilityLabel: String
        get() = when (stabilityCode) {
            "A" -> "Gelassen (A)"
            "T" -> "Reaktiv (T)"
            else -> "Ausgeglichen (A/T)"
        }
}

data class ActiveSession(
    val answers: List<Int>,
    val currentIndex: Int,
    val startedAt: Long
) {
    val answeredCount: Int get() = answers.count { it in 1..5 }
}
