package dev.kevin.kevbazar.domain.rules

import dev.kevin.kevbazar.domain.model.Bazaar
import dev.kevin.kevbazar.domain.model.Panorama
import dev.kevin.kevbazar.domain.model.Spotted

/**
 * Le test de toucher, tolérant. Dans l'ordre :
 *  1. un toucher sur un objet de la liste (à [Bazaar.PRECISE] près) le trouve ;
 *  2. un toucher précis sur un autre objet est un raté, et l'on dit ce que c'est ;
 *  3. sinon, chaque objet de la liste a une zone d'au moins [touch] unités de côté autour de lui :
 *     un toucher dedans le trouve (le plus proche s'il y en a deux) ;
 *  4. sinon, c'est un raté dans le décor.
 * [touch] vaut au moins [Bazaar.TOUCH] à l'écran le plus petit ; l'écran le recalcule selon le zoom
 * pour que la zone mesure toujours au moins 44 dp.
 */
object Hit {
    fun locate(
        panorama: Panorama,
        found: Set<Int>,
        x: Float,
        y: Float,
        touch: Float = Bazaar.TOUCH,
    ): Spotted {
        val open = panorama.targets.filter { it !in found }
        // On cherche du dernier dessiné au premier : l'objet du dessus l'emporte.
        open
            .filter {
                panorama.objects[it]
                    .box
                    .grow(Bazaar.PRECISE)
                    .contains(x, y)
            }.minByOrNull { distance(panorama, it, x, y) }
            ?.let { return Spotted.Target(it) }
        panorama.objects.indices
            .lastOrNull { it !in open && panorama.objects[it].box.contains(x, y) }
            ?.let { return Spotted.Decoy(it) }
        return open
            .filter {
                panorama.objects[it]
                    .box
                    .zone(touch)
                    .contains(x, y)
            }.minByOrNull { distance(panorama, it, x, y) }
            ?.let { Spotted.Target(it) }
            ?: Spotted.Nothing
    }

    private fun distance(
        panorama: Panorama,
        obj: Int,
        x: Float,
        y: Float,
    ): Float {
        val b = panorama.objects[obj].box
        return (b.x - x) * (b.x - x) + (b.y - y) * (b.y - y)
    }
}
