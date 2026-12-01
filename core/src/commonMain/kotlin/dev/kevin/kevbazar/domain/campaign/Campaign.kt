package dev.kevin.kevbazar.domain.campaign

import dev.kevin.kevbazar.domain.generator.BazaarGenerator
import dev.kevin.kevbazar.domain.generator.GenParams
import dev.kevin.kevbazar.domain.model.Market
import dev.kevin.kevbazar.domain.model.Panorama

/** Une nouveauté de la campagne, annoncée à l'avance puis débloquée à son marché. */
enum class Feature(
    val level: Int,
) {
    /** Des objets demandés par leur seule silhouette. */
    SILHOUETTE(11),

    /** Des objets à trouver par paires. */
    PAIRS(21),

    /** Des objets demandés par une énigme écrite. */
    RIDDLE(31),

    /** Des objets aux couleurs de l'étal, qui se fondent dans le décor. */
    CAMOUFLAGE(41),
}

/** Ce que les quatre premiers marchés apprennent (une chose à la fois, par l'action). */
enum class Lesson { TAP, SCROLL, ZOOM, HINT }

/**
 * La campagne : 60 panoramas en 6 marchés de 10. Les quatre premiers sont faits main (ils apprennent
 * les gestes), les autres sortent du générateur avec une graine figée, et la difficulté monte de marché
 * en marché, avec une chine corsée à la 5e et à la 10e de chaque marché et un répit juste après.
 * Après le 60e, les marchés continuent sans fin : pas de mur.
 */
object Campaign {
    const val LEVELS = 60
    const val STAGE = 10
    const val STAGES = LEVELS / STAGE

    fun level(number: Int): Panorama {
        require(number >= 1) { "Les marchés commencent à 1" }
        Tutorial.LEVELS.getOrNull(number - 1)?.let { return it }
        return BazaarGenerator.generate(params(number), seed(number))
    }

    fun lesson(number: Int): Lesson? = Lesson.entries.getOrNull(number - 1)

    /** Marché (0..5) du niveau ; au-delà de la campagne, le dernier. */
    fun stage(number: Int): Int = ((number - 1) / STAGE).coerceIn(0, STAGES - 1)

    /** Chines corsées : la 5e et la 10e de chaque marché (sauf au tout début). */
    fun isHard(number: Int): Boolean = number > STAGE / 2 && number % (STAGE / 2) == 0

    /** Nouveauté qui apparaît exactement à ce niveau. */
    fun unlockedAt(number: Int): Feature? = Feature.entries.firstOrNull { it.level == number }

    /** Niveaux qu'il reste à gagner avant le prochain coffre, une fois [won] gagnés (1..10). */
    fun toNextChest(won: Int): Int = STAGE - won % STAGE

    /** Coffres ouverts après [won] niveaux gagnés. */
    fun chests(won: Int): Int = (won / STAGE).coerceAtMost(STAGES)

    fun seed(number: Int): Long = number * SEED_STEP + if (number > LEVELS) ENDLESS_SEED else 0L

    /** Réglages du générateur : le marché s'élargit et se remplit, la liste s'allonge, les nouveautés s'ajoutent. */
    fun params(number: Int): GenParams {
        val endless = number > LEVELS
        val stage = stage(number)
        val step = if (endless) STAGE - 1 else (number - 1) % STAGE
        val hard = isHard(number) || endless
        val relief = isHard(number - 1) && !endless
        val wants = (BASE_WANTS + stage + step / WANT_EVERY + (if (hard) 1 else 0) - (if (relief) 1 else 0)).coerceIn(BASE_WANTS, MAX_WANTS)
        return GenParams(
            market = if (endless) Market.entries[number % Market.entries.size] else Market.entries[stage],
            width = BASE_WIDTH + stage * STAGE_WIDTH + step * STEP_WIDTH + (if (hard) HARD_WIDTH else 0f),
            wants = wants,
            silhouettes = growing(number, Feature.SILHOUETTE, MAX_SILHOUETTES),
            pairs = growing(number, Feature.PAIRS, MAX_PAIRS),
            riddles = growing(number, Feature.RIDDLE, MAX_RIDDLES),
            masked = (stage + step / MASK_EVERY + (if (hard) 1 else 0)).coerceAtMost(wants - 1),
            decoys = BASE_DECOYS + stage / 2 + (if (hard) 1 else 0),
            crowd = BASE_CROWD + stage * CROWD_STEP,
            patience = if (hard) HARD_PATIENCE else PATIENCE,
            camouflage = number >= Feature.CAMOUFLAGE.level && (hard || number % 2 == 1),
        )
    }

    /** Une nouveauté : une ligne à son apparition, puis une de plus tous les 15 niveaux, sans dépasser [max]. */
    private fun growing(
        number: Int,
        feature: Feature,
        max: Int,
    ): Int = if (number < feature.level) 0 else (1 + (number - feature.level) / GROW_EVERY).coerceAtMost(max)

    private const val SEED_STEP = 1_000L
    private const val ENDLESS_SEED = 7_000_000L
    private const val BASE_WANTS = 3
    private const val MAX_WANTS = 8
    private const val WANT_EVERY = 4
    private const val MASK_EVERY = 3
    private const val BASE_WIDTH = 150f
    private const val STAGE_WIDTH = 34f
    private const val STEP_WIDTH = 5f
    private const val HARD_WIDTH = 24f
    private const val BASE_DECOYS = 3
    private const val BASE_CROWD = 0.5f
    private const val CROWD_STEP = 0.12f
    private const val PATIENCE = 7
    private const val HARD_PATIENCE = 5
    private const val MAX_SILHOUETTES = 3
    private const val MAX_PAIRS = 2
    private const val MAX_RIDDLES = 2
    private const val GROW_EVERY = 15
}
