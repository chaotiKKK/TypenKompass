package de.typenkompass.app

import de.typenkompass.app.data.AnalystProfiles
import de.typenkompass.app.data.Construct
import de.typenkompass.app.data.ConstructKind
import de.typenkompass.app.data.DiplomatProfiles
import de.typenkompass.app.data.ExplorerProfiles
import de.typenkompass.app.data.ItemBank
import de.typenkompass.app.data.SentinelProfiles
import de.typenkompass.app.data.TypeProfiles
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ItemBankTest {

    @Test
    fun `item bank has 90 items in nine sections of ten`() {
        assertEquals(90, ItemBank.totalCount)
        assertEquals(9, ItemBank.sections.size)
        ItemBank.sections.forEach { section ->
            assertEquals(10, section.items.size)
            assertTrue(section.items.all { it.construct == section.construct })
        }
        assertEquals(Construct.entries.toSet(), ItemBank.sections.map { it.construct }.toSet())
    }

    @Test
    fun `item ids and texts are unique and non-empty`() {
        assertEquals(90, ItemBank.items.map { it.id }.toSet().size)
        assertEquals(90, ItemBank.items.map { it.text }.toSet().size)
        assertTrue(ItemBank.items.none { it.text.isBlank() })
        assertTrue(ItemBank.items.all { it.keyed == 1 || it.keyed == -1 })
    }

    @Test
    fun `preference axes are balanced with five items per pole`() {
        ItemBank.sections.filter { it.construct.kind == ConstructKind.DICHOTOMY }.forEach { section ->
            assertEquals(section.construct.name, 5, section.items.count { it.keyed == 1 })
            assertEquals(section.construct.name, 5, section.items.count { it.keyed == -1 })
        }
    }

    @Test
    fun `big five scales contain positively and negatively keyed items`() {
        ItemBank.sections.filter { it.construct.kind == ConstructKind.BIG_FIVE }.forEach { section ->
            val positive = section.items.count { it.keyed == 1 }
            val negative = section.items.count { it.keyed == -1 }
            assertTrue("${section.construct.name} needs positive items", positive >= 2)
            assertTrue("${section.construct.name} needs reverse-keyed items", negative >= 2)
            assertEquals(10, positive + negative)
        }
    }

    @Test
    fun `section lookup maps every index correctly`() {
        assertEquals(0 to 0, ItemBank.sectionAndPosition(0))
        assertEquals(0 to 9, ItemBank.sectionAndPosition(9))
        assertEquals(1 to 0, ItemBank.sectionAndPosition(10))
        assertEquals(8 to 0, ItemBank.sectionAndPosition(80))
        assertEquals(8 to 9, ItemBank.sectionAndPosition(89))
    }

    @Test
    fun `all 16 type profiles exist exactly once`() {
        assertEquals(16, TypeProfiles.all.size)
        val expected = buildSet {
            for (a in listOf("E", "I")) {
                for (b in listOf("S", "N")) {
                    for (c in listOf("T", "F")) {
                        for (d in listOf("J", "P")) add("$a$b$c$d")
                    }
                }
            }
        }
        assertEquals(expected, TypeProfiles.all.keys)
        assertEquals(4, AnalystProfiles.list.size)
        assertEquals(4, DiplomatProfiles.list.size)
        assertEquals(4, SentinelProfiles.list.size)
        assertEquals(4, ExplorerProfiles.list.size)
    }

    @Test
    fun `every type profile is complete`() {
        TypeProfiles.all.values.forEach { profile ->
            assertTrue(profile.code, profile.archetype.isNotBlank())
            assertTrue(profile.code, profile.tagline.isNotBlank())
            assertTrue(profile.code, profile.overview.length > 80)
            assertTrue(profile.code, profile.strengths.size >= 3)
            assertTrue(profile.code, profile.growth.size >= 3)
            assertTrue(profile.code, profile.work.isNotBlank())
            assertTrue(profile.code, profile.relationships.isNotBlank())
            assertTrue(profile.code, profile.stress.isNotBlank())
        }
    }
}
