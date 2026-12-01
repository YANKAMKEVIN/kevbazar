package dev.kevin.kevbazar.domain.model

/** Un étal : sa table (de [left] sur [width] unités), son auvent et le motif de sa toile. */
data class Stall(
    val left: Float,
    val width: Float,
    /** Motif de l'auvent (rayures, damier, pagne…), un numéro que l'écran interprète. */
    val awning: Int,
) {
    val right: Float get() = left + width
    val center: Float get() = left + width / 2
}

/**
 * Un objet posé dans le panorama : à trouver s'il figure dans la liste, simple leurre sinon.
 * [tilt] l'incline un peu (en degrés), [shade] varie sa teinte d'un exemplaire à l'autre.
 */
data class Placed(
    val kind: Kind,
    val box: Box,
    val tilt: Float = 0f,
    val shade: Int = 0,
)

/** Ce qui cache une partie des objets : passant, sac, pagne suspendu, cagette. [look] varie le dessin. */
data class Veil(
    val type: VeilType,
    val box: Box,
    val look: Int = 0,
)

/** Une ligne de la liste à trouver : un genre d'objet, sa façon d'être demandé, et ses exemplaires (1, ou 2 par paire). */
data class Want(
    val kind: Kind,
    val clue: Clue,
    /** Numéros des objets du panorama qui répondent à cette ligne. */
    val objects: List<Int>,
) {
    val count: Int get() = objects.size
}

/**
 * Un panorama de marché, entièrement décrit par des données : étals, objets (dans l'ordre du dessin),
 * voiles devant eux, et la liste des objets à trouver. [patience] est le nombre de touchers ratés
 * permis avant que le vendeur ne range tout (0 : illimité, pour les leçons).
 */
data class Panorama(
    val market: Market,
    val width: Float,
    val stalls: List<Stall>,
    val objects: List<Placed>,
    val veils: List<Veil>,
    val wants: List<Want>,
    val patience: Int = 0,
    /** Objets aux couleurs de l'étal (la nouveauté « camouflage »). */
    val camouflage: Boolean = false,
) {
    /** Tous les objets à trouver. */
    val targets: List<Int> by lazy { wants.flatMap { it.objects } }

    private val owner: Map<Int, Int> by lazy { wants.flatMapIndexed { w, want -> want.objects.map { it to w } }.toMap() }

    /** La ligne de la liste à laquelle répond l'objet [obj], ou `null` pour un leurre. */
    fun wantOf(obj: Int): Int? = owner[obj]

    fun isTarget(obj: Int): Boolean = owner.containsKey(obj)
}
