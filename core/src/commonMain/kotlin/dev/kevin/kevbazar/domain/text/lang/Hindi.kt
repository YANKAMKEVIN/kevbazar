package dev.kevin.kevbazar.domain.text.lang

import dev.kevin.kevbazar.domain.model.Clue
import dev.kevin.kevbazar.domain.model.Kind
import dev.kevin.kevbazar.domain.model.Spot
import dev.kevin.kevbazar.domain.text.Side
import dev.kevin.kevbazar.domain.text.Voice

/**
 * बाबू हिंदी में। संज्ञा हमेशा मूल रूप में आती है (परसर्ग के बिना), ताकि तिर्यक रूप और लिंग-मेल
 * की गड़बड़ी न हो; बहुवचन संज्ञा के लिए क्रिया « हैं » होती है।
 */
object Hindi : Voice() {
    private class N(
        val name: String,
        val plural: Boolean = false,
    )

    private fun n(kind: Kind): N = checkNotNull(NOUNS[kind])

    override fun name(kind: Kind): String = n(kind).name

    override fun riddle(kind: Kind): String = checkNotNull(RIDDLES[kind])

    override val known = "यह तो पहले से आपकी टोकरी में है!"
    override val zone = "बाबू ने जगह सूँघ ली है: घेरे के अंदर ढूँढिए। आप जितना पास जाएँगे, वह उतना लाल होगा।"
    override val masked = "बस एक कोना दिख रहा है: राहगीरों, बोरों और कपड़ों के पीछे देखिए।"
    override val camouflage = "इसके रंग दुकान में घुल-मिल गए हैं: इसके आकार पर भरोसा कीजिए।"

    private val cheers = listOf("क्या नज़र है: %s!", "बढ़िया खोज: %s!", "टोकरी में: %s!", "शाबाश: %s!")

    override fun found(
        kind: Kind,
        cheer: Int,
    ): String = cheers[cheer % cheers.size].replace("%s", n(kind).name)

    override fun half(kind: Kind): String = "दो में से एक! एक और ढूँढिए: ${n(kind).name}।"

    override fun missed(decoy: Kind?): String =
        decoy?.let {
            val n = n(it)
            if (n.plural) "ये तो ${n.name} हैं: आपकी सूची में नहीं।" else "यह तो ${n.name} है: आपकी सूची में नहीं।"
        } ?: "यहाँ लेने लायक कुछ नहीं है।"

    override fun slips(left: Int): String =
        if (left == 1) "सावधान: एक और चूक, और दुकानदार सब समेट लेगा।" else "अभी $left चूकें और चल सकती हैं।"

    override fun lost(patience: Int): String =
        "$patience बार अंदाज़े से छुआ: दुकानदार अपनी दुकान समेट रहा है। पहले आँखों से ढूँढिए, फिर छुइए। " +
            "जो मिल चुका है, वह टोकरी में ही रहेगा।"

    override fun ask(
        kind: Kind,
        clue: Clue,
        count: Int,
    ): String =
        when (clue) {
            Clue.PICTURE -> if (count == 2) "ऐसी दो चीज़ें ढूँढिए: ${n(kind).name}।" else "${n(kind).name} ढूँढिए।"
            Clue.SILHOUETTE -> if (count == 2) "इस आकार की दो चीज़ें ढूँढिए।" else "इस आकार की चीज़ ढूँढिए।"
            Clue.RIDDLE -> "पहेली: “${riddle(kind)}”"
        }

    override fun reveal(
        kind: Kind,
        clue: Clue,
    ): String =
        when (clue) {
            Clue.RIDDLE -> "पहेली का जवाब: ${n(kind).name}।"
            Clue.SILHOUETTE -> "यह आकार है: ${n(kind).name}।"
            Clue.PICTURE -> ""
        }

    override fun spot(
        kind: Kind,
        spot: Spot,
        side: Side,
    ): String {
        val name = n(kind).name
        val where =
            when (spot) {
                Spot.HOOK -> "$name: ऐसी चीज़ें छज्जों के नीचे हुकों पर टँगी रहती हैं।"
                Spot.TABLE -> "$name: ऐसी चीज़ें दुकानों की मेज़ों और अलमारियों पर रखी रहती हैं।"
                Spot.GROUND -> "$name: ऐसी चीज़ें गलियारे में ज़मीन पर रखी रहती हैं।"
            }
        val look =
            when (side) {
                Side.START -> "बाज़ार की शुरुआत में, बाईं ओर देखिए।"
                Side.MIDDLE -> "बाज़ार के बीच में देखिए।"
                Side.END -> "बाज़ार के आख़िरी छोर पर, दाईं ओर देखिए।"
            }
        return "$where $look"
    }

    override fun verdict(
        found: Int,
        helped: Boolean,
        misses: Int,
    ): String {
        val objects = if (found == 1) "1 चीज़ मिली" else "$found चीज़ें मिलीं"
        val how =
            when {
                helped -> "बाबू की मदद से"
                misses == 0 -> "एक भी चूक के बिना"
                misses == 1 -> "बस एक चूक के साथ"
                else -> "$misses चूकों के साथ"
            }
        return "सूची पूरी: $objects, $how।"
    }

