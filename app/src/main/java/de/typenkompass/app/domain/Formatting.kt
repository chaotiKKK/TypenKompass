package de.typenkompass.app.domain

import android.content.Context
import android.content.Intent
import de.typenkompass.app.data.BigFiveTrait
import de.typenkompass.app.data.PreferenceAxis
import de.typenkompass.app.data.TestResult
import de.typenkompass.app.data.TypeProfiles
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

fun Double.percentText(): String = "${roundToInt()}\u00A0%"

fun Double.probabilityText(): String = "${(this * 100.0).roundToInt()}\u00A0%"

fun Double.decimalText(digits: Int = 2): String =
    String.format(Locale.GERMANY, "%.${digits}f", this)

fun formatDate(millis: Long): String =
    SimpleDateFormat("d. MMMM yyyy, HH:mm", Locale.GERMANY).format(Date(millis))

fun formatDateShort(millis: Long): String =
    SimpleDateFormat("d. MMM yyyy", Locale.GERMANY).format(Date(millis))

fun formatDuration(seconds: Int): String {
    if (seconds < 60) return "$seconds Sek."
    val minutes = seconds / 60
    val rest = seconds % 60
    if (minutes >= 60) {
        val hours = minutes / 60
        val remainingMinutes = minutes % 60
        return "$hours Std. $remainingMinutes Min."
    }
    return "$minutes:${rest.toString().padStart(2, '0')} Min."
}

fun buildShareText(result: TestResult): String {
    val profile = TypeProfiles[result.typeCode]
    val axes = PreferenceAxis.entries.joinToString("\n") { axis ->
        val right = result.dimensionScores[axis.key] ?: 50.0
        val left = 100.0 - right
        "• ${axis.title}: ${axis.leftCode} ${left.percentText()} – ${axis.rightCode} ${right.percentText()} (${axis.clarity(right).label})"
    }
    val five = BigFiveTrait.entries.joinToString("\n") { trait ->
        val value = result.bigFive[trait.key] ?: 0.0
        "• ${trait.title}: ${value.percentText()} (${trait.labelFor(value)})"
    }
    return buildString {
        appendLine("Mein TypenKompass-Ergebnis")
        appendLine("${result.fullTypeLabel} – ${profile.archetype}")
        appendLine(profile.tagline)
        appendLine()
        appendLine("Vier Präferenzachsen")
        appendLine(axes)
        appendLine()
        appendLine("Big Five")
        appendLine(five)
        appendLine()
        appendLine(
            "Antwortqualität: ${result.quality.label} · Konsistenzindex " +
                "${result.meanConsistency.decimalText(2)}"
        )
        appendLine(
            "Typnähe: ${result.topProbability.probabilityText()} " +
                "(Unsicherheit: ${result.confidence.label.lowercase(Locale.GERMANY)})"
        )
        appendLine()
        append("Selbsteinschätzung, kein diagnostischer Test. Erstellt mit TypenKompass.")
    }
}

fun sharePlainText(context: Context, chooserTitle: String, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, chooserTitle)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, chooserTitle))
}
