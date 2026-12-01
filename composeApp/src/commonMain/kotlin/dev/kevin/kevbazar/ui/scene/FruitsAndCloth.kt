package dev.kevin.kevbazar.ui.scene

import dev.kevin.kevbazar.ui.scene.Goods.Black
import dev.kevin.kevbazar.ui.scene.Goods.Blue
import dev.kevin.kevbazar.ui.scene.Goods.Brown
import dev.kevin.kevbazar.ui.scene.Goods.BrownDark
import dev.kevin.kevbazar.ui.scene.Goods.Leaf
import dev.kevin.kevbazar.ui.scene.Goods.LeafDark
import dev.kevin.kevbazar.ui.scene.Goods.Metal
import dev.kevin.kevbazar.ui.scene.Goods.MetalDark
import dev.kevin.kevbazar.ui.scene.Goods.Orange
import dev.kevin.kevbazar.ui.scene.Goods.Outline
import dev.kevin.kevbazar.ui.scene.Goods.Pink
import dev.kevin.kevbazar.ui.scene.Goods.Purple
import dev.kevin.kevbazar.ui.scene.Goods.Red
import dev.kevin.kevbazar.ui.scene.Goods.Straw
import dev.kevin.kevbazar.ui.scene.Goods.StrawDark
import dev.kevin.kevbazar.ui.scene.Goods.Teal
import dev.kevin.kevbazar.ui.scene.Goods.White
import dev.kevin.kevbazar.ui.scene.Goods.Yellow

// Les fruits et les tissus, dessinés dans leur boîte (voir [Sketch]).

internal fun Sketch.mangue() {
    o(Outline, 0.5f, 0.55f, 1f, 0.9f)
    o(pick(Orange, Yellow, Red), 0.5f, 0.55f, 0.92f, 0.8f)
    o(Yellow, 0.36f, 0.42f, 0.36f, 0.26f)
    ln(BrownDark, 0.62f, 0.14f, 0.66f, 0.02f, 0.1f)
    p(Leaf, 0.66f, 0.08f, 0.98f, 0f, 0.84f, 0.2f)
}

internal fun Sketch.ananas() {
    p(LeafDark, 0.5f, 0f, 0.3f, 0.42f, 0.7f, 0.42f)
    p(Leaf, 0.2f, 0.06f, 0.42f, 0.42f, 0.56f, 0.4f)
    p(Leaf, 0.8f, 0.06f, 0.58f, 0.42f, 0.44f, 0.4f)
    o(Outline, 0.5f, 0.7f, 0.96f, 0.6f)
    o(pick(Orange, Yellow, Goods.StrawDark), 0.5f, 0.7f, 0.88f, 0.54f)
    for (i in 0..2) {
        ln(BrownDark, 0.18f + i * 0.22f, 0.48f, 0.4f + i * 0.22f, 0.94f, 0.07f)
        ln(BrownDark, 0.82f - i * 0.22f, 0.48f, 0.6f - i * 0.22f, 0.94f, 0.07f)
    }
}

internal fun Sketch.bananes() {
    r(BrownDark, 0.45f, 0f, 0.1f, 0.3f)
    for (i in 0..3) {
        val x = 0.16f + i * 0.22f
        o(Outline, x, 0.62f, 0.26f, 0.76f)
        o(pick(Yellow, Leaf, Yellow), x, 0.62f, 0.2f, 0.7f)
        dot(BrownDark, x, 0.98f, 0.06f)
    }
    r(LeafDark, 0.08f, 0.22f, 0.84f, 0.1f, 0.05f)
}

internal fun Sketch.pasteque() {
    o(Outline, 0.5f, 0.55f, 1f, 0.9f)
    o(pick(Leaf, LeafDark, Leaf), 0.5f, 0.55f, 0.94f, 0.82f)
    for (i in 0..3) cv(LeafDark, 0.12f + i * 0.25f, 0.2f, 0.06f + i * 0.27f, 0.55f, 0.12f + i * 0.25f, 0.92f, 0.1f)
    // Une tranche ouverte : rouge et pépins.
    p(Red, 0.55f, 0.25f, 0.95f, 0.5f, 0.6f, 0.75f)
    dot(Black, 0.7f, 0.45f, 0.04f)
    dot(Black, 0.68f, 0.58f, 0.04f)
}

