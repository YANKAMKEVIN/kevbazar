package dev.kevin.kevbazar.domain.check

import dev.kevin.kevbazar.domain.model.Bazaar
import dev.kevin.kevbazar.domain.model.Box
import dev.kevin.kevbazar.domain.model.Panorama
import dev.kevin.kevbazar.domain.model.Veil

/** Part visible des objets, une fois les voiles posés devant (échantillonnage sur une grille). */
object Visibility {
    private const val GRID = 10

    /** Part de [box] qui n'est couverte par aucun des [veils] (0..1). Les voiles sont comptés pleins : c'est prudent. */
    fun of(
        box: Box,
        veils: List<Veil>,
    ): Float {
        if (veils.none { it.box.overlaps(box) }) return 1f
        var seen = 0
        for (i in 0 until GRID) {
            for (j in 0 until GRID) {
                val px = box.left + (i + 0.5f) * box.w / GRID
                val py = box.top + (j + 0.5f) * box.h / GRID
                if (veils.none { it.box.contains(px, py) }) seen++
            }
        }
        return seen / (GRID * GRID).toFloat()
    }
}

/**
 * Le contrôleur d'équité : un panorama est jouable si chaque ligne de la liste désigne bien des
 * objets de son genre, si aucun leurre n'est du genre d'un objet demandé (pas de confusion possible),
 * si les objets ne se chevauchent pas, si les zones tactiles des objets à trouver ne se recouvrent pas
 * (aucun toucher ambigu) et si chacun reste visible au moins à [Bazaar.MIN_VISIBLE].
 * Renvoie la liste des problèmes (vide : panorama juste).
 */
object Checker {
    fun problems(p: Panorama): List<String> = list(p) + objects(p) + targets(p)

    /** La liste : non vide, sans doublon, chaque ligne désigne 1 ou 2 objets de son genre. */
    private fun list(p: Panorama): List<String> =
        buildList {
            if (p.wants.isEmpty()) add("liste vide")
            val wanted = p.wants.map { it.kind }
            if (wanted.toSet().size != wanted.size) add("genre demandé deux fois")
            p.wants.forEachIndexed { w, want ->
                if (want.objects.isEmpty() || want.objects.size > 2) add("ligne $w : ${want.objects.size} exemplaires")
                want.objects.filter { it !in p.objects.indices || p.objects[it].kind != want.kind }.forEach { add("ligne $w : objet $it") }
            }
            if (p.targets.toSet().size != p.targets.size) add("objet demandé deux fois")
        }

    /** Les objets : dans le cadre, sans chevauchement, aucun leurre du genre d'un objet demandé. */
    private fun objects(p: Panorama): List<String> =
        buildList {
            val wanted = p.wants.map { it.kind }.toSet()
            p.objects.forEachIndexed { i, o ->
                if (!p.isTarget(i) && o.kind in wanted) add("leurre $i du genre ${o.kind}")
                if (o.box.left < 0f || o.box.right > p.width || o.box.top < 0f || o.box.bottom > Bazaar.HEIGHT) add("objet $i hors cadre")
                for (j in 0 until i) if (o.box.overlaps(p.objects[j].box)) add("objets $j et $i se chevauchent")
            }
        }

    /** Les objets à trouver : zones tactiles séparées, assez visibles. */
    private fun targets(p: Panorama): List<String> =
        buildList {
            val targets = p.targets.filter { it in p.objects.indices }
            targets.forEachIndexed { k, a ->
                val zone = p.objects[a].box.zone(Bazaar.TOUCH)
                targets.take(k).filter { zone.overlaps(p.objects[it].box.zone(Bazaar.TOUCH)) }.forEach { add("zones de $it et $a") }
                val seen = Visibility.of(p.objects[a].box, p.veils)
                if (seen < Bazaar.MIN_VISIBLE) add("objet $a visible à ${(seen * PERCENT).toInt()} %")
            }
        }

    fun fair(p: Panorama): Boolean = problems(p).isEmpty()

    private const val PERCENT = 100
}
