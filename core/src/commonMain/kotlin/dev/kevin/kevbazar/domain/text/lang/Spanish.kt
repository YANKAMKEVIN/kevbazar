package dev.kevin.kevbazar.domain.text.lang

import dev.kevin.kevbazar.domain.model.Clue
import dev.kevin.kevbazar.domain.model.Kind
import dev.kevin.kevbazar.domain.model.Spot
import dev.kevin.kevbazar.domain.text.Side
import dev.kevin.kevbazar.domain.text.Voice
import dev.kevin.kevbazar.domain.text.lang.G.F
import dev.kevin.kevbazar.domain.text.lang.G.FP
import dev.kevin.kevbazar.domain.text.lang.G.M

/** Babou en español. */
object Spanish : Voice() {
    private fun n(kind: Kind): Gendered = checkNotNull(NOUNS[kind])

    override fun name(kind: Kind): String = n(kind).the

    override fun riddle(kind: Kind): String = checkNotNull(RIDDLES[kind])

    override val known = "¡Ya está en tu cesta!"
    override val zone = "Babou ha olfateado la zona: busca dentro del círculo. Cuanto más te acerques, más rojo se pone."
    override val masked = "Solo asoma un trocito: mira detrás de la gente, los sacos y las telas colgadas."
    override val camouflage = "Sus colores se confunden con el puesto: fíate de su forma."

    private val cheers = listOf("¡Bien visto: %s!", "¡Ganga: %s!", "¡A la cesta: %s!", "¡Hallazgo: %s!")

    override fun found(
        kind: Kind,
        cheer: Int,
    ): String = cheers[cheer % cheers.size].replace("%s", n(kind).the)

    override fun half(kind: Kind): String {
        val n = n(kind)
        val other = n.g.pick("el otro", "la otra", "los otros", "las otras")
        return "¡Uno de dos! ${n.the.capitalized()} ${n.g.number("va", "van")} de dos en dos: busca $other."
    }

    override fun missed(decoy: Kind?): String =
        decoy?.let {
            val n = n(it)
            "${n.g.number("Eso es", "Eso son")} ${n.a}: no ${n.g.number("está", "están")} en tu lista."
        } ?: "Aquí no hay nada que llevarse."

    override fun slips(left: Int): String =
        if (left == 1) "Cuidado: un fallo más y el vendedor lo recoge todo." else "Te quedan $left fallos."

    override fun lost(patience: Int): String =
        "$patience toques al azar: el vendedor recoge su puesto. Busca primero con los ojos y toca después. " +
            "Lo que encontraste se queda en tu cesta."

    override fun ask(
        kind: Kind,
        clue: Clue,
        count: Int,
    ): String =
        when (clue) {
            Clue.PICTURE -> if (count == 2) "Encuentra dos ejemplares: ${n(kind).the}." else "Encuentra ${n(kind).a}."
            Clue.SILHOUETTE -> if (count == 2) "Encuentra los dos objetos con esta forma." else "Encuentra el objeto con esta forma."
            Clue.RIDDLE -> "Adivinanza: «${riddle(kind)}»"
        }

    override fun reveal(
        kind: Kind,
        clue: Clue,
    ): String =
        when (clue) {
            Clue.RIDDLE -> "La adivinanza habla de ${n(kind).a}."
            Clue.SILHOUETTE -> "Esta forma corresponde a ${n(kind).a}."
            Clue.PICTURE -> ""
        }

    override fun spot(
        kind: Kind,
        spot: Spot,
        side: Side,
    ): String {
        val n = n(kind)
        val the = n.the.capitalized()
        val where =
            when (spot) {
                Spot.HOOK -> "$the se ${n.g.number("cuelga", "cuelgan")} de los ganchos, bajo los toldos"
                Spot.TABLE -> "$the se ${n.g.number("pone", "ponen")} en las mesas y estantes de los puestos"
                Spot.GROUND -> "$the se ${n.g.number("deja", "dejan")} en el suelo, en el pasillo"
            }
        val look =
            when (side) {
                Side.START -> "al principio del mercado, a la izquierda"
                Side.MIDDLE -> "hacia el centro del mercado"
                Side.END -> "hacia el final del mercado, a la derecha"
            }
        return "$where: mira $look."
    }

    override fun verdict(
        found: Int,
        helped: Boolean,
        misses: Int,
    ): String {
        val objects = if (found == 1) "1 objeto encontrado" else "$found objetos encontrados"
        val how =
            when {
                helped -> "con la ayuda de Babou"
                misses == 0 -> "sin un solo fallo"
                misses == 1 -> "con un solo fallo"
                else -> "con $misses fallos"
            }
        return "Lista completa: $objects, $how."
    }

