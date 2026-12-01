package dev.kevin.kevbazar.domain.text

import dev.kevin.kevbazar.domain.check.Visibility
import dev.kevin.kevbazar.domain.model.Clue
import dev.kevin.kevbazar.domain.model.HuntState
import dev.kevin.kevbazar.domain.model.Panorama
import dev.kevin.kevbazar.domain.model.Spot
import dev.kevin.kevbazar.domain.model.Want

/**
 * Les phrases de Babou, le caméléon chineur : ce qu'on vient de toucher, pourquoi c'est raté, où
 * chercher (l'indice explique le raisonnement, sans jouer à la place du joueur), et le bilan.
 */
object Explain {
    const val KNOWN = "Déjà dans ton panier !"
    const val ZONE = "Babou a flairé la zone : cherche dans le cercle. Plus tu t'approches, plus il rougit."

    private val CHEERS = listOf("Bien vu : %s !", "Chiné : %s !", "Dans le panier : %s !", "Trouvé : %s !")

    fun found(
        p: Panorama,
        obj: Int,
        complete: Boolean,
    ): String {
        val kind = p.objects[obj].kind
        if (!complete) return "Un sur deux ! ${kind.capital} ${if (kind.plural) "vont" else "va"} par paire : cherche l'autre."
        return CHEERS[obj % CHEERS.size].replace("%s", kind.the)
    }

    fun missed(
        p: Panorama,
        decoy: Int?,
        slipsLeft: Int?,
    ): String {
        val what = decoy?.let { "Ça, c'est ${p.objects[it].kind.a} : pas sur ta liste." } ?: "Rien à chiner ici."
        val warn =
            when (slipsLeft) {
                null -> ""
                1 -> " Attention : encore un raté et le vendeur range tout."
                in 2..WARN_FROM -> " Encore $slipsLeft ratés permis."
                else -> ""
            }
        return what + warn
    }

    /** Le vendeur a rangé : la règle enfreinte, et comment faire mieux. */
    fun lost(patience: Int): String =
        "$patience touchers au hasard : le vendeur range son étal. Cherche d'abord des yeux, touche ensuite. " +
            "Tes trouvailles restent dans ton panier."

    /** Ce que demande une ligne de la liste, sans trahir une silhouette ni une énigme. */
    fun ask(want: Want): String =
        when (want.clue) {
            Clue.PICTURE -> if (want.count == 2) "Trouve deux exemplaires : ${want.kind.the}." else "Trouve ${want.kind.a}."
            Clue.SILHOUETTE -> if (want.count == 2) "Trouve les deux objets qui ont cette forme." else "Trouve l'objet qui a cette forme."
            Clue.RIDDLE -> "Énigme : « ${Riddles.of(want.kind)} »"
        }

    /** Premier indice : où l'on range ce genre d'objet, de quel côté du marché, et ce qui le cache. */
    fun where(
        p: Panorama,
        obj: Int,
    ): String {
        val o = p.objects[obj]
        val want = p.wants[checkNotNull(p.wantOf(obj))]
        val parts = ArrayList<String>()
        when (want.clue) {
            Clue.RIDDLE -> parts += "L'énigme parle ${of(want.kind.a)}."
            Clue.SILHOUETTE -> parts += "Cette forme, c'est ${want.kind.a}."
            Clue.PICTURE -> Unit
        }
        parts +=
            when (o.kind.spot) {
                Spot.HOOK -> "On suspend ${o.kind.the} aux crochets, sous les auvents"
                Spot.TABLE -> "On range ${o.kind.the} sur les tables et les étagères des étals"
                Spot.GROUND -> "On pose ${o.kind.the} par terre, dans l'allée"
            } + " : regarde " + side(p, o.box.x) + "."
        if (Visibility.of(o.box, p.veils) <
            MASKED
        ) {
            parts += "Un bout seulement dépasse : regarde derrière les passants, les sacs et les pagnes."
        }
        if (p.camouflage) parts += "Ses couleurs se fondent dans l'étal : fie-toi à sa forme."
        return parts.joinToString(" ")
    }

    /** Le bilan de la victoire : la liste, les ratés, l'aide. */
    fun verdict(
        state: HuntState,
        hints: Int,
    ): String {
        val n = state.panorama.targets.size
        val objects = if (n == 1) "1 objet chiné" else "$n objets chinés"
        val how =
            when {
                hints > 0 -> "avec l'aide de Babou"
                state.misses == 0 -> "sans un seul raté"
                state.misses == 1 -> "avec un seul raté"
                else -> "avec ${state.misses} ratés"
            }
        return "Liste complète : $objects, $how."
    }

    /** « de une mangue » → « d'une mangue », « de des ciseaux » → « des ciseaux ». */
    private fun of(a: String): String =
        when {
            a.startsWith("des ") -> a
            a.first().lowercaseChar() in "aeiouyéh" -> "d'$a"
            else -> "de $a"
        }

    /** Le côté du marché où se trouve x. */
    private fun side(
        p: Panorama,
        x: Float,
    ): String {
        val r = x / p.width
        return when {
            r < THIRD -> "au début du marché, à gauche"
            r < 2 * THIRD -> "vers le milieu du marché"
            else -> "vers le bout du marché, à droite"
        }
    }

    private const val THIRD = 1f / 3
    private const val MASKED = 0.9f
    private const val WARN_FROM = 3
}
