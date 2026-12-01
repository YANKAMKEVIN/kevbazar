package dev.kevin.kevbazar.ui.scene

import dev.kevin.kevbazar.ui.scene.Goods.Black
import dev.kevin.kevbazar.ui.scene.Goods.Blue
import dev.kevin.kevbazar.ui.scene.Goods.Brass
import dev.kevin.kevbazar.ui.scene.Goods.BrownDark
import dev.kevin.kevbazar.ui.scene.Goods.Glass
import dev.kevin.kevbazar.ui.scene.Goods.Leaf
import dev.kevin.kevbazar.ui.scene.Goods.MetalDark
import dev.kevin.kevbazar.ui.scene.Goods.Orange
import dev.kevin.kevbazar.ui.scene.Goods.Outline
import dev.kevin.kevbazar.ui.scene.Goods.Red
import dev.kevin.kevbazar.ui.scene.Goods.Teal
import dev.kevin.kevbazar.ui.scene.Goods.White
import dev.kevin.kevbazar.ui.scene.Goods.Yellow

// La brocante et les jeux, dessinés dans leur boîte (voir [Sketch]).

internal fun Sketch.radio() {
    ln(MetalDark, 0.75f, 0.2f, 0.95f, 0f, 0.07f)
    r(Outline, 0f, 0.2f, 1f, 0.8f, 0.15f)
    r(pick(Red, Teal, Orange), 0.04f, 0.25f, 0.92f, 0.7f, 0.12f)
    ring(Outline, 0.3f, 0.6f, 0.3f, 0.06f)
    dot(MetalDark, 0.3f, 0.6f, 0.24f)
    r(White, 0.58f, 0.38f, 0.32f, 0.16f, 0.05f)
    dot(Outline, 0.66f, 0.74f, 0.07f)
    dot(Outline, 0.82f, 0.74f, 0.07f)
}

internal fun Sketch.lanterne() {
    arc(Outline, 0.5f, 0.12f, 0.3f, 180f, 180f, 0.08f)
    r(steel, 0.15f, 0.12f, 0.7f, 0.12f, 0.05f)
    o(Outline, 0.5f, 0.52f, 0.8f, 0.5f)
    o(Glass, 0.5f, 0.52f, 0.7f, 0.42f)
    o(Yellow, 0.5f, 0.56f, 0.2f, 0.24f)
    o(Orange, 0.5f, 0.6f, 0.1f, 0.12f)
    r(pick(Red, Blue, Leaf), 0.1f, 0.78f, 0.8f, 0.22f, 0.1f)
}

internal fun Sketch.reveil() {
    dot(Outline, 0.18f, 0.12f, 0.22f)
    dot(Outline, 0.82f, 0.12f, 0.22f)
    dot(Outline, 0.5f, 0.55f, 0.48f)
    dot(pick(Red, Blue, Yellow), 0.5f, 0.55f, 0.43f)
    dot(White, 0.5f, 0.55f, 0.33f)
    ln(Outline, 0.5f, 0.55f, 0.5f, 0.32f, 0.07f)
    ln(Outline, 0.5f, 0.55f, 0.67f, 0.6f, 0.07f)
    ln(Outline, 0.25f, 0.92f, 0.18f, 1f, 0.08f)
    ln(Outline, 0.75f, 0.92f, 0.82f, 1f, 0.08f)
}

internal fun Sketch.lunettes() {
    ln(Outline, 0.42f, 0.4f, 0.58f, 0.4f, 0.14f)
    for (x in listOf(0.24f, 0.76f)) {
        o(pick(Black, BrownDark, Red), x, 0.55f, 0.44f, 0.86f)
        o(Glass, x, 0.55f, 0.32f, 0.6f)
    }
    ln(Outline, 0.03f, 0.4f, 0f, 0.1f, 0.1f)
    ln(Outline, 0.97f, 0.4f, 1f, 0.1f, 0.1f)
}

internal fun Sketch.cle() {
    ring(Outline, 0.2f, 0.5f, 0.42f, 0.24f)
    ring(pick(Brass, Goods.Metal, Brass), 0.2f, 0.5f, 0.42f, 0.16f)
    ln(pick(Brass, Goods.Metal, Brass), 0.36f, 0.5f, 0.98f, 0.5f, 0.24f)
    r(pick(Brass, Goods.Metal, Brass), 0.72f, 0.5f, 0.08f, 0.44f)
    r(pick(Brass, Goods.Metal, Brass), 0.86f, 0.5f, 0.08f, 0.36f)
}

internal fun Sketch.cadenas() {
    arc(Outline, 0.5f, 0.38f, 0.32f, 180f, 180f, 0.16f)
    arc(steel, 0.5f, 0.38f, 0.32f, 180f, 180f, 0.09f)
    r(Outline, 0f, 0.36f, 1f, 0.64f, 0.12f)
    r(pick(Brass, MetalDark, Brass), 0.06f, 0.4f, 0.88f, 0.56f, 0.1f)
    dot(Outline, 0.5f, 0.62f, 0.1f)
    ln(Outline, 0.5f, 0.64f, 0.5f, 0.8f, 0.08f)
}

internal fun Sketch.telephone() {
    r(Outline, 0f, 0f, 1f, 1f, 0.2f)
    r(pick(Black, Blue, Red), 0.06f, 0.03f, 0.88f, 0.94f, 0.16f)
    r(Teal, 0.16f, 0.1f, 0.68f, 0.3f, 0.05f)
    for (row in 0..2) {
        for (col in 0..2) dot(White, 0.25f + col * 0.25f, 0.52f + row * 0.13f, 0.08f)
    }
}

internal fun Sketch.ballon() {
    dot(Outline, 0.5f, 0.5f, 0.5f)
    dot(White, 0.5f, 0.5f, 0.45f)
    p(pick(Black, Red, Blue), 0.5f, 0.32f, 0.66f, 0.44f, 0.6f, 0.63f, 0.4f, 0.63f, 0.34f, 0.44f)
    p(pick(Black, Red, Blue), 0.12f, 0.36f, 0.2f, 0.28f, 0.24f, 0.46f)
    p(pick(Black, Red, Blue), 0.88f, 0.36f, 0.8f, 0.28f, 0.76f, 0.46f)
    p(pick(Black, Red, Blue), 0.36f, 0.9f, 0.5f, 0.84f, 0.64f, 0.9f, 0.5f, 0.96f)
}
