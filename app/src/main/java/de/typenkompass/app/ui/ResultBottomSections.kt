package de.typenkompass.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.typenkompass.app.data.Confidence
import de.typenkompass.app.data.Construct
import de.typenkompass.app.data.Quality
import de.typenkompass.app.data.TestResult
import de.typenkompass.app.data.TypeProfile
import de.typenkompass.app.data.TypeProfiles
import de.typenkompass.app.domain.decimalText
import de.typenkompass.app.domain.formatDuration
import de.typenkompass.app.domain.probabilityText
import de.typenkompass.app.ui.components.BulletRow
import de.typenkompass.app.ui.components.Pill
import de.typenkompass.app.ui.components.SectionHeading
import de.typenkompass.app.ui.components.SurfaceCard

@Composable
fun TypeDetailSection(result: TestResult, profile: TypeProfile) {
    val scheme = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeading(
            overline = "DEIN TYP IM DETAIL · ${result.typeCode}",
            title = profile.archetype,
            subtitle = profile.tagline
        )
        SurfaceCard(contentPadding = PaddingValues(20.dp)) {
            Text(
                text = "ÜBERBLICK",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                color = scheme.secondary
            )
            Spacer(Modifier.height(9.dp))
            Text(
                text = profile.overview,
                style = MaterialTheme.typography.bodyLarge,
                color = scheme.onSurface
            )
        }
        SurfaceCard(contentPadding = PaddingValues(20.dp)) {
            Text(
                text = "WAS DICH STARK MACHT",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                color = scheme.secondary
            )
            Spacer(Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                profile.strengths.forEach { strength ->
                    BulletRow(text = strength, accent = scheme.primary)
                }
            }
        }
        SurfaceCard(contentPadding = PaddingValues(20.dp)) {
            Text(
                text = "WO DU WACHSEN KANNST",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                color = scheme.secondary
            )
            Spacer(Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                profile.growth.forEach { point ->
                    BulletRow(
                        text = point,
                        accent = scheme.secondary,
                        icon = Icons.Rounded.Lightbulb
                    )
                }
            }
        }
        StoryCard(
            icon = Icons.Rounded.Work,
            title = "Arbeit & Lernen",
            text = profile.work,
            iconContainer = scheme.primaryContainer,
            iconTint = scheme.onPrimaryContainer
        )
        StoryCard(
            icon = Icons.Rounded.Favorite,
            title = "Beziehungen & Nähe",
            text = profile.relationships,
            iconContainer = scheme.secondaryContainer,
            iconTint = scheme.onSecondaryContainer
        )
        StoryCard(
            icon = Icons.Rounded.SelfImprovement,
            title = "Stress & Regeneration",
            text = profile.stress,
            iconContainer = scheme.surfaceVariant,
            iconTint = scheme.onSurfaceVariant
        )
    }
}

