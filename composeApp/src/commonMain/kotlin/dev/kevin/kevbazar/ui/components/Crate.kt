package dev.kevin.kevbazar.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import dev.kevin.kevbazar.ui.theme.BazarColors
import dev.kevin.kevbazar.ui.theme.Dimens

/**
 * Une cagette de bois blond vue de face : trois planches clouées sur deux montants d'angle plus foncés,
 * des jours sombres entre les planches, la poignée découpée dans la planche du haut, l'ombre portée
 * sur le bois de l'étal. [handle] faux : la poignée n'est pas découpée (petites cagettes).
 */
fun DrawScope.drawCrate(handle: Boolean = true) {
    val drop = Dimens.crateDrop.toPx()
    val corner = CornerRadius(Dimens.crateCorner.toPx())
    val post = minOf(Dimens.cratePost.toPx(), size.width / POST_MAX_SHARE)
    val gap = Dimens.plankGap.toPx() * GAP_SCALE
    val face = Size(size.width, size.height)
    drawRoundRect(CRATE_SHADOW, Offset(0f, drop), face, corner)
    // Le fond, visible par les jours entre les planches.
    drawRoundRect(BazarColors.PineHole, Offset.Zero, face, corner)
    // Trois planches : la première porte la poignée et fait la bande du haut.
    val band = if (handle) Dimens.crateHandleBand.toPx() else size.height / SLATS
    val rest = (size.height - band) / (SLATS - 1)
    val tops = listOf(0f, band, band + rest)
    val heights = listOf(band, rest, rest)
    tops.zip(heights).forEach { (y, h) ->
        drawRect(BazarColors.Pine, Offset(0f, y + gap / 2), Size(size.width, h - gap))
        // Le bas de chaque planche dans l'ombre, et un fil de veinage.
        drawRect(BazarColors.PineShade, Offset(0f, y + h - gap / 2 - h * EDGE), Size(size.width, h * EDGE))
        drawLine(GRAIN, Offset(post, y + h * GRAIN_AT), Offset(size.width - post, y + h * GRAIN_AT), 1f)
    }
    // Les deux montants d'angle, cloués à chaque planche.
    listOf(0f, size.width - post).forEach { x ->
        drawRect(BazarColors.PinePost, Offset(x, 0f), Size(post, size.height))
        drawLine(POST_EDGE, Offset(if (x == 0f) post else x, 0f), Offset(if (x == 0f) post else x, size.height), 1.5f)
        tops.zip(heights).forEach { (y, h) -> drawCircle(NAIL, Dimens.nail.toPx(), Offset(x + post / 2, y + h / 2)) }
    }
    if (handle) {
        val w = Dimens.crateHandleWidth.toPx()
        val hh = Dimens.crateHandleHeight.toPx()
        drawRoundRect(
            BazarColors.PineHole,
            Offset((size.width - w) / 2, (band - hh) / 2),
            Size(w, hh),
            CornerRadius(hh / 2),
        )
    }
}

private val CRATE_SHADOW = Color(0x66000000)
private val GRAIN = Color(0x269A6A33)
private val POST_EDGE = Color(0x33000000)
private val NAIL = Color(0xFF6E5036)
private const val SLATS = 3
private const val POST_MAX_SHARE = 4f
private const val GAP_SCALE = 1.5f
private const val EDGE = 0.12f
private const val GRAIN_AT = 0.45f
