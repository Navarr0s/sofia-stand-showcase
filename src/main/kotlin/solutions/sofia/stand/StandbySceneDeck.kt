package solutions.sofia.stand

/** Extra scenes reuse an original renderer but have independent identity and title. */
internal data class AddedStandbyScene(
    val id: String,
    val kind: StandbyScene,
    val title: String
)

internal data class StandbyStageEntry(
    val id: String,
    val kind: StandbyScene,
    val title: String,
    val builtin: Boolean
)

/** v2 ordering includes core and user scenes with immutable stable IDs. */
internal val StandbySceneConfig.entries: List<StandbyStageEntry>
    get() {
        val core = order.map { StandbyStageEntry("base-" + it.name, it, it.title, true) }
        val extra = added.map { StandbyStageEntry(it.id, it.kind, it.title, false) }
        val combined = core + extra
        if (sequence.isEmpty()) return combined
        val byId = combined.associateBy { it.id }
        return sequence.distinct().mapNotNull { byId[it] } +
            combined.filterNot { it.id in sequence }
    }

internal val StandbySceneConfig.visibleEntries: List<StandbyStageEntry>
    get() = entries.filter { item ->
        if (item.builtin) item.kind !in hidden else item.id !in hiddenAdded
    }

internal val StandbySceneConfig.initialEntryId: String
    get() = startAddedId?.takeIf { id -> visibleEntries.any { it.id == id } }
        ?: ("base-" + start.name).takeIf { id -> visibleEntries.any { it.id == id } }
        ?: visibleEntries.firstOrNull()?.id ?: "base-CLOCK"

/** All public operations validate IDs, count and visibility; never delete native widget IDs. */
internal object StandbySceneDeck {
    const val MAX_ENTRIES = 20
    private val idPattern = Regex("[A-Za-z0-9_-]{5,32}")

    fun normalize(input: StandbySceneConfig): StandbySceneConfig {
        val base = StandbySceneOps.normalize(input.order, input.hidden, input.start)
        val added = input.added.asSequence()
            .filter { idPattern.matches(it.id) && !it.id.startsWith("base-") &&
                it.title.isNotBlank() }
            .distinctBy { it.id }
            .take(MAX_ENTRIES - StandbyScene.entries.size)
            .map { it.copy(title = it.title.trim().take(32)) }.toList()
        val validIds = (base.order.map { "base-" + it.name } + added.map { it.id }).toSet()
        val hiddenAdded = input.hiddenAdded.intersect(added.map { it.id }.toSet())
        val coreHidden = input.hidden.intersect(StandbyScene.entries.toSet()).let {
            if (it.size == StandbyScene.entries.size &&
                added.any { e -> e.id !in hiddenAdded }) it else base.hidden
        }
        val candidate = input.copy(
            order = base.order, hidden = coreHidden, start = base.start,
            added = added,
            sequence = input.sequence.distinct().filter { it in validIds },
            hiddenAdded = hiddenAdded,
            startAddedId = input.startAddedId?.takeIf { it in validIds }
        )
        return if (candidate.visibleEntries.isEmpty()) candidate.copy(
            hidden = emptySet(), hiddenAdded = emptySet(), startAddedId = null)
        else candidate.copy(startAddedId = candidate.startAddedId?.takeIf { id ->
            candidate.visibleEntries.any { it.id == id }
        })
    }

    fun add(config: StandbySceneConfig, kind: StandbyScene, id: String): StandbySceneConfig {
        val valid = normalize(config)
        if (!idPattern.matches(id) || id.startsWith("base-") ||
            valid.entries.any { it.id == id } || valid.entries.size >= MAX_ENTRIES) return valid
        val name = kind.title + " " + (valid.added.count { it.kind == kind } + 2)
        return normalize(valid.copy(
            added = valid.added + AddedStandbyScene(id, kind, name),
            sequence = valid.entries.map { it.id } + id, startAddedId = id
        ))
    }

    fun rename(config: StandbySceneConfig, id: String, name: String): StandbySceneConfig {
        val title = name.trim().take(32)
        if (title.isEmpty() || config.added.none { it.id == id }) return normalize(config)
        return normalize(config.copy(added = config.added.map {
            if (it.id == id) it.copy(title = title) else it
        }))
    }

    fun remove(config: StandbySceneConfig, id: String): StandbySceneConfig {
        val valid = normalize(config)
        if (valid.added.none { it.id == id }) return valid
        return normalize(valid.copy(
            added = valid.added.filterNot { it.id == id },
            sequence = valid.entries.map { it.id }.filterNot { it == id },
            hiddenAdded = valid.hiddenAdded - id,
            startAddedId = valid.startAddedId?.takeUnless { it == id }
        ))
    }

    fun move(config: StandbySceneConfig, id: String, delta: Int): StandbySceneConfig {
        val valid = normalize(config)
        if (delta !in -1..1 || delta == 0) return valid
        val order = valid.entries.map { it.id }.toMutableList()
        val from = order.indexOf(id)
        val to = from + delta
        if (from < 0 || to !in order.indices) return valid
        val tmp = order[from]; order[from] = order[to]; order[to] = tmp
        return normalize(valid.copy(sequence = order))
    }

    fun toggleVisible(config: StandbySceneConfig, id: String): StandbySceneConfig {
        val valid = normalize(config)
        val entry = valid.entries.firstOrNull { it.id == id } ?: return valid
        if (valid.visibleEntries.size <= 1 &&
            valid.visibleEntries.firstOrNull()?.id == id) return valid
        return normalize(if (entry.builtin) {
            val updated = valid.hidden.toMutableSet()
            if (!updated.add(entry.kind)) updated.remove(entry.kind)
            valid.copy(hidden = updated)
        } else {
            val updated = valid.hiddenAdded.toMutableSet()
            if (!updated.add(id)) updated.remove(id)
            valid.copy(hiddenAdded = updated)
        })
    }

    fun setInitial(config: StandbySceneConfig, id: String): StandbySceneConfig {
        val valid = normalize(config)
        val entry = valid.visibleEntries.firstOrNull { it.id == id } ?: return valid
        return normalize(if (entry.builtin) valid.copy(
            start = entry.kind, startAddedId = null
        ) else valid.copy(startAddedId = id))
    }
}
