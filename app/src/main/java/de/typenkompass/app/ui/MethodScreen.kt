package de.typenkompass.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.typenkompass.app.ui.components.AppBackground
import de.typenkompass.app.ui.components.BulletRow
import de.typenkompass.app.ui.components.ScreenHeader
import de.typenkompass.app.ui.components.SectionHeading
import de.typenkompass.app.ui.components.SurfaceCard

@Composable
fun MethodScreen(onBack: () -> Unit) {
    BackHandler { onBack() }

    AppBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .clipToBounds(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                ScreenHeader(title = "Methode & Grenzen", onBack = onBack)
            }
            item {
                SectionHeading(
                    overline = "TRANSPARENZ",
                    title = "Wie TypenKompass arbeitet",
                    subtitle = "Ein Selbsttest ist ein Werkzeug zum Nachdenken, kein Messgerät für einen Menschen."
                )
            }
            item {
                MethodCard(
                    overline = "01 · VIER PRÄFERENZACHSEN",
                    title = "Energie, Information, Entscheidung, Lebensstil",
                    body = "40 eigene Aussagen, je 10 pro Achse, mit fünf positiv und fünf umgekehrt gepolten Items. " +
                        "Gemessen werden Vorlieben, keine Fähigkeiten. Der Buchstabencode (zum Beispiel INFJ) ist an die " +
                        "16-Typen-Tradition angelehnt, aber kein offizieller MBTI-Test. MBTI ist eine geschützte Marke; " +
                        "diese App steht in keiner Verbindung zu den Rechteinhabern."
                )
            }
            item {
                MethodCard(
                    overline = "02 · BIG FIVE",
                    title = "Fünf breite Dimensionen",
                    body = "50 Aussagen, je 10 pro Dimension. Sie beruhen auf den gemeinfreien IPIP Big-Five Factor Markers " +
                        "(Goldberg, 1992) und wurden für diese App ins Deutsche übertragen und sprachlich angepasst. " +
                        "Openness, Conscientiousness, Extraversion, Agreeableness und Emotionale Stabilität " +
                        "sind der in der Forschung am breitesten getragene Rahmen für Persönlichkeitsunterschiede."
                )
            }
            item {
                MethodCard(
                    overline = "03 · DAS A/T-KÜRZEL",
                    title = "Gelassen, reaktiv oder ausgeglichen",
                    body = "Das Kürzel stammt aus der Big-Five-Dimension Emotionale Stabilität. A bedeutet gelassen, " +
                        "T bedeutet reaktiv, A/T liegt zwischen 45 und 55 Prozent Stabilität. Es ist kein Bestandteil " +
                        "des klassischen Vier-Buchstaben-Codes."
                )
            }
            item {
                MethodCard(
                    overline = "04 · AUSWERTUNG",
                    title = "So entstehen die Zahlen",
                    bullets = listOf(
                        "Antworten liegen zwischen 1 und 5. Umgekehrt gepolte Items werden gespiegelt (6 minus Antwort).",
                        "Achsenwert: Prozent der Antworten in Richtung des rechten Pols (E, N, T, J). 50 Prozent ist die Mitte.",
                        "Klarheit pro Achse: klar ab 18 Prozentpunkten Abstand zur Mitte, moderat ab 7, sonst knapp.",
                        "Typnähe: logistisches Modell (Steigung 2,8) über alle 16 Kombinationen, normiert auf 100 Prozent. " +
                            "Das ist eine Nähe zu deinen Antworten, keine Häufigkeit in der Bevölkerung.",
                        "Konsistenzindex pro Skala: 1 minus mittlere absolute Abweichung der umgepolten Antworten vom Skalenmittel, geteilt durch 2. " +
                            "0 bedeutet maximale Streuung, 1 bedeutet identische Antworten.",
                        "Qualität: gut ab durchschnittlich 0,72 bei ausreichender Bearbeitungszeit und ohne auffälliges Antwortmuster. " +
                            "Eingeschränkt bei geringer Konsistenz oder starker Gleichförmigkeit.",
                        "Hinweise: sehr schnelles Ausfüllen (unter 180 Sekunden), mindestens 75 Prozent gleiche Antwort, " +
                            "mindestens zwei Skalen unter 0,50 oder mindestens zwei Achsen nahe der Mitte (unter 7 Prozentpunkte)."
                    )
                )
            }
            item {
                MethodCard(
                    overline = "05 · WAS DER TEST NICHT KANN",
                    title = "Die wichtigsten Grenzen",
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    bullets = listOf(
                        "Er bestimmt dich nicht eindeutig. Persönlichkeit zeigt sich je nach Rolle, Situation und Tagesform anders.",
                        "Er ist nicht klinisch validiert und ersetzt keine psychologische oder medizinische Diagnostik.",
                        "Selbstauskunft ist anfällig für Selbstdarstellung, Stimmung und Erinnerungseffekte.",
                        "Die vier Achsen sind bewusst als Spektrum modelliert. In der Forschung ist die Trennung in zwei Typen pro Achse umstritten; " +
                            "viele Menschen liegen nahe der Mitte.",
                        "Auch die Big Five messen nur Selbsteinschätzung. Die Zuordnung zu einem von 16 Profilen ist eine Vereinfachung, " +
                            "die Orientierung geben kann – nicht mehr und nicht weniger."
                    )
                )
            }
            item {
                MethodCard(
                    overline = "06 · ZUVERLÄSSIGKEIT",
                    title = "Warum ein Testwert eine Momentaufnahme ist",
                    body = "Die App berechnet bewusst keinen Reliabilitätskoeffizienten aus einer einzelnen Sitzung. " +
                        "Cronbachs Alpha und Test-Retest-Reliabilität brauchen Daten vieler Personen oder mehrerer Messzeitpunkte. " +
                        "Was du tun kannst: Wiederhole den Test nach einigen Wochen. Erst der Vergleich im Verlauf zeigt, " +
                        "ob dein Profil stabil bleibt."
                )
            }
            item {
                MethodCard(
                    overline = "07 · DATENSCHUTZ",
                    title = "Lokal, offline, löschbar",
                    body = "Die App fordert keine Internetberechtigung an. Es gibt kein Konto, keine Analyse-Dienste und keine Werbung. " +
                        "Antworten und Ergebnisse liegen in den lokalen App-Daten als JSON. Die Android-Datensicherung ist deaktiviert. " +
                        "Du kannst einzelne oder alle Ergebnisse im Verlauf löschen. Beim Teilen wird nur der Text weitergegeben, " +
                        "den du selbst auslöst."
                )
            }
            item {
                MethodCard(
                    overline = "08 · QUELLE",
                    title = "IPIP Big-Five Factor Markers",
                    body = "Goldberg, L. R. (1992). The development of markers for the Big-Five factor structure. " +
                        "Psychological Assessment, 4(1), 26–42. Die öffentlichen IPIP-Items stehen unter ipip.ori.org zur freien Nutzung bereit. " +
                        "Die 40 Items der vier Präferenzachsen sind eigene Formulierungen und nicht aus geschützten Tests übernommen."
                )
            }
            item {
                Text(
                    text = "Mit Sorgfalt gebaut, mit Absicht begrenzt.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun MethodCard(
    overline: String,
    title: String,
    body: String? = null,
    bullets: List<String> = emptyList(),
    containerColor: Color? = null
) {
    val scheme = MaterialTheme.colorScheme
    val useAccent = containerColor != null
    val titleColor = if (useAccent) scheme.onSecondaryContainer else scheme.onSurface
    val textColor = if (useAccent) scheme.onSecondaryContainer.copy(alpha = 0.88f) else scheme.onSurfaceVariant
    val overlineColor = if (useAccent) scheme.onSecondaryContainer.copy(alpha = 0.78f) else scheme.secondary
    val bulletAccent = if (useAccent) scheme.onSecondaryContainer else scheme.primary

    SurfaceCard(
        color = containerColor,
        showBorder = !useAccent,
        contentPadding = PaddingValues(20.dp)
    ) {
        Text(
            text = overline,
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
            color = overlineColor
        )
        Spacer(Modifier.height(7.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = titleColor
        )
        if (!body.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = textColor
            )
        }
        if (bullets.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                bullets.forEach { bullet ->
                    BulletRow(text = bullet, accent = bulletAccent)
                }
            }
        }
    }
}
