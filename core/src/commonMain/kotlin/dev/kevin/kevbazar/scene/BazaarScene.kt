package dev.kevin.kevbazar.scene

import dev.kevin.kevbazar.domain.model.HuntState
import dev.kevin.kevbazar.domain.model.MoveResult
import dev.kevin.kevbazar.domain.model.Panorama
import kotlin.math.PI
import kotlin.math.sin

/** Durées des animations, en millisecondes. Tout à zéro en mode rapide (parcours automatisés). */
data class Timing(
    val appearMs: Long = 420,
    val staggerMs: Long = 90,
    val popMs: Long = 260,
    val flyMs: Long = 420,
    val bumpMs: Long = 260,
    val missMs: Long = 380,
    val shakeMs: Long = 400,
    /** Grille résolue laissée à l'écran, animations finies, avant la fenêtre de victoire. */
    val solvedHoldMs: Long = 900,
) {
    companion object {
        val INSTANT = Timing(0, 0, 0, 0, 0, 0, 0, 0)
    }
}

/** Où en est un objet du panorama : il gonfle et s'efface quand il est trouvé, puis n'est plus dessiné. */
data class ObjectPose(
    val scale: Float,
    val alpha: Float,
) {
    val gone: Boolean get() = alpha <= 0f
}

/** Une case de la liste : rebond d'apparition et d'arrivée, et le compteur qui défile à l'arrivée. */
data class ChipPose(
    val scale: Float,
    /** Exemplaires arrivés dans la case. */
    val shown: Int,
    /** Secousse (-1..1) quand le vendeur range. */
    val shake: Float,
)

/** La croix d'un toucher raté, au point touché, qui s'efface. */
data class MissMark(
    val x: Float,
    val y: Float,
    val alpha: Float,
)

enum class CueKind { APPEAR, FOUND, LAND, COMPLETE, MISS }

/** Un son à jouer à l'instant [at]. */
data class Cue(
    val at: Long,
    val kind: CueKind,
)

/**
 * La scène animée de la chine, en Kotlin pur : elle transforme les gestes en une chronologie que
 * l'écran lit à chaque image (cases qui rebondissent à l'apparition, objet trouvé qui gonfle, s'efface
 * en moins de 400 ms et vole jusqu'à sa case, compteur qui défile à l'arrivée, croix des ratés,
 * secousse de la liste quand le vendeur range).
 */
