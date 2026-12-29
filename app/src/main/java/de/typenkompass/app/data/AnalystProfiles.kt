package de.typenkompass.app.data

object AnalystProfiles {
    val list: List<TypeProfile> = listOf(
        TypeProfile(
            code = "INTJ",
            archetype = "Der Architekt",
            tagline = "Unabhängiger Denker mit klarem Blick für Systeme und langfristige Ziele.",
            overview = "Du denkst gern mehrere Schritte voraus und erkennst schnell, wie Dinge zusammenhängen. " +
                "Du triffst Entscheidungen eher aus der Distanz und nach inneren Maßstäben, statt dich von Erwartungen leiten zu lassen. " +
                "Nähe ist dir wichtig, entsteht aber langsam und über Substanz.",
            strengths = listOf(
                "Strategisches Denken",
                "Unabhängiges Urteil",
                "Hohe Problemlösefähigkeit",
                "Verlässlichkeit bei eigenen Vorhaben"
            ),
            growth = listOf(
                "Gefühle früher mitteilen, statt sie erst fertig zu analysieren",
                "Zwischenmenschliche Signale bewusst mitprüfen",
                "Perfektionismus dort lockern, wo ein guter Entwurf genügt"
            ),
            work = "Du arbeitest am besten an komplexen Fragen mit Gestaltungsspielraum und klaren Zielen. " +
                "Enge Kontrolle oder unnötige Meetings kosten dich mehr Energie als schwierige Probleme.",
            relationships = "Du zeigst Zuneigung durch Aufmerksamkeit, Verlässlichkeit und ehrliche Gespräche. " +
                "Dein Gegenüber profitiert davon, wenn du Nähe auch direkt benennst.",
            stress = "Unter Dauerstress ziehst du dich innerlich zurück und wirkst kälter als gemeint. " +
                "Kleine Pausen mit körperlicher Bewegung helfen, den Kopf wieder zu entlasten."
        ),
        TypeProfile(
            code = "INTP",
            archetype = "Der Logiker",
            tagline = "Neugieriger Denker, der Ideen von Grund auf verstehen will.",
            overview = "Du willst Dingen auf den Grund gehen und prüfst gern, ob eine Erklärung wirklich hält. " +
                "Statt vorschnell Stellung zu nehmen, spielst du Möglichkeiten durch und suchst das stimmigste Modell. " +
                "Soziale Konventionen sind dir weniger wichtig als Ehrlichkeit und geistige Freiheit.",
            strengths = listOf(
                "Analytische Schärfe",
                "Originalität",
                "Unabhängigkeit",
                "Offenheit für neue Erklärungen"
            ),
            growth = listOf(
                "Gedanken früher in Taten übersetzen",
                "Gefühle als Information ernst nehmen, nicht nur als Störfaktor",
                "Entscheidungen auch bei unvollständigen Informationen treffen"
            ),
            work = "Du blühst bei offenen, komplexen Problemen auf, die du selbst durchdringen darfst. " +
                "Klare Absprachen und Fristen helfen dir, Ideen auch zu Ende zu bringen.",
            relationships = "Du bist treu, unkompliziert und gesprächsbereit, wenn dich ein Thema wirklich interessiert. " +
                "Nähe braucht bei dir Offenheit ohne Rollenspiel.",
            stress = "Unter Druck verkriechst du dich in Analyse oder ziehst dich zurück. " +
                "Bewegung, Schlaf und ein Gespräch mit vertrauten Menschen bringen dich aus dem Grübeln."
        ),
        TypeProfile(
            code = "ENTJ",
            archetype = "Der Stratege",
            tagline = "Entschlossener Gestalter, der Ziele in Struktur und Tempo übersetzt.",
            overview = "Du denkst in Zielen und Wegen dorthin und übernimmst gern Verantwortung, wenn etwas ins Stocken gerät. " +
                "Du entscheidest zügig, forderst Klarheit und erwartest auch von anderen Einsatz. " +
                "Kritik ist für dich weniger ein Angriff als ein Werkzeug zur Verbesserung.",
            strengths = listOf(
                "Zielklarheit",
                "Entscheidungsstärke",
                "Organisationstalent",
                "Verantwortungsbewusstsein"
            ),
            growth = listOf(
                "Zuhören, bevor du die Lösung vorgibst",
                "Pausen und eigene Schwäche zulassen",
                "Menschen nach ihren Stärken einsetzen statt nach ihrem Tempo"
            ),
            work = "Du arbeitest am besten mit Gestaltungsspielraum, klaren Zielen und Verantwortung. " +
                "Aufgaben ohne sichtbaren Fortschritt ermüden dich.",
            relationships = "Du bist loyal, schützend und packst mit an. " +
                "Achte darauf, dass Nähe nicht zu einer weiteren Aufgabe wird.",
            stress = "Stress macht dich noch kontrollierender und schneller im Urteil. " +
                "Bewusste Erholung ohne Leistungsziel ist für dich kein Luxus."
        ),
        TypeProfile(
            code = "ENTP",
            archetype = "Der Debattierer",
            tagline = "Findiger Ideengeber, der Grenzen gern hinterfragt.",
            overview = "Du liebst es, Dinge aus neuen Winkeln zu drehen und bestehende Annahmen zu testen. " +
                "Im Gespräch entstehen deine besten Ideen, und Widerspruch reizt dich mehr, als er dich abschreckt. " +
                "Routine hältst du nur aus, wenn sie dir genug Freiheit lässt.",
            strengths = listOf(
                "Ideenreichtum",
                "Schnelle Auffassungsgabe",
                "Mut zum Widerspruch",
                "Flexibles Denken"
            ),
            growth = listOf(
                "Ideen konsequent zu Ende führen",
                "Andere nicht nur rhetorisch, sondern auch emotional erreichen",
                "Routine als Basis für Freiheit nutzen"
            ),
            work = "Du passt in Felder, in denen du Neues entwickeln, verhandeln und ausprobieren darfst. " +
                "Wechselnde Projekte halten dich wach.",
            relationships = "Du bringst Leichtigkeit, Witz und überraschende Perspektiven ein. " +
                "Verlässlichkeit im Alltag zeigt dem anderen, dass es dir ernst ist.",
            stress = "Unter Stress wirst du unruhig, widerspenstig oder springst zwischen Themen. " +
                "Erst eine Nacht darüber schlafen, dann umbauen."
        )
    )
}
