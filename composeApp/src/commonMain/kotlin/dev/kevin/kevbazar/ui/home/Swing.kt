package dev.kevin.kevbazar.ui.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Le mouvement de l'étal : l'ardoise pendue à la bâche se balance quand on arrive, comme si le
 * marchand venait de l'accrocher, puis s'immobilise. Une oscillation amortie (en degrés) qui s'éteint
 * en [SWING_MS] ; ensuite plus rien ne bouge, l'écran ne se redessine plus.
 */
object Swing {
    /** Durée du balancement. */
    const val SWING_MS = 2_400

    /** Premier écart, en degrés. */
    const val AMPLITUDE = 5f

    private const val PERIOD_MS = 1_050f
    private const val DAMPING_MS = 620f

    /** Angle de l'ardoise [elapsedMs] après l'arrivée ; zéro avant et après le balancement. */
    fun degrees(elapsedMs: Float): Float {
        if (elapsedMs <= 0f || elapsedMs >= SWING_MS) return 0f
        val wave = sin(2 * PI * elapsedMs / PERIOD_MS).toFloat()
        val fade = exp(-elapsedMs / DAMPING_MS)
        // Le dernier quart s'efface tout à fait, pour finir exactement à zéro.
        val tail = ((SWING_MS - elapsedMs) / (SWING_MS * TAIL)).coerceAtMost(1f)
        return AMPLITUDE * wave * fade * tail
    }

    private const val TAIL = 0.25f
}

/**
 * Le temps écoulé du balancement, en millisecondes ; toujours à la fin quand [animated] est faux
 * (parcours automatisés, animations coupées) : l'ardoise est alors immobile dès la première image.
 */
@Composable
fun swingClock(animated: Boolean): Animatable<Float, AnimationVector1D> {
    val clock = remember { Animatable(if (animated) 0f else Swing.SWING_MS.toFloat()) }
    LaunchedEffect(animated) {
        if (animated) clock.animateTo(Swing.SWING_MS.toFloat(), tween(Swing.SWING_MS, easing = LinearEasing))
    }
    return clock
}
