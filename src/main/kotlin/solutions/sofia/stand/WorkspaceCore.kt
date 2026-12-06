package solutions.sofia.stand


/**
 * SofIA Stand layout schema v1. Stores only layout configuration.
 * Credentials, telemetry and raw media metadata must never be persisted here.
 */
enum class WidgetKind(val label: String, val group: String) {
    CLOCK("Reloj", "Tiempo"),
    BATTERY("Batería", "Sistema"),
    QUOTA("Cuotas de IA", "SofIA"),
    MODEL("Modelo", "SofIA"),
    MUSIC("Música", "Multimedia"),
    ANDROID("Widget Android", "Multimedia"),
    CALENDAR("Calendario", "Tiempo"),
    TIMER("Pomodoro", "Productividad"),
    PHOTO("Fotos", "Ambiental"),
    DEVICE("Dispositivo", "Sistema"),
    ROTATOR("Rotador", "Composición")
}

enum class GridMode(val label: String, val slots: Int) {
    SOLO("Solo", 1), DUO("Duo", 2), TRIO("Trio", 3), QUAD("Quad", 4)
}

enum class SplitDirection(val label: String) {
    AUTO("Auto"), HORIZONTAL("Lado a lado"), VERTICAL("En columna")
}

data class WidgetSlot(
    val id: String,
    val kind: WidgetKind,
    val target: String = ""
)

data class WorkspacePage(
    val id: String,
    val title: String,
    val mode: GridMode,
    val widgets: List<WidgetSlot>,
    val widthRatio: Float = 0.5f,
    val heightRatio: Float = 0.5f,
    val splitDirection: SplitDirection = SplitDirection.AUTO
)

data class WorkspaceDocument(
    val selected: String,
    val pages: List<WorkspacePage>
)

object WorkspaceOps {
    const val MAX_PAGES = 12
    const val MAX_WIDGETS = 4

    fun defaults() = WorkspaceDocument(
        selected = "desk",
        pages = listOf(
            WorkspacePage("desk", "Escritorio", GridMode.QUAD, listOf(
                WidgetSlot("desk-clock", WidgetKind.CLOCK),
                WidgetSlot("desk-timer", WidgetKind.TIMER),
                WidgetSlot("desk-battery", WidgetKind.BATTERY),
                WidgetSlot("desk-music", WidgetKind.MUSIC)
            )),
            WorkspacePage("audio", "Escuchar", GridMode.DUO, listOf(
                WidgetSlot("audio-music", WidgetKind.MUSIC),
                WidgetSlot("audio-clock", WidgetKind.CLOCK)
            ))
        )
    )

    fun selectedPage(document: WorkspaceDocument): WorkspacePage =
        document.pages.firstOrNull { it.id == document.selected }
            ?: document.pages.firstOrNull() ?: defaults().pages.first()

    fun select(document: WorkspaceDocument, id: String): WorkspaceDocument =
        if (document.pages.any { it.id == id }) document.copy(selected = id) else document

    fun addPage(document: WorkspaceDocument, id: String, title: String): WorkspaceDocument {
        if (document.pages.size >= MAX_PAGES || document.pages.any { it.id == id }) return document
        val safeTitle = title.trim().take(32).ifBlank { "Nueva página" }
        return document.copy(
            selected = id,
            pages = document.pages + WorkspacePage(id, safeTitle, GridMode.DUO, emptyList())
        )
    }

    fun rename(document: WorkspaceDocument, pageId: String, title: String): WorkspaceDocument {
        val safe = title.trim().take(32)
        if (safe.isEmpty()) return document
        return document.copy(pages = document.pages.map {
            if (it.id == pageId) it.copy(title = safe) else it
        })
    }

    fun remove(document: WorkspaceDocument, id: String): WorkspaceDocument {
        if (document.pages.size <= 1) return document
        val kept = document.pages.filterNot { it.id == id }
        if (kept.size == document.pages.size) return document
        return document.copy(pages = kept, selected =
            if (document.selected == id) kept.first().id else document.selected)
    }

    fun setMode(document: WorkspaceDocument, pageId: String, mode: GridMode): WorkspaceDocument =
        updatePage(document, pageId) { it.copy(mode = mode) }

    /** Persist a deliberate asymmetric Duo/Quad split, never smaller than 30%. */
    fun setWidthRatio(document: WorkspaceDocument, pageId: String, ratio: Float): WorkspaceDocument =
        if (!ratio.isFinite()) document else updatePage(document, pageId) {
            it.copy(widthRatio = ratio.coerceIn(0.3f, 0.7f))
        }
    fun setHeightRatio(document: WorkspaceDocument, pageId: String, ratio: Float): WorkspaceDocument =
        if (!ratio.isFinite()) document else updatePage(document, pageId) {
            it.copy(heightRatio = ratio.coerceIn(0.3f, 0.7f))
        }

    fun setSplitDirection(
        document: WorkspaceDocument, pageId: String, direction: SplitDirection
    ): WorkspaceDocument = updatePage(document, pageId) {
        it.copy(splitDirection = direction)
    }

    // Slots hidden by switching from Quad/Trio to Solo remain saved.

    fun setSlot(
        document: WorkspaceDocument, pageId: String, index: Int,
        widget: WidgetSlot?
    ): WorkspaceDocument {
        if (index !in 0 until MAX_WIDGETS) return document
        return updatePage(document, pageId) { page ->
            val items = page.widgets.toMutableList()
            while (items.size <= index) {
                items.add(WidgetSlot("empty-${page.id}-${items.size}", WidgetKind.CLOCK, "_empty"))
            }
            if (widget == null) {
                // Use a reserved empty slot rather than shifting neighboring positions.
                items[index] = WidgetSlot("empty-${page.id}-$index", WidgetKind.CLOCK, "_empty")
            } else {
                items[index] = widget.copy(target = widget.target.take(96))
            }
            page.copy(widgets = items.take(MAX_WIDGETS))
        }
    }

    fun swap(document: WorkspaceDocument, pageId: String, left: Int, right: Int): WorkspaceDocument {
        if (left !in 0 until MAX_WIDGETS || right !in 0 until MAX_WIDGETS) return document
        return updatePage(document, pageId) { page ->
            val padded = (0 until MAX_WIDGETS).map { index ->
                page.widgets.getOrNull(index) ?: WidgetSlot(
                    "empty-${page.id}-$index", WidgetKind.CLOCK, "_empty")
            }.toMutableList()
            val tmp = padded[left]
            padded[left] = padded[right]
            padded[right] = tmp
            page.copy(widgets = padded)
        }
    }

    private fun updatePage(
        doc: WorkspaceDocument, id: String,
        update: (WorkspacePage) -> WorkspacePage
    ) = doc.copy(pages = doc.pages.map { if (it.id == id) update(it) else it })
}
