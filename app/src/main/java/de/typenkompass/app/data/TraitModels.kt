package de.typenkompass.app.data

data class TypeProfile(
    val code: String,
    val archetype: String,
    val tagline: String,
    val overview: String,
    val strengths: List<String>,
    val growth: List<String>,
    val work: String,
    val relationships: String,
    val stress: String
)

object TypeProfiles {
    val all: Map<String, TypeProfile> by lazy {
        (AnalystProfiles.list + DiplomatProfiles.list + SentinelProfiles.list + ExplorerProfiles.list)
            .associateBy { it.code }
    }

    operator fun get(code: String): TypeProfile = all[code] ?: all.getValue("INFJ")
}

/** The four bipolar preference axes behind the 16-type code. */
enum class PreferenceAxis(
    val key: String,
    val title: String,
    val leftCode: String,
    val leftName: String,
    val leftDescription: String,
    val rightCode: String,
    val rightName: String,
    val rightDescription: String
) {
    ENERGY(
        key = "energy",
        title = "Energie & Fokus",
        leftCode = "I",
        leftName = "Introversion",
        leftDescription = "Du lädst in der Stille auf und sortierst deine Gedanken am liebsten für dich.",
        rightCode = "E",
        rightName = "Extraversion",
        rightDescription = "Du lädst im Austausch auf und entwickelst Ideen gern im Gespräch."
    ),
    INFORMATION(
        key = "information",
        title = "Wahrnehmung & Information",
        leftCode = "S",
        leftName = "Sensorik",
        leftDescription = "Du vertraust auf konkrete Fakten, Erfahrung und das, was direkt vor dir liegt.",
        rightCode = "N",
        rightName = "Intuition",
        rightDescription = "Du liest Muster, Zusammenhänge und Möglichkeiten zwischen den Zeilen."
    ),
    DECISIONS(
        key = "decisions",
        title = "Entscheidung & Urteil",
        leftCode = "F",
        leftName = "Fühlen",
        leftDescription = "Du entscheidest mit Blick auf Werte, Mitgefühl und die Wirkung auf Menschen.",
        rightCode = "T",
        rightName = "Denken",
        rightDescription = "Du entscheidest mit Blick auf Logik, Konsistenz und sachliche Kriterien."
    ),
    LIFESTYLE(
        key = "lifestyle",
        title = "Lebensstil & Planung",
        leftCode = "P",
        leftName = "Flexibel",
        leftDescription = "Du bleibst gern offen, spontan und anpassungsfähig.",
        rightCode = "J",
        rightName = "Planend",
        rightDescription = "Du strukturierst gern, planst voraus und bringst Dinge zum Abschluss."
    );

    /** [rightPercent] is the share of answers toward the right-hand pole. */
    fun chosenCode(rightPercent: Double): String = if (rightPercent >= 50.0) rightCode else leftCode

    fun chosenName(rightPercent: Double): String = if (rightPercent >= 50.0) rightName else leftName

    fun chosenDescription(rightPercent: Double): String =
        if (rightPercent >= 50.0) rightDescription else leftDescription

    fun clarity(rightPercent: Double): Clarity = when {
        kotlin.math.abs(rightPercent - 50.0) >= 18.0 -> Clarity.KLAR
        kotlin.math.abs(rightPercent - 50.0) >= 7.0 -> Clarity.MODERAT
        else -> Clarity.KNAPP
    }
}

/** The five broad traits shown in the Big Five profile. */
enum class BigFiveTrait(
    val key: String,
    val title: String,
    val highLabel: String,
    val midLabel: String,
    val lowLabel: String,
    val highText: String,
    val midText: String,
    val lowText: String
) {
    OPENNESS(
        key = "openness",
        title = "Offenheit",
        highLabel = "Ausgeprägt",
        midLabel = "Mittel",
        lowLabel = "Gering",
        highText = "Du suchst neue Ideen, Eindrücke und ungewöhnliche Perspektiven.",
        midText = "Du bist neuen Erfahrungen gegenüber offen, bleibst aber auch gern beim Bewährten.",
        lowText = "Du bevorzugst Konkretes, Bewährtes und klare praktische Erfahrungen."
    ),
    CONSCIENTIOUSNESS(
        key = "conscientiousness",
        title = "Gewissenhaftigkeit",
        highLabel = "Ausgeprägt",
        midLabel = "Mittel",
        lowLabel = "Gering",
        highText = "Du arbeitest planvoll, sorgfältig und zuverlässig.",
        midText = "Du kannst strukturiert arbeiten, bleibst aber flexibel, wenn es darauf ankommt.",
        lowText = "Du arbeitest eher spontan und flexibel; starre Abläufe kosten dich unnötig Kraft."
    ),
    EXTRAVERSION(
        key = "extraversion",
        title = "Extraversion",
        highLabel = "Ausgeprägt",
        midLabel = "Mittel",
        lowLabel = "Gering",
        highText = "Du ziehst Energie aus Austausch, Tempo und Gesellschaft.",
        midText = "Du wechselst gern zwischen lebhaften und ruhigen Momenten.",
        lowText = "Du arbeitest und denkst gern konzentriert und eher zurückhaltend."
    ),
    AGREEABLENESS(
        key = "agreeableness",
        title = "Verträglichkeit",
        highLabel = "Ausgeprägt",
        midLabel = "Mittel",
        lowLabel = "Gering",
        highText = "Du suchst Ausgleich, Mitgefühl und gemeinsame Lösungen.",
        midText = "Du bist entgegenkommend, kannst aber auch klar widersprechen.",
        lowText = "Du sagst direkt deine Meinung und stellst sachliche Klarheit über Harmonie."
    ),
    STABILITY(
        key = "stability",
        title = "Emotionale Stabilität",
        highLabel = "Ausgeprägt",
        midLabel = "Mittel",
        lowLabel = "Gering",
        highText = "Du bleibst unter Druck meist ruhig und erholst dich schnell von Ärger.",
        midText = "Du reagierst auf Belastung, findest aber meist einen Weg zurück in die Balance.",
        lowText = "Du nimmst Spannungen stark wahr und brauchst bewusste Wege zur Regulation."
    );

    fun band(percent: Double): Int = when {
        percent >= 65.0 -> 1
        percent <= 35.0 -> -1
        else -> 0
    }

    fun labelFor(percent: Double): String = when (band(percent)) {
        1 -> highLabel
        -1 -> lowLabel
        else -> midLabel
    }

    fun textFor(percent: Double): String = when (band(percent)) {
        1 -> highText
        -1 -> lowText
        else -> midText
    }
}