internal fun Sketch.coco() {
    o(Outline, 0.5f, 0.55f, 1f, 0.9f)
    o(pick(Brown, BrownDark, Brown), 0.5f, 0.55f, 0.9f, 0.8f)
    for (i in 0..4) ln(BrownDark, 0.2f + i * 0.14f, 0.25f, 0.16f + i * 0.15f, 0.85f, 0.05f)
    dot(BrownDark, 0.38f, 0.32f, 0.07f)
    dot(BrownDark, 0.56f, 0.3f, 0.07f)
    dot(BrownDark, 0.47f, 0.44f, 0.07f)
}

internal fun Sketch.pagne() {
    val (a, b) =
        when (shade.mod(3)) {
            0 -> Blue to Orange
            1 -> Purple to Yellow
            else -> Teal to Red
        }
    r(Outline, 0f, 0.05f, 0.86f, 0.9f, 0.3f)
    r(a, 0.03f, 0.12f, 0.8f, 0.76f, 0.25f)
    for (i in 0..3) dot(b, 0.15f + i * 0.2f, 0.5f, 0.13f)
    o(Outline, 0.85f, 0.5f, 0.3f, 0.92f)
    o(a, 0.85f, 0.5f, 0.24f, 0.8f)
    ring(b, 0.85f, 0.5f, 0.18f, 0.08f)
}

internal fun Sketch.bobine() {
    r(Brown, 0f, 0f, 1f, 0.18f, 0.1f)
    r(Brown, 0f, 0.82f, 1f, 0.18f, 0.1f)
    r(pick(Red, Blue, Leaf), 0.12f, 0.18f, 0.76f, 0.64f)
    for (i in 1..4) ln(White.copy(alpha = 0.5f), 0.14f, 0.18f + i * 0.13f, 0.86f, 0.14f + i * 0.13f, 0.06f)
    cv(pick(Red, Blue, Leaf), 0.88f, 0.5f, 1.1f, 0.6f, 1f, 0.95f, 0.06f)
}

internal fun Sketch.ciseaux() {
    ln(MetalDark, 0.05f, 0.15f, 0.95f, 0.75f, 0.2f)
    ln(Metal, 0.05f, 0.85f, 0.95f, 0.3f, 0.2f)
    ring(pick(Red, Blue, Orange), 0.15f, 0.2f, 0.22f, 0.12f)
    ring(pick(Red, Blue, Orange), 0.15f, 0.82f, 0.22f, 0.12f)
    dot(Outline, 0.5f, 0.5f, 0.08f)
}

internal fun Sketch.chapeau() {
    o(StrawDark, 0.5f, 0.78f, 1f, 0.44f)
    o(Straw, 0.5f, 0.75f, 0.94f, 0.36f)
    o(StrawDark, 0.5f, 0.42f, 0.56f, 0.8f)
    o(Straw, 0.5f, 0.4f, 0.5f, 0.72f)
    r(pick(Red, Blue, Leaf), 0.24f, 0.56f, 0.52f, 0.14f)
    for (i in 0..2) ln(StrawDark, 0.32f + i * 0.13f, 0.12f, 0.3f + i * 0.14f, 0.5f, 0.05f)
}

internal fun Sketch.sandales() {
    for (x in listOf(0f, 0.52f)) {
        o(Outline, x + 0.24f, 0.62f, 0.48f, 0.76f)
        o(pick(BrownDark, Black, Brown), x + 0.24f, 0.62f, 0.44f, 0.66f)
        r(pick(Orange, Pink, Teal), x + 0.06f, 0.2f, 0.36f, 0.32f, 0.3f)
    }
}
