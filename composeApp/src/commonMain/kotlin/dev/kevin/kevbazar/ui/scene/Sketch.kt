package dev.kevin.kevbazar.ui.scene

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import dev.kevin.kevbazar.domain.model.Box
import dev.kevin.kevbazar.domain.model.Kind
import dev.kevin.kevbazar.domain.model.Placed

/**
 * Esquisse d'un objet dans sa boîte : toutes les cotes sont des fractions de la boîte (0..1 en x et
 * en y), les rayons et épaisseurs des fractions de son plus petit côté. Chaque objet du catalogue se
 * dessine ainsi, à n'importe quelle taille : dans le panorama comme dans la liste.
 */
class Sketch(
    val pen: Pen,
    val box: Box,
    /** Variante de teinte de l'exemplaire (0..2). */
    val shade: Int = 0,
) {
    private val m: Float get() = minOf(box.w, box.h)

    private fun x(f: Float) = box.left + f * box.w

    private fun y(f: Float) = box.top + f * box.h

    fun o(
        c: Color,
        cx: Float,
        cy: Float,
        w: Float,
        h: Float,
    ) = pen.oval(c, x(cx), y(cy), w * box.w, h * box.h)

    fun r(
        c: Color,
        left: Float,
        top: Float,
        w: Float,
        h: Float,
        round: Float = 0f,
    ) = pen.rect(c, x(left), y(top), w * box.w, h * box.h, round * m)

    fun ln(
        c: Color,
        x0: Float,
        y0: Float,
        x1: Float,
        y1: Float,
        width: Float,
    ) = pen.line(c, x(x0), y(y0), x(x1), y(y1), width * m)

    fun p(
        c: Color,
        vararg f: Float,
    ) = pen.poly(c, *FloatArray(f.size) { if (it % 2 == 0) x(f[it]) else y(f[it]) })

    fun ring(
        c: Color,
        cx: Float,
        cy: Float,
        r: Float,
        width: Float,
    ) = pen.ring(c, x(cx), y(cy), r * m, width * m)

    fun dot(
        c: Color,
        cx: Float,
        cy: Float,
        r: Float,
    ) = pen.circle(c, x(cx), y(cy), r * m)

    @Suppress("LongParameterList")
    fun arc(
        c: Color,
        cx: Float,
        cy: Float,
        r: Float,
        start: Float,
        sweep: Float,
        width: Float,
    ) = pen.arc(c, x(cx), y(cy), r * m, start, sweep, width * m)

    @Suppress("LongParameterList")
    fun cv(
        c: Color,
        x0: Float,
        y0: Float,
        cx: Float,
        cy: Float,
        x1: Float,
        y1: Float,
        width: Float,
    ) = pen.curve(c, x(x0), y(y0), x(cx), y(cy), x(x1), y(y1), width * m)

    // Color est une classe valeur : Kotlin refuse un vararg de Color, d'où ces surcharges.

    /** La teinte de l'exemplaire parmi deux. */
    fun pick(
        a: Color,
        b: Color,
    ): Color = pickIn(listOf(a, b))

    /** La teinte de l'exemplaire parmi trois. */
    fun pick(
        a: Color,
        b: Color,
        c: Color,
    ): Color = pickIn(listOf(a, b, c))

    /** La teinte de l'exemplaire parmi quatre. */
    fun pick(
        a: Color,
        b: Color,
        c: Color,
        d: Color,
    ): Color = pickIn(listOf(a, b, c, d))

    private fun pickIn(options: List<Color>): Color = options[shade.mod(options.size)]
}

/** Dessine un objet du catalogue dans [box]. */
fun Pen.drawKind(
    kind: Kind,
    box: Box,
    shade: Int = 0,
) {
    checkNotNull(DRAWINGS[kind]).invoke(Sketch(this, box, shade))
}

/** Le dessin de chaque genre du catalogue. */
private val DRAWINGS: Map<Kind, Sketch.() -> Unit> =
    mapOf(
        Kind.MANGUE to Sketch::mangue,
        Kind.ANANAS to Sketch::ananas,
        Kind.BANANES to Sketch::bananes,
        Kind.PASTEQUE to Sketch::pasteque,
        Kind.COCO to Sketch::coco,
        Kind.PAGNE to Sketch::pagne,
        Kind.BOBINE to Sketch::bobine,
        Kind.CISEAUX to Sketch::ciseaux,
        Kind.CHAPEAU to Sketch::chapeau,
        Kind.SANDALES to Sketch::sandales,
        Kind.CALEBASSE to Sketch::calebasse,
        Kind.LOUCHE to Sketch::louche,
        Kind.THEIERE to Sketch::theiere,
        Kind.MORTIER to Sketch::mortier,
        Kind.POISSON to Sketch::poisson,
        Kind.CANARI to Sketch::canari,
        Kind.DJEMBE to Sketch::djembe,
        Kind.PANIER to Sketch::panier,
        Kind.COLLIER to Sketch::collier,
        Kind.EVENTAIL to Sketch::eventail,
        Kind.RADIO to Sketch::radio,
        Kind.LANTERNE to Sketch::lanterne,
        Kind.REVEIL to Sketch::reveil,
        Kind.LUNETTES to Sketch::lunettes,
        Kind.CLE to Sketch::cle,
        Kind.CADENAS to Sketch::cadenas,
        Kind.TELEPHONE to Sketch::telephone,
        Kind.BALLON to Sketch::ballon,
    )

/** Dessine un objet posé dans le panorama, incliné comme il l'est, grossi de [scale] autour de son centre. */
fun Pen.drawPlaced(
    o: Placed,
    scale: Float = 1f,
) {
    val b = o.box
    val drawn = if (scale == 1f) b else b.copy(w = b.w * scale, h = b.h * scale)
    if (o.tilt == 0f) {
        drawKind(o.kind, drawn, o.shade)
    } else {
        scope.rotate(o.tilt, at(b.x, b.y)) { drawKind(o.kind, drawn, o.shade) }
    }
}

/** Couleurs des objets (indépendantes de la palette de l'interface). */
internal object Goods {
    val Outline = Color(0xFF3A2312)
    val Leaf = Color(0xFF3E8A3A)
    val LeafDark = Color(0xFF2A5F27)
    val Yellow = Color(0xFFF2C230)
    val Orange = Color(0xFFEE8A2A)
    val Red = Color(0xFFC8341F)
    val Pink = Color(0xFFE86A6A)
    val Brown = Color(0xFF8A5A33)
    val BrownDark = Color(0xFF5C3A1E)
    val Straw = Color(0xFFE2BE72)
    val StrawDark = Color(0xFFB88E44)
    val Clay = Color(0xFFC2673A)
    val ClayDark = Color(0xFF8E4423)
    val Metal = Color(0xFFA9B2B8)
    val MetalDark = Color(0xFF6B757C)
    val Brass = Color(0xFFD9A436)
    val Blue = Color(0xFF2F6FA8)
    val Teal = Color(0xFF2A9D8F)
    val Purple = Color(0xFF7A4B9A)
    val White = Color(0xFFFFFBF2)
    val Black = Color(0xFF2B2522)
    val Glass = Color(0xCCBFE3EC)
}
