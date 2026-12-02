package dev.kevin.kevbazar.domain.text

import dev.kevin.kevbazar.domain.check.Visibility
import dev.kevin.kevbazar.domain.model.HuntState
import dev.kevin.kevbazar.domain.model.Panorama
import dev.kevin.kevbazar.domain.model.Want

/**
 * Ce que dit Babou, le caméléon chineur : ce qu'on vient de toucher, pourquoi c'est raté, où
 * chercher (l'indice explique le raisonnement, sans jouer à la place du joueur), et le bilan.
 * Le domaine choisit la phrase ([Line]) ; chaque langue la rédige ([Voice]).
 */
object Explain {
    fun found(
        p: Panorama,
        obj: Int,
        complete: Boolean,
    ): Line {
        val kind = p.objects[obj].kind
        return if (complete) Line.Found(kind, obj % Line.CHEERS) else Line.Half(kind)
    }

    fun missed(
        p: Panorama,
        decoy: Int?,
        slipsLeft: Int?,
    ): Line = Line.Missed(decoy?.let { p.objects[it].kind }, slipsLeft?.takeIf { it in 1..WARN_FROM })

    /** Le vendeur a rangé : la règle enfreinte, et comment faire mieux. */
    fun lost(patience: Int): Line = Line.Lost(patience)

    /** Ce que demande une ligne de la liste, sans trahir une silhouette ni une énigme. */
    fun ask(want: Want): Line = Line.Ask(want.kind, want.clue, want.count)

    /** Premier indice : où l'on range ce genre d'objet, de quel côté du marché, et ce qui le cache. */
    fun where(
        p: Panorama,
        obj: Int,
    ): Line {
        val o = p.objects[obj]
        val want = p.wants[checkNotNull(p.wantOf(obj))]
        return Line.Where(
            kind = o.kind,
            clue = want.clue,
            spot = o.kind.spot,
            side = side(p, o.box.x),
            masked = Visibility.of(o.box, p.veils) < MASKED,
            camouflage = p.camouflage,
        )
    }

    /** Le bilan de la victoire : la liste, les ratés, l'aide. */
    fun verdict(
        state: HuntState,
        hints: Int,
    ): Line = Line.Verdict(state.panorama.targets.size, hints > 0, state.misses)

    /** Le côté du marché où se trouve x. */
    private fun side(
        p: Panorama,
        x: Float,
    ): Side {
        val r = x / p.width
        return when {
            r < THIRD -> Side.START
            r < 2 * THIRD -> Side.MIDDLE
            else -> Side.END
        }
    }

    private const val THIRD = 1f / 3
    private const val MASKED = 0.9f
    private const val WARN_FROM = 3
}
