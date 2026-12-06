package solutions.sofia.stand

import org.junit.Assert.*
import org.junit.Test

class StandClockCatalogTest {
    @Test fun exactlyTwelveFamiliesAndNineEditions() {
        assertEquals(12, StandClockFamily.entries.size)
        assertEquals(9, StandClockCatalog.EDITIONS)
        assertEquals(108, StandClockCatalog.all.size)
    }

    @Test fun allPresetsAreUniqueAndValid() {
        assertEquals(108, StandClockCatalog.all.map { it.id }.toSet().size)
        assertTrue(StandClockCatalog.all.all(StandClockCatalog::valid))
    }

    @Test fun everyPresetRoundTrips() {
        for (preset in StandClockCatalog.all) {
            assertEquals(preset, StandClockCatalog.parse(preset.id))
        }
    }

    @Test fun malformedAndUnknownPresetsFallbackSafely() {
        for (raw in listOf(null, "", "UNKNOWN:0", "DIGITAL:-1", "DIGITAL:9", "DIGITAL:NaN",
                "DIGITAL", "DIGITAL:0:EXTRA", "X".repeat(33))) {
            assertEquals(StandClockPreset(), StandClockCatalog.parse(raw))
        }
    }

    @Test fun invalidEditionIsRejected() {
        assertFalse(StandClockCatalog.valid(StandClockPreset(edition = -1)))
        assertFalse(StandClockCatalog.valid(StandClockPreset(edition = 9)))
    }
}
