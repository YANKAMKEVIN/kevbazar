package dev.kevin.kevbazar.domain

import dev.kevin.kevbazar.domain.campaign.Campaign
import dev.kevin.kevbazar.domain.campaign.Daily
import dev.kevin.kevbazar.domain.campaign.Feature
import dev.kevin.kevbazar.domain.campaign.Lesson
import dev.kevin.kevbazar.domain.model.Bazaar
import dev.kevin.kevbazar.domain.model.Clue
import dev.kevin.kevbazar.domain.model.Market
import dev.kevin.kevbazar.domain.model.MoveResult
import dev.kevin.kevbazar.domain.rules.Rules
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CampaignTest {
    @Test
    fun `soixante marches en six marches de dix - puis sans fin`() {
        assertEquals(60, Campaign.LEVELS)
        assertEquals(6, Campaign.STAGES)
        assertEquals(0, Campaign.stage(1))
        assertEquals(5, Campaign.stage(60))
        assertEquals(5, Campaign.stage(200))
        (1..Campaign.LEVELS).forEach { assertEquals(Market.entries[Campaign.stage(it)], Campaign.level(it).market) }
        assertEquals(Campaign.level(61), Campaign.level(61))
        assertTrue(Campaign.level(61).wants.size >= Campaign.level(1).wants.size)
        assertFailsWith<IllegalArgumentException> { Campaign.level(0) }
    }

    @Test
    fun `le premier niveau se gagne en un geste`() {
        val p = Campaign.level(1)
        assertEquals(1, p.targets.size)
        assertEquals(0, p.patience)
        val b = p.objects[p.targets.single()].box
        assertIs<MoveResult.Won>(Rules.tap(Rules.initial(p), b.x, b.y, Bazaar.TOUCH))
        // L'objet est bien en vue dès l'arrivée : dans les 70 premières unités, rien devant.
        assertTrue(b.right < 70f)
        assertTrue(p.veils.isEmpty())
    }

    @Test
    fun `les lecons apprennent une chose a la fois`() {
        assertEquals(Lesson.entries, (1..4).map { Campaign.lesson(it) })
        assertNull(Campaign.lesson(5))
        // Glisser : le second objet est loin dans l'allée.
        assertTrue(Campaign.level(2).let { p -> p.targets.any { p.objects[it].box.x > 100f } })
        // Indice : un objet à moitié caché par un passant.
        assertTrue(Campaign.level(4).veils.isNotEmpty())
        (1..4).forEach { n -> assertTrue(Campaign.level(n).wants.all { it.clue == Clue.PICTURE && it.count == 1 }) }
    }

    @Test
    fun `les nouveautes arrivent a leur niveau et jamais avant`() {
        assertEquals(Feature.SILHOUETTE, Campaign.unlockedAt(11))
        assertNull(Campaign.unlockedAt(12))
        (1..Campaign.LEVELS).forEach { n ->
            val p = Campaign.level(n)
            val has =
                setOf(
                    Feature.SILHOUETTE.takeIf { p.wants.any { it.clue == Clue.SILHOUETTE } },
                    Feature.PAIRS.takeIf { p.wants.any { it.count == 2 } },
                    Feature.RIDDLE.takeIf { p.wants.any { it.clue == Clue.RIDDLE } },
                    Feature.CAMOUFLAGE.takeIf { p.camouflage },
                ).filterNotNull()
            has.forEach { f -> assertTrue(n >= f.level, "niveau $n : $f") }
            Campaign.unlockedAt(n)?.let { assertTrue(it in has, "niveau $n doit montrer $it") }
        }
    }

    @Test
    fun `coffres corsees et graines`() {
        assertEquals(10, Campaign.toNextChest(0))
        assertEquals(1, Campaign.toNextChest(9))
        assertEquals(10, Campaign.toNextChest(10))
        assertEquals(0, Campaign.chests(9))
        assertEquals(6, Campaign.chests(100))
        assertTrue(Campaign.isHard(10))
        assertTrue(Campaign.isHard(15))
        assertTrue(!Campaign.isHard(5))
        assertTrue(Campaign.seed(61) != Campaign.seed(1) + 60_000)
        assertEquals(5, Campaign.params(10).patience)
        assertEquals(7, Campaign.params(11).patience)
    }

    @Test
    fun `la serie du jour`() {
        assertEquals(1, Daily.nextStreak(10, -1, 0))
        assertEquals(4, Daily.nextStreak(10, 9, 3))
        assertEquals(3, Daily.nextStreak(10, 10, 3))
        assertEquals(1, Daily.nextStreak(10, 7, 3))
        assertEquals(3, Daily.liveStreak(10, 9, 3))
        assertEquals(0, Daily.liveStreak(12, 9, 3))
        assertEquals(Daily.level(20_100), Daily.level(20_100))
        assertTrue(Daily.params(20_100).camouflage)
    }
}