@Composable
private fun StoryCard(
    icon: ImageVector,
    title: String,
    text: String,
    iconContainer: Color,
    iconTint: Color
) {
    SurfaceCard(contentPadding = PaddingValues(18.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(iconContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TypeProximitySection(result: TestResult) {
    val scheme = MaterialTheme.colorScheme
    val confidenceContainer = when (result.confidence) {
        Confidence.HOCH -> scheme.primaryContainer
        Confidence.MITTEL -> scheme.secondaryContainer
        Confidence.NIEDRIG -> scheme.surfaceVariant
    }
    val confidenceContent = when (result.confidence) {
        Confidence.HOCH -> scheme.onPrimaryContainer
        Confidence.MITTEL -> scheme.onSecondaryContainer
        Confidence.NIEDRIG -> scheme.onSurfaceVariant
    }
    val top = result.topTypes.take(3)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeading(
            overline = "WIE EINDEUTIG?",
            title = "Dein Typ und seine Nachbarn",
            subtitle = "Modellbasierte Nähe zu deinen vier Achsen – keine Häufigkeit in der Bevölkerung."
        )
        SurfaceCard(contentPadding = PaddingValues(20.dp)) {
            top.forEachIndexed { index, candidate ->
                val profile = TypeProfiles[candidate.code]
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        text = candidate.code,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (index == 0) scheme.primary else scheme.onSurface
                    )
                    Spacer(Modifier.width(9.dp))
                    Text(
                        text = profile.archetype,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = candidate.probability.probabilityText(),
                        style = MaterialTheme.typography.titleSmall,
                        color = scheme.onSurface
                    )
                }
                Spacer(Modifier.height(7.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(CircleShape)
                        .background(scheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(candidate.probability.toFloat().coerceIn(0.02f, 1f))
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(
                                if (index == 0) scheme.primary
                                else scheme.onSurfaceVariant.copy(alpha = 0.42f)
                            )
                    )
                }
                if (index != top.lastIndex) Spacer(Modifier.height(14.dp))
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 14.dp),
                color = scheme.outlineVariant.copy(alpha = 0.7f)
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Pill(
                    text = "Unsicherheit: ${result.confidence.label}",
                    containerColor = confidenceContainer,
                    contentColor = confidenceContent
                )
                Text(
                    text = "Top ${top.size} von 16 Typen",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = buildString {
                    append(result.confidence.explanation)
                    append(" ")
                    if (result.confidence == Confidence.HOCH) {
                        append("Trotzdem bleibt ein Typ eine Abkürzung, kein vollständiges Bild.")
                    } else {
                        append("Die Nachbarn zeigen, welche Alternativen ebenfalls zu deinen Antworten passen.")
                    }
                },
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun AnswerQualitySection(result: TestResult) {
    val scheme = MaterialTheme.colorScheme
    val largeFont = LocalDensity.current.fontScale > 1.25f
    val qualityContainer = when (result.quality) {
        Quality.GUT -> scheme.primaryContainer
        Quality.AKZEPTABEL -> scheme.secondaryContainer
        Quality.EINGESCHRAENKT -> scheme.surfaceVariant
    }
    val qualityContent = when (result.quality) {
        Quality.GUT -> scheme.onPrimaryContainer
        Quality.AKZEPTABEL -> scheme.onSecondaryContainer
        Quality.EINGESCHRAENKT -> scheme.onSurfaceVariant
    }
    val onlyNoFlags = result.flags.size == 1 && result.flags.first().startsWith("Keine")

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeading(
            overline = "QUALITÄT DEINER ANTWORTEN",
            title = "Wie belastbar ist das Ergebnis?",
            subtitle = "Wir prüfen dein Antwortmuster – nicht dich."
        )
        SurfaceCard(contentPadding = PaddingValues(20.dp)) {
            if (largeFont) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Konsistenzindex",
                        style = MaterialTheme.typography.titleMedium,
                        color = scheme.onSurface
                    )
                    Text(
                        text = "${result.meanConsistency.decimalText(2)} von 1,00",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Pill(
                        text = "Qualität: ${result.quality.label}",
                        containerColor = qualityContainer,
                        contentColor = qualityContent
                    )
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "Konsistenzindex",
                            style = MaterialTheme.typography.titleMedium,
                            color = scheme.onSurface
                        )
                        Text(
                            text = "${result.meanConsistency.decimalText(2)} von 1,00",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Pill(
                        text = "Qualität: ${result.quality.label}",
                        containerColor = qualityContainer,
                        contentColor = qualityContent
                    )
                }
            }
            Spacer(Modifier.height(9.dp))
            Text(
                text = "Der Index zeigt, wie einheitlich du die Aussagen einer Skala beantwortet hast – nach Umkehrung negativ formulierter Items. " +
                    "Er ist kein Reliabilitätskoeffizient im psychometrischen Sinn; dafür braucht es Daten vieler Personen.",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Dauer: ${formatDuration(result.durationSeconds)} · häufigste Antwort: " +
                    "${result.modeShare.probabilityText()} aller Fragen",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 14.dp),
                color = scheme.outlineVariant.copy(alpha = 0.7f)
            )
            Text(
                text = "Konsistenz pro Skala",
                style = MaterialTheme.typography.titleSmall,
                color = scheme.onSurface
            )
            Spacer(Modifier.height(6.dp))
            Construct.entries.forEach { construct ->
                val value = result.consistencies[construct.key] ?: 0.0
                if (largeFont) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = construct.shortTitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = value.decimalText(2),
                                style = MaterialTheme.typography.labelMedium,
                                color = scheme.onSurface,
                                textAlign = TextAlign.End
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(scheme.surfaceVariant)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(value.toFloat().coerceIn(0f, 1f))
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(if (value >= 0.5) scheme.primary else scheme.secondary)
                            )
                        }
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = construct.shortTitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .width(64.dp)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(scheme.surfaceVariant)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(value.toFloat().coerceIn(0f, 1f))
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(if (value >= 0.5) scheme.primary else scheme.secondary)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = value.decimalText(2),
                            style = MaterialTheme.typography.labelMedium,
                            color = scheme.onSurface,
                            textAlign = TextAlign.End,
                            modifier = Modifier.widthIn(min = 36.dp)
                        )
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 14.dp),
                color = scheme.outlineVariant.copy(alpha = 0.7f)
            )
            Text(
                text = "Beobachtungen",
                style = MaterialTheme.typography.titleSmall,
                color = scheme.onSurface
            )
            Spacer(Modifier.height(9.dp))
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                result.flags.forEach { flag ->
                    BulletRow(
                        text = flag,
                        accent = if (onlyNoFlags) scheme.primary else scheme.onSurfaceVariant,
                        icon = if (onlyNoFlags) Icons.Rounded.Check else Icons.Rounded.Info
                    )
                }
            }
            Spacer(Modifier.height(11.dp))
            Text(
                text = "Niedrige Konsistenz bedeutet nicht, dass dein Ergebnis „falsch“ ist. " +
                    "Sie kann ein Hinweis sein, den Test in einiger Zeit ruhiger zu wiederholen.",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ResultCaveatCard() {
    val scheme = MaterialTheme.colorScheme
    SurfaceCard(
        color = scheme.secondaryContainer,
        showBorder = false,
        contentPadding = PaddingValues(20.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = scheme.onSecondaryContainer,
                modifier = Modifier
                    .padding(top = 3.dp)
                    .size(22.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "WICHTIG ZU WISSEN",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                    color = scheme.onSecondaryContainer.copy(alpha = 0.78f)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Ein Ergebnis, kein Urteil.",
                    style = MaterialTheme.typography.titleLarge,
                    color = scheme.onSecondaryContainer
                )
                Spacer(Modifier.height(7.dp))
                Text(
                    text = "Persönlichkeit ist veränderbar und zeigt sich je nach Situation anders. " +
                        "Dieser Test ist eine strukturierte Selbsteinschätzung, kein psychologisches Gutachten und kein medizinischer Test. " +
                        "Wenn du unter deiner Belastung leidest, sprich mit einer Fachperson.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSecondaryContainer.copy(alpha = 0.88f)
                )
            }
        }
    }
}
