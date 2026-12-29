package de.typenkompass.app.data

object SentinelProfiles {
    val list: List<TypeProfile> = listOf(
        TypeProfile(
            code = "ISTJ",
            archetype = "Der Logistiker",
            tagline = "Verlässlicher Macher, der Verantwortung übernimmt und Dinge zu Ende bringt.",
            overview = "Du arbeitest planvoll, gründlich und mit einem starken Sinn für Verlässlichkeit. " +
                "Du prüfst Informationen, bevor du entscheidest, und hältst dich an Zusagen. " +
                "Neuerungen gegenüber bist du offen, wenn sie sich in der Praxis bewähren.",
            strengths = listOf(
                "Zuverlässigkeit",
                "Genauigkeit",
                "Pflichtbewusstsein",
                "Strukturierte Arbeitsweise"
            ),
            growth = listOf(
                "Spontaneität und Unsicherheit zulassen",
                "Eigene Grenzen früher anzeigen",
                "Andere Wege nicht vorschnell als falsch abtun"
            ),
            work = "Du bist besonders wertvoll, wo Verantwortung, klare Verfahren und sorgfältige Umsetzung gefragt sind. " +
                "Unklare Zuständigkeiten stressen dich.",
            relationships = "Du zeigst Zuneigung durch Verlässlichkeit und konkrete Hilfe. " +
                "Sag hin und wieder offen, was du fühlst, nicht nur, was du tust.",
            stress = "Unter Stress wirst du noch kontrollierter und stiller. " +
                "Pläne zu lockern und Hilfe anzunehmen entlastet dich mehr als noch mehr Disziplin."
        ),
        TypeProfile(
            code = "ISFJ",
            archetype = "Der Beschützer",
            tagline = "Aufmerksamer Anker, der im Hintergrund Fürsorge und Verlässlichkeit schafft.",
            overview = "Du achtest auf die kleinen Dinge, die anderen das Leben leichter machen, und erinnerst dich an Details, die sonst untergehen. " +
                "Du bist loyal, geduldig und suchst stabile Beziehungen. " +
                "Konflikte vermeidest du, solange sie nicht deine Werte verletzen.",
            strengths = listOf(
                "Fürsorglichkeit",
                "Gewissenhaftigkeit",
                "Loyalität",
                "Praktische Hilfsbereitschaft"
            ),
            growth = listOf(
                "Eigene Bedürfnisse klar äußern",
                "Nicht jede Kritik persönlich nehmen",
                "Veränderungen als Chance statt als Risiko prüfen"
            ),
            work = "Du arbeitest am besten in verlässlichen Teams, in denen du Menschen oder Abläufe unterstützen kannst. " +
                "Ungeduld und rauer Umgang verunsichern dich.",
            relationships = "Du gibst Geborgenheit und denkst mit. " +
                "Wichtig ist, dass du nicht stillschweigend erwartest, dass andere deine Mühe bemerken.",
            stress = "Bei Überlastung wirst du unsicher, grübelst viel oder kümmerst dich noch mehr um andere. " +
                "Gib Verantwortung ab und gönn dir echte Pausen."
        ),
        TypeProfile(
            code = "ESTJ",
            archetype = "Der Organisator",
            tagline = "Praktischer Leiter, der klare Abläufe schafft und Ergebnisse messbar macht.",
            overview = "Du packst Dinge gern direkt an und sorgst dafür, dass alle wissen, woran sie sind. " +
                "Du denkst pragmatisch, hältst Zusagen ein und erwartest das auch von anderen. " +
                "Deine Direktheit ist meist effizient, kann aber härter wirken, als du sie meinst.",
            strengths = listOf(
                "Durchsetzungskraft",
                "Organisationstalent",
                "Klarheit",
                "Verlässlichkeit"
            ),
            growth = listOf(
                "Meinungen anderer geduldig anhören",
                "Gefühle nicht als Umweg, sondern als Information sehen",
                "Auch mal abwarten, statt sofort zu regeln"
            ),
            work = "Du bist stark, wo Verantwortung, Struktur und sichtbare Ergebnisse gebraucht werden. " +
                "In langsamen, unklaren Prozessen wirst du ungeduldig.",
            relationships = "Du sorgst für Sicherheit und Klarheit. " +
                "Nimm dir Zeit für Gespräche ohne Ziel, damit Nähe nicht nach Tagesordnung wirkt.",
            stress = "Stress macht dich kontrollierender und lauter. " +
                "Rückzug, Bewegung und bewusstes Zuhören verhindern, dass du andere überrollst."
        ),
        TypeProfile(
            code = "ESFJ",
            archetype = "Der Gastgeber",
            tagline = "Herzlicher Verbinder, der Gemeinschaft, Hilfsbereitschaft und gute Stimmung lebt.",
            overview = "Du hast ein feines Gespür für das Klima in einer Gruppe und sorgst gern dafür, dass sich alle gesehen fühlen. " +
                "Du denkst praktisch und gemeinschaftlich, planst Feste und Hilfen oft im Voraus. " +
                "Anerkennung und Zugehörigkeit bedeuten dir viel.",
            strengths = listOf(
                "Soziale Aufmerksamkeit",
                "Organisation von Gemeinschaft",
                "Hilfsbereitschaft",
                "Praktische Zupackkraft"
            ),
            growth = listOf(
                "Kritik aushalten, ohne dich sofort angegriffen zu fühlen",
                "Eigene Meinung vor dem Gruppenkonsens prüfen",
                "Auch mal nur an dich denken"
            ),
            work = "Du blühst in Teams auf, in denen Zusammenarbeit und menschlicher Kontakt zählen. " +
                "Kalte, rein rationale Umgebungen lassen dich verkümmern.",
            relationships = "Du bist warm, präsent und kümmerst dich. " +
                "Achte darauf, dass du nicht nur gefällst, sondern auch ehrlich bleibst.",
            stress = "Unter Stress suchst du Bestätigung oder kümmerst dich übermäßig um andere. " +
                "Ein ehrliches Gespräch mit einer vertrauten Person klärt dich."
        )
    )
}
