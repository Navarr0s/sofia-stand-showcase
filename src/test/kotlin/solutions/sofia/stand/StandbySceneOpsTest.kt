package solutions.sofia.stand

import org.junit.Assert.*
import org.junit.Test

class StandbySceneOpsTest {
    @Test fun defaultsKeepThreeScenesAndDistinctStarts() {
        assertEquals(3, StandbySceneOps.defaults("CONTROL").visibleOrder.size)
        assertEquals(StandbyScene.DUO, StandbySceneOps.defaults("CONTROL").start)
        assertEquals(StandbyScene.MUSIC, StandbySceneOps.defaults("MUSICA").start)
        assertEquals(StandbyScene.CLOCK, StandbySceneOps.defaults("NOCHE").start)
    }

    @Test fun hideAndRevealSceneWithoutDeletingItsPosition() {
        val original = StandbySceneOps.defaults("CONTROL")
        val hidden = StandbySceneOps.toggleVisible(original, StandbyScene.MUSIC)
        assertEquals(2, hidden.visibleOrder.size)
        assertEquals(original.order, hidden.order)
        assertEquals(original, StandbySceneOps.toggleVisible(hidden, StandbyScene.MUSIC))
    }

    @Test fun neverHideLastScene() {
        val original = StandbySceneOps.defaults("CONTROL")
        val one = StandbySceneOps.toggleVisible(
            StandbySceneOps.toggleVisible(original, StandbyScene.CLOCK), StandbyScene.MUSIC
        )
        assertEquals(listOf(StandbyScene.DUO), one.visibleOrder)
        assertEquals(one, StandbySceneOps.toggleVisible(one, StandbyScene.DUO))
    }

    @Test fun hidingStartSelectsFirstVisible() {
        val original = StandbySceneOps.defaults("MUSICA")
        val next = StandbySceneOps.toggleVisible(original, StandbyScene.MUSIC)
        assertEquals(StandbyScene.CLOCK, next.start)
    }

    @Test fun reorderChangesPresentationSequence() {
        val config = StandbySceneOps.move(StandbySceneOps.defaults("CONTROL"), StandbyScene.MUSIC, -1)
        assertEquals(listOf(StandbyScene.CLOCK, StandbyScene.MUSIC, StandbyScene.DUO), config.order)
        assertEquals(StandbyScene.DUO, config.start)
    }

    @Test fun outOfBoundsMoveDoesNotMutate() {
        val original = StandbySceneOps.defaults("CONTROL")
        assertEquals(original, StandbySceneOps.move(original, StandbyScene.CLOCK, -1))
        assertEquals(original, StandbySceneOps.move(original, StandbyScene.MUSIC, 1))
        assertEquals(original, StandbySceneOps.move(original, StandbyScene.DUO, 3))
    }

    @Test fun invisibleSceneCannotBeStart() {
        val hidden = StandbySceneOps.toggleVisible(
            StandbySceneOps.defaults("CONTROL"), StandbyScene.CLOCK
        )
        assertEquals(hidden, StandbySceneOps.setStart(hidden, StandbyScene.CLOCK))
        assertEquals(StandbyScene.MUSIC,
            StandbySceneOps.setStart(hidden, StandbyScene.MUSIC).start)
    }

    @Test fun corruptedOrderNormalizesAndRetainsEverySceneOnce() {
        val normalized = StandbySceneOps.normalize(
            listOf(StandbyScene.DUO, StandbyScene.DUO),
            emptySet(), StandbyScene.MUSIC
        )
        assertEquals(listOf(StandbyScene.DUO, StandbyScene.CLOCK, StandbyScene.MUSIC), normalized.order)
        assertEquals(3, normalized.visibleOrder.size)
    }

    @Test fun completelyHiddenInputIsRecoveredSafely() {
        val normalized = StandbySceneOps.normalize(
            emptyList(), StandbyScene.entries.toSet(), StandbyScene.MUSIC
        )
        assertEquals(3, normalized.visibleOrder.size)
        assertEquals(StandbyScene.MUSIC, normalized.start)
    }
}
