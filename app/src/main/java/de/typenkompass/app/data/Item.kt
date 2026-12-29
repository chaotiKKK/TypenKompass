package de.typenkompass.app.data

enum class ConstructKind {
    DICHOTOMY,
    BIG_FIVE
}

/**
 * Nine scales: four preference axes for the 16-type profile and five Big Five scales.
 * [REACTIVITY] measures neuroticism; the result screen shows its mirror image as emotional stability.
 */
enum class Construct(
    val key: String,
    val title: String,
    val shortTitle: String,
    val sectionQuestion: String,
    val kind: ConstructKind
) {
    ENERGY(
        key = "energy",
        title = "Energie & Fokus",
        shortTitle = "Energie",
        sectionQuestion = "Wo lädst du auf – im Austausch mit anderen oder in der Stille?",
        kind = ConstructKind.DICHOTOMY
    ),
    INFORMATION(
        key = "information",
        title = "Wahrnehmung & Information",
        shortTitle = "Information",
        sectionQuestion = "Wie nimmst du die Welt auf – über konkrete Fakten oder über Muster und Möglichkeiten?",
        kind = ConstructKind.DICHOTOMY
    ),
    DECISIONS(
        key = "decisions",
        title = "Entscheidung & Urteil",
        shortTitle = "Entscheidung",
        sectionQuestion = "Was gibt bei Entscheidungen den Ausschlag – sachliche Logik oder Werte und Mitgefühl?",
        kind = ConstructKind.DICHOTOMY
    ),
    LIFESTYLE(
        key = "lifestyle",
        title = "Lebensstil & Planung",
        shortTitle = "Lebensstil",
        sectionQuestion = "Wie gestaltest du deinen Alltag – planvoll und strukturiert oder flexibel und spontan?",
        kind = ConstructKind.DICHOTOMY
    ),
    OPENNESS(
        key = "openness",
        title = "Offenheit",
        shortTitle = "Offenheit",
        sectionQuestion = "Wie offen bist du für neue Ideen, Eindrücke und ungewöhnliche Perspektiven?",
        kind = ConstructKind.BIG_FIVE
    ),
    CONSCIENTIOUSNESS(
        key = "conscientiousness",
        title = "Gewissenhaftigkeit",
        shortTitle = "Gewissenhaftigkeit",
        sectionQuestion = "Wie sorgfältig, organisiert und zielstrebig gehst du Aufgaben an?",
        kind = ConstructKind.BIG_FIVE
    ),
    EXTRAVERSION(
        key = "extraversion",
        title = "Extraversion",
        shortTitle = "Extraversion",
        sectionQuestion = "Wie stark ziehst du Energie aus Gesellschaft, Tempo und Stimulation?",
        kind = ConstructKind.BIG_FIVE
    ),
    AGREEABLENESS(
        key = "agreeableness",
        title = "Verträglichkeit",
        shortTitle = "Verträglichkeit",
        sectionQuestion = "Wie sehr richtest du dich nach Mitgefühl, Ausgleich und Gemeinschaft?",
        kind = ConstructKind.BIG_FIVE
    ),
    REACTIVITY(
        key = "reactivity",
        title = "Emotionale Balance",
        shortTitle = "Emotionale Balance",
        sectionQuestion = "Wie leicht bringen dich Stress, Sorgen oder Kritik aus der Balance?",
        kind = ConstructKind.BIG_FIVE
    )
}

data class Item(
    val id: String,
    val text: String,
    val construct: Construct,
    /** +1 means agreement points to the first-named pole / higher trait value; -1 means reverse-keyed. */
    val keyed: Int
)

data class TestSection(
    val construct: Construct,
    val items: List<Item>
)