    private val NOUNS: Map<Kind, Gendered> =
        mapOf(
            Kind.MANGUE to Gendered("el mango", "un mango", M),
            Kind.ANANAS to Gendered("la piña", "una piña", F),
            Kind.BANANES to Gendered("el racimo de plátanos", "un racimo de plátanos", M),
            Kind.PASTEQUE to Gendered("la sandía", "una sandía", F),
            Kind.COCO to Gendered("el coco", "un coco", M),
            Kind.PAGNE to Gendered("el rollo de tela africana", "un rollo de tela africana", M),
            Kind.BOBINE to Gendered("el carrete de hilo", "un carrete de hilo", M),
            Kind.CISEAUX to Gendered("las tijeras", "unas tijeras", FP),
            Kind.CHAPEAU to Gendered("el sombrero de paja", "un sombrero de paja", M),
            Kind.SANDALES to Gendered("las sandalias", "unas sandalias", FP),
            Kind.CALEBASSE to Gendered("la calabaza", "una calabaza", F),
            Kind.LOUCHE to Gendered("el cucharón", "un cucharón", M),
            Kind.THEIERE to Gendered("la tetera", "una tetera", F),
            Kind.MORTIER to Gendered("el mortero con su mano", "un mortero con su mano", M),
            Kind.POISSON to Gendered("el pescado ahumado", "un pescado ahumado", M),
            Kind.CANARI to Gendered("la vasija de barro", "una vasija de barro", F),
            Kind.DJEMBE to Gendered("el yembé", "un yembé", M),
            Kind.PANIER to Gendered("la cesta trenzada", "una cesta trenzada", F),
            Kind.COLLIER to Gendered("el collar de cuentas", "un collar de cuentas", M),
            Kind.EVENTAIL to Gendered("el abanico", "un abanico", M),
            Kind.RADIO to Gendered("la radio", "una radio", F),
            Kind.LANTERNE to Gendered("el farol de queroseno", "un farol de queroseno", M),
            Kind.REVEIL to Gendered("el despertador", "un despertador", M),
            Kind.LUNETTES to Gendered("las gafas", "unas gafas", FP),
            Kind.CLE to Gendered("la llave grande", "una llave grande", F),
            Kind.CADENAS to Gendered("el candado", "un candado", M),
            Kind.TELEPHONE to Gendered("el teléfono viejo", "un teléfono viejo", M),
            Kind.BALLON to Gendered("el balón", "un balón", M),
        )

    private val RIDDLES: Map<Kind, String> =
        mapOf(
            Kind.MANGUE to "Naranja por dentro, con un hueso grande y plano; me pelan para morderme.",
            Kind.ANANAS to "Llevo una corona de hojas, pero no soy rey.",
            Kind.BANANES to "Colgamos todos juntos, y nos pelan uno a uno.",
            Kind.PASTEQUE to "Verde por fuera, roja por dentro, llena de pepitas negras.",
            Kind.COCO to "Duro y peludo por fuera, tengo leche por dentro.",
            Kind.PAGNE to "Enrollado en la mesa, me desenrollan para coser un traje de fiesta.",
            Kind.BOBINE to "Me tiran del hilo y nunca me enfado.",
            Kind.CISEAUX to "Dos hojas que solo cortan juntas.",
            Kind.CHAPEAU to "Trenzado de paja, te doy sombra en la cabeza.",
            Kind.SANDALES to "Siempre de dos en dos, nos llevas en los pies.",
            Kind.CALEBASSE to "Crezco en el campo y luego me parten en dos para servir de cuenco.",
            Kind.LOUCHE to "Brazo largo y gran hueco: sirvo la salsa.",
            Kind.THEIERE to "Tengo pico pero no hablo; sirvo el té desde muy alto.",
            Kind.MORTIER to "Me golpean con un palo para machacar el mijo o el chile.",
            Kind.POISSON to "Nadé, y luego me secaron al humo.",
            Kind.CANARI to "Con mi barriga de barro cocido, guardo el agua bien fresquita.",
            Kind.DJEMBE to "Me golpean y no lloro: hago bailar.",
            Kind.PANIER to "Trenzada con fibras, tengo un asa para ir al mercado.",
            Kind.COLLIER to "Cuentas ensartadas, doy la vuelta al cuello.",
            Kind.EVENTAIL to "Cuando hace calor, me agitan para hacer aire.",
            Kind.RADIO to "Con mi antena, canto y doy las noticias.",
            Kind.LANTERNE to "Una llama dentro de un cristal: alumbro cuando se va la luz.",
            Kind.REVEIL to "Tengo dos agujas y sueno por la mañana.",
            Kind.LUNETTES to "Dos cristales sobre la nariz, para leer mejor.",
            Kind.CLE to "No abro la boca, abro las puertas.",
            Kind.CADENAS to "Cierro sin ser una puerta, y necesito una llave.",
            Kind.TELEPHONE to "Tengo teclas, y sueno cuando te llaman.",
            Kind.BALLON to "Redondo del todo, me dan patadas en el patio.",
        )
}
