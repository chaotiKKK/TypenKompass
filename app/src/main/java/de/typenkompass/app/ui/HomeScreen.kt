package de.typenkompass.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.typenkompass.app.data.TestResult
import de.typenkompass.app.data.UpdateChecker
import de.typenkompass.app.data.UpdateInfo
import de.typenkompass.app.domain.decimalText
import de.typenkompass.app.domain.formatDateShort
import de.typenkompass.app.domain.probabilityText
import de.typenkompass.app.ui.components.AppBackground
import de.typenkompass.app.ui.components.BrandMark
import de.typenkompass.app.ui.components.CircleIconButton
import de.typenkompass.app.ui.components.ClickableCard
import de.typenkompass.app.ui.components.Pill
import de.typenkompass.app.ui.components.PrimaryButton
import de.typenkompass.app.ui.components.SectionHeading
import de.typenkompass.app.ui.components.SurfaceCard
import de.typenkompass.app.ui.theme.Forest
import de.typenkompass.app.ui.theme.ForestDeep
import de.typenkompass.app.ui.theme.ForestLight
import de.typenkompass.app.ui.theme.Gold
import de.typenkompass.app.ui.theme.HeroOverline
import de.typenkompass.app.ui.theme.Paper
import de.typenkompass.app.ui.theme.Sage
import de.typenkompass.app.ui.theme.TerracottaSoft
import de.typenkompass.app.ui.theme.OnSage
import de.typenkompass.app.ui.theme.OnTerracottaSoft

