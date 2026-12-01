package dev.kevin.kevbazar.scene

import kotlin.math.cbrt
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Mesures de couleur : contraste WCAG, simulation des daltonismes (Machado, 2009) et écart perçu
 * (ΔE 1976 dans l'espace Lab). La palette est vérifiée, pas supposée.
 */
object ColorMath {
    enum class Vision(
        val matrix: List<List<Double>>,
    ) {
        NORMAL(listOf(listOf(1.0, 0.0, 0.0), listOf(0.0, 1.0, 0.0), listOf(0.0, 0.0, 1.0))),
        PROTAN(
            listOf(
                listOf(0.152286, 1.052583, -0.204868),
                listOf(0.114503, 0.786281, 0.099216),
                listOf(-0.003882, -0.048116, 1.051998),
            ),
        ),
        DEUTAN(
            listOf(
                listOf(0.367322, 0.860646, -0.227968),
                listOf(0.280085, 0.672501, 0.047413),
                listOf(-0.011820, 0.042940, 0.968881),
            ),
        ),
        TRITAN(
            listOf(
                listOf(1.255528, -0.076749, -0.178779),
                listOf(-0.078411, 0.930809, 0.147602),
                listOf(0.004733, 0.691367, 0.303900),
            ),
        ),
    }

    private fun channel(
        argb: Long,
        shift: Int,
    ): Double {
        val c = ((argb shr shift) and 0xFF) / 255.0
        return if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    }

    /** Composantes linéaires (r, g, b). */
    fun linear(argb: Long): List<Double> = listOf(channel(argb, 16), channel(argb, 8), channel(argb, 0))

    fun luminance(argb: Long): Double = linear(argb).let { 0.2126 * it[0] + 0.7152 * it[1] + 0.0722 * it[2] }

    fun contrast(
        a: Long,
        b: Long,
    ): Double {
        val la = luminance(a)
        val lb = luminance(b)
        return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
    }

    fun simulate(
        argb: Long,
        vision: Vision,
    ): List<Double> {
        val v = linear(argb)
        return vision.matrix.map { row -> (row[0] * v[0] + row[1] * v[1] + row[2] * v[2]).coerceIn(0.0, 1.0) }
    }

    fun lab(v: List<Double>): List<Double> {
        fun f(t: Double) = if (t > 0.008856) cbrt(t) else 7.787 * t + 16.0 / 116
        val fx = f((0.4124 * v[0] + 0.3576 * v[1] + 0.1805 * v[2]) / 0.95047)
        val fy = f(0.2126 * v[0] + 0.7152 * v[1] + 0.0722 * v[2])
        val fz = f((0.0193 * v[0] + 0.1192 * v[1] + 0.9505 * v[2]) / 1.08883)
        return listOf(116 * fy - 16, 500 * (fx - fy), 200 * (fy - fz))
    }

    /** Écart perçu entre deux couleurs pour une vision donnée. */
    fun deltaE(
        a: Long,
        b: Long,
        vision: Vision = Vision.NORMAL,
    ): Double {
        val la = lab(simulate(a, vision))
        val lb = lab(simulate(b, vision))
        return sqrt((0..2).sumOf { (la[it] - lb[it]).pow(2) })
    }
}
