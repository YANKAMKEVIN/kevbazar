package dev.kevin.kevbazar.domain.campaign

import dev.kevin.kevbazar.domain.generator.BazaarGenerator
import dev.kevin.kevbazar.domain.generator.GenParams
import dev.kevin.kevbazar.domain.model.Market
import dev.kevin.kevbazar.domain.model.Panorama

/** Le marché du jour : un par jour, le même pour tout le monde (la graine est le jour). */
object Daily {
    /** Réglages du jour : un marché qui tourne, une liste bien garnie, toutes les nouveautés. */
    fun params(day: Long): GenParams =
        GenParams(
            market = Market.entries[(day % Market.entries.size).toInt()],
            width = 250f,
            wants = 6,
            silhouettes = 1,
            riddles = 1,
            pairs = 1,
            masked = 3,
            decoys = 4,
            crowd = 0.9f,
            patience = 6,
            camouflage = day % 2 == 0L,
        )

    fun level(day: Long): Panorama = BazaarGenerator.generate(params(day), DAY_SEED + day)

    /** Série après une victoire le jour [day], sachant la dernière victoire [lastDay] et la série [streak]. */
    fun nextStreak(
        day: Long,
        lastDay: Long,
        streak: Int,
    ): Int =
        when (day) {
            lastDay -> streak
            lastDay + 1 -> streak + 1
            else -> 1
        }

    /** Série encore vivante le jour [day] (elle tombe si un jour entier a été sauté). */
    fun liveStreak(
        day: Long,
        lastDay: Long,
        streak: Int,
    ): Int = if (day - lastDay <= 1) streak else 0

    private const val DAY_SEED = 500_000L
}
