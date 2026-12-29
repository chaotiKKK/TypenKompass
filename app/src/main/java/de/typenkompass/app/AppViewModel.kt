package de.typenkompass.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import de.typenkompass.app.data.ActiveSession
import de.typenkompass.app.data.ItemBank
import de.typenkompass.app.data.ResultStore
import de.typenkompass.app.domain.Scoring

/**
 * Test state and persistence. The store and clock are injected so JVM tests can cover
 * autosave, resume and finishing without Android framework classes.
 */
class AppViewModel(
    private val store: ResultStore,
    private val clock: () -> Long = System::currentTimeMillis
) : ViewModel() {

    var history by mutableStateOf(store.loadHistory())
        private set

    var active by mutableStateOf(store.loadActive(ItemBank.totalCount))
        private set

    var currentIndex by mutableIntStateOf(resumeIndex(active))
        private set

    val totalItems: Int get() = ItemBank.totalCount

    val hasResumableSession: Boolean get() = (active?.answeredCount ?: 0) > 0

    val resumeQuestionNumber: Int
        get() = currentIndex.coerceIn(0, totalItems - 1) + 1

    val activeAnsweredCount: Int get() = active?.answeredCount ?: 0

    fun startNewTest() {
        val session = ActiveSession(
            answers = List(totalItems) { 0 },
            currentIndex = 0,
            startedAt = clock()
        )
        active = session
        currentIndex = 0
        store.saveActive(session)
    }

    fun resumeTest() {
        active?.let { currentIndex = resumeIndex(it) }
    }

    /**
     * Saves one answer and advances. Returns the new result id when the test is finished.
     */
    fun selectAnswer(value: Int): String? {
        val session = active ?: return null
        if (currentIndex !in session.answers.indices) return null
        val updatedAnswers = session.answers.toMutableList()
        updatedAnswers[currentIndex] = value.coerceIn(ItemBank.LIKERT_MIN, ItemBank.LIKERT_MAX)
        val updated = session.copy(answers = updatedAnswers, currentIndex = currentIndex)
        active = updated

        val allComplete = updatedAnswers.all { it in 1..5 }
        if (allComplete && currentIndex == updatedAnswers.lastIndex) {
            return finish(updated)
        }

        val nextUnanswered = (currentIndex + 1 until updatedAnswers.size)
            .firstOrNull { updatedAnswers[it] !in 1..5 }
        val nextIndex = when {
            nextUnanswered != null -> nextUnanswered
            allComplete -> (currentIndex + 1).coerceAtMost(updatedAnswers.lastIndex)
            else -> updatedAnswers.indexOfFirst { it !in 1..5 }.takeIf { it >= 0 } ?: currentIndex
        }
        moveTo(nextIndex)
        return null
    }

    /** Advances from an already answered question, for example after going back to review. */
    fun goNext(): String? {
        val session = active ?: return null
        val allComplete = session.answers.all { it in 1..5 }
        if (currentIndex >= totalItems - 1) {
            if (allComplete) return finish(session.copy(currentIndex = currentIndex))
            val firstOpen = session.answers.indexOfFirst { it !in 1..5 }
            if (firstOpen >= 0) moveTo(firstOpen)
            return null
        }
        moveTo(currentIndex + 1)
        return null
    }

    fun goBack() {
        if (currentIndex > 0) moveTo(currentIndex - 1)
    }

    fun pauseTest() {
        val session = active
        if (session != null && session.answeredCount > 0) {
            store.saveActive(session.copy(currentIndex = currentIndex))
        } else {
            active = null
            currentIndex = 0
            store.clearActive()
        }
    }

    fun deleteResult(id: String) {
        store.deleteResult(id)
        history = store.loadHistory()
    }

    fun clearHistory() {
        store.clearHistory()
        history = emptyList()
    }

    fun historyAsJson(): String = store.historyAsJson()

    private fun moveTo(index: Int) {
        currentIndex = index
        val moved = active?.copy(currentIndex = index)
        active = moved
        if (moved != null) store.saveActive(moved)
    }

    private fun finish(session: ActiveSession): String {
        val now = clock()
        val durationSeconds = ((now - session.startedAt) / 1000L).toInt().coerceAtLeast(1)
        val result = Scoring.score(
            answers = session.answers,
            durationSeconds = durationSeconds,
            completedAt = now
        )
        store.saveResult(result)
        history = store.loadHistory()
        store.clearActive()
        active = null
        currentIndex = 0
        return result.id
    }

    private fun resumeIndex(session: ActiveSession?): Int {
        if (session == null || session.answers.isEmpty()) return 0
        return session.currentIndex.coerceIn(0, session.answers.lastIndex)
    }
}
