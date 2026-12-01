package dev.kevin.kevbazar.domain.generator

import dev.kevin.kevbazar.domain.check.Visibility
import dev.kevin.kevbazar.domain.model.Clue
import dev.kevin.kevbazar.domain.model.Panorama

/**
 * Mesure de difficulté d'un panorama : plus il y a d'objets à trouver, de place à fouiller, de leurres,
 * d'objets à moitié cachés, et plus la liste est avare (ombre, énigme), plus la chine est dure.
 */
object Difficulty {
    fun score(p: Panorama): Int {
        val targets = p.targets.size
        val clues =
            p.wants.sumOf {
                when (it.clue) {
                    Clue.PICTURE -> 0
                    Clue.SILHOUETTE -> SILHOUETTE
                    Clue.RIDDLE -> RIDDLE
                }
            }
        val hidden = p.targets.count { Visibility.of(p.objects[it].box, p.veils) < MASKED }
        val decoys = p.objects.size - targets
        return targets * TARGET + (p.width / SPAN).toInt() + clues + hidden * HIDDEN + decoys / DECOYS +
            (if (p.camouflage) CAMOUFLAGE else 0)
    }

    private const val TARGET = 3
    private const val SPAN = 30f
    private const val SILHOUETTE = 2
    private const val RIDDLE = 3
    private const val MASKED = 0.9f
    private const val HIDDEN = 2
    private const val DECOYS = 4
    private const val CAMOUFLAGE = 3
}
