package dev.kevin.kevbazar.ui.scene

import androidx.compose.ui.graphics.Color
import dev.kevin.kevbazar.domain.model.Veil
import dev.kevin.kevbazar.domain.model.VeilType

private val SKINS = listOf(Color(0xFF6B4226), Color(0xFF8D5A3B), Color(0xFF4E3020), Color(0xFFA06A45))
private val OUTFITS =
    listOf(
        Color(0xFF2F6FA8) to Color(0xFFF2C230),
        Color(0xFFC8341F) to Color(0xFFFFF1D6),
        Color(0xFF2A9D8F) to Color(0xFFEE8A2A),
        Color(0xFF7A4B9A) to Color(0xFFF2E6C8),
        Color(0xFF3E8A3A) to Color(0xFFF7D58A),
        Color(0xFFE07A2E) to Color(0xFF2F3A6B),
    )
private val Jute = Color(0xFFC9A66B)
private val JuteDark = Color(0xFF9C7A45)
private val Slat = Color(0xFFB7854E)
private val SlatDark = Color(0xFF7A522B)
private val Ink = Color(0xFF3A2312)

/** Ce qui passe ou pend devant les objets : passant (vu de dos), sac de jute, pagne suspendu, cagette. */
fun Pen.drawVeil(v: Veil) {
    when (v.type) {
        VeilType.PERSON -> person(v)
        VeilType.SACK -> sack(v)
        VeilType.CLOTH -> cloth(v)
        VeilType.CRATE -> crate(v)
    }
}

private fun Pen.person(v: Veil) {
    val b = v.box
    val skin = SKINS[v.look % SKINS.size]
    val (main, accent) = OUTFITS[v.look % OUTFITS.size]
    val head = b.w * 0.36f
    val cx = b.x
    val neck = b.top + head * 1.6f
    // Jambes, boubou en trapèze, bras, tête et foulard ou bonnet.
    rect(skin, cx - b.w * 0.22f, b.bottom - b.h * 0.18f, b.w * 0.14f, b.h * 0.18f)
    rect(skin, cx + b.w * 0.08f, b.bottom - b.h * 0.18f, b.w * 0.14f, b.h * 0.18f)
    poly(
        main,
        cx - b.w * 0.32f,
        neck,
        cx + b.w * 0.32f,
        neck,
        cx + b.w * 0.5f,
        b.bottom - b.h * 0.15f,
        cx - b.w * 0.5f,
        b.bottom - b.h * 0.15f,
    )
    for (i in 0..2) {
        line(
            accent,
            cx - b.w * 0.38f + i * 0.02f,
            neck + b.h * (0.2f + i * 0.18f),
            cx + b.w * 0.38f,
            neck + b.h * (0.2f + i * 0.18f),
            0.8f,
        )
    }
    line(main, cx - b.w * 0.34f, neck + 1f, cx - b.w * 0.46f, neck + b.h * 0.32f, b.w * 0.16f)
    line(main, cx + b.w * 0.34f, neck + 1f, cx + b.w * 0.46f, neck + b.h * 0.32f, b.w * 0.16f)
    circle(skin, cx - b.w * 0.46f, neck + b.h * 0.34f, b.w * 0.08f)
    circle(skin, cx + b.w * 0.46f, neck + b.h * 0.34f, b.w * 0.08f)
    circle(skin, cx, b.top + head * 0.9f, head * 0.62f)
    if (v.look % 2 == 0) {
        // Foulard noué.
        oval(accent, cx, b.top + head * 0.5f, head * 1.4f, head * 0.9f)
        circle(accent, cx + head * 0.6f, b.top + head * 0.2f, head * 0.3f)
    } else {
        // Bonnet rond.
        oval(Ink, cx, b.top + head * 0.55f, head * 1.15f, head * 0.6f)
    }
    if (v.look % 3 == 0) {
        // Une bassine portée sur la tête.
        oval(Color(0xFFA9B2B8), cx, b.top - 0.6f, b.w * 0.9f, 2.4f)
        oval(Color(0xFFF2C230), cx, b.top - 1.6f, b.w * 0.6f, 1.8f)
    }
}

private fun Pen.sack(v: Veil) {
    val b = v.box
    oval(JuteDark, b.x, b.y + b.h * 0.1f, b.w, b.h * 0.85f)
    oval(Jute, b.x, b.y + b.h * 0.08f, b.w * 0.92f, b.h * 0.78f)
    poly(
        Jute,
        b.x - b.w * 0.25f,
        b.top + b.h * 0.25f,
        b.x + b.w * 0.25f,
        b.top + b.h * 0.25f,
        b.x + b.w * 0.15f,
        b.top,
        b.x - b.w * 0.15f,
        b.top,
    )
    line(Ink, b.x - b.w * 0.22f, b.top + b.h * 0.24f, b.x + b.w * 0.22f, b.top + b.h * 0.24f, 0.6f)
    line(JuteDark, b.x - b.w * 0.25f, b.y + b.h * 0.1f, b.x + b.w * 0.25f, b.y + b.h * 0.1f, 0.4f)
}

private fun Pen.cloth(v: Veil) {
    val b = v.box
    val (main, accent) = OUTFITS[(v.look + 2) % OUTFITS.size]
    rect(main, b.left, b.top, b.w, b.h)
    var y = b.top + 2f
    while (y < b.bottom - 1f) {
        poly(accent, b.x, y - 1.4f, b.x + b.w * 0.3f, y, b.x, y + 1.4f, b.x - b.w * 0.3f, y)
        y += CLOTH_STEP
    }
    line(accent, b.left + 0.6f, b.top, b.left + 0.6f, b.bottom, 0.5f)
    line(accent, b.right - 0.6f, b.top, b.right - 0.6f, b.bottom, 0.5f)
    var x = b.left + 0.5f
    while (x < b.right) {
        line(main, x, b.bottom, x, b.bottom + 1.2f, 0.3f)
        x += 1f
    }
}

private fun Pen.crate(v: Veil) {
    val b = v.box
    rect(SlatDark, b.left, b.top, b.w, b.h, 0.4f)
    for (i in 0..2) rect(Slat, b.left + 0.5f, b.top + 0.5f + i * (b.h - 1f) / 3f, b.w - 1f, (b.h - 1f) / 3f - 0.6f, 0.2f)
    line(SlatDark, b.left + 1f, b.top + 0.5f, b.left + 1f, b.bottom - 0.5f, 0.6f)
    line(SlatDark, b.right - 1f, b.top + 0.5f, b.right - 1f, b.bottom - 0.5f, 0.6f)
}

private const val CLOTH_STEP = 4.5f
