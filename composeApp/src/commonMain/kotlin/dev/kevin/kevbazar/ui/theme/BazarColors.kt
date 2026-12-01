package dev.kevin.kevbazar.ui.theme

import androidx.compose.ui.graphics.Color
import dev.kevin.kevbazar.scene.Palette

/**
 * Palette de l'interface, tirée de [Palette] (vérifiée par les tests du moteur) : fond crème, encre
 * brune, une seule couleur d'action (le vert feuille), l'or pour ce qui est trouvé, le rouge brique
 * pour ce qui tombe à côté.
 */
object BazarColors {
    val Cream = Color(Palette.CREAM)
    val CreamDeep = Color(Palette.CREAM_DEEP)
    val Line = Color(Palette.LINE)
    val Paper = Color(Palette.PAPER)
    val Ink = Color(Palette.INK)
    val InkSoft = Color(Palette.INK_SOFT)
    val InkFaint = Color(Palette.INK_FAINT)
    val Action = Color(Palette.ACTION)
    val ActionLight = Color(Palette.ACTION_LIGHT)
    val ActionDeep = Color(Palette.ACTION_DEEP)
    val Gold = Color(Palette.GOLD)
    val GoldDeep = Color(Palette.GOLD_DEEP)
    val Danger = Color(Palette.DANGER)
    val White = Color(Palette.WHITE)
    val Shadow = Color(Palette.SHADOW)
    val Scrim = Color(Palette.SCRIM)

    /** Couleur de Babou à la chaleur [level] (0 froid … 3 brûlant), toujours doublée d'un symbole. */
    fun warmth(level: Int): Color = Color(Palette.WARMTH[level.coerceIn(0, Palette.WARMTH.size - 1)])
}
