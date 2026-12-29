package de.typenkompass.app

import android.content.Context
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import de.typenkompass.app.data.ResultStore
import de.typenkompass.app.ui.HistoryScreen
import de.typenkompass.app.ui.HomeScreen
import de.typenkompass.app.ui.MethodScreen
import de.typenkompass.app.ui.ResultScreen
import de.typenkompass.app.ui.TestScreen
import de.typenkompass.app.ui.theme.TypenKompassTheme

private const val ROUTE_HOME = "home"
private const val ROUTE_TEST = "test"
private const val ROUTE_HISTORY = "history"
private const val ROUTE_METHOD = "method"
private const val ROUTE_RESULT_PREFIX = "result:"

@Composable
fun TypenKompassApp(
    viewModel: AppViewModel = viewModel(
        factory = appViewModelFactory(LocalContext.current.applicationContext)
    )
) {
    TypenKompassTheme {
        // String routes survive configuration changes and process death via rememberSaveable.
        var route by rememberSaveable { mutableStateOf(ROUTE_HOME) }
        var resultOrigin by rememberSaveable { mutableStateOf(ROUTE_HOME) }
        var showRestartDialog by rememberSaveable { mutableStateOf(false) }

        fun startNewTestAndOpen() {
            viewModel.startNewTest()
            resultOrigin = ROUTE_HOME
            route = ROUTE_TEST
        }

        // Every entry point asks first before a resumable session is overwritten.
        val requestNewTest: () -> Unit = {
            if (viewModel.hasResumableSession) showRestartDialog = true else startNewTestAndOpen()
        }

        val effectiveRoute = if (
            route == ROUTE_HOME ||
            route == ROUTE_TEST ||
            route == ROUTE_HISTORY ||
            route == ROUTE_METHOD ||
            route.startsWith(ROUTE_RESULT_PREFIX)
        ) {
            route
        } else {
            ROUTE_HOME
        }

        when {
            effectiveRoute == ROUTE_HOME -> HomeScreen(
                lastResult = viewModel.history.firstOrNull(),
                historyCount = viewModel.history.size,
                hasResumableSession = viewModel.hasResumableSession,
                resumeQuestionNumber = viewModel.resumeQuestionNumber,
                activeAnsweredCount = viewModel.activeAnsweredCount,
                totalItems = viewModel.totalItems,
                onStartNew = requestNewTest,
                onResume = {
                    viewModel.resumeTest()
                    route = ROUTE_TEST
                },
                onOpenHistory = { route = ROUTE_HISTORY },
                onOpenResult = { id ->
                    resultOrigin = ROUTE_HOME
                    route = ROUTE_RESULT_PREFIX + id
                },
                onOpenMethod = { route = ROUTE_METHOD }
            )

            effectiveRoute == ROUTE_TEST -> TestScreen(
                viewModel = viewModel,
                onExit = { route = ROUTE_HOME },
                onFinished = { id ->
                    resultOrigin = ROUTE_HOME
                    route = ROUTE_RESULT_PREFIX + id
                }
            )

            effectiveRoute.startsWith(ROUTE_RESULT_PREFIX) -> {
                val resultId = effectiveRoute.removePrefix(ROUTE_RESULT_PREFIX)
                val result = viewModel.history.firstOrNull { it.id == resultId }
                if (result == null) {
                    LaunchedEffect(resultId) { route = resultOrigin }
                } else {
                    ResultScreen(
                        result = result,
                        onBack = { route = resultOrigin },
                        onRetake = requestNewTest,
                        onHome = { route = ROUTE_HOME }
                    )
                }
            }

            effectiveRoute == ROUTE_HISTORY -> HistoryScreen(
                results = viewModel.history,
                onBack = { route = ROUTE_HOME },
                onOpenResult = { id ->
                    resultOrigin = ROUTE_HISTORY
                    route = ROUTE_RESULT_PREFIX + id
                },
                onStartNew = requestNewTest,
                onDelete = { id -> viewModel.deleteResult(id) },
                onClearAll = { viewModel.clearHistory() },
                historyAsJson = { viewModel.historyAsJson() }
            )

            effectiveRoute == ROUTE_METHOD -> MethodScreen(onBack = { route = ROUTE_HOME })
        }

        if (showRestartDialog) {
            AlertDialog(
                onDismissRequest = { showRestartDialog = false },
                containerColor = MaterialTheme.colorScheme.surface,
                title = { Text("Test neu beginnen?") },
                text = {
                    Text(
                        "Dein laufender Fortschritt (${viewModel.activeAnsweredCount} von " +
                            "${viewModel.totalItems} Fragen) geht verloren. " +
                            "Abgeschlossene Ergebnisse im Verlauf bleiben erhalten."
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        showRestartDialog = false
                        startNewTestAndOpen()
                    }) {
                        Text("Neu beginnen")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showRestartDialog = false }) {
                        Text("Abbrechen")
                    }
                }
            )
        }
    }
}

private fun appViewModelFactory(context: Context): ViewModelProvider.Factory = viewModelFactory {
    initializer { AppViewModel(ResultStore(context)) }
}
