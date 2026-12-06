package solutions.sofia.stand

/**
 * Twelve original clock families x nine selectable color editions.
 * 108 genuine parameter combinations. This is not 108 independently designed
 * clocks; each family is a distinct renderer and each edition changes its palette.
 */
enum class StandClockFamily(val label: String) {
    DIGITAL("Digital clásico"),
    MONO("Monoespaciado"),
    FLIP("Flip"),
    ANALOG("Analógico"),
    MATRIX("Matriz"),
    PIXEL("Píxel"),
    OUTLINE("Contorno"),
    TERMINAL("Terminal"),
    MINIMAL("Minimal"),
    SPLIT("Horas / minutos"),
    RING("Anillo"),
    SOLAR("Solar")
}

data class StandClockPreset(
    val family: StandClockFamily = StandClockFamily.DIGITAL,
    val edition: Int = 0
) {
    val id: String get() = "${family.name}:${edition}"
}

object StandClockCatalog {
    const val EDITIONS = 9
    val all: List<StandClockPreset> = StandClockFamily.entries.flatMap { family ->
        (0 until EDITIONS).map { StandClockPreset(family, it) }
    }

    fun parse(raw: String?): StandClockPreset {
        if (raw.isNullOrBlank() || raw.length > 32) return StandClockPreset()
        val parts = raw.split(':')
        if (parts.size != 2) return StandClockPreset()
        val family = StandClockFamily.entries.firstOrNull { it.name == parts[0] }
            ?: return StandClockPreset()
        val edition = parts[1].toIntOrNull()?.takeIf { it in 0 until EDITIONS }
            ?: return StandClockPreset()
        return StandClockPreset(family, edition)
    }

    fun valid(preset: StandClockPreset): Boolean = preset.edition in 0 until EDITIONS
}
