package dev.kevin.kevbazar.ui.theme

import androidx.compose.ui.graphics.Color
import dev.kevin.kevbazar.scene.Palette

/**
 * Palette de l'interface. Le jeu (panorama, Babou, liste) peint avec [Palette], vérifiée par les tests
 * du moteur ; l'habillage est celui de l'étal : bâche rayée vert et toile, papier kraft, cagettes de
 * bois blond, ardoise écrite à la craie, orange fruit pour ce qui presse.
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

    // L'étal.

    /** Bâche : la rayure verte, son ombre, et la rayure de toile écrue. */
    val Awning = Color(0xFF2F6B3C)
    val AwningDeep = Color(0xFF214D2B)
    val Canvas = Color(0xFFF4E7C5)
    val CanvasShade = Color(0xFFDCCB9F)

    /** Papier kraft (étiquettes, feuilles d'emballage) et son pli. */
    val Kraft = Color(0xFFF4E7C5)
    val KraftDeep = Color(0xFFE6D3A4)
    val KraftEdge = Color(0xFFB8975C)

    /** Le fond de l'étal : planches sombres, et les joints entre elles. */
    val Wall = Color(0xFF5A3B25)
    val WallLight = Color(0xFF6B4930)
    val WallGap = Color(0xFF3B2617)

    /** Cagettes de bois blond : la planche, son ombre, le montant d'angle, la poignée découpée. */
    val Pine = Color(0xFFE3B676)
    val PineShade = Color(0xFFCB9A58)
    val PinePost = Color(0xFFB07E42)
    val PineHole = Color(0xFF3B2617)

    /** Orange fruit (tampon, ce qui presse) et son encre plus sombre, lisible sur le kraft. */
    val Fruit = Color(0xFFD9642B)
    val FruitInk = Color(0xFF9E3F12)

    /** Ardoise du marchand et ses craies. */
    val Slate = Color(0xFF2B2B2B)
    val SlateDust = Color(0x0CFFFFFF)
    val Chalk = Color(0xFFF6F1E4)
    val ChalkOrange = Color(0xFFF5A66E)
    val ChalkGreen = Color(0xFFA9DDB0)
    val ChalkRed = Color(0xFFF08A78)

    /** Encre de l'ardoise du marchand : l'encre du papier, plus neutre. */
    val Charcoal = Color(0xFF2B2B2B)

    /** Couleur de Babou à la chaleur [level] (0 froid … 3 brûlant), toujours doublée d'un symbole. */
    fun warmth(level: Int): Color = Color(Palette.WARMTH[level.coerceIn(0, Palette.WARMTH.size - 1)])
}
