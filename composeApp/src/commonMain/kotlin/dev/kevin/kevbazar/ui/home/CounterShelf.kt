package dev.kevin.kevbazar.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import dev.kevin.kevbazar.ui.components.Mascot
import dev.kevin.kevbazar.ui.components.Mood
import dev.kevin.kevbazar.ui.theme.BazarColors

/**
 * Le rebord de l'étal : une planche de bois blond où sont posés deux tas de fruits, et Babou au milieu,
 * assis sur le comptoir comme un marchand qui attend le client. Purement décoratif.
 */
@Composable
fun CounterShelf(modifier: Modifier = Modifier) {
    Box(modifier.clearAndSetSemantics {}, contentAlignment = Alignment.BottomCenter) {
        Canvas(Modifier.fillMaxSize()) { drawShelf() }
        Mascot(
            Mood.HAPPY,
            Modifier
                .fillMaxHeight()
                .aspectRatio(1f)
                .padding(bottom = BABOU_LIFT),
        )
    }
}

private fun DrawScope.drawShelf() {
    val board = size.height * BOARD
    val top = size.height - board
    // Deux tas de fruits aux bouts du rebord : oranges et mangues, une feuille ici et là.
    listOf(size.width * PILE_LEFT, size.width * (1 - PILE_LEFT)).forEachIndexed { side, cx ->
        val r = size.height * FRUIT_R
        PILE.forEachIndexed { i, (dx, dy) ->
            val color = if ((i + side) % 3 == 0) MANGO else BazarColors.Fruit
            val c = Offset(cx + dx * r * 2, top - r - dy * r * 2)
            drawCircle(FRUIT_SHADOW, r, c + Offset(r * SHADOW_SHIFT, r * SHADOW_SHIFT))
            drawCircle(color, r, c)
            drawCircle(SHINE, r * SHINE_R, c - Offset(r * SHINE_AT, r * SHINE_AT))
        }
        drawOval(LEAF, Offset(cx - r * LEAF_X, top - r * LEAF_Y), Size(r * LEAF_W, r * LEAF_H))
    }
    // La planche du rebord, sa tranche dans l'ombre, et son ombre sur le fond.
    drawRect(BOARD_SHADOW, Offset(0f, size.height - board * SHADOW_AT), Size(size.width, board))
    drawRect(BazarColors.Pine, Offset(0f, top), Size(size.width, board * EDGE_AT))
    drawRect(BazarColors.PineShade, Offset(0f, top + board * EDGE_AT), Size(size.width, board * (1 - EDGE_AT)))
    drawLine(GRAIN, Offset(0f, top + board * GRAIN_AT), Offset(size.width, top + board * GRAIN_AT), 1f)
}

private val MANGO = Color(0xFFF2B33D)
private val LEAF = Color(0xFF3F8A4A)
private val SHINE = Color(0x55FFFFFF)
private val FRUIT_SHADOW = Color(0x40000000)
private val BOARD_SHADOW = Color(0x55000000)
private val GRAIN = Color(0x339A6A33)
private val BABOU_LIFT = 10.dp
private const val BOARD = 0.14f
private const val EDGE_AT = 0.6f
private const val SHADOW_AT = 0.5f
private const val GRAIN_AT = 0.3f
private const val PILE_LEFT = 0.14f
private const val FRUIT_R = 0.13f
private const val SHADOW_SHIFT = 0.15f
private const val SHINE_R = 0.3f
private const val SHINE_AT = 0.35f
private const val LEAF_X = 0.2f
private const val LEAF_Y = 3.4f
private const val LEAF_W = 1.1f
private const val LEAF_H = 0.55f

/** Le tas : position de chaque fruit, en diamètres, depuis le pied du tas. */
private val PILE = listOf(-1f to 0f, 0f to 0f, 1f to 0f, -0.5f to 0.85f, 0.5f to 0.85f, 0f to 1.7f)
