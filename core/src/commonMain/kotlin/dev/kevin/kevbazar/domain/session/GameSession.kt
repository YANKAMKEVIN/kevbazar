package dev.kevin.kevbazar.domain.session

import dev.kevin.kevbazar.domain.model.Circle
import dev.kevin.kevbazar.domain.model.HuntState
import dev.kevin.kevbazar.domain.model.MoveResult
import dev.kevin.kevbazar.domain.model.Panorama
import dev.kevin.kevbazar.domain.model.Status
import dev.kevin.kevbazar.domain.rules.Rules
import dev.kevin.kevbazar.domain.text.Explain
import dev.kevin.kevbazar.domain.text.Line

/** Les marches de l'indice du caméléon : d'abord où l'on range ce genre d'objet, puis la zone. */
enum class HintStep { WHERE, ZONE }

/**
 * Un indice : il explique le raisonnement ; [focus] est l'objet que Babou a flairé (il se colore
 * quand la vue s'en approche), [zone] le cercle de la seconde marche.
 */
data class Hint(
    val step: HintStep,
    val line: Line,
    val focus: Int,
    val zone: Circle? = null,
)

/** Chine en cours, telle qu'on la sauvegarde : les gestes joués et l'aide utilisée. */
data class SavedRun(
    val moves: List<Int> = emptyList(),
    val retries: Int = 0,
    val hints: Int = 0,
)

/** Une chine : état courant, gestes joués (pour la sauvegarde), reprises, indices et étoiles. */
class GameSession(
    val panorama: Panorama,
    saved: SavedRun = SavedRun(),
) {
    private val played = ArrayList<Int>()

    var state: HuntState = Rules.initial(panorama)
        private set

    var retries: Int = saved.retries
        private set

    var hints: Int = saved.hints
        private set

    private var lastHint: Hint? = null

    val moves: List<Int> get() = played.toList()

    val canRetry: Boolean get() = state.status == Status.LOST

    init {
        // Une sauvegarde abîmée s'arrête au premier geste sans effet : la chine reste jouable.
        for (move in saved.moves) {
            val next = Rules.replay(state, move) ?: break
            played += move
            state = next
        }
    }

    private fun record(result: MoveResult): MoveResult {
        val code = Rules.code(result) ?: return result
        played += code
        state = checkNotNull(Rules.stateOf(result))
        if (lastHint?.focus in state.found) lastHint = null
        return result
    }

    /** Touche le point (x, y) du panorama avec une zone tactile de [touch] unités. */
    fun tap(
        x: Float,
        y: Float,
        touch: Float,
    ): MoveResult = record(Rules.tap(state, x, y, touch))

    /** Désigne l'objet [obj] directement (lecteur d'écran). */
    fun pick(obj: Int): MoveResult = record(Rules.pick(state, obj))

    /** Reprend après que le vendeur a rangé : la patience repart, les trouvailles restent. */
    fun retry(): Boolean {
        val next = Rules.retry(state) ?: return false
        state = next
        played += Rules.RETRY
        retries++
        return true
    }

    fun restart() {
        played.clear()
        state = Rules.initial(panorama)
        retries = 0
        hints = 0
        lastHint = null
    }

    fun snapshot(): SavedRun = SavedRun(moves, retries, hints)

    /**
     * Demande un indice (il coûte des étoiles). Babou flaire l'objet restant le plus proche de la vue
     * ([viewX], [viewY]) ; redemandé sur le même objet, l'indice se resserre en une zone.
     */
    fun hint(
        viewX: Float = 0f,
        viewY: Float = 0f,
    ): Hint? {
        if (state.status != Status.PLAYING) return null
        val previous = lastHint
        val hint =
            if (previous != null && previous.focus !in state.found) {
                Hint(HintStep.ZONE, Line.Zone, previous.focus, Zone.around(panorama, panorama.objects[previous.focus].box))
            } else {
                val focus = nearest(viewX, viewY)
                Hint(HintStep.WHERE, Explain.where(panorama, focus), focus)
            }
        hints++
        lastHint = hint
        return hint
    }

    private fun nearest(
        x: Float,
        y: Float,
    ): Int =
        panorama.targets
            .filter { it !in state.found }
            .minBy {
                val b = panorama.objects[it].box
                (b.x - x) * (b.x - x) + (b.y - y) * (b.y - y)
            }

    /** Étoiles d'une victoire : 3 sans aide ni reprise et au plus [CALM] ratés, 2 sans indice, 1 sinon. */
    fun stars(): Int =
        when {
            hints == 0 && retries == 0 && state.misses <= CALM -> 3
            hints == 0 -> 2
            else -> 1
        }

    companion object {
        /** Ratés tolérés pour garder les trois étoiles. */
        const val CALM = 2
    }
}
