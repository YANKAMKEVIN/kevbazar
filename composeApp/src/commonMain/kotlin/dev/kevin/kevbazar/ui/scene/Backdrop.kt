package dev.kevin.kevbazar.ui.scene

import androidx.compose.ui.graphics.Color
import dev.kevin.kevbazar.domain.model.Bazaar
import dev.kevin.kevbazar.domain.model.Market
import dev.kevin.kevbazar.domain.model.Panorama
import dev.kevin.kevbazar.domain.model.Stall

/** L'ambiance d'un marché : ciel, murs du fond, sol de l'allée, toiles des auvents, nappes des tables. */
private class Mood(
    val skyTop: Color,
    val skyLow: Color,
    val walls: List<Color>,
    val ground: Color,
    val awnings: List<Pair<Color, Color>>,
    val cloth: Color,
)

private val MOODS: Map<Market, Mood> =
    mapOf(
        Market.FRUITS to
            Mood(
                Color(0xFF8FD0E8),
                Color(0xFFDDF1EC),
                listOf(Color(0xFFE9C9A0), Color(0xFFD9A77A), Color(0xFFF0DDB8)),
                Color(0xFFD8B98A),
                listOf(Color(0xFF2E8B57) to Color(0xFFF2E6C8), Color(0xFFE07A2E) to Color(0xFFFFF1D6)),
                Color(0xFF6E9B3A),
            ),
        Market.TISSUS to
            Mood(
                Color(0xFF9CC9F0),
                Color(0xFFEAF2F7),
                listOf(Color(0xFFE6CFE0), Color(0xFFD7B0A0), Color(0xFFF2E2C9)),
                Color(0xFFCFB08C),
                listOf(Color(0xFF7A4B9A) to Color(0xFFF7E3A1), Color(0xFF2F6FA8) to Color(0xFFF2C230)),
                Color(0xFF9A3E5E),
            ),
        Market.EPICES to
            Mood(
                Color(0xFFF2C07A),
                Color(0xFFFBE7C2),
                listOf(Color(0xFFD98B5F), Color(0xFFE8B07A), Color(0xFFC9734A)),
                Color(0xFFC79A6A),
                listOf(Color(0xFFC8341F) to Color(0xFFF7D58A), Color(0xFF8E4423) to Color(0xFFF2B33D)),
                Color(0xFFB5602F),
            ),
        Market.ARTISANS to
            Mood(
                Color(0xFFA8D8D0),
                Color(0xFFEFF5E9),
                listOf(Color(0xFFC9A27A), Color(0xFFB5876A), Color(0xFFDCC49A)),
                Color(0xFFBFA07A),
                listOf(Color(0xFF2A9D8F) to Color(0xFFF2E6C8), Color(0xFF5C3A1E) to Color(0xFFE2BE72)),
                Color(0xFF4F6B70),
            ),
        Market.BROCANTE to
            Mood(
                Color(0xFFB8C7D9),
                Color(0xFFEEF0EA),
                listOf(Color(0xFFBFB6A5), Color(0xFFA9A08F), Color(0xFFD8D0BE)),
                Color(0xFFB9A88E),
                listOf(Color(0xFF3D7A3A) to Color(0xFFEDE4CF), Color(0xFF8C3B2E) to Color(0xFFEBD9B4)),
                Color(0xFF5A5F6E),
            ),
        Market.NUIT to
            Mood(
                Color(0xFF1C2147),
                Color(0xFF3B3F70),
                listOf(Color(0xFF4A3F5C), Color(0xFF3E3550), Color(0xFF574A66)),
                Color(0xFF6B5A55),
                listOf(Color(0xFF2E6B8A) to Color(0xFFE7D7B0), Color(0xFF8A2E4F) to Color(0xFFF2C76A)),
                Color(0xFF34495E),
            ),
    )

private val Wood = Color(0xFF8A5A33)
private val WoodDark = Color(0xFF5C3A1E)
private val Bulb = Color(0xFFFFE08A)
private val Star = Color(0xCCFFFFFF)

/** Couleur dominante de l'étal [stall] : le camouflage y tire les objets. */
fun awningColor(
    p: Panorama,
    stall: Stall,
): Color {
    val mood = checkNotNull(MOODS[p.market])
    return mood.awnings[stall.awning % mood.awnings.size].first
}

/**
 * Le décor du marché entre [fromX] et [toX] (la partie visible) : ciel, murs du fond, allée, puis
 * les étals (poteaux, auvent, barre des crochets, étagère, table et sa nappe). Les objets et les
 * passants se dessinent par-dessus.
 */
fun Pen.drawMarket(
    p: Panorama,
    fromX: Float,
    toX: Float,
) {
    val mood = checkNotNull(MOODS[p.market])
    val left = fromX - 1f
    val w = toX - fromX + 2f
    rect(mood.skyTop, left, 0f, w, SKY_SPLIT)
    rect(mood.skyLow, left, SKY_SPLIT, w, Bazaar.TABLE_BOTTOM - SKY_SPLIT)
    if (p.market.night) {
        var x = (fromX / STAR_STEP).toInt() * STAR_STEP
        while (x < toX) {
            circle(Star, x + (x * STAR_MIX) % STAR_STEP, 3f + (x * STAR_MIX) % 9f, 0.35f)
            x += STAR_STEP
        }
    }
    walls(mood, fromX, toX)
    rect(mood.ground, left, Bazaar.TABLE_BOTTOM, w, Bazaar.HEIGHT - Bazaar.TABLE_BOTTOM)
    var x = (fromX / TILE).toInt() * TILE
    while (x < toX) {
        line(WoodDark.copy(alpha = 0.15f), x, Bazaar.TABLE_BOTTOM + 4f, x - 4f, Bazaar.HEIGHT, 0.3f)
        x += TILE
    }
    p.stalls.filter { it.right >= fromX && it.left <= toX }.forEach { stall(mood, it, p.market.night) }
}

