package dev.kevin.kevbazar.domain.text.lang

import dev.kevin.kevbazar.domain.model.Clue
import dev.kevin.kevbazar.domain.model.Kind
import dev.kevin.kevbazar.domain.model.Spot
import dev.kevin.kevbazar.domain.text.Side
import dev.kevin.kevbazar.domain.text.Voice

/** Babou in English. */
object English : Voice() {
    /** A name with its definite (“the mango”) and indefinite (“a mango”, “a pair of scissors”) forms. */
    private class N(
        val the: String,
        val a: String,
        val plural: Boolean = false,
    )

    private fun n(kind: Kind): N = checkNotNull(NOUNS[kind])

    override fun name(kind: Kind): String = n(kind).the

    override fun riddle(kind: Kind): String = checkNotNull(RIDDLES[kind])

    override val known = "Already in your basket!"
    override val zone = "Babou has sniffed out the area: search inside the circle. The closer you get, the redder he turns."
    override val masked = "Only a bit is sticking out: look behind the passers-by, the sacks and the hanging cloths."
    override val camouflage = "Its colours blend into the stall: trust its shape."

    private val cheers = listOf("Well spotted: %s!", "Snapped up: %s!", "In the basket: %s!", "Found it: %s!")

    override fun found(
        kind: Kind,
        cheer: Int,
    ): String = cheers[cheer % cheers.size].replace("%s", n(kind).the)

    override fun half(kind: Kind): String {
        val n = n(kind)
        return "One of two! ${n.the.capitalized()} ${if (n.plural) "come" else "comes"} in twos here: find the other one."
    }

    override fun missed(decoy: Kind?): String = decoy?.let { "That's ${n(it).a}: not on your list." } ?: "Nothing to pick up here."

    override fun slips(left: Int): String =
        if (left == 1) "Careful: one more miss and the stallholder packs everything away." else "$left more misses allowed."

    override fun lost(patience: Int): String =
        "$patience random taps: the stallholder is packing up. Search with your eyes first, then tap. " +
            "Your finds stay in your basket."

    override fun ask(
        kind: Kind,
        clue: Clue,
        count: Int,
    ): String =
        when (clue) {
            Clue.PICTURE -> if (count == 2) "Find two of them: ${n(kind).the}." else "Find ${n(kind).a}."
            Clue.SILHOUETTE -> if (count == 2) "Find the two objects with this shape." else "Find the object with this shape."
            Clue.RIDDLE -> "Riddle: “${riddle(kind)}”"
        }

