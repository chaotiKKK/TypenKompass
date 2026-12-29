package de.typenkompass.app.data

object ExplorerProfiles {
    val list: List<TypeProfile> = listOf(
        TypeProfile(
            code = "ISTP",
            archetype = "Der Tüftler",
            tagline = "Ruhiger Pragmatiker, der Probleme am liebsten direkt löst.",
            overview = "Du beobachtest erst, bevor du eingreifst, und hast oft schneller eine praktische Lösung als andere mit langen Erklärungen. " +
                "Du brauchst Freiheit, Abwechslung und die Möglichkeit, Dinge selbst auszuprobieren. " +
                "Gefühle zeigen sich bei dir eher in Taten als in großen Worten.",
            strengths = listOf(
                "Praktisches Geschick",
                "Ruhige Krisenfestigkeit",
                "Flexibilität",
                "Eigenständigkeit"
            ),
            growth = listOf(
                "Gefühle und Beziehungen nicht nur technisch behandeln",
                "Langfristige Ziele früher mitdenken",
                "Dich rechtzeitig melden, statt einfach zu verschwinden"
            ),
            work = "Du arbeitest gern hands-on, mit klaren Problemen und viel Eigenständigkeit. " +
                "Micromanagement und endlose Sitzungen langweilen dich.",
            relationships = "Du bist unkompliziert, humorvoll und loyal auf deine Art. " +
                "Der andere braucht manchmal mehr Worte von dir, als du von selbst gibst.",
            stress = "Unter Stress wirst du still und suchst Abstand. " +
                "Riskante Kurzschlusshandlungen vermeidest du besser, indem du erst eine Nacht abwartest."
        ),
        TypeProfile(
            code = "ISFP",
            archetype = "Der Ästhet",
            tagline = "Feinfühliger Gestalter, der im Moment lebt und Werte durch Taten zeigt.",
            overview = "Du nimmst Schönheit, Stimmungen und feine Unterschiede intensiv wahr und gestaltest gern mit Händen oder Sinn für Atmosphäre. " +
                "Du bist eher zurückhaltend, aber in dem, was dir wichtig ist, sehr klar. " +
                "Konflikte gehst du lieber leise und flexibel an.",
            strengths = listOf(
                "Ästhetisches Gespür",
                "Einfühlung",
                "Anpassungsfähigkeit",
                "Aufrichtigkeit"
            ),
            growth = listOf(
                "Unangenehme Themen nicht endlos hinausschieben",
                "Klare Grenzen setzen, statt still zu leiden",
                "Zukunftsentscheidungen nicht nur vertagen"
            ),
            work = "Du blühst auf, wenn du etwas Kreatives oder Praktisches gestalten kannst und genug Freiraum hast. " +
                "Starre Regeln und Leistungsdruck ersticken deine Motivation.",
            relationships = "Du zeigst Nähe durch Gesten, Aufmerksamkeit und gemeinsame Erlebnisse. " +
                "Sage öfter direkt, was du brauchst.",
            stress = "Unter Druck ziehst du dich zurück oder überspielst Konflikte. " +
                "Natur, Kreativität und ein klärendes Gespräch helfen dir, wieder bei dir anzukommen."
        ),
        TypeProfile(
            code = "ESTP",
            archetype = "Der Macher",
            tagline = "Mutiger Pragmatiker, der Chancen sofort ergreift.",
            overview = "Du bist wach, direkt und handlungsorientiert und fühlst dich in Situationen wohl, in denen du schnell reagieren kannst. " +
                "Neue Menschen und Herausforderungen reizen dich mehr als lange Vorausplanung. " +
                "Du lernst am besten, indem du es einfach ausprobierst.",
            strengths = listOf(
                "Tatkraft",
                "Kontaktfreude",
                "Schnelle Reaktion",
                "Pragmatisches Geschick"
            ),
            growth = listOf(
                "Erst nachdenken, dann handeln",
                "Langfristige Folgen mitdenken",
                "Auch leise Menschen zu Wort kommen lassen"
            ),
            work = "Du brauchst Tempo, Abwechslung und sichtbare Ergebnisse. " +
                "Lange Konzeptphasen ohne Umsetzung machen dich unruhig.",
            relationships = "Du bringst Schwung, Humor und Direktheit in Beziehungen. " +
                "Zuverlässigkeit im Kleinen zeigt, dass du bleibst, auch wenn es interessant wird.",
            stress = "Unter Stress wirst du impulsiv oder suchst Ablenkung. " +
                "Ein körperlicher Ausgleich und ein bewusster Stopp schützen dich vor übereilten Entscheidungen."
        ),
        TypeProfile(
            code = "ESFP",
            archetype = "Der Entertainer",
            tagline = "Lebensfroher Gestalter, der Energie, Nähe und schöne Momente in den Alltag bringt.",
            overview = "Du lebst gern im Hier und Jetzt, genießt Begegnungen und steckst andere mit deiner Energie an. " +
                "Du bist warmherzig, spontan und praktisch und merkst schnell, was die Stimmung braucht. " +
                "Zu viel Theorie und Routine dämpfen dich.",
            strengths = listOf(
                "Lebensfreude",
                "Kontaktstärke",
                "Praktische Kreativität",
                "Mitfühlende Aufmerksamkeit"
            ),
            growth = listOf(
                "Langweilige, aber wichtige Aufgaben strukturieren",
                "Bei Kritik einen Moment innehalten",
                "Nicht jeder Versuchung sofort folgen"
            ),
            work = "Du blühst auf, wo du mit Menschen zu tun hast, etwas ausprobieren oder andere begeistern kannst. " +
                "Stille Einzelarbeit über lange Zeit liegt dir weniger.",
            relationships = "Du bist zugewandt, großzügig und machst den Alltag lebendig. " +
                "Achte darauf, dass du schwierige Gespräche nicht mit Leichtigkeit überdeckst.",
            stress = "Unter Stress suchst du Zerstreuung oder wirst dünnhäutig. " +
                "Ein klärendes Gespräch und eine Pause ohne Ablenkung bringen dich zurück ins Lot."
        )
    )
}
