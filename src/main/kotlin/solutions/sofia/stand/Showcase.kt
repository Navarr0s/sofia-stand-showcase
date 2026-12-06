package solutions.sofia.stand

import java.nio.file.Files
import java.nio.file.Path

/** Generate a static, offline browser showcase using the same core operations as the Android lab. */
fun main(args: Array<String>) {
    val destination = Path.of(args.firstOrNull() ?: "demo/index.html")
    destination.parent?.let { Files.createDirectories(it) }
    Files.writeString(destination, makeDemo())
    println("Demo: ${destination.toAbsolutePath()}")
}

private fun makeDemo(): String {
    val base = StandbySceneOps.defaults("CONTROL")
    val deck = StandbySceneDeck.add(base, StandbyScene.DUO, "added-demo0001")
        .let { StandbySceneDeck.rename(it, "added-demo0001", "Mi escritorio") }
    val timer = StandTimerOps.clock(StandTimerOps.remaining(StandTimerData(), 0L))
    val rotator = StandRotatorOps.defaults("demo")
        .let { StandRotatorOps.add(it, WidgetSlot("demo-timer", WidgetKind.TIMER)) }
    val desk = WorkspaceOps.defaults()
    val plan = WorkspaceOps.selectedPage(desk)
    fun panel(kind: WidgetKind): String = when (kind) {
        WidgetKind.CLOCK -> "<article><span>Reloj</span><strong>08:24</strong><small>Hora de ejemplo</small></article>"
        WidgetKind.BATTERY -> "<article><span>Batería</span><strong>73 %</strong><small>Valor simulado</small></article>"
        WidgetKind.TIMER -> "<article><span>Enfoque</span><strong>$timer</strong><small>Duración inicial del Pomodoro</small></article>"
        WidgetKind.MUSIC -> "<article><span>Música</span><strong>Pausa</strong><small>Sin cuenta ni servicio musical</small></article>"
        else -> error("Unsupported demo widget: $kind")
    }
    fun panels(kinds: List<WidgetKind>) = kinds.joinToString("") { panel(it) }
    val styles = """
        :root{color-scheme:dark;--text:#fff6eb;--muted:#b4afbd;--line:#393342;--panel:#242333;--accent:#ffc883;background:#161623;color:var(--text);font-family:system-ui,sans-serif}
        body{margin:auto;max-width:66rem;padding:3rem clamp(1.15rem,5vw,4.5rem);min-height:75vh}
        header{margin-bottom:2.4rem} header p{max-width:42rem} h1{font-size:clamp(2.8rem,8vw,5rem);line-height:1.05;margin:.25rem 0 .8rem;letter-spacing:-.06em}
        p{line-height:1.55;color:var(--muted)} .tag{display:inline-block;font-size:.75rem;color:var(--accent);letter-spacing:.12em;text-transform:uppercase;font-weight:700}
        details{border:1px solid var(--line);border-radius:1rem;margin:1rem 0;background:#1d1c2a;padding:1rem 1.25rem}
        summary{padding:.3rem 0;cursor:pointer;font-weight:700;color:var(--text)} summary:focus-visible{outline:2px solid var(--accent);outline-offset:5px}
        .panels{display:grid;grid-template-columns:repeat(auto-fit,minmax(min(100%,11rem),1fr));gap:.8rem;margin:1rem 0 .25rem}
        article{background:var(--panel);padding:1.15rem;border-radius:.75rem;display:grid;gap:.25rem;min-width:0} article span{color:var(--accent);font-size:.85rem}
        article strong{font-size:clamp(1.7rem,4vw,2.5rem);letter-spacing:-.06em;font-variant-numeric:tabular-nums} small,footer{color:var(--muted)} footer{margin-top:2rem;font-size:.83rem}
    """.trimIndent()
    val cards = deck.visibleEntries.joinToString("\n") { entry ->
        val widgets = when {
            entry.id == "added-demo0001" -> plan.widgets.map { it.kind }
            entry.kind == StandbyScene.CLOCK -> listOf(WidgetKind.CLOCK)
            entry.kind == StandbyScene.MUSIC -> listOf(WidgetKind.MUSIC)
            else -> listOf(WidgetKind.CLOCK, WidgetKind.MUSIC)
        }
        val isInitial = entry.id == deck.initialEntryId
        "<details${if (isInitial) " open" else ""}><summary>${entry.title}</summary>" +
            "<div class=\"panels\">${panels(widgets)}</div></details>"
    }
    return """
        <!doctype html>
        <html lang="es">
        <head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
        <meta http-equiv="Content-Security-Policy" content="default-src 'none'; style-src 'unsafe-inline'">
        <title>SofIA Stand · Escenas</title><style>$styles</style></head>
        <body><header><span class="tag">DEMO SIN CONEXIÓN · ANDROID LAB</span><h1>SofIA Stand</h1>
        <p>Un escritorio por escenas. Abre una plantilla para ver cómo se combinan sus paneles.
        La demo se genera con los modelos Kotlin de la aplicación; los valores son ilustrativos.</p></header>
        <main aria-label="Escenas y rotador">$cards
        <details><summary>Rotador de widgets</summary><p>Se muestran sus ${rotator.entries.size} posiciones de ejemplo.
        Intervalo configurado: ${rotator.intervalSeconds} s. Esta vista estática no reproduce el temporizador de Android.</p>
        <div class="panels">${panels(rotator.entries.map { it.kind })}</div></details></main>
        <footer>Demostración de portafolio. Sin servidores, permisos, cuentas ni datos personales.
        El catálogo del código abarca ${StandClockCatalog.all.size} combinaciones de familia y paleta; la demo no incluye el renderer Android.</footer>
        </body></html>
    """.trimIndent() + "\n"
}

