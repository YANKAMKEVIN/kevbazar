package dev.kevin.kevbazar.ui.scene

import dev.kevin.kevbazar.ui.scene.Goods.Black
import dev.kevin.kevbazar.ui.scene.Goods.Blue
import dev.kevin.kevbazar.ui.scene.Goods.Brass
import dev.kevin.kevbazar.ui.scene.Goods.Brown
import dev.kevin.kevbazar.ui.scene.Goods.BrownDark
import dev.kevin.kevbazar.ui.scene.Goods.Clay
import dev.kevin.kevbazar.ui.scene.Goods.ClayDark
import dev.kevin.kevbazar.ui.scene.Goods.Leaf
import dev.kevin.kevbazar.ui.scene.Goods.Metal
import dev.kevin.kevbazar.ui.scene.Goods.MetalDark
import dev.kevin.kevbazar.ui.scene.Goods.Orange
import dev.kevin.kevbazar.ui.scene.Goods.Outline
import dev.kevin.kevbazar.ui.scene.Goods.Red
import dev.kevin.kevbazar.ui.scene.Goods.Straw
import dev.kevin.kevbazar.ui.scene.Goods.StrawDark
import dev.kevin.kevbazar.ui.scene.Goods.Teal
import dev.kevin.kevbazar.ui.scene.Goods.White
import dev.kevin.kevbazar.ui.scene.Goods.Yellow

// La cuisine et l'artisanat, dessinés dans leur boîte (voir [Sketch]).

internal fun Sketch.calebasse() {
    o(Outline, 0.5f, 0.6f, 1f, 0.8f)
    r(Outline, 0f, 0.15f, 1f, 0.45f)
    o(pick(Straw, Orange, StrawDark), 0.5f, 0.6f, 0.94f, 0.72f)
    o(BrownDark, 0.5f, 0.22f, 0.94f, 0.2f)
    o(Yellow, 0.5f, 0.2f, 0.84f, 0.12f)
    cv(Brown, 0.12f, 0.55f, 0.5f, 0.78f, 0.88f, 0.55f, 0.06f)
}

internal fun Sketch.louche() {
    ln(pick(Brown, MetalDark, Brown), 0.5f, 0f, 0.5f, 0.66f, 0.28f)
    o(Outline, 0.5f, 0.82f, 1f, 0.36f)
    o(pick(Brown, Metal, StrawDark), 0.5f, 0.8f, 0.9f, 0.3f)
    o(BrownDark, 0.5f, 0.74f, 0.6f, 0.12f)
}

internal fun Sketch.theiere() {
    cv(Outline, 0.82f, 0.55f, 1.05f, 0.35f, 1f, 0.12f, 0.12f)
    ring(MetalDark, 0.18f, 0.55f, 0.22f, 0.1f)
    o(Outline, 0.5f, 0.62f, 0.7f, 0.7f)
    o(pick(Metal, Blue, Red), 0.5f, 0.62f, 0.64f, 0.64f)
    p(pick(Metal, Blue, Red), 0.5f, 0.05f, 0.32f, 0.32f, 0.68f, 0.32f)
    dot(Outline, 0.5f, 0.06f, 0.06f)
    o(White.copy(alpha = 0.5f), 0.38f, 0.5f, 0.14f, 0.24f)
}

internal fun Sketch.mortier() {
    ln(pick(Brown, BrownDark, Brown), 0.72f, 0f, 0.55f, 0.6f, 0.2f)
    p(Outline, 0.08f, 0.42f, 0.92f, 0.42f, 0.72f, 0.88f, 0.28f, 0.88f)
    p(pick(Brown, Clay, BrownDark), 0.12f, 0.45f, 0.88f, 0.45f, 0.7f, 0.85f, 0.3f, 0.85f)
    r(BrownDark, 0.25f, 0.85f, 0.5f, 0.15f, 0.1f)
    o(BrownDark, 0.5f, 0.45f, 0.76f, 0.08f)
}

