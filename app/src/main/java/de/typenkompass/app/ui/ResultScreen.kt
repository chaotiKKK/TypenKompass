package de.typenkompass.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import de.typenkompass.app.data.TestResult
import de.typenkompass.app.data.TypeProfiles
import de.typenkompass.app.domain.buildShareText
import de.typenkompass.app.domain.sharePlainText
import de.typenkompass.app.ui.components.AppBackground
import de.typenkompass.app.ui.components.CircleIconButton
import de.typenkompass.app.ui.components.OutlinedActionButton
import de.typenkompass.app.ui.components.PrimaryButton
import de.typenkompass.app.ui.components.ScreenHeader

@Composable
fun ResultScreen(
    result: TestResult,
    onBack: () -> Unit,
    onRetake: () -> Unit,
    onHome: () -> Unit
) {
    val context = LocalContext.current
    val profile = TypeProfiles[result.typeCode]
    val share = {
        sharePlainText(
            context = context,
            chooserTitle = "Mein TypenKompass-Ergebnis",
            text = buildShareText(result)
        )
    }

    BackHandler { onBack() }

    AppBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .clipToBounds(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                ScreenHeader(
                    title = "Dein Ergebnis",
                    onBack = onBack,
                    actions = {
                        CircleIconButton(
                            icon = Icons.Rounded.Share,
                            contentDescription = "Ergebnis teilen",
                            onClick = share
                        )
                    }
                )
            }
            item { ResultHeroCard(result = result, profile = profile) }
            item { ResultQuickStats(result = result) }
            item { PreferenceAxesSection(result = result) }
            item { BigFiveSection(result = result) }
            item { TypeDetailSection(result = result, profile = profile) }
            item { TypeProximitySection(result = result) }
            item { AnswerQualitySection(result = result) }
            item { ResultCaveatCard() }
            item {
                PrimaryButton(
                    text = "Ergebnis teilen",
                    onClick = share,
                    icon = Icons.Rounded.Share
                )
            }
            item {
                OutlinedActionButton(
                    text = "Test wiederholen",
                    onClick = onRetake,
                    icon = Icons.Rounded.Refresh
                )
            }
            item {
                TextButton(
                    onClick = onHome,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Zur Startseite",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
            item {
                Text(
                    text = "Automatisch im Verlauf gespeichert. Beim Teilen wird nur der Text weitergegeben, den du hier siehst.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
