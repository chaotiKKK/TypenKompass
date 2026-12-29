package de.typenkompass.app.data

object DiplomatProfiles {
    val list: List<TypeProfile> = listOf(
        TypeProfile(
            code = "INFJ",
            archetype = "Der Sinnsucher",
            tagline = "Tiefgründiger Beobachter, der Menschen versteht und nach sinnvollem Wandel sucht.",
            overview = "Du nimmst Stimmungen und Zwischentöne schnell wahr und suchst hinter dem Offensichtlichen nach Bedeutung. " +
                "Deine Entscheidungen folgen einer inneren Werteordnung, die du nur mit wenigen teilst. " +
                "Du brauchst Tiefe statt vieler oberflächlicher Kontakte.",
            strengths = listOf(
                "Empathische Beobachtungsgabe",
                "Sinnorientierung",
                "Kreative Vision",
                "Loyalität"
            ),
            growth = listOf(
                "Erwartungen offen aussprechen, statt sie still zu hegen",
                "Perfektionismus und Selbstkritik begrenzen",
                "Konflikte früher ansprechen"
            ),
            work = "Du brauchst Arbeit, die dir sinnvoll erscheint und bei der du Menschen oder Ideen wirklich bewegen kannst. " +
                "Laute, hektische Umgebungen leeren dich schnell.",
            relationships = "Du gehst tief und aufmerksam auf andere ein. " +
                "Wichtig ist, dass du ebenso klar sagst, was du selbst brauchst.",
            stress = "Stress führt dazu, dass du dich in Sorgen um andere verlierst oder dich ganz zurückziehst. " +
                "Grenzen und körperliche Ruhe sind deine wichtigsten Schutzräume."
        ),
        TypeProfile(
            code = "INFP",
            archetype = "Der Friedensstifter",
            tagline = "Werteorientierter Idealist, der leise für Authentizität eintritt.",
            overview = "Du hast einen reichen inneren Kosmos und misst das Leben daran, ob es sich für dich stimmig anfühlt. " +
                "Du beobachtest genau, bevor du dich zeigst, und öffnest dich dann mit großer Wärme. " +
                "Harmonie ist dir wichtig, aber nicht um jeden Preis.",
            strengths = listOf(
                "Einfühlungsvermögen",
                "Starke Wertebindung",
                "Kreative Vorstellungskraft",
                "Offenheit für andere Sichtweisen"
            ),
            growth = listOf(
                "Unangenehme Dinge rechtzeitig ansprechen",
                "Ideen in realistische kleine Schritte übersetzen",
                "Selbstzweifel nicht mit Wahrheit verwechseln"
            ),
            work = "Du arbeitest gern an Aufgaben, die zu deinen Werten passen und Raum für Eigenständigkeit lassen. " +
                "Enge Hierarchien und sinnloses Tempo stressen dich.",
            relationships = "Du bist aufmerksam, treu und suchst echte Begegnung. " +
                "Du brauchst Menschen, die deine leise Art nicht als Desinteresse lesen.",
            stress = "Unter Druck ziehst du dich in Tagträume oder Grübelschleifen zurück. " +
                "Ein konkretes kleines Vorhaben hilft dir, wieder Boden zu spüren."
        ),
        TypeProfile(
            code = "ENFJ",
            archetype = "Der Mentor",
            tagline = "Charismatischer Ermöglicher, der Menschen sieht und wachsen lässt.",
            overview = "Du nimmst schnell wahr, was eine Gruppe braucht, und bringst Menschen gern miteinander in Bewegung. " +
                "Du denkst in Möglichkeiten und sprichst andere in ihren Stärken an. " +
                "Dabei übersiehst du leicht, dass auch du selbst Zuwendung brauchst.",
            strengths = listOf(
                "Einfühlsame Führung",
                "Motivationsfähigkeit",
                "Klare Kommunikation",
                "Gemeinschaftssinn"
            ),
            growth = listOf(
                "Nein sagen, ohne dich schuldig zu fühlen",
                "Eigene Bedürfnisse so ernst nehmen wie die der anderen",
                "Kritik nicht sofort als Beziehungsbruch lesen"
            ),
            work = "Du blühst auf, wenn du Menschen entwickeln, Teams verbinden oder etwas Sinnvolles aufbauen kannst. " +
                "Dauerhafte Detailarbeit ohne Kontakt zehrt an dir.",
            relationships = "Du gibst viel und schaffst Nähe fast mühelos. " +
                "Achte darauf, dass Geben und Nehmen im Gleichgewicht bleiben.",
            stress = "Stress äußert sich oft in Überverantwortung oder innerer Unruhe. " +
                "Zieh dich bewusst zurück, bevor deine Geduld aufgebraucht ist."
        ),
        TypeProfile(
            code = "ENFP",
            archetype = "Der Ideengeber",
            tagline = "Enthusiastischer Entdecker, der Menschen und Möglichkeiten verbindet.",
            overview = "Dich begeistern neue Ideen, Menschen und Perspektiven, und du teilst diese Begeisterung gern. " +
                "Du erkennst schnell Verbindungen, wo andere nur Einzelteile sehen. " +
                "Gleichzeitig brauchst du Authentizität und Spielraum, sonst fühlst du dich eingesperrt.",
            strengths = listOf(
                "Begeisterungsfähigkeit",
                "Kreativität",
                "Kontaktfreude",
                "Gespür für Möglichkeiten"
            ),
            growth = listOf(
                "Weniger anfangen, mehr abschließen",
                "Bei Rückschlägen nicht gleich das Ganze infrage stellen",
                "Alltagsroutine als Stütze akzeptieren"
            ),
            work = "Du brauchst Abwechslung, Menschen und ein Warum, das dich trägt. " +
                "Zu enge Vorgaben oder monotoner Alltag rauben dir schnell die Energie.",
            relationships = "Du bringst Wärme, Humor und Aufmerksamkeit in Beziehungen. " +
                "Wichtig ist, dass du auch unbequeme Wahrheiten nicht übergehst.",
            stress = "Unter Stress wirst du sprunghaft oder überempfindlich gegen Kritik. " +
                "Ein klärendes Gespräch und eine Nacht Schlaf ordnen deine Gedanken wieder."
        )
    )
}
