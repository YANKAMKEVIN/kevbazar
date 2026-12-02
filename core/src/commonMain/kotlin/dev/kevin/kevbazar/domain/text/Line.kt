package dev.kevin.kevbazar.domain.text

import dev.kevin.kevbazar.domain.model.Clue
import dev.kevin.kevbazar.domain.model.Kind
import dev.kevin.kevbazar.domain.model.Spot

/** Le côté du marché où se trouve un objet, tel que l'indice le dit. */
enum class Side { START, MIDDLE, END }

/**
 * Une phrase de Babou, sous forme de donnée : le domaine dit QUOI dire, chaque langue ([Voice]) dit
 * COMMENT, avec sa grammaire (articles, genres, cas, pluriels). Rien n'est recollé d'une langue à l'autre.
 */
sealed interface Line {
    /** L'objet touché est déjà dans le panier. */
    data object Known : Line

    /** Seconde marche de l'indice : la zone entourée. */
    data object Zone : Line

    /** Trouvé ; [cheer] choisit l'exclamation (0..[CHEERS]-1). */
    data class Found(
        val kind: Kind,
        val cheer: Int,
    ) : Line

    /** Un exemplaire sur deux trouvé : l'autre reste à chercher. */
    data class Half(
        val kind: Kind,
    ) : Line

    /** Raté : sur un leurre ([decoy]) ou dans le vide, avec un avertissement s'il reste peu de ratés ([slipsLeft]). */
    data class Missed(
        val decoy: Kind?,
        val slipsLeft: Int?,
    ) : Line

    /** Le vendeur a rangé après [patience] touchers au hasard. */
    data class Lost(
        val patience: Int,
    ) : Line

    /** Ce que demande une case de la liste. */
    data class Ask(
        val kind: Kind,
        val clue: Clue,
        val count: Int,
    ) : Line

    /** Premier indice : ce que désigne l'énigme ou l'ombre, où l'on range l'objet, de quel côté, ce qui le cache. */
    data class Where(
        val kind: Kind,
        val clue: Clue,
        val spot: Spot,
        val side: Side,
        val masked: Boolean,
        val camouflage: Boolean,
    ) : Line

    /** Bilan de la victoire. */
    data class Verdict(
        val found: Int,
        val helped: Boolean,
        val misses: Int,
    ) : Line

    companion object {
        /** Nombre d'exclamations différentes à la trouvaille. */
        const val CHEERS = 4
    }
}
