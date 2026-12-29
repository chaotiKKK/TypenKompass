package de.typenkompass.app

import de.typenkompass.app.data.ActiveSession
import de.typenkompass.app.data.ItemBank
import de.typenkompass.app.data.ResultStore
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ResultStoreTest {

    private lateinit var storage: InMemoryKeyValueStore
    private lateinit var store: ResultStore

    @Before
    fun setUp() {
        storage = InMemoryKeyValueStore()
        store = ResultStore(storage)
    }

    @Test
    fun `empty store returns no history and no active session`() {
        assertTrue(store.loadHistory().isEmpty())
        assertNull(store.loadActive(ItemBank.totalCount))
        assertEquals("[]", store.historyAsJson())
    }

    @Test
    fun `history round-trips every field of a result`() {
        val original = sampleResult()
        assertEquals("INFJ", original.typeCode)
        assertEquals("A/T", original.stabilityCode)
        assertTrue(original.flags.isNotEmpty())

        store.saveResult(original)
        val loaded = ResultStore(storage).loadHistory()

        assertEquals(listOf(original), loaded)
        assertEquals(original.dimensionScores, loaded.single().dimensionScores)
        assertEquals(original.bigFive, loaded.single().bigFive)
        assertEquals(original.consistencies, loaded.single().consistencies)
        assertEquals(original.topTypes, loaded.single().topTypes)
        assertEquals(original.flags, loaded.single().flags)
    }

    @Test
    fun `history is returned newest first regardless of save order`() {
        val older = sampleResult(id = "older", completedAt = 1_000L)
        val newer = sampleResult(id = "newer", completedAt = 2_000L)

        store.saveResult(older)
        store.saveResult(newer)
        assertEquals(listOf("newer", "older"), store.loadHistory().map { it.id })

        storage.data.remove(ResultStore.KEY_HISTORY)
        store.saveResult(newer)
        store.saveResult(older)
        assertEquals(listOf("newer", "older"), store.loadHistory().map { it.id })
    }

    @Test
    fun `saving the same result id again replaces the older entry`() {
        store.saveResult(sampleResult(id = "same", completedAt = 1_000L, durationSeconds = 500))
        store.saveResult(sampleResult(id = "same", completedAt = 2_000L, durationSeconds = 900))

        val loaded = store.loadHistory()
        assertEquals(1, loaded.size)
        assertEquals(2_000L, loaded.single().completedAt)
        assertEquals(900, loaded.single().durationSeconds)
    }

    @Test
    fun `duplicate ids in stored raw data keep only the newest entry`() {
        store.saveResult(sampleResult(id = "dup", completedAt = 1_000L))
        val raw = JSONArray(storage.data.getValue(ResultStore.KEY_HISTORY))
        val oldEntry = raw.getJSONObject(0)
        val newEntry = JSONObject(oldEntry.toString()).put("completedAt", 5_000L)
        storage.data[ResultStore.KEY_HISTORY] = JSONArray().put(newEntry).put(oldEntry).toString()

        val loaded = store.loadHistory()
        assertEquals(1, loaded.size)
        assertEquals(5_000L, loaded.single().completedAt)
    }

    @Test
    fun `history keeps at most 50 results and drops the oldest`() {
        for (i in 0 until 55) {
            store.saveResult(sampleResult(id = "id-$i", completedAt = 1_000_000L + i * 1_000L))
        }

        val loaded = store.loadHistory()
        assertEquals(ResultStore.MAX_HISTORY, loaded.size)
        assertEquals("id-54", loaded.first().id)
        assertEquals("id-5", loaded.last().id)
        assertFalse(loaded.any { it.id == "id-0" || it.id == "id-4" })
    }

    @Test
    fun `loading raw history with more than 50 entries truncates it`() {
        val array = JSONArray()
        store.saveResult(sampleResult(id = "template", completedAt = 999_999_999L))
        val template = JSONArray(storage.data.getValue(ResultStore.KEY_HISTORY)).getJSONObject(0)
        for (i in 0 until 52) {
            array.put(JSONObject(template.toString()).put("id", "raw-$i").put("completedAt", 1_000L + i))
        }
        storage.data[ResultStore.KEY_HISTORY] = array.toString()

        val loaded = store.loadHistory()
        assertEquals(50, loaded.size)
        assertEquals("raw-51", loaded.first().id)
    }

    @Test
    fun `delete removes one result and clear removes all without touching the active session`() {
        val a = sampleResult(id = "a", completedAt = 1_000L)
        val b = sampleResult(id = "b", completedAt = 2_000L)
        val active = ActiveSession(
            answers = List(ItemBank.totalCount) { if (it == 0) 5 else 0 },
            currentIndex = 1,
            startedAt = 1_234_567L
        )
        store.saveResult(a)
        store.saveResult(b)
        store.saveActive(active)

        store.deleteResult("a")
        assertEquals(listOf("b"), store.loadHistory().map { it.id })
        store.deleteResult("does-not-exist")
        assertEquals(listOf("b"), store.loadHistory().map { it.id })

        store.clearHistory()
        assertTrue(store.loadHistory().isEmpty())
        assertEquals(active, store.loadActive(ItemBank.totalCount))
        assertTrue(storage.data.containsKey(ResultStore.KEY_ACTIVE))
    }

    @Test
    fun `history export is readable JSON without raw answers`() {
        val result = sampleResult()
        store.saveResult(result)

        val exported = store.historyAsJson()
        val array = JSONArray(exported)
        assertEquals(1, array.length())
        val entry = array.getJSONObject(0)
        assertEquals(result.typeCode, entry.getString("typeCode"))
        assertEquals(result.id, entry.getString("id"))
        assertFalse(entry.has("answers"))
        assertTrue(exported.contains("\n  "))
    }

    @Test
    fun `corrupt top-level history JSON is ignored`() {
        storage.data[ResultStore.KEY_HISTORY] = "{this is not json"
        assertTrue(store.loadHistory().isEmpty())

        storage.data[ResultStore.KEY_HISTORY] = "{\"not\":\"an array\"}"
        assertTrue(store.loadHistory().isEmpty())

        storage.data[ResultStore.KEY_HISTORY] = ""
        assertTrue(store.loadHistory().isEmpty())
    }

    @Test
    fun `malformed entries are dropped while valid entries survive`() {
        val valid = sampleResult()
        store.saveResult(valid)
        val array = JSONArray(storage.data.getValue(ResultStore.KEY_HISTORY))
        array.put(JSONObject().put("id", "missing-fields"))
        array.put(JSONObject.NULL)
        array.put("not an object")
        array.put(42)
        array.put(JSONArray().put("not an object either"))
        storage.data[ResultStore.KEY_HISTORY] = array.toString()

        assertEquals(listOf(valid), store.loadHistory())
    }

    @Test
    fun `invalid fields make a history entry invalid`() {
        store.saveResult(sampleResult())
        val base = JSONArray(storage.data.getValue(ResultStore.KEY_HISTORY)).getJSONObject(0)

        val cases = listOf<Pair<String, (JSONObject) -> Unit>>(
            "blank id" to { it.put("id", "  ") },
            "missing id" to { it.remove("id") },
            "zero completion time" to { it.put("completedAt", 0L) },
            "negative duration" to { it.put("durationSeconds", -1) },
            "unknown type code" to { it.put("typeCode", "XXXX") },
            "unknown stability code" to { it.put("stabilityCode", "Z") },
            "missing dimension score" to { it.getJSONObject("dimensionScores").remove("energy") },
            "out-of-range dimension score" to { it.getJSONObject("dimensionScores").put("energy", 150.0) },
            "missing big five trait" to { it.getJSONObject("bigFive").remove("stability") },
            "out-of-range consistency" to { it.getJSONObject("consistencies").put("openness", 1.5) },
            "invalid mean consistency" to { it.put("meanConsistency", -0.1) },
            "unknown confidence" to { it.put("confidence", "VIELLEICHT") },
            "unknown quality" to { it.put("quality", "SEHR_GUT") },
            "missing top types" to { it.remove("topTypes") },
            "empty top types" to { it.put("topTypes", JSONArray()) },
            "unknown top type" to {
                it.put("topTypes", JSONArray().put(JSONObject().put("code", "ZZZZ").put("probability", 0.1)))
            },
            "invalid top probability" to {
                it.put("topTypes", JSONArray().put(JSONObject().put("code", "INFJ").put("probability", 2.0)))
            },
            "duplicate top types" to {
                it.put(
                    "topTypes",
                    JSONArray()
                        .put(JSONObject().put("code", "INFJ").put("probability", 0.5))
                        .put(JSONObject().put("code", "INFJ").put("probability", 0.5))
                )
            },
            "missing flags" to { it.remove("flags") },
            "non-string flag" to { it.put("flags", JSONArray().put(7)) },
            "invalid mode share" to { it.put("modeShare", 1.2) },
            "zero answer count" to { it.put("answersCount", 0) }
        )

        cases.forEach { (name, mutate) ->
            val copy = JSONObject(base.toString())
            mutate(copy)
            storage.data[ResultStore.KEY_HISTORY] = JSONArray().put(copy).toString()
            assertTrue(name, store.loadHistory().isEmpty())
        }
    }

    @Test
    fun `active session round-trips and keeps the stored reading position`() {
        val answers = List(ItemBank.totalCount) { index ->
            when (index) {
                0 -> 5
                1 -> 4
                2 -> 3
                else -> 0
            }
        }
        val session = ActiveSession(answers = answers, currentIndex = 1, startedAt = 1_700_000_000_000L)

        store.saveActive(session)
        val loaded = ResultStore(storage).loadActive(ItemBank.totalCount)

        assertEquals(session, loaded)
        assertEquals(1, loaded?.currentIndex)
        assertEquals(3, loaded?.answeredCount)
    }

    @Test
    fun `loadActive rejects malformed or inconsistent sessions`() {
        val validAnswers = List(ItemBank.totalCount) { if (it == 0) 5 else 0 }

        assertNull(store.loadActive(0))
        assertNull(store.loadActive(-5))

        storage.data[ResultStore.KEY_ACTIVE] = "not json"
        assertNull(store.loadActive(ItemBank.totalCount))

        storage.data[ResultStore.KEY_ACTIVE] = JSONObject().put("answers", JSONArray(validAnswers))
            .put("currentIndex", 1).put("startedAt", 1_000L).toString()
        assertEquals(1, store.loadActive(ItemBank.totalCount)?.currentIndex)

        assertNull(store.loadActive(0))
    }

    @Test
    fun `active session with invalid answers or timestamp is rejected`() {
        val validAnswers = List(ItemBank.totalCount) { if (it == 0) 5 else 0 }

        fun write(
            answers: Any? = JSONArray(validAnswers),
            startedAt: Any? = 1_700_000_000_000L,
            includeAnswers: Boolean = true,
            includeStartedAt: Boolean = true
        ) {
            val obj = JSONObject()
            if (includeAnswers) obj.put("answers", answers)
            if (includeStartedAt) obj.put("startedAt", startedAt)
            obj.put("currentIndex", 1)
            storage.data[ResultStore.KEY_ACTIVE] = obj.toString()
        }

        fun assertRejected(name: String, session: ActiveSession?) {
            assertNull(name, session)
        }

        write(answers = JSONArray(validAnswers.take(ItemBank.totalCount - 1)))
        assertRejected("too few answers", store.loadActive(ItemBank.totalCount))

        write(answers = JSONArray(validAnswers.plus(3)))
        assertRejected("too many answers", store.loadActive(ItemBank.totalCount))

        write(answers = JSONArray(List(ItemBank.totalCount) { 0 }))
        assertRejected("all unanswered", store.loadActive(ItemBank.totalCount))

        write(answers = JSONArray(validAnswers.toMutableList().also { it[2] = 6 }))
        assertRejected("answer above range", store.loadActive(ItemBank.totalCount))

        write(answers = JSONArray(validAnswers.toMutableList().also { it[2] = -1 }))
        assertRejected("answer below range", store.loadActive(ItemBank.totalCount))

        val withString = validAnswers.toMutableList<Any>().also { it[2] = "3" }
        write(answers = JSONArray(withString))
        assertRejected("non-numeric answer", store.loadActive(ItemBank.totalCount))

        write(includeAnswers = false)
        assertRejected("missing answers", store.loadActive(ItemBank.totalCount))

        write(answers = "not an array")
        assertRejected("answers not an array", store.loadActive(ItemBank.totalCount))

        write(includeStartedAt = false)
        assertRejected("missing timestamp", store.loadActive(ItemBank.totalCount))

        write(startedAt = 0L)
        assertRejected("zero timestamp", store.loadActive(ItemBank.totalCount))

        write(startedAt = -5L)
        assertRejected("negative timestamp", store.loadActive(ItemBank.totalCount))

        write(startedAt = "gestern")
        assertRejected("non-numeric timestamp", store.loadActive(ItemBank.totalCount))
    }

    @Test
    fun `missing or invalid current index falls back to the first unanswered question`() {
        val answers = List(ItemBank.totalCount) { index -> if (index < 4) 3 else 0 }
        fun write(index: Any?, includeIndex: Boolean = true) {
            val obj = JSONObject()
                .put("answers", JSONArray(answers))
                .put("startedAt", 1_700_000_000_000L)
            if (includeIndex && index != null) obj.put("currentIndex", index)
            storage.data[ResultStore.KEY_ACTIVE] = obj.toString()
        }

        write(index = null, includeIndex = false)
        assertEquals(4, store.loadActive(ItemBank.totalCount)?.currentIndex)

        listOf<Any>(-1, ItemBank.totalCount, 999, "2").forEach { invalid ->
            write(index = invalid)
            assertEquals("currentIndex=$invalid", 4, store.loadActive(ItemBank.totalCount)?.currentIndex)
        }

        write(index = 2)
        assertEquals(2, store.loadActive(ItemBank.totalCount)?.currentIndex)
    }

    @Test
    fun `active session with all questions answered still loads`() {
        val answers = List(ItemBank.totalCount) { 4 }
        store.saveActive(ActiveSession(answers = answers, currentIndex = ItemBank.totalCount - 1, startedAt = 5_000L))

        val loaded = store.loadActive(ItemBank.totalCount)
        assertEquals(ItemBank.totalCount, loaded?.answeredCount)
        assertEquals(ItemBank.totalCount - 1, loaded?.currentIndex)
    }
}
