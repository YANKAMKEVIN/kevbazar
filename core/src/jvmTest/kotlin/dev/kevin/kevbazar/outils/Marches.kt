package dev.kevin.kevbazar.outils

import dev.kevin.kevbazar.domain.campaign.Campaign
import dev.kevin.kevbazar.domain.check.Checker
import dev.kevin.kevbazar.domain.generator.Difficulty
import kotlin.test.Test

/** Outil de relecture : imprime les 60 marchés (largeur, liste, difficulté, problèmes). `-Dmarches=1` pour l'activer. */
class Marches {
    @Test
    fun imprimer() {
        if (System.getProperty("marches") == null && System.getenv("MARCHES") == null) return
        for (n in 1..Campaign.LEVELS + 2) {
            val p = Campaign.level(n)
            val wants = p.wants.joinToString(" ") { "${it.kind}/${it.clue.name.first()}${it.count}" }
            println(
                "$n w=${p.width.toInt()} obj=${p.objects.size} voiles=${p.veils.size} d=${Difficulty.score(
                    p,
                )} $wants ${Checker.problems(p)}",
            )
        }
    }
}
