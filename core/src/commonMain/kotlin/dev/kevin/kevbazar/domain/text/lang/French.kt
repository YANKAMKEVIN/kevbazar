package dev.kevin.kevbazar.domain.text.lang

import dev.kevin.kevbazar.domain.model.Clue
import dev.kevin.kevbazar.domain.model.Kind
import dev.kevin.kevbazar.domain.model.Spot
import dev.kevin.kevbazar.domain.text.Side
import dev.kevin.kevbazar.domain.text.Voice

/** Babou en français, la langue d'origine. */
object French : Voice() {
    /** Un nom avec son article défini (« la mangue ») et indéfini (« une mangue »). */
    private class N(
        val the: String,
        val a: String,
    ) {
        val plural: Boolean get() = the.startsWith("les ")

        /** « de une mangue » → « d'une mangue », « de des ciseaux » → « des ciseaux ». */
        val ofA: String
            get() =
                when {
                    a.startsWith("des ") -> a
                    a.first().lowercaseChar() in "aeiouyéh" -> "d'$a"
                    else -> "de $a"
                }
    }

    private fun n(kind: Kind): N = checkNotNull(NOUNS[kind])

    override fun name(kind: Kind): String = n(kind).the

    override fun riddle(kind: Kind): String = checkNotNull(RIDDLES[kind])

    override val known = "Déjà dans ton panier !"
    override val zone = "Babou a flairé la zone : cherche dans le cercle. Plus tu t'approches, plus il rougit."
    override val masked = "Un bout seulement dépasse : regarde derrière les passants, les sacs et les pagnes."
    override val camouflage = "Ses couleurs se fondent dans l'étal : fie-toi à sa forme."

    private val cheers = listOf("Bien vu : %s !", "Chiné : %s !", "Dans le panier : %s !", "Trouvé : %s !")

    override fun found(
        kind: Kind,
        cheer: Int,
    ): String = cheers[cheer % cheers.size].replace("%s", n(kind).the)

    override fun half(kind: Kind): String {
        val n = n(kind)
        return "Un sur deux ! ${n.the.capitalized()} ${if (n.plural) "vont" else "va"} par paire : cherche l'autre."
    }

    override fun missed(decoy: Kind?): String = decoy?.let { "Ça, c'est ${n(it).a} : pas sur ta liste." } ?: "Rien à chiner ici."

    override fun slips(left: Int): String =
        if (left == 1) "Attention : encore un raté et le vendeur range tout." else "Encore $left ratés permis."

    override fun lost(patience: Int): String =
        "$patience touchers au hasard : le vendeur range son étal. Cherche d'abord des yeux, touche ensuite. " +
            "Tes trouvailles restent dans ton panier."

    override fun ask(
        kind: Kind,
        clue: Clue,
        count: Int,
    ): String =
        when (clue) {
            Clue.PICTURE -> if (count == 2) "Trouve deux exemplaires : ${n(kind).the}." else "Trouve ${n(kind).a}."
            Clue.SILHOUETTE -> if (count == 2) "Trouve les deux objets qui ont cette forme." else "Trouve l'objet qui a cette forme."
            Clue.RIDDLE -> "Énigme : « ${riddle(kind)} »"
        }

    override fun reveal(
        kind: Kind,
        clue: Clue,
    ): String =
        when (clue) {
            Clue.RIDDLE -> "L'énigme parle ${n(kind).ofA}."
            Clue.SILHOUETTE -> "Cette forme, c'est ${n(kind).a}."
            Clue.PICTURE -> ""
        }

    override fun spot(
        kind: Kind,
        spot: Spot,
        side: Side,
    ): String {
        val the = n(kind).the
        val where =
            when (spot) {
                Spot.HOOK -> "On suspend $the aux crochets, sous les auvents"
                Spot.TABLE -> "On range $the sur les tables et les étagères des étals"
                Spot.GROUND -> "On pose $the par terre, dans l'allée"
            }
        val look =
            when (side) {
                Side.START -> "au début du marché, à gauche"
                Side.MIDDLE -> "vers le milieu du marché"
                Side.END -> "vers le bout du marché, à droite"
            }
        return "$where : regarde $look."
    }

    override fun verdict(
        found: Int,
        helped: Boolean,
        misses: Int,
    ): String {
        val objects = if (found == 1) "1 objet chiné" else "$found objets chinés"
        val how =
            when {
                helped -> "avec l'aide de Babou"
                misses == 0 -> "sans un seul raté"
                misses == 1 -> "avec un seul raté"
                else -> "avec $misses ratés"
            }
        return "Liste complète : $objects, $how."
    }

