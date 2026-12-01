package dev.kevin.kevbazar.scene

import dev.kevin.kevbazar.domain.model.Bazaar

/**
 * La vue sur le panorama : un écran de [screenW] x [screenH] pixels qui montre toute la hauteur du
 * marché au zoom 1, et une partie de sa largeur. [x] et [y] sont le coin haut gauche visible, en unités.
 * Glisser déplace la vue, pincer zoome autour des doigts ; la vue ne sort jamais du marché (un marché
 * plus étroit que l'écran est centré). Tout est calculé ici, en Kotlin pur, et vérifié par les tests.
 */
data class Viewport(
    val worldWidth: Float,
    val screenW: Float,
    val screenH: Float,
    val zoom: Float = 1f,
    val x: Float = 0f,
    val y: Float = 0f,
) {
    /** Pixels par unité. */
    val unit: Float get() = screenH / Bazaar.HEIGHT * zoom

    val visibleW: Float get() = screenW / unit
    val visibleH: Float get() = Bazaar.HEIGHT / zoom

    /** Centre de la vue, en unités. */
    val centerX: Float get() = x + visibleW / 2
    val centerY: Float get() = y + visibleH / 2

    fun sx(wx: Float): Float = (wx - x) * unit

    fun sy(wy: Float): Float = (wy - y) * unit

    fun worldX(px: Float): Float = x + px / unit

    fun worldY(py: Float): Float = y + py / unit

    /** La vue ramenée dans le marché. */
    fun clamped(): Viewport {
        val z = zoom.coerceIn(1f, Bazaar.MAX_ZOOM)
        val v = copy(zoom = z)
        val cx = if (v.visibleW >= worldWidth) (worldWidth - v.visibleW) / 2 else x.coerceIn(0f, worldWidth - v.visibleW)
        return v.copy(x = cx, y = y.coerceIn(0f, Bazaar.HEIGHT - v.visibleH))
    }

    /** Le doigt a glissé de ([dx], [dy]) pixels : le marché suit le doigt. */
    fun pan(
        dx: Float,
        dy: Float,
    ): Viewport = copy(x = x - dx / unit, y = y - dy / unit).clamped()

    /** Pincer : zoom multiplié par [factor] autour du point ([fx], [fy]) de l'écran, qui reste sous les doigts. */
    fun zoomBy(
        factor: Float,
        fx: Float,
        fy: Float,
    ): Viewport {
        val wx = worldX(fx)
        val wy = worldY(fy)
        val z = (zoom * factor).coerceIn(1f, Bazaar.MAX_ZOOM)
        val u = screenH / Bazaar.HEIGHT * z
        return copy(zoom = z, x = wx - fx / u, y = wy - fy / u).clamped()
    }

    /** La vue centrée sur le point ([wx], [wy]) du marché, autant que possible. */
    fun centeredOn(
        wx: Float,
        wy: Float,
    ): Viewport = copy(x = wx - visibleW / 2, y = wy - visibleH / 2).clamped()

    /** Même vue, sur un écran redimensionné. */
    fun resized(
        w: Float,
        h: Float,
    ): Viewport = copy(screenW = w, screenH = h).clamped()

    /** Côté de la zone tactile, en unités, pour qu'elle mesure [dp] à l'écran ([density] pixels par dp). */
    fun touch(
        density: Float,
        dp: Float = Bazaar.TOUCH_DP,
    ): Float = dp * density / unit

    companion object {
        /** La vue de départ : zoom 1, au début du marché. */
        fun start(
            worldWidth: Float,
            screenW: Float,
            screenH: Float,
        ): Viewport = Viewport(worldWidth, screenW, screenH).clamped()
    }
}

/**
 * La chaleur de Babou : 0 (froid) à 3 (brûlant), selon la distance entre le centre de la vue et
 * l'objet flairé, comptée en largeurs d'écran.
 */
object Warmth {
    const val LEVELS = 4

    fun level(
        view: Viewport,
        targetX: Float,
        targetY: Float,
    ): Int {
        val dx = (targetX - view.centerX) / view.visibleW
        val dy = (targetY - view.centerY) / view.visibleH
        val d = kotlin.math.sqrt(dx * dx + dy * dy)
        return when {
            d < HOT -> 3
            d < WARM -> 2
            d < MILD -> 1
            else -> 0
        }
    }

    private const val HOT = 0.18f
    private const val WARM = 0.45f
    private const val MILD = 1.1f
}
