package de.typenkompass.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.typenkompass.app.AppViewModel
import de.typenkompass.app.data.ItemBank
import de.typenkompass.app.ui.components.AppBackground
import de.typenkompass.app.ui.components.CircleIconButton
import de.typenkompass.app.ui.components.OutlinedActionButton
import de.typenkompass.app.ui.components.SurfaceCard
import de.typenkompass.app.ui.theme.cappedHeadingSp
import kotlinx.coroutines.delay

private val ANSWER_OPTIONS = listOf(
    1 to "Stimmt gar nicht",
    2 to "Stimmt eher nicht",
    3 to "Teils/teils",
    4 to "Stimmt eher",
    5 to "Stimmt genau"
)

@Composable
fun TestScreen(
    viewModel: AppViewModel,
    onExit: () -> Unit,
    onFinished: (String) -> Unit
) {
    val session = viewModel.active
    val index = viewModel.currentIndex
    val totalItems = viewModel.totalItems

    if (session == null) {
        LaunchedEffect(Unit) { onExit() }
        return
    }

    var showPauseDialog by remember { mutableStateOf(false) }
    var advancing by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    LaunchedEffect(index) {
        scrollState.scrollTo(0)
        if (advancing) {
            delay(240)
            advancing = false
        }
    }

    val handleSelect: (Int) -> Unit = { value ->
        if (!advancing) {
            advancing = true
            val finishedId = viewModel.selectAnswer(value)
            if (finishedId != null) onFinished(finishedId)
        }
    }

    val handleNext: () -> Unit = {
        if (!advancing) {
            advancing = true
            val finishedId = viewModel.goNext()
            if (finishedId != null) onFinished(finishedId)
        }
    }

    BackHandler {
        if (index > 0) {
            if (!advancing) viewModel.goBack()
        } else {
            showPauseDialog = true
        }
    }

    AppBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircleIconButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "Test pausieren",
                    onClick = { showPauseDialog = true }
                )
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Frage ${index + 1} von $totalItems",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (index == totalItems - 1) {
                            "Letzte Frage"
                        } else {
                            "≈ ${((totalItems - index - 1) * 8 / 60).coerceAtLeast(1)} Min übrig"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (index > 0) {
                    CircleIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Vorherige Frage",
                        onClick = { if (!advancing) viewModel.goBack() }
                    )
                } else {
                    Spacer(Modifier.size(48.dp))
                }
            }

            Spacer(Modifier.height(14.dp))
            LinearProgressIndicator(
                progress = { (index + 1).toFloat() / totalItems.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(CircleShape)
                    .semantics { contentDescription = "Fortschritt: Frage ${index + 1} von $totalItems" },
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
            )

            Crossfade(
                targetState = index,
                animationSpec = tween(durationMillis = 160),
                label = "question"
            ) { shownIndex ->
                val item = ItemBank.items[shownIndex]
                val construct = item.construct
                val (sectionIndex, sectionPosition) = ItemBank.sectionAndPosition(shownIndex)
                val shownAnswer = session.answers.getOrNull(shownIndex)?.takeIf { it in 1..5 }

                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(Modifier.height(22.dp))
                    Text(
                        text = "TEIL ${sectionIndex + 1} VON ${ItemBank.sections.size} · ${construct.shortTitle.uppercase()}",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = construct.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (sectionPosition == 0) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = construct.sectionQuestion,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(Modifier.height(16.dp))
                    SurfaceCard(
                        modifier = Modifier.semantics(mergeDescendants = true) {
                            liveRegion = LiveRegionMode.Polite
                        },
                        shape = RoundedCornerShape(26.dp),
                        contentPadding = PaddingValues(22.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(16.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondary)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "WIE SEHR STIMMT DAS?",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(13.dp))
                        Text(
                            text = item.text,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = cappedHeadingSp(21f),
                                lineHeight = cappedHeadingSp(29f),
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(Modifier.height(18.dp))
                    Text(
                        text = "Wähle die Antwort, die dir am nächsten kommt.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Column(modifier = Modifier.selectableGroup()) {
                        ANSWER_OPTIONS.forEachIndexed { optionIndex, (value, label) ->
                            AnswerOption(
                                label = label,
                                selected = shownAnswer == value,
                                enabled = !advancing,
                                onClick = { handleSelect(value) }
                            )
                            if (optionIndex != ANSWER_OPTIONS.lastIndex) {
                                Spacer(Modifier.height(9.dp))
                            }
                        }
                    }

                    if (shownAnswer != null) {
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "Deine Antwort ist gespeichert. Wähle eine andere Option, um sie zu ändern, oder gehe weiter.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedActionButton(
                            text = if (shownIndex == totalItems - 1) "Test abschließen" else "Weiter",
                            onClick = handleNext,
                            icon = Icons.AutoMirrored.Filled.ArrowForward,
                            enabled = !advancing
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                }
            }
        }
    }

    if (showPauseDialog) {
        val answered = session.answeredCount
        AlertDialog(
            onDismissRequest = { showPauseDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(if (answered > 0) "Test pausieren?" else "Test beenden?") },
            text = {
                Text(
                    if (answered > 0) {
                        "Dein Fortschritt ($answered von $totalItems Fragen) wird auf diesem Gerät gespeichert. Du kannst später weitermachen."
                    } else {
                        "Du hast noch keine Frage beantwortet. Es wird kein Fortschritt gespeichert."
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showPauseDialog = false
                    viewModel.pauseTest()
                    onExit()
                }) {
                    Text(if (answered > 0) "Pausieren" else "Beenden")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPauseDialog = false }) {
                    Text("Weiter")
                }
            }
        )
    }
}

@Composable
private fun AnswerOption(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    val background = if (selected) scheme.primaryContainer else scheme.surface
    val borderColor = if (selected) scheme.primary else scheme.outlineVariant
    val contentColor = if (selected) scheme.onPrimaryContainer else scheme.onSurface

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(shape)
            .background(background)
            .border(1.5.dp, borderColor, shape)
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = contentColor.copy(alpha = if (enabled) 1f else 0.6f),
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(if (selected) scheme.primary else Color.Transparent)
                .border(2.dp, if (selected) scheme.primary else scheme.outline, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = scheme.onPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
