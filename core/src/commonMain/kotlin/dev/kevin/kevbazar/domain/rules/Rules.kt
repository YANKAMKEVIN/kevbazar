package dev.kevin.kevbazar.domain.rules

import dev.kevin.kevbazar.domain.model.HuntState
import dev.kevin.kevbazar.domain.model.MoveResult
import dev.kevin.kevbazar.domain.model.Panorama
import dev.kevin.kevbazar.domain.model.Spotted
import dev.kevin.kevbazar.domain.model.Status

/**
 * Règles de la chine.
 *  - Toucher un objet de la liste le trouve ; une paire demande ses deux exemplaires ; la liste
 *    entièrement cochée, la chine est gagnée.
 *  - Toucher un autre objet, ou le décor, est un raté : on dit ce qu'on a touché.
 *  - Toucher un objet déjà trouvé ne compte pas.
 *  - Si le panorama fixe une patience, au bout de ce nombre de ratés le vendeur range son étal ; une
 *    reprise remet la patience à neuf et garde les trouvailles.
 */
object Rules {
    /** Codage des gestes sauvegardés : un objet trouvé vaut son numéro. */
    const val MAX_OBJECTS = 400

    /** Une reprise après que le vendeur a rangé. */
    const val RETRY = 900

    /** Un raté vaut [MISS] + le numéro de l'objet touché, ou [MISS_EMPTY] dans le décor. */
    const val MISS = 1_000
    const val MISS_EMPTY = MISS + MAX_OBJECTS

    fun initial(panorama: Panorama): HuntState = HuntState(panorama)

    /** Le joueur touche le point ([x], [y]) du panorama, avec une zone tactile de [touch] unités. */
    fun tap(
        state: HuntState,
        x: Float,
        y: Float,
        touch: Float,
    ): MoveResult =
        when (val spotted = Hit.locate(state.panorama, state.found, x, y, touch)) {
            is Spotted.Target -> pick(state, spotted.obj)
            is Spotted.Decoy -> if (spotted.obj in state.found) MoveResult.Known(spotted.obj) else miss(state, spotted.obj)
            Spotted.Nothing -> miss(state, null)
        }

    /** Le joueur désigne l'objet [obj] (lecteur d'écran, ou toucher déjà localisé). */
    fun pick(
        state: HuntState,
        obj: Int,
    ): MoveResult {
        val panorama = state.panorama
        if (state.status != Status.PLAYING || obj !in panorama.objects.indices) return MoveResult.Ignored
        if (obj in state.found) return MoveResult.Known(obj)
        val want = panorama.wantOf(obj) ?: return miss(state, obj)
        val next = state.copy(found = state.found + obj)
        return if (next.left == 0) {
            MoveResult.Won(obj, want, next.copy(status = Status.WON))
        } else {
            MoveResult.Found(obj, want, next.done(want), next)
        }
    }

    /** Un raté, sur l'objet [decoy] ou dans le décor. */
    fun miss(
        state: HuntState,
        decoy: Int?,
    ): MoveResult {
        if (state.status != Status.PLAYING) return MoveResult.Ignored
        val next = state.copy(misses = state.misses + 1, slips = state.slips + 1)
        val patience = state.panorama.patience
        return if (patience > 0 && next.slips >= patience) {
            MoveResult.Lost(decoy, next.copy(status = Status.LOST))
        } else {
            MoveResult.Missed(decoy, next)
        }
    }

    /** Reprend une chine arrêtée : la patience repart à neuf, les trouvailles restent. */
    fun retry(state: HuntState): HuntState? = if (state.status == Status.LOST) state.copy(status = Status.PLAYING, slips = 0) else null

    /** Code de sauvegarde d'un geste qui a produit [result], ou `null` s'il ne change rien. */
    fun code(result: MoveResult): Int? =
        when (result) {
            is MoveResult.Found -> result.obj
            is MoveResult.Won -> result.obj
            is MoveResult.Missed -> MISS + (result.decoy ?: MAX_OBJECTS)
            is MoveResult.Lost -> MISS + (result.decoy ?: MAX_OBJECTS)
            is MoveResult.Known, MoveResult.Ignored -> null
        }

    /** Rejoue un geste codé ; renvoie le nouvel état, ou `null` s'il ne change rien. */
    fun replay(
        state: HuntState,
        move: Int,
    ): HuntState? =
        when (move) {
            RETRY -> retry(state)
            in MISS..MISS_EMPTY -> stateOf(miss(state, (move - MISS).takeIf { it < MAX_OBJECTS && it in state.panorama.objects.indices }))
            else -> stateOf(pick(state, move))
        }

    /** Un code de geste plausible (pour relire une sauvegarde). */
    fun isMove(move: Int): Boolean = move in 0 until MAX_OBJECTS || move == RETRY || move in MISS..MISS_EMPTY

    /** Nouvel état après un geste, s'il en produit un. */
    fun stateOf(result: MoveResult): HuntState? =
        when (result) {
            is MoveResult.Found -> result.state
            is MoveResult.Won -> result.state
            is MoveResult.Missed -> result.state
            is MoveResult.Lost -> result.state
            is MoveResult.Known, MoveResult.Ignored -> null
        }
}
