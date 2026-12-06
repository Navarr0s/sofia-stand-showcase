package solutions.sofia.stand

import org.junit.Assert.*
import org.junit.Test

class StandbySceneDeckTest {
    private val base = StandbySceneOps.defaults("MUSICA")

    @Test fun newSceneIsIndependentFromBuiltinsAndSelected() {
        val next = StandbySceneDeck.add(base, StandbyScene.MUSIC, "added-test0001")
        assertEquals(4, next.entries.size)
        assertEquals(4, next.visibleEntries.size)
        assertEquals("added-test0001", next.initialEntryId)
        assertEquals(StandbyScene.MUSIC, next.entries.last().kind)
    }

    @Test fun multipleMusicScenesKeepUniqueIdentity() {
        val one = StandbySceneDeck.add(base, StandbyScene.MUSIC, "added-test0001")
        val two = StandbySceneDeck.add(one, StandbyScene.MUSIC, "added-test0002")
        assertEquals(5, two.entries.size)
        assertEquals(two.entries.size, two.entries.map { it.id }.distinct().size)
        assertEquals("added-test0002", two.initialEntryId)
    }

    @Test fun moveAnySceneAcrossBuiltInBoundaries() {
        val added = StandbySceneDeck.add(base, StandbyScene.CLOCK, "added-test0001")
        val moved = StandbySceneDeck.move(added, "added-test0001", -1)
        assertEquals("added-test0001", moved.entries[2].id)
        assertEquals("base-MUSIC", moved.entries[3].id)
        assertEquals("added-test0001", moved.initialEntryId)
    }

    @Test fun renameAndDeleteCustomButNotBuiltins() {
        val added = StandbySceneDeck.add(base, StandbyScene.DUO, "added-test0001")
        val renamed = StandbySceneDeck.rename(added, "added-test0001", "  Mis widgets  ")
        assertEquals("Mis widgets", renamed.entries.last().title)
        assertEquals(renamed, StandbySceneDeck.remove(renamed, "base-CLOCK"))
        val removed = StandbySceneDeck.remove(renamed, "added-test0001")
        assertEquals(3, removed.entries.size)
        assertEquals(3, removed.visibleEntries.size)
    }

    @Test fun lastVisibleSceneCannotBeHidden() {
        var next = StandbySceneDeck.add(base, StandbyScene.MUSIC, "added-test0001")
        for (kind in StandbyScene.entries) {
            next = StandbySceneDeck.toggleVisible(next, "base-" + kind.name)
        }
        assertEquals(1, next.visibleEntries.size)
        val unchanged = StandbySceneDeck.toggleVisible(next, "added-test0001")
        assertEquals(next, unchanged)
    }

    @Test fun addedCanBeHiddenWithoutBeingDeleted() {
        val cfg = StandbySceneDeck.add(base, StandbyScene.DUO, "added-test0001")
        val hidden = StandbySceneDeck.toggleVisible(cfg, "added-test0001")
        assertEquals(3, hidden.visibleEntries.size)
        assertEquals(4, hidden.entries.size)
        assertEquals(4, StandbySceneDeck.toggleVisible(hidden, "added-test0001").visibleEntries.size)
    }

    @Test fun userScenesAreBounded() {
        var cfg = base
        repeat(35) {
            cfg = StandbySceneDeck.add(cfg, StandbyScene.DUO, "added-test" + it)
        }
        assertEquals(StandbySceneDeck.MAX_ENTRIES, cfg.entries.size)
        assertEquals(cfg.entries.size, cfg.entries.map { it.id }.distinct().size)
    }

    @Test fun corruptedIdsAndSequenceAreNormalized() {
        val cfg = StandbySceneDeck.normalize(base.copy(
            added = listOf(
                AddedStandbyScene("base-CLOCK", StandbyScene.CLOCK, "Bad"),
                AddedStandbyScene("added-test0001", StandbyScene.MUSIC, "Valid"),
                AddedStandbyScene("added-test0001", StandbyScene.CLOCK, "Duplicate")),
            sequence = listOf("missing", "base-DUO", "base-DUO", "added-test0001"),
            hiddenAdded = setOf("not-in-deck"),
            startAddedId = "not-in-deck"
        ))
        assertEquals(4, cfg.entries.size)
        assertEquals(4, cfg.entries.map { it.id }.distinct().size)
        assertEquals("base-DUO", cfg.entries.first().id)
        assertNull(cfg.startAddedId)
    }

    @Test fun initialSceneCannotSelectHiddenInstance() {
        val cfg = StandbySceneDeck.add(base, StandbyScene.CLOCK, "added-test0001")
        val hidden = StandbySceneDeck.toggleVisible(cfg, "added-test0001")
        assertNotEquals("added-test0001", hidden.initialEntryId)
        assertEquals(hidden, StandbySceneDeck.setInitial(hidden, "added-test0001"))
    }

    @Test fun legacyDefaultsStillContainThreeTemplates() {
        for (space in listOf("CONTROL", "MUSICA", "NOCHE")) {
            val cfg = StandbySceneDeck.normalize(StandbySceneOps.defaults(space))
            assertEquals(3, cfg.entries.size)
            assertEquals(3, cfg.visibleEntries.size)
        }
    }
}
