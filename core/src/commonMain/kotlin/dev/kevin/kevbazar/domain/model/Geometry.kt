package dev.kevin.kevbazar.domain.model

/**
 * Rectangle dans le repère du panorama (largeur variable, [Bazaar.HEIGHT] de haut, y vers le bas),
 * donné par son centre. C'est la place du dessin ; la cible tactile en est une version élargie.
 */
data class Box(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
) {
    val left: Float get() = x - w / 2
    val right: Float get() = x + w / 2
    val top: Float get() = y - h / 2
    val bottom: Float get() = y + h / 2

    fun contains(
        px: Float,
        py: Float,
    ): Boolean = px >= left && px <= right && py >= top && py <= bottom

    /** Les deux rectangles se chevauchent, ou s'approchent à moins de [margin]. */
    fun overlaps(
        o: Box,
        margin: Float = 0f,
    ): Boolean = left < o.right + margin && o.left < right + margin && top < o.bottom + margin && o.top < bottom + margin

    /** Le même rectangle, agrandi pour mesurer au moins [side] dans chaque dimension (même centre). */
    fun zone(side: Float): Box = Box(x, y, maxOf(w, side), maxOf(h, side))

    /** Le même rectangle, grossi de [margin] de chaque côté. */
    fun grow(margin: Float): Box = Box(x, y, w + 2 * margin, h + 2 * margin)

    companion object {
        /** Rectangle posé : centré en [x], le bas à [bottom]. */
        fun standing(
            x: Float,
            bottom: Float,
            w: Float,
            h: Float,
        ): Box = Box(x, bottom - h / 2, w, h)

        /** Rectangle suspendu : centré en [x], le haut à [top]. */
        fun hanging(
            x: Float,
            top: Float,
            w: Float,
            h: Float,
        ): Box = Box(x, top + h / 2, w, h)
    }
}

/** Un cercle du panorama (la zone de l'indice). */
data class Circle(
    val x: Float,
    val y: Float,
    val r: Float,
) {
    fun contains(
        px: Float,
        py: Float,
    ): Boolean = (px - x) * (px - x) + (py - y) * (py - y) <= r * r

    /** Les quatre coins de [box] sont dans le cercle. */
    fun covers(box: Box): Boolean =
        contains(box.left, box.top) && contains(box.right, box.top) && contains(box.left, box.bottom) && contains(box.right, box.bottom)
}

/**
 * Le repère du marché : une bande de [HEIGHT] unités de haut, aussi large que le panorama. De haut en
 * bas : le ciel et les toits, les auvents des étals et leurs crochets, l'étagère du fond, la table, puis
 * l'allée où passe la foule.
 */
object Bazaar {
    const val HEIGHT = 100f

    /** Haut des auvents. */
    const val AWNING_TOP = 16f

    /** Barre des crochets, sous l'auvent : le haut des objets suspendus. */
    const val HOOK_Y = 27f

    /** Dessus de l'étagère du fond : le bas des objets qui y sont posés. */
    const val SHELF_Y = 50f

    /** Dessus de la table de l'étal. */
    const val TABLE_Y = 66f

    /** Bas de la table (là où commence l'allée). */
    const val TABLE_BOTTOM = 80f

    /** Sol de l'allée : le bas des objets posés par terre. */
    const val GROUND_Y = 93f

    /**
     * Côté minimal d'une zone tactile, en unités. Le panorama fait au moins [MIN_HEIGHT_DP] de haut sur
     * le plus petit téléphone visé : 15 unités y valent 45 dp, au-dessus des 44 dp exigés.
     */
    const val TOUCH = 15f

    /** Hauteur minimale du panorama à l'écran, en dp. */
    const val MIN_HEIGHT_DP = 300f

    /** Cible tactile minimale exigée, en dp. */
    const val TOUCH_DP = 44f

    /** Écart minimal entre deux objets : jamais deux objets collés. */
    const val GAP = 1.2f

    /** Part minimale de chaque objet à trouver qui reste visible, même à moitié caché. */
    const val MIN_VISIBLE = 0.45f

    /** Marge accordée autour d'un objet pour un toucher « précis ». */
    const val PRECISE = 1.5f

    /** Grossissement maximal (pincer pour zoomer). */
    const val MAX_ZOOM = 3f
}
