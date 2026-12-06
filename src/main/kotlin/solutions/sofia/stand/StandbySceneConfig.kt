package solutions.sofia.stand

/**
 * Pure, bounded operations for StandBy scenes. Storage and UI are separate, so
 * invalid preferences never hide every scene or select an invisible scene.
 */
internal enum class StandbyScene(val title: String) {
    CLOCK("Reloj"),
    DUO("Reloj + música"),
    MUSIC("Música")
}

internal data class StandbySceneConfig(
    val order: List<StandbyScene>,
    val hidden: Set<StandbyScene>,
    val start: StandbyScene,
    /** v2 additional user scenes, independent from the three legacy templates. */
    val added: List<AddedStandbyScene> = emptyList(),
    val sequence: List<String> = emptyList(),
    val hiddenAdded: Set<String> = emptySet(),
    val startAddedId: String? = null
) {
    val visibleOrder: List<StandbyScene> get() = order.filterNot { it in hidden }
}

internal object StandbySceneOps {
    fun defaults(spaceName: String): StandbySceneConfig {
        val start = when (spaceName) {
            "MUSICA" -> StandbyScene.MUSIC
            "NOCHE" -> StandbyScene.CLOCK
            else -> StandbyScene.DUO
        }
        return StandbySceneConfig(StandbyScene.entries.toList(), emptySet(), start)
    }

    fun normalize(
        order: List<StandbyScene>,
        hidden: Set<StandbyScene>,
        start: StandbyScene
    ): StandbySceneConfig {
        val sanitizedOrder = order.distinct() +
            StandbyScene.entries.filterNot { it in order }
        val sanitizedHidden = hidden.intersect(StandbyScene.entries.toSet())
            .takeIf { it.size < StandbyScene.entries.size } ?: emptySet()
        val visible = sanitizedOrder.filterNot { it in sanitizedHidden }
        return StandbySceneConfig(sanitizedOrder, sanitizedHidden,
            start.takeIf { it in visible } ?: visible.first())
    }

    fun move(config: StandbySceneConfig, scene: StandbyScene, delta: Int): StandbySceneConfig {
        if (delta !in -1..1 || delta == 0) return config
        val order = config.order.toMutableList()
        val old = order.indexOf(scene)
        val next = old + delta
        if (old < 0 || next !in order.indices) return config
        val item = order[old]
        order[old] = order[next]
        order[next] = item
        return normalize(order, config.hidden, config.start)
    }

    fun toggleVisible(config: StandbySceneConfig, scene: StandbyScene): StandbySceneConfig {
        if (scene !in config.order) return config
        if (scene !in config.hidden && config.visibleOrder.size <= 1) return config
        val hidden = config.hidden.toMutableSet()
        if (!hidden.add(scene)) hidden.remove(scene)
        return normalize(config.order, hidden, config.start)
    }

    fun setStart(config: StandbySceneConfig, scene: StandbyScene): StandbySceneConfig =
        if (scene in config.visibleOrder) config.copy(start = scene) else config
}
