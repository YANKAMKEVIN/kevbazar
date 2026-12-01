package dev.kevin.kevbazar.ui.scene

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import dev.kevin.kevbazar.scene.Viewport

/**
 * Crayon du marché : dessine en unités du panorama, converties en pixels ([unit] pixels par unité,
 * l'origine du panorama en ([ox], [oy]) pixels). Le même crayon dessine les cases de la liste.
 *  - [mono] remplace toutes les couleurs (la silhouette d'un objet) ;
 *  - [toward] et [blend] tirent les couleurs vers une autre (nuit, camouflage) ;
 *  - [alpha] rend le trait transparent (objet trouvé qui s'efface).
 */
class Pen(
    val scope: DrawScope,
    val unit: Float,
    private val ox: Float = 0f,
    private val oy: Float = 0f,
    private val mono: Color? = null,
    private val toward: Color? = null,
    private val blend: Float = 0f,
    private val alpha: Float = 1f,
) {
    /** Le même crayon, avec d'autres réglages de couleur. */
    fun with(
        mono: Color? = this.mono,
        toward: Color? = this.toward,
        blend: Float = this.blend,
        alpha: Float = this.alpha,
    ): Pen = Pen(scope, unit, ox, oy, mono, toward, blend, alpha)

    fun at(
        x: Float,
        y: Float,
    ) = Offset(ox + x * unit, oy + y * unit)

    private fun size(
        w: Float,
        h: Float,
    ) = Size(w * unit, h * unit)

    fun tint(c: Color): Color {
        val base = mono ?: if (toward != null && blend > 0f) lerp(c, toward, blend) else c
        return if (alpha >= 1f) base else base.copy(alpha = base.alpha * alpha)
    }

    fun rect(
        c: Color,
        left: Float,
        top: Float,
        w: Float,
        h: Float,
        r: Float = 0f,
    ) {
        if (r > 0f) {
            scope.drawRoundRect(tint(c), at(left, top), size(w, h), CornerRadius(r * unit))
        } else {
            scope.drawRect(tint(c), at(left, top), size(w, h))
        }
    }

    fun frame(
        c: Color,
        left: Float,
        top: Float,
        w: Float,
        h: Float,
        r: Float,
        width: Float,
    ) = scope.drawRoundRect(tint(c), at(left, top), size(w, h), CornerRadius(r * unit), style = Stroke(width * unit))

    fun oval(
        c: Color,
        cx: Float,
        cy: Float,
        w: Float,
        h: Float,
    ) = scope.drawOval(tint(c), at(cx - w / 2, cy - h / 2), size(w, h))

    fun circle(
        c: Color,
        cx: Float,
        cy: Float,
        r: Float,
    ) = scope.drawCircle(tint(c), r * unit, at(cx, cy))

    fun ring(
        c: Color,
        cx: Float,
        cy: Float,
        r: Float,
        width: Float,
    ) = scope.drawCircle(tint(c), r * unit, at(cx, cy), style = Stroke(width * unit))

    fun line(
        c: Color,
        x0: Float,
        y0: Float,
        x1: Float,
        y1: Float,
        width: Float,
    ) = scope.drawLine(tint(c), at(x0, y0), at(x1, y1), width * unit, StrokeCap.Round)

    /** Arc de cercle (angles en degrés, 0 à droite, sens horaire). */
    @Suppress("LongParameterList")
    fun arc(
        c: Color,
        cx: Float,
        cy: Float,
        r: Float,
        start: Float,
        sweep: Float,
        width: Float,
    ) = scope.drawArc(
        tint(c),
        start,
        sweep,
        useCenter = false,
        topLeft = at(cx - r, cy - r),
        size = size(r * 2, r * 2),
        style = Stroke(width * unit, cap = StrokeCap.Round),
    )

    /** Polygone plein : [points] alterne x et y. */
    fun poly(
        c: Color,
        vararg points: Float,
    ) {
        val path = Path()
        for (i in points.indices step 2) {
            val p = at(points[i], points[i + 1])
            if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
        }
        path.close()
        scope.drawPath(path, tint(c))
    }

    /** Courbe ouverte : de (x0, y0) à (x1, y1) en passant près de (cx, cy). */
    @Suppress("LongParameterList")
    fun curve(
        c: Color,
        x0: Float,
        y0: Float,
        cx: Float,
        cy: Float,
        x1: Float,
        y1: Float,
        width: Float,
    ) {
        val a = at(x0, y0)
        val m = at(cx, cy)
        val b = at(x1, y1)
        val path =
            Path().apply {
                moveTo(a.x, a.y)
                quadraticTo(m.x, m.y, b.x, b.y)
            }
        scope.drawPath(path, tint(c), style = Stroke(width * unit, cap = StrokeCap.Round))
    }

    companion object {
        /** Le crayon du panorama vu par [view]. */
        fun of(
            scope: DrawScope,
            view: Viewport,
        ): Pen = Pen(scope, view.unit, -view.x * view.unit, -view.y * view.unit)
    }
}
