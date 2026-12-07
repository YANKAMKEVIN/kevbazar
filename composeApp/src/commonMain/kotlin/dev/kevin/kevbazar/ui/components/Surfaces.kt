package dev.kevin.kevbazar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import dev.kevin.kevbazar.ui.theme.BazarColors
import dev.kevin.kevbazar.ui.theme.BazarTheme
import dev.kevin.kevbazar.ui.theme.Dimens
import dev.kevin.kevbazar.ui.theme.Spacing

/**
 * Feuille de papier kraft, comme celle qui emballe les fruits : le support des textes hors du marché.
 * Coin replié en haut à droite, ombre portée sur les planches. Ce qui s'y écrit est à l'encre.
 */
@Composable
fun Panel(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(Dimens.crateCorner / 2)
    Column(
        modifier
            .drawBehind {
                drawRoundRect(SHEET_SHADOW, Offset(0f, Dimens.crateDrop.toPx()), size, CornerRadius(Dimens.crateCorner.toPx() / 2))
            }.clip(shape)
            .background(Brush.verticalGradient(listOf(BazarColors.Kraft, BazarColors.KraftDeep)))
            .drawBehind {
                // Le coin replié : un triangle de kraft plus foncé, et l'ombre de la planche dessous.
                val fold = Dimens.tagNotch.toPx() * FOLD
                val corner =
                    Path().apply {
                        moveTo(size.width - fold, 0f)
                        lineTo(size.width, 0f)
                        lineTo(size.width, fold)
                        close()
                    }
                drawPath(corner, BazarColors.Wall)
                val flap =
                    Path().apply {
                        moveTo(size.width - fold, 0f)
                        lineTo(size.width - fold, fold)
                        lineTo(size.width, fold)
                        close()
                    }
                drawPath(flap, BazarColors.KraftEdge)
            }.padding(Spacing.l),
        verticalArrangement = Arrangement.spacedBy(Spacing.s),
        content = content,
    )
}

/**
 * Écran secondaire (réglages, album) : la bâche en haut, avec la cagette de retour et le titre peint sur
 * une étiquette de kraft ; dessous, le contenu centré, de largeur bornée, sur les planches de l'étal.
 */
@Composable
fun MenuScaffold(
    title: String,
    backLabel: String,
    onBack: () -> Unit,
    tag: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    ScreenBackground(Modifier.testTag(tag)) {
        Column(Modifier.fillMaxSize()) {
            Awning(height = Dimens.awningBar) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = Spacing.m).align(Alignment.Center),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.m),
                ) {
                    RoundIconButton(BazarIcons.Back, backLabel, onBack, Modifier.testTag("retour"))
                    Box(Modifier.weight(1f, fill = false).priceTag().padding(horizontal = Spacing.m, vertical = Spacing.xxs)) {
                        Text(
                            title,
                            style = BazarTheme.type.title.copy(color = BazarColors.Charcoal),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.semantics { heading() },
                        )
                    }
                }
            }
            Column(
                Modifier
                    .widthIn(max = Dimens.contentMaxWidth)
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.l)
                    .padding(top = Spacing.s)
                    .align(Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(Spacing.m),
                content = content,
            )
        }
    }
}

/** Rangée d'étoiles : [count] pleines sur [of]. La couleur n'est pas seule à parler : les vides sont creuses. */
@Composable
fun StarRow(
    count: Int,
    modifier: Modifier = Modifier,
    of: Int = MAX_STARS,
    size: Dp = Dimens.star,
    empty: Color = BazarColors.InkFaint,
) {
    Row(modifier.clearAndSetSemantics {}, horizontalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
        repeat(of) { i ->
            Icon(
                BazarIcons.Star,
                contentDescription = null,
                tint = if (i < count) BazarColors.FruitInk else empty,
                modifier = Modifier.size(size),
            )
        }
    }
}

const val MAX_STARS = 3
private val SHEET_SHADOW = Color(0x59000000)
private const val FOLD = 1.6f
