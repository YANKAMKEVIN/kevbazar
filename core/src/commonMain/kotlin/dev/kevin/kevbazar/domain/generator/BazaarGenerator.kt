package dev.kevin.kevbazar.domain.generator

import dev.kevin.kevbazar.domain.check.Checker
import dev.kevin.kevbazar.domain.check.Visibility
import dev.kevin.kevbazar.domain.model.Bazaar
import dev.kevin.kevbazar.domain.model.Box
import dev.kevin.kevbazar.domain.model.Clue
import dev.kevin.kevbazar.domain.model.Kind
import dev.kevin.kevbazar.domain.model.Panorama
import dev.kevin.kevbazar.domain.model.Placed
import dev.kevin.kevbazar.domain.model.Stall
import dev.kevin.kevbazar.domain.model.Veil
import dev.kevin.kevbazar.domain.model.VeilType
import dev.kevin.kevbazar.domain.model.Want
import dev.kevin.kit.random.Mulberry32

/**
 * Générateur reproductible de panoramas : même graine, même marché. Il dresse les étals, choisit la
 * liste (en majorité des objets du marché), place d'abord les objets à trouver (zones tactiles
 * séparées), puis les leurres, cache à moitié ceux qu'il doit cacher, et lâche la foule devant sans
 * jamais masquer un objet de la liste au-delà du permis. Chaque essai est contrôlé par [Checker] ;
 * en cas d'échec, il recommence avec une graine dérivée.
 */
object BazaarGenerator {
    fun generate(
        params: GenParams,
        seed: Long,
    ): Panorama {
        repeat(ATTEMPTS) { attempt ->
            val p = attempt(params, Mulberry32(seed * SEED_MIX + attempt))
            if (p != null && Checker.fair(p)) return p
        }
        // Repli : une liste plus courte, toujours juste (jamais atteint par la campagne, vérifié par les tests).
        return generate(params.copy(wants = (params.wants - 1).coerceAtLeast(1), masked = 0, pairs = 0), seed + 1)
    }

    private fun attempt(
        params: GenParams,
        rng: Mulberry32,
    ): Panorama? {
        val layout = Layout(rng)
        val stalls = layout.stalls(params.width)
        val width = layout.width(stalls)
        val kinds = pickWants(params, layout)
        val draft = Draft(stalls, width, layout)
        val objects = draft.objects
        val wants = ArrayList<WantDraft>()
        val pairs = layout.shuffle(kinds.indices.toList()).take(params.pairs).toSet()
        for ((i, kind) in kinds.withIndex()) {
            val copies = if (i in pairs) 2 else 1
            val ids = (0 until copies).map { draft.place(kind, true) ?: return null }
            wants += WantDraft(kind, ids)
        }
        val others = layout.shuffle(Kind.entries.filter { it !in kinds })
        val local = others.filter { it in params.market.featured }
        val decoyCount = stalls.size * params.decoys
        repeat(decoyCount) { n ->
            val pool = if (n % DECOY_LOCAL_EVERY != 0 && local.isNotEmpty()) local else others
            draft.place(pool[layout.between(0f, pool.size.toFloat()).toInt().coerceAtMost(pool.size - 1)], false)
        }
        val targets = wants.flatMap { it.ids }
        val veils = veils(params, layout, objects, targets, stalls, width)
        return Panorama(
            market = params.market,
            width = width,
            stalls = stalls,
            objects = objects,
            veils = veils,
            wants = clues(params, wants, layout),
            patience = params.patience,
            camouflage = params.camouflage,
        )
    }

    private class WantDraft(
        val kind: Kind,
        val ids: List<Int>,
    )

    /** La liste : surtout des objets du marché, puis d'ailleurs, tous de genres différents. */
    private fun pickWants(
        params: GenParams,
        layout: Layout,
    ): List<Kind> {
        val local = layout.shuffle(params.market.featured)
        val fromHere = (params.wants * LOCAL_SHARE).toInt().coerceAtLeast(1).coerceAtMost(local.size)
        val rest = layout.shuffle(Kind.entries.filter { it !in local.take(fromHere) })
        return (local.take(fromHere) + rest).take(params.wants)
    }