internal fun Sketch.poisson() {
    p(Outline, 0.78f, 0.5f, 1f, 0.05f, 1f, 0.95f)
    o(Outline, 0.42f, 0.5f, 0.84f, 1f)
    o(pick(Brass, Orange, StrawDark), 0.42f, 0.5f, 0.78f, 0.84f)
    p(pick(Brass, Orange, StrawDark), 0.8f, 0.5f, 0.96f, 0.15f, 0.96f, 0.85f)
    dot(Black, 0.16f, 0.42f, 0.1f)
    for (i in 0..2) cv(BrownDark, 0.36f + i * 0.12f, 0.2f, 0.42f + i * 0.12f, 0.5f, 0.36f + i * 0.12f, 0.8f, 0.05f)
}

internal fun Sketch.canari() {
    o(Outline, 0.5f, 0.6f, 1f, 0.8f)
    o(pick(Clay, ClayDark, Clay), 0.5f, 0.6f, 0.94f, 0.74f)
    r(Outline, 0.28f, 0.05f, 0.44f, 0.2f, 0.2f)
    r(pick(Clay, ClayDark, Clay), 0.31f, 0.08f, 0.38f, 0.16f, 0.2f)
    for (i in 0..4) dot(ClayDark, 0.22f + i * 0.14f, 0.5f, 0.05f)
    cv(ClayDark, 0.15f, 0.62f, 0.5f, 0.72f, 0.85f, 0.62f, 0.05f)
}

internal fun Sketch.djembe() {
    p(Outline, 0.02f, 0.06f, 0.98f, 0.06f, 0.66f, 0.5f, 0.82f, 1f, 0.18f, 1f, 0.34f, 0.5f)
    p(pick(Brown, BrownDark, Clay), 0.06f, 0.08f, 0.94f, 0.08f, 0.62f, 0.5f, 0.78f, 0.97f, 0.22f, 0.97f, 0.38f, 0.5f)
    o(Straw, 0.5f, 0.08f, 0.96f, 0.12f)
    for (i in 0..3) ln(White, 0.12f + i * 0.25f, 0.12f, 0.38f + i * 0.08f, 0.5f, 0.05f)
    r(pick(Red, Yellow, Teal), 0.28f, 0.6f, 0.44f, 0.08f)
}

internal fun Sketch.panier() {
    arc(StrawDark, 0.5f, 0.42f, 0.4f, 180f, 180f, 0.12f)
    p(Outline, 0f, 0.35f, 1f, 0.35f, 0.88f, 1f, 0.12f, 1f)
    p(pick(Straw, StrawDark, Straw), 0.04f, 0.38f, 0.96f, 0.38f, 0.85f, 0.96f, 0.15f, 0.96f)
    for (i in 0..2) ln(StrawDark, 0.08f + i * 0.02f, 0.52f + i * 0.15f, 0.92f - i * 0.02f, 0.52f + i * 0.15f, 0.06f)
    r(pick(Red, Leaf, Blue), 0.04f, 0.38f, 0.92f, 0.1f)
}

internal fun Sketch.collier() {
    cv(Outline, 0.12f, 0f, 0.5f, 1.25f, 0.88f, 0f, 0.05f)
    for (i in 0..8) {
        val t = i / 8f
        val x = 0.14f + 0.72f * t
        val yy = 0.05f + 0.82f * (1 - (2 * t - 1) * (2 * t - 1))
        dot(if (i % 2 == 0) pick(Red, Blue, Yellow) else pick(Yellow, White, Teal), x, yy, 0.13f)
    }
}

internal fun Sketch.eventail() {
    ln(BrownDark, 0.5f, 0.7f, 0.5f, 1f, 0.16f)
    p(Outline, 0.5f, 0.8f, 0f, 0.15f, 0.25f, 0f, 0.75f, 0f, 1f, 0.15f)
    p(pick(Straw, Red, Teal), 0.5f, 0.76f, 0.05f, 0.18f, 0.27f, 0.05f, 0.73f, 0.05f, 0.95f, 0.18f)
    for (i in 0..4) ln(StrawDark, 0.5f, 0.76f, 0.1f + i * 0.2f, 0.1f, 0.04f)
}

/** Teinte métallique de secours, pour un objet dont la variante n'a pas de couleur propre. */
internal val Sketch.steel get() = pick(Metal, MetalDark, Metal)
