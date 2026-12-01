package dev.kevin.kevbazar.domain.session

import dev.kevin.kevbazar.domain.model.Bazaar
import dev.kevin.kevbazar.domain.model.Box
import dev.kevin.kevbazar.domain.model.Circle
import dev.kevin.kevbazar.domain.model.Panorama
import kotlin.math.sqrt

/**
 * La zone de l'indice : un cercle qui contient l'objet sans le viser en son centre (il est décalé vers
 * le milieu de la hauteur et d'un côté, selon l'objet), pour montrer où chercher sans désigner.
 */
object Zone {
    fun around(
        p: Panorama,
        box: Box,
    ): Circle {
        val half = sqrt(box.w * box.w + box.h * box.h) / 2
        val r = maxOf(MIN_RADIUS, half + ROOM)
        val shift = r - half - SAFETY
        // Décalage reproductible : vers le centre de la bande, et d'un côté qui dépend de l'objet.
        val dy = (Bazaar.HEIGHT / 2 - box.y).coerceIn(-shift, shift) * SHIFT_Y
        val side = if ((box.x * SIDE_MIX).toInt() % 2 == 0) 1f else -1f
        val dx = side * sqrt((shift * shift - dy * dy).coerceAtLeast(0f)) * SHIFT_X
        // Près d'un bord du marché, le cercle penche vers l'intérieur.
        val inward = if (box.x + dx < r || box.x + dx > p.width - r) -dx else dx
        return Circle(box.x + inward, box.y + dy, r)
    }

    private const val MIN_RADIUS = 20f
    private const val ROOM = 8f
    private const val SAFETY = 0.5f
    private const val SHIFT_Y = 0.6f
    private const val SHIFT_X = 0.8f
    private const val SIDE_MIX = 0.37f
}
