package solutions.sofia.stand

import org.junit.Assert.*
import org.junit.Test

class WorkspaceOpsTest {
    @Test fun defaultsProvideTwoValidPages() {
        val doc = WorkspaceOps.defaults()
        assertEquals(2, doc.pages.size)
        assertEquals("Escritorio", WorkspaceOps.selectedPage(doc).title)
        assertEquals(GridMode.QUAD, WorkspaceOps.selectedPage(doc).mode)
    }
    @Test fun addingPageSelectsItAndPreservesOthers() {
        val baseline = WorkspaceOps.defaults()
        val changed = WorkspaceOps.addPage(baseline, "new-page", "  Producción  ")
        assertEquals(3, changed.pages.size)
        assertEquals("Producción", WorkspaceOps.selectedPage(changed).title)
        assertEquals(baseline.pages, changed.pages.take(2))
    }
    @Test fun duplicateIdsAndExcessPagesRejected() {
        var document = WorkspaceOps.defaults()
        assertSame(document, WorkspaceOps.addPage(document, "desk", "Duplicada"))
        for (n in 1..20) document = WorkspaceOps.addPage(document, "page-$n", "Página $n")
        assertEquals(WorkspaceOps.MAX_PAGES, document.pages.size)
    }
    @Test fun swapPreservesWidgetIdentities() {
        val before = WorkspaceOps.defaults()
        val after = WorkspaceOps.swap(before, "desk", 0, 3)
        val original = before.pages.first().widgets
        val moved = after.pages.first().widgets
        assertEquals(original[0].id, moved[3].id)
        assertEquals(original[3].id, moved[0].id)
        assertEquals(original.map { it.id }.toSet(), moved.map { it.id }.toSet())
    }
    @Test fun resizeRetainsHiddenWidgets() {
        val original = WorkspaceOps.defaults()
        val solo = WorkspaceOps.setMode(original, "desk", GridMode.SOLO)
        assertEquals(GridMode.SOLO, solo.pages.first().mode)
        assertEquals(original.pages.first().widgets,
            WorkspaceOps.setMode(solo, "desk", GridMode.QUAD).pages.first().widgets)
    }
    @Test fun deletePagePreservesOtherPagesAndSelection() {
        val original = WorkspaceOps.defaults()
        val removed = WorkspaceOps.remove(original, "desk")
        assertEquals(1, removed.pages.size)
        assertEquals("audio", removed.selected)
        assertSame(removed, WorkspaceOps.remove(removed, "audio"))
    }
    @Test fun removingWidgetLeavesEmptySlotWithoutShifting() {
        val original = WorkspaceOps.defaults()
        val changed = WorkspaceOps.setSlot(original, "desk", 2, null)
        assertEquals("_empty", changed.pages.first().widgets[2].target)
        assertEquals(WidgetKind.MUSIC, changed.pages.first().widgets[3].kind)
    }
    @Test fun changingWidgetKeepsNeighborSlots() {
        val original = WorkspaceOps.defaults()
        val changed = WorkspaceOps.setSlot(original, "desk", 1,
            WidgetSlot("slot-123", WidgetKind.MODEL, "example/demo-model"))
        val data = changed.pages.first().widgets
        assertEquals("slot-123", data[1].id)
        assertEquals("example/demo-model", data[1].target)
        assertEquals("desk-clock", data[0].id)
        assertEquals("desk-battery", data[2].id)
    }
    @Test fun splitRatioIsBoundedAndPerPage() {
        val original = WorkspaceOps.defaults()
        val updated = WorkspaceOps.setWidthRatio(original, "desk", 0.67f)
        assertEquals(0.67f, updated.pages[0].widthRatio, 0.001f)
        assertEquals(0.5f, updated.pages[1].widthRatio, 0.001f)
        assertEquals(0.3f, WorkspaceOps.setWidthRatio(updated, "desk", -1f).pages[0].widthRatio, 0.001f)
        assertEquals(0.7f, WorkspaceOps.setWidthRatio(updated, "desk", 2f).pages[0].widthRatio, 0.001f)
        assertEquals(updated, WorkspaceOps.setWidthRatio(updated, "desk", Float.NaN))
    }

    @Test fun invalidOperationsLeaveDocumentUnchanged() {
        val original = WorkspaceOps.defaults()
        assertEquals(original, WorkspaceOps.swap(original, "desk", 99, 1))
        assertEquals(original, WorkspaceOps.select(original, "missing"))
        assertEquals(original, WorkspaceOps.rename(original, "desk", " "))
    }

    @Test fun trioExposesThreeAndPreservesFourthHiddenSlot() {
        val original = WorkspaceOps.defaults()
        val trio = WorkspaceOps.setMode(original, "desk", GridMode.TRIO)
        assertEquals(3, WorkspaceOps.selectedPage(trio).mode.slots)
        assertEquals(original.pages.first().widgets,
            WorkspaceOps.setMode(trio, "desk", GridMode.QUAD).pages.first().widgets)
    }

    @Test fun splitDirectionIsIndependentPerPage() {
        val original = WorkspaceOps.defaults()
        val changed = WorkspaceOps.setSplitDirection(original, "desk", SplitDirection.VERTICAL)
        assertEquals(SplitDirection.VERTICAL, changed.pages.first().splitDirection)
        assertEquals(SplitDirection.AUTO, changed.pages[1].splitDirection)
    }

    @Test fun heightRatioIsBoundedAndRejectsNaN() {
        val original = WorkspaceOps.defaults()
        assertEquals(0.3f, WorkspaceOps.setHeightRatio(original, "desk", -1f)
            .pages.first().heightRatio, 0.001f)
        assertEquals(0.7f, WorkspaceOps.setHeightRatio(original, "desk", 10f)
            .pages.first().heightRatio, 0.001f)
        assertEquals(original, WorkspaceOps.setHeightRatio(original, "desk", Float.NaN))
    }

    @Test fun legacyWorkspacePageDefaultsRemainCompatible() {
        val oldPage = WorkspacePage("legacy", "Anterior", GridMode.DUO, emptyList(), 0.6f)
        assertEquals(SplitDirection.AUTO, oldPage.splitDirection)
        assertEquals(0.5f, oldPage.heightRatio, 0.001f)
        assertEquals(0.6f, oldPage.widthRatio, 0.001f)
    }
}
