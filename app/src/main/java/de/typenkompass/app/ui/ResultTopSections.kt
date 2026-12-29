package de.typenkompass.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.typenkompass.app.data.BigFiveTrait
import de.typenkompass.app.data.Clarity
import de.typenkompass.app.data.PreferenceAxis
import de.typenkompass.app.data.TestResult
import de.typenkompass.app.data.TypeProfile
import de.typenkompass.app.domain.decimalText
import de.typenkompass.app.domain.percentText
import de.typenkompass.app.domain.probabilityText
import de.typenkompass.app.ui.components.Pill
import de.typenkompass.app.ui.components.SectionHeading
import de.typenkompass.app.ui.components.SpectrumBar
import de.typenkompass.app.ui.components.SurfaceCard
import de.typenkompass.app.ui.theme.AxisExtraversionColor
import de.typenkompass.app.ui.theme.AxisFeelingColor
import de.typenkompass.app.ui.theme.AxisInformationColor
import de.typenkompass.app.ui.theme.AxisIntroversionColor
import de.typenkompass.app.ui.theme.AxisIntuitionColor
import de.typenkompass.app.ui.theme.AxisJudgingColor
import de.typenkompass.app.ui.theme.AxisPerceivingColor
import de.typenkompass.app.ui.theme.AxisThinkingColor
import de.typenkompass.app.ui.theme.Forest
import de.typenkompass.app.ui.theme.ForestDeep
import de.typenkompass.app.ui.theme.ForestLight
import de.typenkompass.app.ui.theme.Gold
import de.typenkompass.app.ui.theme.HeroOverline
import de.typenkompass.app.ui.theme.Paper
import de.typenkompass.app.ui.theme.TraitAgreeablenessColor
import de.typenkompass.app.ui.theme.TraitAgreeablenessTextColor
import de.typenkompass.app.ui.theme.TraitConscientiousnessColor
import de.typenkompass.app.ui.theme.TraitConscientiousnessTextColor
import de.typenkompass.app.ui.theme.TraitExtraversionColor
import de.typenkompass.app.ui.theme.TraitExtraversionTextColor
import de.typenkompass.app.ui.theme.TraitOpennessColor
import de.typenkompass.app.ui.theme.TraitOpennessTextColor
import de.typenkompass.app.ui.theme.TraitStabilityColor
import de.typenkompass.app.ui.theme.TraitStabilityTextColor
import de.typenkompass.app.ui.theme.cappedHeadingSp

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResultHeroCard(result: TestResult, profile: TypeProfile) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(ForestLight, Forest, ForestDeep)))
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                color = Color.White.copy(alpha = 0.055f),
                radius = w * 0.44f,
                center = Offset(w * 0.98f, h * 0.08f)
            )
            drawCircle(
                color = Gold.copy(alpha = 0.3f),
                radius = w * 0.24f,
                center = Offset(w * 0.92f, h * 0.9f),
                style = Stroke(width = 1.4.dp.toPx())
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.1f),
                radius = w * 0.12f,
                center = Offset(w * 0.14f, h * 0.95f),
                style = Stroke(width = 1.dp.toPx())
            )
        }
        Column(modifier = Modifier.padding(24.dp)) {
            Text(
                text = "DEIN TYPENPROFIL",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp),
                color = HeroOverline
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = result.typeCode,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = cappedHeadingSp(68f),
                    lineHeight = cappedHeadingSp(72f),
                    letterSpacing = cappedHeadingSp(2f)
                ),
                color = Paper
            )
            Text(
                text = profile.archetype,
                style = MaterialTheme.typography.headlineSmall,
                color = Paper
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = profile.tagline,
                style = MaterialTheme.typography.bodyMedium,
                color = Paper.copy(alpha = 0.9f)
            )
            Spacer(Modifier.height(16.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Pill(
                    text = result.stabilityLabel,
                    containerColor = Paper.copy(alpha = 0.14f),
                    contentColor = Paper
                )
                Pill(
                    text = "Typnähe ${result.topProbability.probabilityText()}",
                    containerColor = Paper.copy(alpha = 0.14f),
                    contentColor = Paper
                )
            }
        }
    }
}

