package solutions.sofia.stand

import org.junit.Assert.*
import org.junit.Test

class StandRotatorOpsTest {
    private val a = StandRotatorOps.defaults("rotator-one")
    private val b = StandRotatorOps.defaults("rotator-two")

    @Test fun defaultsHaveTwoStableOriginalWidgets() {
        assertEquals(2, a.entries.size)
        assertEquals(listOf(WidgetKind.CLOCK, WidgetKind.BATTERY), a.entries.map { it.kind })
        assertNotEquals(a.entries.first().id, b.entries.first().id)
        assertEquals(30, a.intervalSeconds)
    }

    @Test fun independentRotatorsDoNotShareState() {
        val changed = StandRotatorOps.seconds(a, 120)
        assertEquals(120, changed.intervalSeconds)
        assertEquals(30, b.intervalSeconds)
        assertEquals(a.entries, changed.entries)
    }

    @Test fun acceptsExternalAndroidAsDistinctAuthorizedSubslot() {
        val native = WidgetSlot("external-alpha", WidgetKind.ANDROID)
        val result = StandRotatorOps.add(a, native)
        assertEquals(3, result.entries.size)
        assertEquals("external-alpha", result.entries.last().id)
        assertEquals(WidgetKind.ANDROID, result.entries.last().kind)
    }

    @Test fun replacingOrderDoesNotRegenerateAndroidEntryIdentifiers() {
        val native = WidgetSlot("external-alpha", WidgetKind.ANDROID)
        val result = StandRotatorOps.move(StandRotatorOps.add(a, native), native.id, -1)
        assertEquals(1, result.entries.indexOfFirst { it.id == native.id })
        assertEquals(3, result.entries.map { it.id }.distinct().size)
    }

    @Test fun removedExternalEntryDoesNotAffectOtherEntries() {
        val native = WidgetSlot("external-alpha", WidgetKind.ANDROID)
        val result = StandRotatorOps.remove(StandRotatorOps.add(a, native), native.id)
        assertEquals(a.entries, result.entries)
    }

    @Test fun cannotEraseLastWidget() {
        val single = StandRotatorConfig(listOf(WidgetSlot("one", WidgetKind.CLOCK)))
        assertEquals(single, StandRotatorOps.remove(single, "one"))
    }

    @Test fun rejectsNestedRotators() {
        val bad = WidgetSlot("nested-rot", WidgetKind.ROTATOR)
        assertEquals(a, StandRotatorOps.add(a, bad))
    }

    @Test fun removesDuplicatesAndBadIdsOnNormalize() {
        val c = StandRotatorConfig(listOf(
            WidgetSlot("good", WidgetKind.CLOCK),
            WidgetSlot("good", WidgetKind.BATTERY),
            WidgetSlot("", WidgetKind.MUSIC),
            WidgetSlot("nested", WidgetKind.ROTATOR)
        ), intervalSeconds = 0, initialIndex = 80)
        val safe = StandRotatorOps.normalize(c)
        assertEquals(1, safe.entries.size)
        assertEquals("good", safe.entries.single().id)
        assertEquals(15, safe.intervalSeconds)
        assertEquals(0, safe.initialIndex)
    }

    @Test fun intervalBoundsAndValuesAreEnforced() {
        assertEquals(15, StandRotatorOps.seconds(a, -55).intervalSeconds)
        assertEquals(600, StandRotatorOps.seconds(a, 9000).intervalSeconds)
        assertEquals(60, StandRotatorOps.seconds(a, 60).intervalSeconds)
    }

    @Test fun sixEntriesMaximum() {
        var c = a
        repeat(20) { i ->
            c = StandRotatorOps.add(c, WidgetSlot("entry-$i", WidgetKind.TIMER))
        }
        assertEquals(6, c.entries.size)
    }

    @Test fun progressionIsIndependentAndWraps() {
        assertEquals(1, StandRotatorOps.advance(a, 0))
        assertEquals(0, StandRotatorOps.advance(a, 1))
        assertEquals(0, StandRotatorOps.advance(b, 1))
    }

    @Test fun pausedStateDoesNotMutateWidgetOrder() {
        val paused = a.copy(paused = true)
        assertTrue(paused.paused)
        assertEquals(a.entries, StandRotatorOps.normalize(paused).entries)
        assertFalse(a.paused)
    }
}
