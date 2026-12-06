package solutions.sofia.stand


/** Rotation belongs to one stable Workspace slot and is independent of neighboring slots. */
internal data class StandRotatorConfig(
    val entries: List<WidgetSlot>,
    val intervalSeconds: Int = 30,
    val paused: Boolean = false,
    val initialIndex: Int = 0
)

internal object StandRotatorOps {
    const val MIN_SECONDS = 15
    const val MAX_SECONDS = 600
    const val MAX_ENTRIES = 6
    private val validId = Regex("[A-Za-z0-9_.-]{1,80}")

    fun defaults(id: String) = StandRotatorConfig(listOf(
        WidgetSlot("$id-clock", WidgetKind.CLOCK),
        WidgetSlot("$id-battery", WidgetKind.BATTERY)
    ))

    fun normalize(config: StandRotatorConfig): StandRotatorConfig {
        val entries = config.entries.asSequence()
            .filter { it.kind != WidgetKind.ROTATOR && validId.matches(it.id) &&
                it.target.length <= 96 }
            .distinctBy { it.id }
            .take(MAX_ENTRIES).toList()
        val safe = entries.ifEmpty {
            listOf(WidgetSlot("rot-default-clock", WidgetKind.CLOCK))
        }
        return config.copy(
            entries = safe,
            intervalSeconds = config.intervalSeconds.coerceIn(MIN_SECONDS, MAX_SECONDS),
            initialIndex = config.initialIndex.coerceIn(0, safe.lastIndex)
        )
    }

    fun add(config: StandRotatorConfig, entry: WidgetSlot): StandRotatorConfig {
        val current = normalize(config)
        if (entry.kind == WidgetKind.ROTATOR || current.entries.size >= MAX_ENTRIES ||
            current.entries.any { it.id == entry.id } || !validId.matches(entry.id)) return current
        return normalize(current.copy(entries = current.entries + entry,
            initialIndex = current.entries.size))
    }

    fun remove(config: StandRotatorConfig, id: String): StandRotatorConfig {
        val current = normalize(config)
        if (current.entries.size <= 1) return current
        val kept = current.entries.filterNot { it.id == id }
        return if (kept.size == current.entries.size) current else normalize(current.copy(
            entries = kept,
            initialIndex = current.initialIndex.coerceAtMost(kept.lastIndex)
        ))
    }

    fun move(config: StandRotatorConfig, id: String, delta: Int): StandRotatorConfig {
        val current = normalize(config)
        if (delta != 1 && delta != -1) return current
        val items = current.entries.toMutableList()
        val old = items.indexOfFirst { it.id == id }
        val next = old + delta
        if (old !in items.indices || next !in items.indices) return current
        val item = items[old]; items[old] = items[next]; items[next] = item
        return normalize(current.copy(entries = items))
    }

    fun advance(config: StandRotatorConfig, index: Int): Int {
        val safe = normalize(config)
        return if (safe.entries.size < 2) 0 else (index.coerceAtLeast(0) + 1) % safe.entries.size
    }

    fun seconds(config: StandRotatorConfig, value: Int): StandRotatorConfig =
        normalize(config.copy(intervalSeconds = value))
}