    private val NOUNS: Map<Kind, N> =
        mapOf(
            Kind.MANGUE to N("la mangue", "une mangue"),
            Kind.ANANAS to N("l'ananas", "un ananas"),
            Kind.BANANES to N("le régime de bananes", "un régime de bananes"),
            Kind.PASTEQUE to N("la pastèque", "une pastèque"),
            Kind.COCO to N("la noix de coco", "une noix de coco"),
            Kind.PAGNE to N("le rouleau de pagne", "un rouleau de pagne"),
            Kind.BOBINE to N("la bobine de fil", "une bobine de fil"),
            Kind.CISEAUX to N("les ciseaux", "des ciseaux"),
            Kind.CHAPEAU to N("le chapeau de paille", "un chapeau de paille"),
            Kind.SANDALES to N("les sandales", "des sandales"),
            Kind.CALEBASSE to N("la calebasse", "une calebasse"),
            Kind.LOUCHE to N("la louche", "une louche"),
            Kind.THEIERE to N("la théière", "une théière"),
            Kind.MORTIER to N("le mortier et son pilon", "un mortier et son pilon"),
            Kind.POISSON to N("le poisson fumé", "un poisson fumé"),
            Kind.CANARI to N("la jarre en terre", "une jarre en terre"),
            Kind.DJEMBE to N("le djembé", "un djembé"),
            Kind.PANIER to N("le panier tressé", "un panier tressé"),
            Kind.COLLIER to N("le collier de perles", "un collier de perles"),
            Kind.EVENTAIL to N("l'éventail", "un éventail"),
            Kind.RADIO to N("la radio", "une radio"),
            Kind.LANTERNE to N("la lampe-tempête", "une lampe-tempête"),
            Kind.REVEIL to N("le réveil", "un réveil"),
            Kind.LUNETTES to N("les lunettes", "des lunettes"),
            Kind.CLE to N("la grosse clé", "une grosse clé"),
            Kind.CADENAS to N("le cadenas", "un cadenas"),
            Kind.TELEPHONE to N("le vieux téléphone", "un vieux téléphone"),
            Kind.BALLON to N("le ballon", "un ballon"),
        )

    private val RIDDLES: Map<Kind, String> =
        mapOf(
            Kind.MANGUE to "Orange dedans, j'ai un gros noyau plat ; on me pèle pour me croquer.",
            Kind.ANANAS to "J'ai une couronne de feuilles, mais je ne suis pas roi.",
            Kind.BANANES to "Nous pendons ensemble en grappe, et l'on nous pèle une à une.",
            Kind.PASTEQUE to "Verte dehors, rouge dedans, pleine de pépins noirs.",
            Kind.COCO to "Dure et poilue dehors, j'ai du lait dedans.",
            Kind.PAGNE to "Roulé sur la table, on me déroule pour coudre une tenue de fête.",
            Kind.BOBINE to "On me tire le fil sans jamais me fâcher.",
            Kind.CISEAUX to "Deux lames qui ne coupent qu'ensemble.",
            Kind.CHAPEAU to "Tressé de paille, je garde ta tête à l'ombre.",
            Kind.SANDALES to "Toujours par deux, on nous porte aux pieds.",
            Kind.CALEBASSE to "Je pousse au champ, puis on me coupe en deux pour servir de bol.",
            Kind.LOUCHE to "Long manche, grand creux : je sers la sauce.",
            Kind.THEIERE to "J'ai un bec mais je ne parle pas ; je verse le thé de très haut.",
            Kind.MORTIER to "On me frappe avec un bâton pour piler le mil ou le piment.",
            Kind.POISSON to "J'ai nagé, puis j'ai séché à la fumée.",
            Kind.CANARI to "Ventre de terre cuite, je garde l'eau bien fraîche.",
            Kind.DJEMBE to "On me frappe et je ne pleure pas : je fais danser.",
            Kind.PANIER to "Tressé de fibres, j'ai une anse pour aller au marché.",
            Kind.COLLIER to "Des perles enfilées, je fais le tour du cou.",
            Kind.EVENTAIL to "Quand il fait chaud, on m'agite pour faire du vent.",
            Kind.RADIO to "Avec mon antenne, je chante et je donne les nouvelles.",
            Kind.LANTERNE to "Une flamme dans un verre : j'éclaire quand le courant est coupé.",
            Kind.REVEIL to "J'ai deux aiguilles et je sonne le matin.",
            Kind.LUNETTES to "Deux verres posés sur le nez, pour mieux lire.",
            Kind.CLE to "Je n'ouvre pas la bouche, j'ouvre les portes.",
            Kind.CADENAS to "Je ferme sans être une porte, et il me faut une clé.",
            Kind.TELEPHONE to "J'ai des touches, et je sonne quand on t'appelle.",
            Kind.BALLON to "Tout rond, on me tape du pied dans la cour.",
        )
}