class BazaarScene(
    private val panorama: Panorama,
    private val timing: Timing = Timing(),
) {
    private val foundAt = LongArray(panorama.objects.size) { NEVER }
    private val chipAt = LongArray(panorama.wants.size) { PAST }
    private val bumpAt = LongArray(panorama.wants.size) { NEVER }
    private var missAt = NEVER
    private var missX = 0f
    private var missY = 0f
    private var shakeAt = NEVER

    /** Instant où toutes les animations lancées seront finies. */
    var settleAt: Long = PAST
        private set

    /** Remet la scène dans l'état [state] ; [appearFrom] lance l'apparition des cases de la liste, une à une. */
    fun reset(
        state: HuntState,
        appearFrom: Long? = null,
    ) {
        foundAt.fill(NEVER)
        bumpAt.fill(NEVER)
        missAt = NEVER
        shakeAt = NEVER
        settleAt = PAST
        state.found.forEach { foundAt[it] = PAST }
        chipAt.indices.forEach { chipAt[it] = if (appearFrom == null) PAST else appearFrom + it * timing.staggerMs }
        if (appearFrom != null) settle(appearFrom + chipAt.size * timing.staggerMs + timing.appearMs)
    }

    /** Instant où un objet trouvé à [at] arrive dans sa case. */
    private fun landing(at: Long): Long = at + timing.popMs / 2 + timing.flyMs

    /** Programme l'animation d'un geste joué à [now] (au point [x], [y] pour un raté) ; renvoie les sons. */
    fun apply(
        result: MoveResult,
        now: Long,
        x: Float = 0f,
        y: Float = 0f,
    ): List<Cue> =
        when (result) {
            is MoveResult.Found -> found(result.obj, result.want, result.complete, now)
            is MoveResult.Won -> found(result.obj, result.want, true, now)
            is MoveResult.Missed -> missed(now, x, y)
            is MoveResult.Lost -> {
                shakeAt = now
                settle(now + timing.shakeMs)
                missed(now, x, y)
            }
            is MoveResult.Known, MoveResult.Ignored -> emptyList()
        }

    private fun found(
        obj: Int,
        want: Int,
        complete: Boolean,
        now: Long,
    ): List<Cue> {
        foundAt[obj] = now
        val land = landing(now)
        bumpAt[want] = land
        settle(land + timing.bumpMs)
        return listOfNotNull(Cue(now, CueKind.FOUND), Cue(land, CueKind.LAND), Cue(land, CueKind.COMPLETE).takeIf { complete })
    }

    private fun missed(
        now: Long,
        x: Float,
        y: Float,
    ): List<Cue> {
        missAt = now
        missX = x
        missY = y
        settle(now + timing.missMs)
        return listOf(Cue(now, CueKind.MISS))
    }

    fun animating(now: Long): Boolean = now < settleAt

    fun objectPose(
        obj: Int,
        now: Long,
    ): ObjectPose {
        val at = foundAt[obj]
        if (at == NEVER || now < at) return ObjectPose(1f, 1f)
        val t = ratio(now, at, timing.popMs)
        return ObjectPose(1f + POP_GROW * t, 1f - t)
    }

    /** Vol d'un objet trouvé vers sa case (0..1), ou -1 s'il ne vole pas à cet instant. */
    fun flight(
        obj: Int,
        now: Long,
    ): Float {
        val at = foundAt[obj]
        if (at == NEVER || at == PAST) return -1f
        val start = at + timing.popMs / 2
        if (now < start || now >= start + timing.flyMs) return -1f
        return easeInOut(ratio(now, start, timing.flyMs))
    }

    fun chipPose(
        want: Int,
        now: Long,
    ): ChipPose {
        val appear = if (now < chipAt[want]) 0f else easeOutBack(ratio(now, chipAt[want], timing.appearMs))
        val bumping = bumpAt[want] != NEVER && now >= bumpAt[want] && now < bumpAt[want] + timing.bumpMs
        val bump = if (bumping) sin(ratio(now, bumpAt[want], timing.bumpMs) * PI.toFloat()) * BUMP_GROW else 0f
        val shown = panorama.wants[want].objects.count { foundAt[it] != NEVER && now >= landing(foundAt[it]) }
        val shaking = shakeAt != NEVER && now >= shakeAt && now < shakeAt + timing.shakeMs
        return ChipPose(appear + bump, shown, if (shaking) wave(ratio(now, shakeAt, timing.shakeMs)) else 0f)
    }

    fun missMark(now: Long): MissMark? {
        if (missAt == NEVER || now < missAt || now >= missAt + timing.missMs) return null
        return MissMark(missX, missY, 1f - ratio(now, missAt, timing.missMs))
    }

    /** Petit « non » de la tête de Babou après un raté (-1..1). */
    fun babouShake(now: Long): Float =
        if (missAt == NEVER || now < missAt || now >= missAt + timing.missMs) 0f else wave(ratio(now, missAt, timing.missMs))

    private fun settle(at: Long) {
        if (at > settleAt) settleAt = at
    }

    private fun ratio(
        now: Long,
        start: Long,
        duration: Long,
    ): Float = if (duration <= 0 || start == PAST) 1f else ((now - start).toFloat() / duration).coerceIn(0f, 1f)

    companion object {
        private const val NEVER = Long.MAX_VALUE
        private const val PAST = Long.MIN_VALUE / 4
        private const val BACK = 1.70158f
        private const val WAVES = 3
        private const val POP_GROW = 0.35f
        private const val BUMP_GROW = 0.18f

        /** Va-et-vient qui s'amortit (secousse, « non » de la tête). */
        fun wave(t: Float): Float = sin(t * PI.toFloat() * WAVES) * (1f - t)

        /** Arrivée avec un léger dépassement : le rebond d'apparition. */
        fun easeOutBack(t: Float): Float {
            val u = t - 1f
            return 1f + (BACK + 1f) * u * u * u + BACK * u * u
        }

        fun easeInOut(t: Float): Float = if (t < HALF) 2 * t * t else 1 - (-2 * t + 2) * (-2 * t + 2) / 2

        private const val HALF = 0.5f
    }
}