    /** Silhouettes et énigmes sur des lignes différentes ; une paire n'est jamais une énigme. */
    private fun clues(
        params: GenParams,
        drafts: List<WantDraft>,
        layout: Layout,
    ) = drafts.indices.let { all ->
        val singles = layout.shuffle(all.filter { drafts[it].ids.size == 1 })
        val riddles = singles.take(params.riddles).toSet()
        val shadows = layout.shuffle(all.filter { it !in riddles }).take(params.silhouettes).toSet()
        drafts.mapIndexed { i, d ->
            val clue =
                when (i) {
                    in riddles -> Clue.RIDDLE
                    in shadows -> Clue.SILHOUETTE
                    else -> Clue.PICTURE
                }
            Want(d.kind, clue, d.ids)
        }
    }

    /** Le panorama en cours de pose : les objets, et les zones tactiles des objets à trouver déjà posés. */
    private class Draft(
        val stalls: List<Stall>,
        val width: Float,
        val layout: Layout,
    ) {
        val objects = ArrayList<Placed>()
        private val zones = ArrayList<Box>()

        /** Pose un objet ; un objet à trouver garde sa zone tactile libre de toute autre cible. */
        fun place(
            kind: Kind,
            target: Boolean,
        ): Int? {
            repeat(TRIES) {
                val box = layout.spot(kind, stalls, width)
                val zone = box.zone(Bazaar.TOUCH)
                val free = objects.none { it.box.overlaps(box, Bazaar.GAP) }
                if (free && (!target || zones.none { it.overlaps(zone) })) {
                    objects += layout.placed(kind, box)
                    if (target) zones += zone
                    return objects.lastIndex
                }
            }
            return null
        }
    }

    private fun veils(
        params: GenParams,
        layout: Layout,
        objects: List<Placed>,
        targets: List<Int>,
        stalls: List<Stall>,
        width: Float,
    ): List<Veil> {
        val veils = ArrayList<Veil>()
        val boxes = targets.map { objects[it].box }
        // Objets volontairement à moitié cachés.
        for (t in layout.shuffle(targets).take(params.masked)) {
            val box = objects[t].box
            for (side in listOf(true, false)) {
                val veil = layout.mask(box, objects[t].kind.spot, layout.between(MIN_SHARE, MAX_SHARE), side)
                if (veil.box.left >= 0f && veil.box.right <= width && boxes.all { Visibility.of(it, veils + veil) >= Bazaar.MIN_VISIBLE }) {
                    veils += veil
                    break
                }
            }
        }
        // La foule et le bric-à-brac : jamais au point de trop cacher un objet de la liste.
        val strays = (width / CROWD_SPAN * params.crowd).toInt()
        repeat(strays * 2) { n ->
            if (veils.size >= params.masked + strays) return@repeat
            val type = if (n % DECOR_EVERY == DECOR_EVERY - 1) DECOR[n / DECOR_EVERY % DECOR.size] else VeilType.PERSON
            val veil = layout.stray(width, type, stalls)
            val ok =
                boxes.all { b ->
                    val before = Visibility.of(b, veils)
                    val after = Visibility.of(b, veils + veil)
                    after == before || after >= Bazaar.MIN_VISIBLE + STRAY_ROOM
                }
            if (ok) veils += veil
        }
        return veils.sortedBy { it.box.bottom }
    }

    private const val ATTEMPTS = 40
    private const val TRIES = 60
    private const val SEED_MIX = 7_919L
    private const val LOCAL_SHARE = 0.6
    private const val DECOY_LOCAL_EVERY = 3
    private const val MIN_SHARE = 0.3f
    private const val MAX_SHARE = 0.5f
    private const val CROWD_SPAN = 40f
    private const val DECOR_EVERY = 3
    private const val STRAY_ROOM = 0.1f
    private val DECOR = listOf(VeilType.SACK, VeilType.CLOTH, VeilType.CRATE)
}
