package dev.kevin.kevbazar

import dev.kevin.kevbazar.domain.model.Bazaar
import dev.kevin.kevbazar.domain.model.Box
import dev.kevin.kevbazar.domain.model.Clue
import dev.kevin.kevbazar.domain.model.Kind
import dev.kevin.kevbazar.domain.model.Market
import dev.kevin.kevbazar.domain.model.Panorama
import dev.kevin.kevbazar.domain.model.Placed
import dev.kevin.kevbazar.domain.model.Progress
import dev.kevin.kevbazar.domain.model.Stall
import dev.kevin.kevbazar.domain.model.Veil
import dev.kevin.kevbazar.domain.model.VeilType
import dev.kevin.kevbazar.domain.model.Want
import dev.kevin.kevbazar.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Progression en mémoire pour les tests ; [fail] simule un stockage plein. */
class FakeProgressRepository(
    start: Progress = Progress(),
    var fail: Boolean = false,
) : ProgressRepository {
    private val state = MutableStateFlow(start)
    override val progress: StateFlow<Progress> = state

    override fun update(transform: (Progress) -> Progress): Boolean {
        state.value = transform(state.value).let { it.copy(writes = it.writes + 1) }
        return !fail
    }

    override fun reset() {
        state.value = Progress()
    }
}

fun table(
    kind: Kind,
    x: Float,
) = Placed(kind, Box.standing(x, Bazaar.TABLE_Y, kind.w, kind.h))

fun ground(
    kind: Kind,
    x: Float,
) = Placed(kind, Box.standing(x, Bazaar.GROUND_Y, kind.w, kind.h))

fun hook(
    kind: Kind,
    x: Float,
) = Placed(kind, Box.hanging(x, Bazaar.HOOK_Y, kind.w, kind.h))

/**
 * Marché d'école : 0 mangue (à trouver), 1 radio (leurre), 2 et 3 sandales (une paire, en silhouette),
 * 4 noix de coco (leurre), 5 régime de bananes (leurre). Trois ratés permis.
 */
val SAMPLE =
    Panorama(
        market = Market.FRUITS,
        width = 70f,
        stalls = listOf(Stall(4f, 63f, 0)),
        objects =
            listOf(
                table(Kind.MANGUE, 15f),
                table(Kind.RADIO, 35f),
                ground(Kind.SANDALES, 20f),
                ground(Kind.SANDALES, 50f),
                ground(Kind.COCO, 35f),
                hook(Kind.BANANES, 40f),
            ),
        veils = listOf(Veil(VeilType.PERSON, Box.standing(62f, Bazaar.HEIGHT, 12f, 44f))),
        wants = listOf(Want(Kind.MANGUE, Clue.PICTURE, listOf(0)), Want(Kind.SANDALES, Clue.SILHOUETTE, listOf(2, 3))),
        patience = 3,
    )

const val MANGO = 0
const val RADIO = 1
const val SANDAL_A = 2
const val SANDAL_B = 3
const val COCO = 4
