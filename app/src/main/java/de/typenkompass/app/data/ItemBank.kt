package de.typenkompass.app.data

/**
 * The item bank.
 *
 * The first 40 items are original German statements for the four preference axes.
 * The following 50 items are German adaptations of the public-domain IPIP Big-Five Factor Markers
 * (Goldberg, 1992). They are not a clinical or diagnostic instrument.
 */
object ItemBank {

    const val ITEMS_PER_SECTION = 10
    const val LIKERT_MIN = 1
    const val LIKERT_MAX = 5

    private fun block(
        prefix: String,
        construct: Construct,
        statements: List<Pair<String, Int>>
    ): TestSection {
        require(statements.size == ITEMS_PER_SECTION) {
            "Scale ${construct.name} must contain exactly $ITEMS_PER_SECTION items."
        }
        val items = statements.mapIndexed { index, (text, keyed) ->
            Item(
                id = prefix + (index + 1).toString().padStart(2, '0'),
                text = text,
                construct = construct,
                keyed = keyed
            )
        }
        return TestSection(construct, items)
    }

    val sections: List<TestSection> = listOf(
        block(
            prefix = "EN",
            construct = Construct.ENERGY,
            statements = listOf(
                "Nach einem Treffen mit vielen Menschen fühle ich mich meist energiegeladen." to 1,
                "Ich denke gern laut und entwickle Ideen im Gespräch mit anderen." to 1,
                "Ich suche häufig den Kontakt zu neuen Menschen." to 1,
                "In einer Gruppe ergreife ich eher früh das Wort." to 1,
                "Ich fühle mich in lebhaften Diskussionen wohl." to 1,
                "Nach einem langen Tag mit vielen Kontakten brauche ich Zeit für mich." to -1,
                "Ich sortiere meine Gedanken lieber allein, bevor ich sie teile." to -1,
                "Bei kleinen Treffen fühle ich mich oft wohler als bei großen Veranstaltungen." to -1,
                "Ich warte oft ab, bis mich jemand anspricht." to -1,
                "Ich brauche regelmäßige Pausen, in denen ich ungestört bin." to -1
            )
        ),
        block(
            prefix = "IN",
            construct = Construct.INFORMATION,
            statements = listOf(
                "Ich achte stark auf Muster und größere Zusammenhänge." to 1,
                "Mich interessieren besonders Ideen, die über das Offensichtliche hinausgehen." to 1,
                "Ich stelle mir gern vor, wie sich Dinge künftig entwickeln könnten." to 1,
                "Beim Lesen oder Zuhören denke ich oft über mögliche Bedeutungen hinter dem Gesagten nach." to 1,
                "Ich experimentiere gern mit ungewöhnlichen Gedanken." to 1,
                "Ich verlasse mich gern auf konkrete Fakten und eigene Erfahrungen." to -1,
                "Ich achte mehr auf das, was jetzt ist, als auf das, was sein könnte." to -1,
                "Ich beschreibe Dinge lieber genau und praktisch als bildhaft." to -1,
                "Ich bevorzuge erprobte Wege gegenüber neuen, noch unklaren Ideen." to -1,
                "Schritt-für-Schritt-Anleitungen helfen mir mehr als abstrakte Konzepte." to -1
            )
        ),
        block(
            prefix = "DE",
            construct = Construct.DECISIONS,
            statements = listOf(
                "Ich treffe Entscheidungen eher nach sachlichen Kriterien als nach persönlichen Vorlieben." to 1,
                "In Konflikten finde ich klare Argumente wichtiger als Harmonie." to 1,
                "Ich prüfe eine Idee zuerst auf Logik, bevor ich sie emotional bewerte." to 1,
                "Ich sage meine Meinung auch dann direkt, wenn sie unangenehm ist." to 1,
                "Gerechtigkeit bedeutet für mich vor allem, gleiche Regeln für alle anzuwenden." to 1,
                "Bevor ich kritisiere, überlege ich, wie meine Worte beim anderen ankommen." to -1,
                "Die Auswirkungen einer Entscheidung auf Menschen sind mir oft wichtiger als reine Effizienz." to -1,
                "Ich merke schnell, wenn sich jemand in einer Gruppe unwohl fühlt." to -1,
                "Ich gehe Konflikte eher aus dem Weg, als um jeden Preis Recht zu behalten." to -1,
                "Bei schwierigen Entscheidungen vertraue ich stark auf mein Gefühl für die Betroffenen." to -1
            )
        ),
        block(
            prefix = "LI",
            construct = Construct.LIFESTYLE,
            statements = listOf(
                "Ich plane Aufgaben lieber im Voraus, als sie auf mich zukommen zu lassen." to 1,
                "Listen und klare Abläufe geben mir Sicherheit." to 1,
                "Ich erledige Dinge gern frühzeitig, bevor Druck entsteht." to 1,
                "Ich fühle mich wohler, wenn Entscheidungen abgeschlossen sind." to 1,
                "Mein Alltag folgt gern einer erkennbaren Struktur." to 1,
                "Ich bleibe gern flexibel und entscheide spontan." to -1,
                "Zu strenge Pläne schränken mich mehr ein, als sie mir helfen." to -1,
                "Ich schiebe Aufgaben manchmal auf, weil ich auf neue Eingebungen warte." to -1,
                "Mir macht es Spaß, Dinge unterwegs noch zu ändern." to -1,
                "Ich lasse Dinge gern offen, bis ich mehr Informationen habe." to -1
            )
        ),
        block(
            prefix = "OP",
            construct = Construct.OPENNESS,
            statements = listOf(
                "Ich habe einen großen Wortschatz." to 1,
                "Abstrakte Ideen verstehe ich nur schwer." to -1,
                "Ich habe eine lebhafte Fantasie." to 1,
                "Für abstrakte Ideen interessiere ich mich wenig." to -1,
                "Ich habe viele gute Ideen." to 1,
                "Meine Fantasie ist nicht besonders ausgeprägt." to -1,
                "Ich begreife neue Dinge schnell." to 1,
                "Ich verwende schwierige Wörter." to 1,
                "Ich denke gern über Dinge nach." to 1,
                "Ich sprudle vor Ideen." to 1
            )
        ),
        block(
            prefix = "CO",
            construct = Construct.CONSCIENTIOUSNESS,
            statements = listOf(
                "Ich bin stets gut vorbereitet." to 1,
                "Ich lasse meine Sachen herumliegen." to -1,
                "Ich achte auf Details." to 1,
                "Ich bringe Dinge oft durcheinander." to -1,
                "Ich erledige Hausarbeit sofort." to 1,
                "Ich vergesse oft, Dinge an ihren Platz zurückzulegen." to -1,
                "Ich mag Ordnung." to 1,
                "Ich drücke mich vor meinen Pflichten." to -1,
                "Ich halte mich an einen Zeitplan." to 1,
                "Ich arbeite sehr genau." to 1
            )
        ),
        block(
            prefix = "EX",
            construct = Construct.EXTRAVERSION,
            statements = listOf(
                "Ich bin auf Feiern oft die Person, die die Stimmung in Gang bringt." to 1,
                "Ich rede nicht besonders viel." to -1,
                "In der Nähe anderer Menschen fühle ich mich wohl." to 1,
                "Ich halte mich lieber im Hintergrund." to -1,
                "Ich komme gern mit anderen ins Gespräch." to 1,
                "Ich habe wenig zu sagen." to -1,
                "Auf Partys unterhalte ich mich mit vielen verschiedenen Menschen." to 1,
                "Ich möchte nicht gern im Mittelpunkt stehen." to -1,
                "Es macht mir nichts aus, im Mittelpunkt der Aufmerksamkeit zu stehen." to 1,
                "In der Gesellschaft von Fremden bin ich schweigsam." to -1
            )
        ),
        block(
            prefix = "AG",
            construct = Construct.AGREEABLENESS,
            statements = listOf(
                "Was anderen Menschen passiert, berührt mich wenig." to -1,
                "Ich interessiere mich für Menschen." to 1,
                "Ich werde anderen gegenüber schnell grob." to -1,
                "Ich fühle mit anderen mit." to 1,
                "Die Probleme anderer interessieren mich wenig." to -1,
                "Ich habe ein weiches Herz." to 1,
                "Andere Menschen interessieren mich nicht besonders." to -1,
                "Ich nehme mir Zeit für andere." to 1,
                "Ich spüre, wie sich andere fühlen." to 1,
                "Ich lasse andere sich in meiner Nähe wohlfühlen." to 1
            )
        ),
        block(
            prefix = "RE",
            construct = Construct.REACTIVITY,
            statements = listOf(
                "Ich bin schnell gestresst." to 1,
                "Meistens bin ich entspannt." to -1,
                "Ich mache mir oft Sorgen." to 1,
                "Ich bin selten niedergeschlagen." to -1,
                "Kleinigkeiten bringen mich schnell aus der Ruhe." to 1,
                "Ich rege mich schnell auf." to 1,
                "Meine Stimmung wechselt oft." to 1,
                "Ich habe häufige Stimmungsschwankungen." to 1,
                "Ich werde schnell gereizt." to 1,
                "Ich bin oft niedergeschlagen." to 1
            )
        )
    )

    val items: List<Item> = sections.flatMap { it.items }

    val totalCount: Int get() = items.size

    /** Index of the first item of each section, useful for progress labels. */
    private val sectionStartIndices: List<Int> = buildList {
        var running = 0
        sections.forEach {
            add(running)
            running += it.items.size
        }
    }

    private fun sectionIndexForItem(itemIndex: Int): Int {
        var running = 0
        sections.forEachIndexed { sectionIndex, section ->
            running += section.items.size
            if (itemIndex < running) return sectionIndex
        }
        return sections.lastIndex
    }

    fun sectionAndPosition(itemIndex: Int): Pair<Int, Int> {
        val sectionIndex = sectionIndexForItem(itemIndex)
        return sectionIndex to (itemIndex - sectionStartIndices[sectionIndex])
    }
}