@Composable
fun ResultQuickStats(result: TestResult) {
    val clearAxes = PreferenceAxis.entries.count { axis ->
        axis.clarity(result.dimensionScores[axis.key] ?: 50.0) == Clarity.KLAR
    }
    val stats = listOf(
        "$clearAxes / 4" to "Klare Achsen",
        result.topProbability.probabilityText() to "Typnähe",
        result.meanConsistency.decimalText(2) to "Konsistenz"
    )
    if (LocalDensity.current.fontScale > 1.25f) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            stats.forEach { (value, label) ->
                StatCard(value = value, label = label, modifier = Modifier.fillMaxWidth())
            }
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            stats.forEach { (value, label) ->
                StatCard(value = value, label = label, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun StatCard(value: String, label: String, modifier: Modifier = Modifier) {
    SurfaceCard(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun PreferenceAxesSection(result: TestResult) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeading(
            overline = "VIER PRÄFERENZACHSEN",
            title = "Wie du tickst",
            subtitle = "Die Mitte ist kein Fehler: Knappe Werte bedeuten, dass du beide Seiten gut nutzen kannst."
        )
        PreferenceAxis.entries.forEach { axis ->
            AxisCard(axis = axis, rightPercent = result.dimensionScores[axis.key] ?: 50.0)
        }
    }
}

@Composable
private fun AxisCard(axis: PreferenceAxis, rightPercent: Double) {
    val scheme = MaterialTheme.colorScheme
    val leftShare = 100.0 - rightPercent
    val (leftColor, rightColor) = axisColors(axis)
    val clarity = axis.clarity(rightPercent)
    val clarityContainer = when (clarity) {
        Clarity.KLAR -> scheme.primaryContainer
        Clarity.MODERAT -> scheme.secondaryContainer
        Clarity.KNAPP -> scheme.surfaceVariant
    }
    val clarityContent = when (clarity) {
        Clarity.KLAR -> scheme.onPrimaryContainer
        Clarity.MODERAT -> scheme.onSecondaryContainer
        Clarity.KNAPP -> scheme.onSurfaceVariant
    }
    val chosenShare = maxOf(leftShare, rightPercent)

    SurfaceCard(contentPadding = PaddingValues(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = axis.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${axis.chosenName(rightPercent)} · ${chosenShare.percentText()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            Pill(
                text = clarity.label,
                containerColor = clarityContainer,
                contentColor = clarityContent
            )
        }
        Spacer(Modifier.height(14.dp))
        SpectrumBar(
            rightPercent = rightPercent.toFloat(),
            leftColor = leftColor,
            rightColor = rightColor
        )
        Spacer(Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "${axis.leftCode} · ${leftShare.percentText()}",
                    style = MaterialTheme.typography.titleSmall,
                    color = scheme.onSurface
                )
                Text(
                    text = axis.leftName,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "${axis.rightCode} · ${rightPercent.percentText()}",
                    style = MaterialTheme.typography.titleSmall,
                    color = scheme.onSurface,
                    textAlign = TextAlign.End
                )
                Text(
                    text = axis.rightName,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    textAlign = TextAlign.End
                )
            }
        }
        Spacer(Modifier.height(11.dp))
        Text(
            text = axis.chosenDescription(rightPercent),
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant
        )
    }
}

private fun axisColors(axis: PreferenceAxis): Pair<Color, Color> = when (axis) {
    PreferenceAxis.ENERGY -> AxisIntroversionColor to AxisExtraversionColor
    PreferenceAxis.INFORMATION -> AxisInformationColor to AxisIntuitionColor
    PreferenceAxis.DECISIONS -> AxisFeelingColor to AxisThinkingColor
    PreferenceAxis.LIFESTYLE -> AxisPerceivingColor to AxisJudgingColor
}

@Composable
fun BigFiveSection(result: TestResult) {
    val largeFont = LocalDensity.current.fontScale > 1.25f
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeading(
            overline = "BIG FIVE",
            title = "Deine fünf Dimensionen",
            subtitle = "Breite Persönlichkeitsmerkmale, unabhängig vom Buchstabencode. Die Werte sind keine Noten."
        )
        SurfaceCard(contentPadding = PaddingValues(18.dp)) {
            BigFiveTrait.entries.forEachIndexed { index, trait ->
                val value = result.bigFive[trait.key] ?: 0.0
                val accent = traitColor(trait)
                val labelColor = if (isSystemInDarkTheme()) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    traitTextColor(trait)
                }
                Column {
                    if (largeFont) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = trait.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = value.percentText(),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = trait.labelFor(value),
                                style = MaterialTheme.typography.labelMedium,
                                color = labelColor
                            )
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = trait.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = value.percentText(),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = trait.labelFor(value),
                                style = MaterialTheme.typography.labelMedium,
                                color = labelColor
                            )
                        }
                    }
                    Spacer(Modifier.height(9.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((value / 100.0).toFloat().coerceIn(0.02f, 1f))
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(accent)
                        )
                    }
                    Spacer(Modifier.height(7.dp))
                    Text(
                        text = trait.textFor(value),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (index != BigFiveTrait.entries.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 14.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                    )
                }
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 14.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
            )
            Text(
                text = "Emotionale Stabilität ist das Spiegelbild von Neurotizismus: Ein hoher Wert bedeutet, dass du auf Stress eher gelassen reagierst.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun traitColor(trait: BigFiveTrait): Color = when (trait) {
    BigFiveTrait.OPENNESS -> TraitOpennessColor
    BigFiveTrait.CONSCIENTIOUSNESS -> TraitConscientiousnessColor
    BigFiveTrait.EXTRAVERSION -> TraitExtraversionColor
    BigFiveTrait.AGREEABLENESS -> TraitAgreeablenessColor
    BigFiveTrait.STABILITY -> TraitStabilityColor
}

private fun traitTextColor(trait: BigFiveTrait): Color = when (trait) {
    BigFiveTrait.OPENNESS -> TraitOpennessTextColor
    BigFiveTrait.CONSCIENTIOUSNESS -> TraitConscientiousnessTextColor
    BigFiveTrait.EXTRAVERSION -> TraitExtraversionTextColor
    BigFiveTrait.AGREEABLENESS -> TraitAgreeablenessTextColor
    BigFiveTrait.STABILITY -> TraitStabilityTextColor
}
