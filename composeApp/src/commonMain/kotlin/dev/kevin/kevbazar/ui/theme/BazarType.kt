package dev.kevin.kevbazar.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import dev.kevin.kevbazar.resources.Res
import dev.kevin.kevbazar.resources.chewy
import dev.kevin.kevbazar.resources.nunito_bold
import dev.kevin.kevbazar.resources.nunito_extrabold
import dev.kevin.kevbazar.resources.nunito_regular
import dev.kevin.kit.ui.i18n.scriptAware
import org.jetbrains.compose.resources.Font

/**
 * Typographie de l'étal :
 *  - Chewy, lettre ronde et pâteuse de pancarte peinte : le titre, les libellés des cagettes, les
 *    titres, les prix à la craie sur l'ardoise ;
 *  - Nunito pour le texte courant (lisible en petit, chiffres nets).
 * Hors écriture latine, la police du système prend le relais (scriptAware). Échelle courte.
 */
@Immutable
data class BazarTypography(
    /** Titres d'émotion (victoire, échec) : dessinés avec contour et relief. */
    val display: TextStyle,
    val title: TextStyle,
    val heading: TextStyle,
    val button: TextStyle,
    val number: TextStyle,
    val body: TextStyle,
    val bodyStrong: TextStyle,
    val label: TextStyle,
    val caption: TextStyle,
    /** Le nom du jeu, à la craie sur l'ardoise de l'étal. */
    val sign: TextStyle,
    /** Craie sur l'ardoise : grand (prix, titre) et petit (mention). */
    val chalk: TextStyle,
    val chalkSmall: TextStyle,
    /** Texte net, couleur craie, sur l'ardoise : là où il faut lire une consigne sans hésiter. */
    val onSlate: TextStyle,
    /** Mention tamponnée sur l'étiquette d'une cagette (« marché 12 »). */
    val stamp: TextStyle,
)

@Suppress("LongMethod")
@Composable
fun bazarTypography(): BazarTypography {
    val painted = scriptAware(FontFamily(Font(Res.font.chewy, FontWeight.Normal)))
    val sans =
        scriptAware(
            FontFamily(
                Font(Res.font.nunito_regular, FontWeight.Normal),
                Font(Res.font.nunito_bold, FontWeight.Bold),
                Font(Res.font.nunito_extrabold, FontWeight.ExtraBold),
            ),
        )
    // La police du système n'a pas la pâte de Chewy : on la demande grasse.
    val weight = if (painted == FontFamily.Default) FontWeight.Bold else FontWeight.Normal
    return BazarTypography(
        display =
            TextStyle(
                fontFamily = painted,
                fontWeight = weight,
                fontSize = 40.sp,
                lineHeight = 44.sp,
                color = BazarColors.Fruit,
            ),
        title = TextStyle(fontFamily = painted, fontWeight = weight, fontSize = 28.sp, lineHeight = 32.sp, color = BazarColors.Ink),
        heading = TextStyle(fontFamily = painted, fontWeight = weight, fontSize = 20.sp, lineHeight = 24.sp, color = BazarColors.Ink),
        button = TextStyle(fontFamily = painted, fontWeight = weight, fontSize = 24.sp, lineHeight = 26.sp, color = BazarColors.Charcoal),
        number = TextStyle(fontFamily = painted, fontWeight = weight, fontSize = 20.sp, lineHeight = 22.sp, color = BazarColors.Ink),
        body = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 22.sp, color = BazarColors.Ink),
        bodyStrong =
            TextStyle(
                fontFamily = sans,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                color = BazarColors.Ink,
            ),
        label =
            TextStyle(
                fontFamily = sans,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                lineHeight = 16.sp,
                color = BazarColors.InkSoft,
            ),
        caption =
            TextStyle(
                fontFamily = sans,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 15.sp,
                color = BazarColors.InkSoft,
            ),
        sign = TextStyle(fontFamily = painted, fontWeight = weight, fontSize = 46.sp, lineHeight = 46.sp, color = BazarColors.Chalk),
        chalk = TextStyle(fontFamily = painted, fontWeight = weight, fontSize = 20.sp, lineHeight = 23.sp, color = BazarColors.Chalk),
        chalkSmall =
            TextStyle(fontFamily = painted, fontWeight = weight, fontSize = 16.sp, lineHeight = 19.sp, color = BazarColors.Chalk),
        onSlate =
            TextStyle(
                fontFamily = sans,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                lineHeight = 19.sp,
                color = BazarColors.Chalk,
            ),
        stamp =
            TextStyle(
                fontFamily = sans,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
                lineHeight = 14.sp,
                letterSpacing = 1.sp,
                color = BazarColors.FruitInk,
            ),
    )
}

val LocalBazarTypography = staticCompositionLocalOf<BazarTypography> { error("BazarTheme absent") }