@Composable
fun HomeScreen(
    lastResult: TestResult?,
    historyCount: Int,
    hasResumableSession: Boolean,
    resumeQuestionNumber: Int,
    activeAnsweredCount: Int,
    totalItems: Int,
    onStartNew: () -> Unit,
    onResume: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenResult: (String) -> Unit,
    onOpenMethod: () -> Unit
) {
    val largeFont = LocalDensity.current.fontScale > 1.25f
    val context = LocalContext.current
    var updateInfo by remember { mutableStateOf<UpdateInfo?>(null) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val info = UpdateChecker.check(
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "0.0.0"
        )
        if (info != null) {
            updateInfo = info
            showUpdateDialog = true
        }
    }
    AppBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .clipToBounds(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BrandMark(markSize = if (largeFont) 36.dp else 42.dp)
                    Spacer(Modifier.width(if (largeFont) 10.dp else 12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "TypenKompass",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Persönlichkeit verstehen",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box {
                        CircleIconButton(
                            icon = Icons.Rounded.History,
                            contentDescription = if (historyCount > 0) {
                                "Verlauf öffnen, $historyCount gespeichert"
                            } else {
                                "Verlauf öffnen"
                            },
                            onClick = onOpenHistory
                        )
                        if (historyCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 3.dp, y = (-3).dp)
                                    .size(19.dp)
                                    .clearAndSetSemantics {}
                                    .background(MaterialTheme.colorScheme.secondary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = historyCount.coerceAtMost(9).toString(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        letterSpacing = 0.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSecondary
                                )
                            }
                        }
                    }
                }
            }

            item { HeroCard(hasResumableSession, resumeQuestionNumber, activeAnsweredCount, totalItems, onStartNew, onResume) }

            if (lastResult != null) {
                item {
                    if (largeFont) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            SectionHeading(
                                overline = "ZULETZT",
                                title = "Dein letztes Ergebnis"
                            )
                            Spacer(Modifier.height(2.dp))
                            TextButton(onClick = onOpenHistory) {
                                Text("Verlauf ($historyCount)")
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SectionHeading(
                                overline = "ZULETZT",
                                title = "Dein letztes Ergebnis",
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = onOpenHistory) {
                                Text("Verlauf ($historyCount)")
                            }
                        }
                    }
                }
                item { LastResultCard(result = lastResult, onClick = { onOpenResult(lastResult.id) }) }
            }

            item {
                SectionHeading(
                    overline = "WAS DU BEKOMMST",
                    title = "Mehr als vier Buchstaben",
                    subtitle = "Der Test verbindet drei Perspektiven auf dieselben Antworten."
                )
            }
            item {
                FeatureCard(
                    icon = Icons.Rounded.Psychology,
                    iconContainer = Sage,
                    iconTint = OnSage,
                    title = "16-Typen-Profil",
                    text = "Vier Präferenzachsen zeigen, wie du Energie tankst, Informationen aufnimmst, entscheidest und planst – mit Klarheit pro Achse."
                )
            }
            item {
                FeatureCard(
                    icon = Icons.Rounded.Insights,
                    iconContainer = TerracottaSoft,
                    iconTint = OnTerracottaSoft,
                    title = "Big Five",
                    text = "Fünf breite Persönlichkeitsdimensionen ordnen dein Profil unabhängig vom Buchstabencode ein."
                )
            }
            item {
                FeatureCard(
                    icon = Icons.Rounded.Verified,
                    iconContainer = MaterialTheme.colorScheme.surfaceVariant,
                    iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                    title = "Qualität & Typnähe",
                    text = "Konsistenzindex, Antwortmuster und die drei plausibelsten Typen zeigen, wie eindeutig dein Ergebnis ist."
                )
            }

            item {
                ClickableCard(
                    onClick = onOpenMethod,
                    color = TerracottaSoft,
                    showBorder = false,
                    contentPadding = PaddingValues(20.dp)
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Rounded.Science,
                            contentDescription = null,
                            tint = OnTerracottaSoft,
                            modifier = Modifier
                                .padding(top = 3.dp)
                                .size(22.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "METHODE & GRENZEN",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                                color = OnTerracottaSoft.copy(alpha = 0.78f)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Wissenschaftlich orientiert. Ehrlich begrenzt.",
                                style = MaterialTheme.typography.titleLarge,
                                color = OnTerracottaSoft
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Kein Fragebogen bestimmt einen Menschen eindeutig. Hier liest du, woher die Fragen kommen, wie gerechnet wird und was das Ergebnis nicht kann.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = OnTerracottaSoft.copy(alpha = 0.86f)
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Methode ansehen",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = OnTerracottaSoft
                                )
                                Spacer(Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = OnTerracottaSoft,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                SurfaceCard(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Alles bleibt auf deinem Gerät. Keine Anmeldung, keine Werbung. Internet nur für Update-Prüfung.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Text(
                    text = "TypenKompass · Für Selbsterkenntnis, nicht für Diagnosen",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        if (showUpdateDialog && updateInfo != null) {
            val info = updateInfo!!
            AlertDialog(
                onDismissRequest = { showUpdateDialog = false },
                title = { Text("Neue Version verfügbar") },
                text = { Text("Version ${info.version} ist verfügbar. Möchtest du sie herunterladen und installieren?") },
                confirmButton = {
                    TextButton(onClick = {
                        showUpdateDialog = false
                        UpdateChecker.openDownload(context, info)
                    }) { Text("Herunterladen") }
                },
                dismissButton = {
                    TextButton(onClick = { showUpdateDialog = false }) { Text("Später") }
                }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroCard(
    hasResumableSession: Boolean,
    resumeQuestionNumber: Int,
    activeAnsweredCount: Int,
    totalItems: Int,
    onStartNew: () -> Unit,
    onResume: () -> Unit
) {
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
                radius = w * 0.46f,
                center = Offset(w * 0.96f, h * 0.02f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.09f),
                radius = w * 0.32f,
                center = Offset(w * 1.02f, h * 0.72f),
                style = Stroke(
                    width = 1.4.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 9f), 0f)
                )
            )
            drawCircle(
                color = Gold.copy(alpha = 0.25f),
                radius = w * 0.2f,
                center = Offset(w * 0.92f, h * 0.93f),
                style = Stroke(width = 1.2.dp.toPx())
            )
        }
        Column(modifier = Modifier.padding(24.dp)) {
            Text(
                text = "UMFASSENDER PERSÖNLICHKEITSTEST",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp),
                color = HeroOverline
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Wer du bist, hat viele Facetten.",
                style = MaterialTheme.typography.headlineLarge,
                color = Paper
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Verstehe, wie du denkst, fühlst und entscheidest – mit einem Profil aus 16-Typen-Modell und Big Five.",
                style = MaterialTheme.typography.bodyMedium,
                color = Paper.copy(alpha = 0.84f)
            )
            Spacer(Modifier.height(16.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HeroChip(text = "$totalItems Fragen")
                HeroChip(text = "≈ 12 Min")
                HeroChip(text = "4 Achsen")
                HeroChip(text = "Big Five")
                HeroChip(text = "9 Skalen")
            }
            Spacer(Modifier.height(20.dp))
            if (hasResumableSession) {
                Text(
                    text = "Du hast $activeAnsweredCount von $totalItems Fragen beantwortet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Paper.copy(alpha = 0.9f)
                )
                Spacer(Modifier.height(8.dp))
                PrimaryButton(
                    text = "Test fortsetzen",
                    onClick = onResume,
                    icon = Icons.AutoMirrored.Filled.ArrowForward,
                    containerColor = Paper,
                    contentColor = ForestDeep
                )
                Spacer(Modifier.height(4.dp))
                TextButton(
                    onClick = onStartNew,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        text = "Neu beginnen",
                        style = MaterialTheme.typography.labelLarge,
                        color = Paper.copy(alpha = 0.88f)
                    )
                }
                Text(
                    text = "Weiter bei Frage $resumeQuestionNumber",
                    style = MaterialTheme.typography.bodySmall,
                    color = Paper.copy(alpha = 0.9f),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            } else {
                PrimaryButton(
                    text = "Test starten",
                    onClick = onStartNew,
                    icon = Icons.AutoMirrored.Filled.ArrowForward,
                    containerColor = Paper,
                    contentColor = ForestDeep
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Ohne Anmeldung. Unterbrechbar und automatisch gespeichert.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Paper.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
private fun HeroChip(text: String) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(Paper.copy(alpha = 0.12f))
            .padding(horizontal = 11.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.3.sp),
            color = Paper.copy(alpha = 0.95f)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LastResultCard(result: TestResult, onClick: () -> Unit) {
    ClickableCard(onClick = onClick, contentPadding = PaddingValues(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = result.typeCode,
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Box(Modifier.padding(top = 8.dp)) {
                        Pill(
                            text = result.stabilityLabel,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${de.typenkompass.app.data.TypeProfiles[result.typeCode].archetype} · ${formatDateShort(result.completedAt)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Pill(text = "Typnähe ${result.topProbability.probabilityText()}")
                    Pill(text = "Konsistenz ${result.meanConsistency.decimalText(2)}")
                }
            }
            Spacer(Modifier.width(10.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun FeatureCard(
    icon: ImageVector,
    iconContainer: Color,
    iconTint: Color,
    title: String,
    text: String
) {
    SurfaceCard(contentPadding = PaddingValues(18.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(iconContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(23.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
