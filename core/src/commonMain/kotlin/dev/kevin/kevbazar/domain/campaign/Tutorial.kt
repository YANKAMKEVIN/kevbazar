package dev.kevin.kevbazar.domain.campaign

import dev.kevin.kevbazar.domain.model.Bazaar
import dev.kevin.kevbazar.domain.model.Box
import dev.kevin.kevbazar.domain.model.Clue
import dev.kevin.kevbazar.domain.model.Kind
import dev.kevin.kevbazar.domain.model.Market
import dev.kevin.kevbazar.domain.model.Panorama
import dev.kevin.kevbazar.domain.model.Placed
import dev.kevin.kevbazar.domain.model.Spot
import dev.kevin.kevbazar.domain.model.Stall
import dev.kevin.kevbazar.domain.model.Veil
import dev.kevin.kevbazar.domain.model.VeilType
import dev.kevin.kevbazar.domain.model.Want

/**
 * Les quatre premiers marchés, faits main : chacun apprend une seule chose, en jouant.
 *  1. Toucher : une mangue, bien en vue, à toucher (gagné en un geste).
 *  2. Glisser : le second objet est plus loin dans l'allée, il faut faire défiler le marché.
 *  3. Zoomer : une petite clé, à moitié derrière une cagette.
 *  4. L'indice : une jarre derrière un passant ; le caméléon dit où chercher.
 */
internal object Tutorial {
    /** Rangée d'un objet : l'étagère du fond est une table plus haute. */
    private enum class Row { HOOK, SHELF, TABLE, GROUND }

    private class Item(
        val kind: Kind,
        val x: Float,
        val row: Row,
        val wanted: Boolean = false,
    ) {
        val box: Box
            get() =
                when (row) {
                    Row.HOOK -> Box.hanging(x, Bazaar.HOOK_Y, kind.w, kind.h)
                    Row.SHELF -> Box.standing(x, Bazaar.SHELF_Y, kind.w, kind.h)
                    Row.TABLE -> Box.standing(x, Bazaar.TABLE_Y, kind.w, kind.h)
                    Row.GROUND -> Box.standing(x, Bazaar.GROUND_Y, kind.w, kind.h)
                }

        init {
            require((row == Row.HOOK) == (kind.spot == Spot.HOOK))
        }
    }

    private fun build(
        market: Market,
        stalls: List<Stall>,
        items: List<Item>,
        veils: List<Veil> = emptyList(),
    ): Panorama {
        val objects = items.map { Placed(it.kind, it.box) }
        val wants = items.indices.filter { items[it].wanted }.map { Want(items[it].kind, Clue.PICTURE, listOf(it)) }
        return Panorama(market, stalls.last().right + EDGE, stalls, objects, veils, wants)
    }

    private fun want(
        kind: Kind,
        x: Float,
        row: Row,
    ) = Item(kind, x, row, wanted = true)

    private val ROW3 = listOf(Stall(4f, 44f, 0), Stall(56f, 44f, 1), Stall(108f, 44f, 2))

    val LEVELS: List<Panorama> =
        listOf(
            build(
                Market.FRUITS,
                listOf(Stall(6f, 64f, 0)),
                listOf(
                    Item(Kind.ANANAS, 20f, Row.SHELF),
                    want(Kind.MANGUE, 36f, Row.TABLE),
                    Item(Kind.CALEBASSE, 58f, Row.TABLE),
                    Item(Kind.PANIER, 50f, Row.SHELF),
                    Item(Kind.BANANES, 28f, Row.HOOK),
                ),
            ),
            build(
                Market.FRUITS,
                ROW3,
                listOf(
                    want(Kind.BANANES, 26f, Row.HOOK),
                    Item(Kind.MANGUE, 14f, Row.TABLE),
                    Item(Kind.ANANAS, 40f, Row.SHELF),
                    Item(Kind.COCO, 60f, Row.GROUND),
                    Item(Kind.PANIER, 75f, Row.TABLE),
                    Item(Kind.CALEBASSE, 120f, Row.SHELF),
                    Item(Kind.CHAPEAU, 125f, Row.HOOK),
                    Item(Kind.PAGNE, 140f, Row.TABLE),
                    want(Kind.PASTEQUE, 135f, Row.GROUND),
                ),
                listOf(Veil(VeilType.PERSON, Box.standing(95f, Bazaar.HEIGHT, 13f, 44f), 1)),
            ),
            build(
                Market.FRUITS,
                ROW3.take(2),
                listOf(
                    Item(Kind.MANGUE, 16f, Row.SHELF),
                    Item(Kind.CALEBASSE, 26f, Row.SHELF),
                    want(Kind.CLE, 30f, Row.TABLE),
                    Item(Kind.REVEIL, 44f, Row.TABLE),
                    Item(Kind.PANIER, 66f, Row.TABLE),
                    want(Kind.BOBINE, 72f, Row.SHELF),
                    Item(Kind.LUNETTES, 84f, Row.TABLE),
                    Item(Kind.BANANES, 80f, Row.HOOK),
                    want(Kind.COCO, 90f, Row.GROUND),
                ),
                listOf(Veil(VeilType.CRATE, Box.standing(24.4f, Bazaar.TABLE_Y + 1f, 10f, 8f), 0)),
            ),
            build(
                Market.FRUITS,
                ROW3,
                listOf(
                    Item(Kind.PAGNE, 20f, Row.TABLE),
                    Item(Kind.MANGUE, 30f, Row.SHELF),
                    want(Kind.CHAPEAU, 40f, Row.HOOK),
                    Item(Kind.BALLON, 60f, Row.GROUND),
                    Item(Kind.PANIER, 70f, Row.SHELF),
                    want(Kind.THEIERE, 80f, Row.TABLE),
                    Item(Kind.BOBINE, 95f, Row.TABLE),
                    want(Kind.CANARI, 120f, Row.GROUND),
                    Item(Kind.LOUCHE, 125f, Row.HOOK),
                    Item(Kind.CALEBASSE, 130f, Row.TABLE),
                    Item(Kind.RADIO, 140f, Row.SHELF),
                ),
                listOf(
                    Veil(VeilType.PERSON, Box.standing(40f, Bazaar.HEIGHT, 13f, 44f), 2),
                    Veil(VeilType.PERSON, Box.standing(112.15f, Bazaar.HEIGHT, 13f, 44f), 3),
                ),
            ),
        )

    private const val EDGE = 3f
}