    private val NOUNS: Map<Kind, N> =
        mapOf(
            Kind.MANGUE to N("आम"),
            Kind.ANANAS to N("अनानास"),
            Kind.BANANES to N("केले का गुच्छा"),
            Kind.PASTEQUE to N("तरबूज़"),
            Kind.COCO to N("नारियल"),
            Kind.PAGNE to N("अफ़्रीकी कपड़े का थान"),
            Kind.BOBINE to N("धागे की रील"),
            Kind.CISEAUX to N("कैंची"),
            Kind.CHAPEAU to N("तिनकों की टोपी"),
            Kind.SANDALES to N("सैंडल", plural = true),
            Kind.CALEBASSE to N("तुंबा"),
            Kind.LOUCHE to N("करछी"),
            Kind.THEIERE to N("चायदानी"),
            Kind.MORTIER to N("ओखली और मूसल", plural = true),
            Kind.POISSON to N("धुएँ में सुखाई मछली"),
            Kind.CANARI to N("मिट्टी का घड़ा"),
            Kind.DJEMBE to N("जेम्बे ढोल"),
            Kind.PANIER to N("बुनी हुई टोकरी"),
            Kind.COLLIER to N("मोतियों का हार"),
            Kind.EVENTAIL to N("हाथ का पंखा"),
            Kind.RADIO to N("रेडियो"),
            Kind.LANTERNE to N("लालटेन"),
            Kind.REVEIL to N("अलार्म घड़ी"),
            Kind.LUNETTES to N("चश्मा"),
            Kind.CLE to N("बड़ी चाबी"),
            Kind.CADENAS to N("ताला"),
            Kind.TELEPHONE to N("पुराना टेलीफ़ोन"),
            Kind.BALLON to N("गेंद"),
        )

    private val RIDDLES: Map<Kind, String> =
        mapOf(
            Kind.MANGUE to "अंदर से नारंगी, बड़ी चपटी गुठली; छीलकर मुझे खाते हैं।",
            Kind.ANANAS to "पत्तों का ताज पहनता हूँ, पर राजा नहीं हूँ।",
            Kind.BANANES to "हम गुच्छे में साथ लटकते हैं, और एक-एक कर छीले जाते हैं।",
            Kind.PASTEQUE to "बाहर से हरा, अंदर से लाल, काले बीजों से भरा।",
            Kind.COCO to "बाहर से सख़्त और रेशेदार, अंदर मीठा पानी।",
            Kind.PAGNE to "मेज़ पर लिपटा रहता हूँ, खोलकर मुझसे त्योहार के कपड़े सिलते हैं।",
            Kind.BOBINE to "सब मेरा धागा खींचते हैं, फिर भी मैं कभी नाराज़ नहीं होती।",
            Kind.CISEAUX to "दो धारें, जो साथ मिलकर ही काटती हैं।",
            Kind.CHAPEAU to "तिनकों से बुनी, मैं आपके सिर पर छाँव करती हूँ।",
            Kind.SANDALES to "हमेशा जोड़ी में, हमें पैरों में पहनते हैं।",
            Kind.CALEBASSE to "खेत में उगता हूँ, फिर आधा काटकर मुझसे कटोरा बना लेते हैं।",
            Kind.LOUCHE to "लंबा हत्था, गहरा पेट: मैं तरी परोसती हूँ।",
            Kind.THEIERE to "मेरी टोंटी है पर मैं बोलती नहीं; ऊँचाई से चाय उँडेलती हूँ।",
            Kind.MORTIER to "डंडे से मुझे कूटते हैं, बाजरा या मिर्च पीसने के लिए।",
            Kind.POISSON to "मैं पानी में तैरती थी, फिर धुएँ में सूखी।",
            Kind.CANARI to "पकी मिट्टी का पेट, पानी को ठंडा रखता हूँ।",
            Kind.DJEMBE to "मुझे पीटते हैं पर मैं रोता नहीं: मैं सबको नचाता हूँ।",
            Kind.PANIER to "रेशों से बुनी, मेरे हत्थे को पकड़कर बाज़ार जाते हैं।",
            Kind.COLLIER to "पिरोए हुए मोती, मैं गले के चारों ओर रहता हूँ।",
            Kind.EVENTAIL to "गर्मी में मुझे झलते हैं, ताकि हवा लगे।",
            Kind.RADIO to "अपने एंटीना से मैं गाता हूँ और ख़बरें सुनाता हूँ।",
            Kind.LANTERNE to "काँच में एक लौ: बिजली जाने पर मैं रोशनी करती हूँ।",
            Kind.REVEIL to "मेरी दो सुइयाँ हैं और मैं सुबह बजती हूँ।",
            Kind.LUNETTES to "नाक पर टिके दो शीशे, अच्छे से पढ़ने के लिए।",
            Kind.CLE to "मैं मुँह नहीं खोलती, दरवाज़े खोलती हूँ।",
            Kind.CADENAS to "दरवाज़ा नहीं हूँ, फिर भी बंद करता हूँ, और मुझे चाबी चाहिए।",
            Kind.TELEPHONE to "मुझमें बटन हैं, और जब कोई आपको बुलाता है, मैं बजता हूँ।",
            Kind.BALLON to "एकदम गोल, आँगन में मुझे ठोकरें लगाते हैं।",
        )
}
