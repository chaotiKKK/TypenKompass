package de.typenkompass.app

import de.typenkompass.app.data.ActiveSession
import de.typenkompass.app.data.ItemBank
import de.typenkompass.app.data.ResultStore
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AppViewModelTest {

    private lateinit var storage: InMemoryKeyValueStore
    private lateinit var store: ResultStore
    private var now = 1_700_000_000_000L

    @Before
    fun setUp() {
        storage = InMemoryKeyValueStore()
        store = ResultStore(storage)
        now = 1_700_000_000_000L
    }

    private fun newViewModel(): AppViewModel = AppViewModel(ResultStore(storage), clock = { now })

    @Test
    fun `new view model starts empty`() {
        val vm = newViewModel()
        assertTrue(vm.history.isEmpty())
        assertNull(vm.active)
        assertFalse(vm.hasResumableSession)
        assertEquals(0, vm.activeAnsweredCount)
        assertEquals(1, vm.resumeQuestionNumber)
    }

    @Test
    fun `start without answers leaves no resumable session after reload`() {
        val vm = newViewModel()
        vm.startNewTest()
        assertEquals(ItemBank.totalCount, vm.totalItems)
        assertNotNull(vm.active)
        assertEquals(0, vm.activeAnsweredCount)
        assertFalse(vm.hasResumableSession)

        val untouched = InMemoryKeyValueStore()
        val other = AppViewModel(ResultStore(untouched), clock = { now })
        other.startNewTest()
        val reloaded = AppViewModel(ResultStore(untouched), clock = { now })
        assertNull(reloaded.active)
        assertFalse(reloaded.hasResumableSession)
    }

    @Test
    fun `answers are autosaved and resumed after a reload`() {
        val vm = newViewModel()
        vm.startNewTest()
        now += 2_000L
        assertNull(vm.selectAnswer(5))
        assertNull(vm.selectAnswer(4))

        assertEquals(2, vm.currentIndex)
        assertEquals(2, vm.activeAnsweredCount)
        assertTrue(vm.hasResumableSession)
        assertEquals(3, vm.resumeQuestionNumber)

        val reloaded = newViewModel()
        assertTrue(reloaded.hasResumableSession)
        assertEquals(2, reloaded.activeAnsweredCount)
        assertEquals(2, reloaded.currentIndex)
        assertEquals(3, reloaded.resumeQuestionNumber)
        assertEquals(listOf(5, 4), reloaded.active?.answers?.take(2))
        assertEquals(now - 2_000L, reloaded.active?.startedAt)
    }

    @Test
    fun `reviewing a previous question keeps the reading position after reload`() {
        val vm = newViewModel()
        vm.startNewTest()
        repeat(3) { assertNull(vm.selectAnswer(4)) }
        assertEquals(3, vm.currentIndex)

        vm.goBack()
        vm.goBack()
        assertEquals(1, vm.currentIndex)
        assertEquals(1, vm.active?.currentIndex)

        val reloaded = newViewModel()
        assertEquals(1, reloaded.currentIndex)
        assertEquals(2, reloaded.resumeQuestionNumber)
        reloaded.resumeTest()
        assertEquals(1, reloaded.currentIndex)
    }

    @Test
    fun `changing a reviewed answer autosaves the new value and continues`() {
        val vm = newViewModel()
        vm.startNewTest()
        vm.selectAnswer(2)
        vm.selectAnswer(2)
        vm.selectAnswer(2)
        vm.goBack()
        vm.goBack()
        assertEquals(1, vm.currentIndex)

        assertNull(vm.selectAnswer(5))
        assertEquals(3, vm.currentIndex)

        val reloaded = newViewModel()
        assertEquals(listOf(2, 5, 2), reloaded.active?.answers?.take(3))
        assertEquals(3, reloaded.currentIndex)
    }

    @Test
    fun `goNext from a reviewed question advances one step`() {
        val vm = newViewModel()
        vm.startNewTest()
        vm.selectAnswer(4)
        vm.selectAnswer(4)
        vm.goBack()
        vm.goBack()
        assertEquals(0, vm.currentIndex)

        assertNull(vm.goNext())
        assertEquals(1, vm.currentIndex)
        val reloaded = newViewModel()
        assertEquals(1, reloaded.currentIndex)
    }

    @Test
    fun `pause with zero answers clears the active session`() {
        val vm = newViewModel()
        vm.startNewTest()
        vm.pauseTest()

        assertNull(vm.active)
        assertFalse(vm.hasResumableSession)
        assertFalse(storage.data.containsKey(ResultStore.KEY_ACTIVE))
        assertNull(newViewModel().active)
    }

    @Test
    fun `pause with answers keeps progress and position`() {
        val vm = newViewModel()
        vm.startNewTest()
        vm.selectAnswer(5)
        vm.selectAnswer(3)
        vm.goBack()
        vm.pauseTest()

        assertNotNull(vm.active)
        assertTrue(vm.hasResumableSession)

        val reloaded = newViewModel()
        assertTrue(reloaded.hasResumableSession)
        assertEquals(2, reloaded.activeAnsweredCount)
        assertEquals(1, reloaded.currentIndex)
        assertEquals(listOf(5, 3), reloaded.active?.answers?.take(2))
    }

    @Test
    fun `answering the last question saves the result and clears the active session`() {
        val vm = newViewModel()
        vm.startNewTest()
        now += 600_000L

        var finishedId: String? = null
        for (i in 0 until vm.totalItems) {
            finishedId = vm.selectAnswer(if (i % 2 == 0) 4 else 2)
            if (i < vm.totalItems - 1) assertNull(finishedId)
        }

        assertNotNull(finishedId)
        assertNull(vm.active)
        assertFalse(vm.hasResumableSession)
        assertEquals(1, vm.history.size)
        val result = vm.history.single()
        assertEquals(finishedId, result.id)
        assertEquals(now, result.completedAt)
        assertEquals(600, result.durationSeconds)
        assertEquals(ItemBank.totalCount, result.answersCount)

        val storedHistory = ResultStore(storage).loadHistory()
        assertEquals(listOf(result), storedHistory)
        assertNull(ResultStore(storage).loadActive(ItemBank.totalCount))
        assertFalse(storage.data.containsKey(ResultStore.KEY_ACTIVE))

        val reloaded = newViewModel()
        assertEquals(listOf(result), reloaded.history)
        assertNull(reloaded.active)
    }

    @Test
    fun `duration is at least one second even if the clock stands still`() {
        val vm = newViewModel()
        vm.startNewTest()
        var finishedId: String? = null
        for (i in 0 until vm.totalItems) finishedId = vm.selectAnswer(3)

        assertNotNull(finishedId)
        assertEquals(1, vm.history.single().durationSeconds)
    }

    @Test
    fun `answers are clamped to the valid range`() {
        val vm = newViewModel()
        assertNull(vm.selectAnswer(5))

        vm.startNewTest()
        vm.selectAnswer(9)
        vm.goBack()
        vm.selectAnswer(0)

        val reloaded = newViewModel()
        assertEquals(listOf(1, 0), reloaded.active?.answers?.take(2))
        assertEquals(1, reloaded.activeAnsweredCount)
    }

    @Test
    fun `history is loaded and can be deleted or cleared`() {
        store.saveResult(sampleResult(id = "a", completedAt = 1_000L))
        store.saveResult(sampleResult(id = "b", completedAt = 2_000L))

        val vm = newViewModel()
        assertEquals(listOf("b", "a"), vm.history.map { it.id })

        vm.deleteResult("b")
        assertEquals(listOf("a"), vm.history.map { it.id })
        assertEquals(listOf("a"), ResultStore(storage).loadHistory().map { it.id })

        vm.clearHistory()
        assertTrue(vm.history.isEmpty())
        assertTrue(ResultStore(storage).loadHistory().isEmpty())
    }

    @Test
    fun `history export reflects stored results`() {
        store.saveResult(sampleResult())
        val vm = newViewModel()

        val exported = JSONArray(vm.historyAsJson())
        assertEquals(1, exported.length())
        assertEquals("INFJ", exported.getJSONObject(0).getString("typeCode"))
    }

    @Test
    fun `legacy active session without current index resumes at first unanswered question`() {
        val answers = List(ItemBank.totalCount) { index -> if (index < 3) 4 else 0 }
        val legacy = JSONObject()
            .put("answers", JSONArray(answers))
            .put("startedAt", 1_700_000_000_000L)
        storage.data[ResultStore.KEY_ACTIVE] = legacy.toString()

        val vm = newViewModel()
        assertTrue(vm.hasResumableSession)
        assertEquals(3, vm.currentIndex)
        assertEquals(4, vm.resumeQuestionNumber)
    }

    @Test
    fun `corrupt stored data does not break the view model`() {
        storage.data[ResultStore.KEY_HISTORY] = "{broken"
        storage.data[ResultStore.KEY_ACTIVE] = JSONObject()
            .put("answers", JSONArray(List(ItemBank.totalCount) { 0 }))
            .put("startedAt", 1_000L)
            .toString()

        val vm = newViewModel()
        assertTrue(vm.history.isEmpty())
        assertNull(vm.active)
        assertFalse(vm.hasResumableSession)
    }

    @Test
    fun `an active session is ignored when its answer count does not match the item bank`() {
        store.saveActive(
            ActiveSession(
                answers = List(ItemBank.totalCount - 1) { 3 },
                currentIndex = 0,
                startedAt = 1_000L
            )
        )
        val vm = newViewModel()
        assertNull(vm.active)
    }
}