    override fun reveal(
        kind: Kind,
        clue: Clue,
    ): String =
        when (clue) {
            Clue.RIDDLE -> "The riddle is about ${n(kind).a}."
            Clue.SILHOUETTE -> "This shape is ${n(kind).a}."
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
                Spot.HOOK -> "You'll find $the hanging from the hooks under the awnings"
                Spot.TABLE -> "You'll find $the on the tables and shelves of the stalls"
                Spot.GROUND -> "You'll find $the on the ground, in the aisle"
            }
        val look =
            when (side) {
                Side.START -> "at the start of the market, on the left"
                Side.MIDDLE -> "around the middle of the market"
                Side.END -> "towards the far end of the market, on the right"
            }
        return "$where: look $look."
    }

    override fun verdict(
        found: Int,
        helped: Boolean,
        misses: Int,
    ): String {
        val objects = if (found == 1) "1 item found" else "$found items found"
        val how =
            when {
                helped -> "with Babou's help"
                misses == 0 -> "without a single miss"
                misses == 1 -> "with just one miss"
                else -> "with $misses misses"
            }
        return "List complete: $objects, $how."
    }

    private val NOUNS: Map<Kind, N> =
        mapOf(
            Kind.MANGUE to N("the mango", "a mango"),
            Kind.ANANAS to N("the pineapple", "a pineapple"),
            Kind.BANANES to N("the bunch of bananas", "a bunch of bananas"),
            Kind.PASTEQUE to N("the watermelon", "a watermelon"),
            Kind.COCO to N("the coconut", "a coconut"),
            Kind.PAGNE to N("the roll of wax-print fabric", "a roll of wax-print fabric"),
            Kind.BOBINE to N("the spool of thread", "a spool of thread"),
            Kind.CISEAUX to N("the scissors", "a pair of scissors", plural = true),
            Kind.CHAPEAU to N("the straw hat", "a straw hat"),
            Kind.SANDALES to N("the sandals", "a pair of sandals", plural = true),
            Kind.CALEBASSE to N("the calabash", "a calabash"),
            Kind.LOUCHE to N("the ladle", "a ladle"),
            Kind.THEIERE to N("the teapot", "a teapot"),
            Kind.MORTIER to N("the mortar and pestle", "a mortar and pestle"),
            Kind.POISSON to N("the smoked fish", "a smoked fish"),
            Kind.CANARI to N("the clay jar", "a clay jar"),
            Kind.DJEMBE to N("the djembe", "a djembe"),
            Kind.PANIER to N("the woven basket", "a woven basket"),
            Kind.COLLIER to N("the bead necklace", "a bead necklace"),
            Kind.EVENTAIL to N("the hand fan", "a hand fan"),
            Kind.RADIO to N("the radio", "a radio"),
            Kind.LANTERNE to N("the storm lantern", "a storm lantern"),
            Kind.REVEIL to N("the alarm clock", "an alarm clock"),
            Kind.LUNETTES to N("the glasses", "a pair of glasses", plural = true),
            Kind.CLE to N("the big key", "a big key"),
            Kind.CADENAS to N("the padlock", "a padlock"),
            Kind.TELEPHONE to N("the old telephone", "an old telephone"),
            Kind.BALLON to N("the ball", "a ball"),
        )

    private val RIDDLES: Map<Kind, String> =
        mapOf(
            Kind.MANGUE to "Orange inside, with a big flat stone; peel me before you bite.",
            Kind.ANANAS to "I wear a crown of leaves, but I'm no king.",
            Kind.BANANES to "We hang together in a cluster, and you peel us one by one.",
            Kind.PASTEQUE to "Green outside, red inside, full of black seeds.",
            Kind.COCO to "Hard and hairy outside, I have milk inside.",
            Kind.PAGNE to "Rolled up on the table, I'm unrolled to sew a party outfit.",
            Kind.BOBINE to "Pull my line as much as you like, I never lose my temper.",
            Kind.CISEAUX to "Two blades that only cut together.",
            Kind.CHAPEAU to "Woven from dry stalks, I keep your head in the shade.",
            Kind.SANDALES to "Always in twos, you wear us on your feet.",
            Kind.CALEBASSE to "I grow in the field, then I'm cut in half to serve as a bowl.",
            Kind.LOUCHE to "Long handle, deep scoop: I serve the sauce.",
            Kind.THEIERE to "I have a spout but I never speak; I pour from up high.",
            Kind.MORTIER to "I get pounded with a stick to crush millet or chilli.",
            Kind.POISSON to "I used to swim, then I dried in the smoke.",
            Kind.CANARI to "With a belly of baked earth, I keep the water nice and cool.",
            Kind.DJEMBE to "You beat me and I don't cry: I make people dance.",
            Kind.PANIER to "Woven from fibres, I have a handle for going to market.",
            Kind.COLLIER to "Beads on a string, I go all the way round your neck.",
            Kind.EVENTAIL to "When it's hot, you wave me to make a breeze.",
            Kind.RADIO to "With my antenna, I sing and bring you the news.",
            Kind.LANTERNE to "A flame behind glass: I shine when the power is cut.",
            Kind.REVEIL to "I have two hands and I ring in the morning.",
            Kind.LUNETTES to "Two lenses resting on your nose, to help you read.",
            Kind.CLE to "I don't open my mouth, I open doors.",
            Kind.CADENAS to "I lock things without being a door, and I need a key.",
            Kind.TELEPHONE to "I have buttons, and I ring when someone calls you.",
            Kind.BALLON to "Perfectly round, I get kicked around the yard.",
        )
}
