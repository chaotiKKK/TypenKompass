package de.typenkompass.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.typenkompass.app.data.BigFiveTrait
import de.typenkompass.app.data.TestResult
import de.typenkompass.app.data.TypeProfiles
import de.typenkompass.app.domain.decimalText
import de.typenkompass.app.domain.formatDate
import de.typenkompass.app.domain.formatDateShort
import de.typenkompass.app.domain.percentText
import de.typenkompass.app.domain.sharePlainText
import de.typenkompass.app.ui.components.AppBackground
import de.typenkompass.app.ui.components.CircleIconButton
import de.typenkompass.app.ui.components.ClickableCard
import de.typenkompass.app.ui.components.Pill
import de.typenkompass.app.ui.components.PrimaryButton
import de.typenkompass.app.ui.components.ScreenHeader
import de.typenkompass.app.ui.components.SectionHeading
import de.typenkompass.app.ui.components.SurfaceCard
import kotlin.math.roundToInt

@Composable
fun HistoryScreen(
    results: List<TestResult>,
    onBack: () -> Unit,
    onOpenResult: (String) -> Unit,
    onStartNew: () -> Unit,
    onDelete: (String) -> Unit,
    onClearAll: () -> Unit,
    historyAsJson: () -> String
) {
    val context = LocalContext.current
    var pendingDelete by remember { mutableStateOf<TestResult?>(null) }
    var showClearDialog by remember { mutableStateOf(false) }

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
                ScreenHeader(
                    title = "Dein Verlauf",
                    onBack = onBack,
                    actions = {
                        if (results.isNotEmpty()) {
                            CircleIconButton(
                                icon = Icons.Rounded.Share,
                                contentDescription = "Verlauf als JSON teilen",
                                onClick = {
                                    sharePlainText(
                                        context = context,
                                        chooserTitle = "TypenKompass-Verlauf (JSON)",
                                        text = historyAsJson()
                                    )
                                }
                            )
                        }
                    }
                )
            }

            if (results.isEmpty()) {
                item {
                    SectionHeading(
                        overline = "VERLAUF",
                        title = "Noch keine Ergebnisse",
                        subtitle = "Nach jedem abgeschlossenen Test wird dein Ergebnis automatisch hier gespeichert – nur auf diesem Gerät."
                    )
                }
                item {
                    SurfaceCard(contentPadding = PaddingValues(22.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Insights,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Mehrere Messzeitpunkte bringen mehr als ein einzelner Test.",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Wiederhole den Test nach einigen Wochen. So siehst du, welche Präferenzen stabil bleiben und welche sich verändern.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(18.dp))
                        PrimaryButton(
                            text = "Test starten",
                            onClick = onStartNew,
                            icon = Icons.AutoMirrored.Filled.ArrowForward
                        )
                    }
                }
                item {
                    Text(
                        text = "Deine Ergebnisse bleiben auf diesem Gerät. Es gibt kein Konto und keine Cloud-Synchronisierung.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                item {
                    SectionHeading(
                        overline = "MESSZEITPUNKTE",
                        title = "Was stabil bleibt",
                        subtitle = "Vergleiche am besten mit einigem Abstand. Ein einzelner Tag oder eine bestimmte Lebensphase kann das Profil einfärben."
                    )
                }
                if (results.size >= 2) {
                    item {
                        ComparisonCard(previous = results[1], newest = results[0])
                    }
                }
                item {
                    SectionHeading(
                        overline = "${results.size} GESPEICHERT",
                        title = "Alle Ergebnisse"
                    )
                }
                items(items = results, key = { it.id }) { result ->
                    HistoryCard(
                        result = result,
                        onClick = { onOpenResult(result.id) },
                        onDeleteClick = { pendingDelete = result }
                    )
                }
                item {
                    TextButton(
                        onClick = { showClearDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Verlauf komplett löschen")
                    }
                }
                item {
                    Text(
                        text = "Der JSON-Export enthält deine gespeicherten Ergebnisse, aber keine einzelnen Antworten. Beim Teilen entscheidest du selbst, wohin die Daten gehen.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Ergebnis löschen?") },
            text = {
                Text(
                    "Das Ergebnis vom ${formatDate(target.completedAt)} (${target.fullTypeLabel}) " +
                        "wird dauerhaft von diesem Gerät entfernt."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    pendingDelete = null
                    onDelete(target.id)
                }) {
                    Text("Löschen", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Abbrechen")
                }
            }
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Gesamten Verlauf löschen?") },
            text = {
                Text(
                    "Alle ${results.size} gespeicherten Ergebnisse werden dauerhaft entfernt. " +
                        "Ein laufender Test ist nicht betroffen."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showClearDialog = false
                    onClearAll()
                }) {
                    Text("Alle löschen", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Abbrechen")
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HistoryCard(
    result: TestResult,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    ClickableCard(onClick = onClick, contentPadding = PaddingValues(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = formatDate(result.completedAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = result.typeCode,
                        style = MaterialTheme.typography.headlineMedium,
                        color = scheme.primary
                    )
                    Spacer(Modifier.width(9.dp))
                    Text(
                        text = TypeProfiles[result.typeCode].archetype,
                        style = MaterialTheme.typography.titleSmall,
                        color = scheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(9.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Pill(text = "Konsistenz ${result.meanConsistency.decimalText(2)}")
                    Pill(text = result.quality.label)
                }
            }
            Spacer(Modifier.width(6.dp))
            Column(horizontalAlignment = Alignment.End) {
                CircleIconButton(
                    icon = Icons.Rounded.DeleteOutline,
                    contentDescription = "Ergebnis ${result.fullTypeLabel} vom ${formatDate(result.completedAt)} löschen",
                    onClick = onDeleteClick
                )
                Spacer(Modifier.height(2.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = scheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun ComparisonCard(previous: TestResult, newest: TestResult) {
    val scheme = MaterialTheme.colorScheme
    val largeFont = LocalDensity.current.fontScale > 1.25f
    val sameType = previous.typeCode == newest.typeCode
    SurfaceCard(contentPadding = PaddingValues(20.dp)) {
        Text(
            text = "VERGLEICH DER LETZTEN ZWEI",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
            color = scheme.secondary
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Davor",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
                Text(
                    text = previous.typeCode,
                    style = MaterialTheme.typography.headlineMedium,
                    color = scheme.onBackground
                )
                Text(
                    text = formatDateShort(previous.completedAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = scheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "Aktuell",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
                Text(
                    text = newest.typeCode,
                    style = MaterialTheme.typography.headlineMedium,
                    color = scheme.primary
                )
                Text(
                    text = formatDateShort(newest.completedAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = if (sameType) {
                "Der Buchstabencode ist gleich geblieben. Die folgende Übersicht zeigt, wie stark sich die fünf Dimensionen verschoben haben."
            } else {
                "Der Buchstabencode hat sich verändert. Das kann an knappen Achsen, an der Tagesform oder an echter Entwicklung liegen."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant
        )
        Spacer(Modifier.height(14.dp))
        if (largeFont) {
            Text(
                text = "Big Five",
                style = MaterialTheme.typography.titleSmall,
                color = scheme.onSurface
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Davor → Aktuell · Δ",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant
            )
        } else {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Big Five",
                    style = MaterialTheme.typography.titleSmall,
                    color = scheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Davor → Aktuell · Δ",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(7.dp))
        BigFiveTrait.entries.forEach { trait ->
            val before = previous.bigFive[trait.key] ?: 0.0
            val after = newest.bigFive[trait.key] ?: 0.0
            val delta = (after - before).roundToInt()
            val deltaText = when {
                delta > 0 -> "+$delta"
                else -> delta.toString()
            }
            if (largeFont) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = trait.title,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = deltaText,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (delta == 0) scheme.onSurfaceVariant else scheme.onSurface,
                            textAlign = TextAlign.End
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${before.percentText()} → ${after.percentText()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSurface
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = trait.title,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${before.percentText()} → ${after.percentText()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSurface
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = deltaText,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (delta == 0) scheme.onSurfaceVariant else scheme.onSurface,
                        textAlign = TextAlign.End,
                        modifier = Modifier.widthIn(min = 32.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Δ in Prozentpunkten. Kleine Unterschiede sind normal; erst größere Verschiebungen über mehrere Testungen hinweg lohnen einen genaueren Blick.",
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant
        )
    }
}