private fun Pen.walls(
    mood: Mood,
    fromX: Float,
    toX: Float,
) {
    var x = (fromX / WALL).toInt() * WALL - WALL
    while (x < toX) {
        val i = ((x / WALL).toInt()).mod(mood.walls.size)
        val top = WALL_TOP + ((x * WALL_MIX) % WALL_VARY)
        rect(mood.walls[i], x, top, WALL + 0.5f, Bazaar.TABLE_BOTTOM - top)
        rect(WoodDark.copy(alpha = 0.25f), x, top, WALL + 0.5f, 1.2f)
        rect(WoodDark.copy(alpha = 0.3f), x + WALL * 0.3f, top + 4f, 5f, 6f, 0.6f)
        x += WALL
    }
}

private fun Pen.stall(
    mood: Mood,
    s: Stall,
    night: Boolean,
) {
    val (main, light) = mood.awnings[s.awning % mood.awnings.size]
    // Fond de l'étal, poteaux, barre des crochets et étagère.
    rect(light.copy(alpha = 0.55f), s.left, Bazaar.AWNING_TOP + 6f, s.width, Bazaar.TABLE_Y - Bazaar.AWNING_TOP - 6f)
    line(WoodDark, s.left + 1f, Bazaar.AWNING_TOP, s.left + 1f, Bazaar.TABLE_BOTTOM, 1.4f)
    line(WoodDark, s.right - 1f, Bazaar.AWNING_TOP, s.right - 1f, Bazaar.TABLE_BOTTOM, 1.4f)
    line(Wood, s.left + 1f, Bazaar.HOOK_Y - 0.6f, s.right - 1f, Bazaar.HOOK_Y - 0.6f, 0.9f)
    rect(Wood, s.left + 1f, Bazaar.SHELF_Y, s.width - 2f, 2.2f)
    rect(WoodDark, s.left + 1f, Bazaar.SHELF_Y + 2.2f, s.width - 2f, 0.6f)
    // Auvent rayé, bord festonné.
    rect(main, s.left - 1.5f, Bazaar.AWNING_TOP, s.width + 3f, AWNING_H)
    var x = s.left - 1.5f
    var odd = false
    while (x < s.right + 1.5f) {
        if (odd || s.awning >= 2) rect(light, x, Bazaar.AWNING_TOP, minOf(STRIPE, s.right + 1.5f - x), AWNING_H)
        circle(if (odd) light else main, x + STRIPE / 2, Bazaar.AWNING_TOP + AWNING_H, STRIPE / 2)
        x += STRIPE
        odd = !odd
    }
    if (s.awning >= 2) {
        // Toile à motif de pagne : des losanges sur fond clair.
        var d = s.left + 1f
        while (d < s.right - 1f) {
            poly(
                main,
                d,
                Bazaar.AWNING_TOP + 3f,
                d + 1.5f,
                Bazaar.AWNING_TOP + 1.2f,
                d + 3f,
                Bazaar.AWNING_TOP + 3f,
                d + 1.5f,
                Bazaar.AWNING_TOP + 4.8f,
            )
            d += STRIPE * 2
        }
    }
    if (night) {
        var b = s.left
        while (b <= s.right) {
            circle(Bulb, b, Bazaar.AWNING_TOP + AWNING_H + 2.4f, 0.8f)
            b += BULB
        }
    }
    // Table et nappe.
    rect(Wood, s.left, Bazaar.TABLE_Y, s.width, 2.4f)
    rect(mood.cloth, s.left + 0.5f, Bazaar.TABLE_Y + 2.4f, s.width - 1f, Bazaar.TABLE_BOTTOM - Bazaar.TABLE_Y - 3.4f)
    var c = s.left + 3f
    while (c < s.right - 2f) {
        circle(light.copy(alpha = 0.6f), c, Bazaar.TABLE_Y + 7.5f, 1f)
        c += CLOTH_DOT
    }
    rect(WoodDark, s.left + 1f, Bazaar.TABLE_BOTTOM - 1f, 1.4f, 3f)
    rect(WoodDark, s.right - 2.4f, Bazaar.TABLE_BOTTOM - 1f, 1.4f, 3f)
}

private const val SKY_SPLIT = 12f
private const val STAR_STEP = 11f
private const val STAR_MIX = 7.3f
private const val TILE = 9f
private const val WALL = 26f
private const val WALL_TOP = 6f
private const val WALL_MIX = 3.7f
private const val WALL_VARY = 7f
private const val AWNING_H = 6f
private const val STRIPE = 4f
private const val BULB = 6f
private const val CLOTH_DOT = 6f
