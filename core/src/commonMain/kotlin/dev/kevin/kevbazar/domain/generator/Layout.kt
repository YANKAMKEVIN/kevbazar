package dev.kevin.kevbazar.domain.generator

import dev.kevin.kevbazar.domain.model.Bazaar
import dev.kevin.kevbazar.domain.model.Box
import dev.kevin.kevbazar.domain.model.Kind
import dev.kevin.kevbazar.domain.model.Placed
import dev.kevin.kevbazar.domain.model.Spot
import dev.kevin.kevbazar.domain.model.Stall
import dev.kevin.kevbazar.domain.model.Veil
import dev.kevin.kevbazar.domain.model.VeilType
import dev.kevin.kit.random.Mulberry32

/** Géométrie du marché : où se dressent les étals, où se posent les objets, où passent les voiles. */
internal class Layout(
    private val rng: Mulberry32,
) {
    fun between(
        from: Float,
        to: Float,
    ): Float = from + (to - from) * rng.next().toFloat()

    /** Une rangée d'étals sur [width] unités ; le dernier fixe la largeur réelle du panorama. */
    fun stalls(width: Float): List<Stall> {
        val list = ArrayList<Stall>()
        var x = MARGIN + between(0f, MAX_GAP)
        while (true) {
            val w = between(MIN_STALL, MAX_STALL)
            if (x + w > width - MARGIN && list.isNotEmpty()) break
            list += Stall(x, w, rng.nextInt(AWNINGS))
            x += w + between(MIN_GAP, MAX_GAP)
        }
        return list
    }

    /** Largeur du panorama une fois les étals posés. */
    fun width(stalls: List<Stall>): Float = stalls.last().right + MARGIN

    /** Une place au hasard pour un objet de genre [kind] (selon où il se range). */
    fun spot(
        kind: Kind,
        stalls: List<Stall>,
        width: Float,
    ): Box {
        val stall = stalls[rng.nextInt(stalls.size)]
        return when (kind.spot) {
            Spot.HOOK ->
                Box.hanging(
                    between(stall.left + SIDE + kind.w / 2, stall.right - SIDE - kind.w / 2),
                    Bazaar.HOOK_Y,
                    kind.w,
                    kind.h,
                )
            Spot.TABLE -> {
                val bottom = if (rng.next() < SHELF_SHARE) Bazaar.SHELF_Y else Bazaar.TABLE_Y
                Box.standing(between(stall.left + SIDE + kind.w / 2, stall.right - SIDE - kind.w / 2), bottom, kind.w, kind.h)
            }
            Spot.GROUND ->
                Box.standing(between(MARGIN + kind.w / 2, width - MARGIN - kind.w / 2), Bazaar.GROUND_Y + between(-1f, 2f), kind.w, kind.h)
        }
    }

    fun placed(
        kind: Kind,
        box: Box,
    ): Placed = Placed(kind, box, tilt = if (kind.spot == Spot.HOOK) 0f else between(-MAX_TILT, MAX_TILT), shade = rng.nextInt(SHADES))

    /** Un voile du genre qui convient à l'objet [target], qui en cache une part [share] d'un côté. */
    fun mask(
        target: Box,
        row: Spot,
        share: Float,
        left: Boolean,
    ): Veil {
        val type =
            when {
                row == Spot.HOOK -> VeilType.CLOTH
                target.bottom <= Bazaar.SHELF_Y -> VeilType.CLOTH
                row == Spot.TABLE -> if (rng.next() < HALF) VeilType.CRATE else VeilType.PERSON
                else -> if (rng.next() < HALF) VeilType.SACK else VeilType.PERSON
            }
        val shape = shape(type, target)
        val inside = target.w * share
        val x = if (left) target.left + inside - shape.w / 2 else target.right - inside + shape.w / 2
        return Veil(type, shape.copy(x = x), rng.nextInt(LOOKS))
    }

    /** Un voile de décor posé au hasard (la foule surtout). */
    fun stray(
        width: Float,
        type: VeilType,
        stalls: List<Stall>,
    ): Veil {
        val shape = shape(type, null)
        val x =
            if (type == VeilType.CLOTH || type == VeilType.CRATE) {
                val stall = stalls[rng.nextInt(stalls.size)]
                between(stall.left + shape.w / 2, stall.right - shape.w / 2)
            } else {
                between(shape.w / 2, width - shape.w / 2)
            }
        return Veil(type, shape.copy(x = x), rng.nextInt(LOOKS))
    }

    /** Taille et hauteur d'un voile ; pour un pagne qui masque, il descend jusqu'au milieu de l'objet. */
    private fun shape(
        type: VeilType,
        target: Box?,
    ): Box =
        when (type) {
            VeilType.PERSON -> Box.standing(0f, Bazaar.HEIGHT, between(PERSON_W, PERSON_W + VARY), between(PERSON_H, PERSON_H + VARY * 2))
            VeilType.SACK -> Box.standing(0f, Bazaar.HEIGHT - 2f, between(SACK_W, SACK_W + VARY), between(SACK_H, SACK_H + VARY / 2))
            VeilType.CRATE -> Box.standing(0f, Bazaar.TABLE_Y + 1f, between(CRATE_W, CRATE_W + VARY), between(CRATE_H, CRATE_H + VARY / 2))
            VeilType.CLOTH -> {
                val bottom = target?.let { it.bottom + 1f } ?: between(CLOTH_MIN_BOTTOM, CLOTH_MAX_BOTTOM)
                Box(0f, (Bazaar.AWNING_TOP + 4f + bottom) / 2, between(CLOTH_W, CLOTH_W + VARY), bottom - Bazaar.AWNING_TOP - 4f)
            }
        }

    fun <T> shuffle(list: List<T>): List<T> {
        val out = list.toMutableList()
        for (i in out.indices.reversed()) {
            val j = rng.nextInt(i + 1)
            val t = out[i]
            out[i] = out[j]
            out[j] = t
        }
        return out
    }

    companion object {
        const val MARGIN = 3f
        const val MIN_STALL = 34f
        const val MAX_STALL = 46f
        const val MIN_GAP = 3f
        const val MAX_GAP = 9f
        const val SIDE = 2f
        const val SHELF_SHARE = 0.4
        const val MAX_TILT = 10f
        const val SHADES = 3
        const val AWNINGS = 4
        const val LOOKS = 6
        const val HALF = 0.5
        const val PERSON_W = 12f
        const val PERSON_H = 42f
        const val SACK_W = 9f
        const val SACK_H = 9f
        const val CRATE_W = 9f
        const val CRATE_H = 7f
        const val CLOTH_W = 7f
        const val CLOTH_MIN_BOTTOM = 36f
        const val CLOTH_MAX_BOTTOM = 52f
        const val VARY = 3f
    }
}
