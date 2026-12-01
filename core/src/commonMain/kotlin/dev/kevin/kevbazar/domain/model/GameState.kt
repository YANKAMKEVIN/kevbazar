package dev.kevin.kevbazar.domain.model

enum class Status { PLAYING, WON, LOST }

/**
 * État d'une chine : les objets trouvés, les touchers ratés depuis le début ([misses], pour les étoiles)
 * et depuis la dernière reprise ([slips], pour la patience du vendeur).
 */
data class HuntState(
    val panorama: Panorama,
    val found: Set<Int> = emptySet(),
    val misses: Int = 0,
    val slips: Int = 0,
    val status: Status = Status.PLAYING,
) {
    /** Objets qu'il reste à trouver. */
    val left: Int get() = panorama.targets.size - found.size

    /** Exemplaires trouvés de la ligne [want]. */
    fun foundOf(want: Int): Int = panorama.wants[want].objects.count { it in found }

    fun done(want: Int): Boolean = foundOf(want) == panorama.wants[want].count

    /** Ratés encore permis avant que le vendeur ne range (ou `null` si la patience est illimitée). */
    val slipsLeft: Int? get() = if (panorama.patience > 0) panorama.patience - slips else null
}

/** Ce qu'il y a sous le doigt. */
sealed interface Spotted {
    /** Un objet de la liste, pas encore trouvé. */
    data class Target(
        val obj: Int,
    ) : Spotted

    /** Un objet qui n'est pas dans la liste (ou déjà trouvé et rangé). */
    data class Decoy(
        val obj: Int,
    ) : Spotted

    /** Rien de particulier : le décor, la foule. */
    data object Nothing : Spotted
}

/** Résultat d'un geste du joueur. L'écran l'explique et l'anime tel quel. */
sealed interface MoveResult {
    /** Un objet de la liste est trouvé ; [complete] : sa ligne est entièrement cochée. */
    data class Found(
        val obj: Int,
        val want: Int,
        val complete: Boolean,
        val state: HuntState,
    ) : MoveResult

    /** Le dernier objet de la liste : la chine est gagnée. */
    data class Won(
        val obj: Int,
        val want: Int,
        val state: HuntState,
    ) : MoveResult

    /** Toucher à côté ; [decoy] nomme l'objet touché s'il y en a un. */
    data class Missed(
        val decoy: Int?,
        val state: HuntState,
    ) : MoveResult

    /** Un raté de trop : le vendeur range son étal (un toucher reprend, les trouvailles restent). */
    data class Lost(
        val decoy: Int?,
        val state: HuntState,
    ) : MoveResult

    /** Objet déjà trouvé : rien ne se passe. */
    data class Known(
        val obj: Int,
    ) : MoveResult

    /** Geste sans objet (chine finie, numéro inconnu). */
    data object Ignored : MoveResult
}
