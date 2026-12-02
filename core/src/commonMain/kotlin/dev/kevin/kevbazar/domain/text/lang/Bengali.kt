package dev.kevin.kevbazar.domain.text.lang

import dev.kevin.kevbazar.domain.model.Clue
import dev.kevin.kevbazar.domain.model.Kind
import dev.kevin.kevbazar.domain.model.Spot
import dev.kevin.kevbazar.domain.text.Side
import dev.kevin.kevbazar.domain.text.Voice

/** বাবু বাংলায়। বাংলায় লিঙ্গভেদ নেই, তাই নাম সবসময় মূল রূপেই বসে। */
object Bengali : Voice() {
    private fun n(kind: Kind): String = checkNotNull(NOUNS[kind])

    override fun name(kind: Kind): String = n(kind)

    override fun riddle(kind: Kind): String = checkNotNull(RIDDLES[kind])

    override val known = "এটা তো আগেই আপনার ঝুড়িতে আছে!"
    override val zone = "বাবু জায়গাটা শুঁকে ফেলেছে: বৃত্তের ভেতরে খুঁজুন। যত কাছে যাবেন, সে তত লাল হবে।"
    override val masked = "শুধু একটুখানি দেখা যাচ্ছে: পথচারী, বস্তা আর কাপড়ের পেছনে দেখুন।"
    override val camouflage = "এর রং দোকানের সঙ্গে মিশে গেছে: আকার দেখে চিনুন।"

    private val cheers = listOf("দারুণ চোখ: %s!", "পাওয়া গেছে: %s!", "ঝুড়িতে: %s!", "সাবাশ: %s!")

    override fun found(
        kind: Kind,
        cheer: Int,
    ): String = cheers[cheer % cheers.size].replace("%s", n(kind))

    override fun half(kind: Kind): String = "দুটোর একটা! আরেকটা খুঁজুন: ${n(kind)}।"

    override fun missed(decoy: Kind?): String = decoy?.let { "এটা তো ${n(it)}: আপনার তালিকায় নেই।" } ?: "এখানে নেওয়ার মতো কিছু নেই।"

    override fun slips(left: Int): String =
        if (left == 1) "সাবধান: আর একটা ভুল হলেই দোকানি সব গুটিয়ে ফেলবে।" else "আর $left বার ভুল করা যাবে।"

    override fun lost(patience: Int): String =
        "আন্দাজে $patience বার ছোঁয়া: দোকানি দোকান গুটিয়ে নিচ্ছে। আগে চোখ দিয়ে খুঁজুন, তারপর ছুঁয়ে দেখুন। " +
            "যা পেয়েছেন, তা ঝুড়িতেই থাকবে।"

    override fun ask(
        kind: Kind,
        clue: Clue,
        count: Int,
    ): String =
        when (clue) {
            Clue.PICTURE -> if (count == 2) "দুটো খুঁজুন: ${n(kind)}।" else "${n(kind)} খুঁজুন।"
            Clue.SILHOUETTE -> if (count == 2) "এই আকারের দুটো জিনিস খুঁজুন।" else "এই আকারের জিনিসটা খুঁজুন।"
            Clue.RIDDLE -> "ধাঁধা: “${riddle(kind)}”"
        }

    override fun reveal(
        kind: Kind,
        clue: Clue,
    ): String =
        when (clue) {
            Clue.RIDDLE -> "ধাঁধার উত্তর: ${n(kind)}।"
            Clue.SILHOUETTE -> "এই আকারটা হলো: ${n(kind)}।"
            Clue.PICTURE -> ""
        }

    override fun spot(
        kind: Kind,
        spot: Spot,
        side: Side,
    ): String {
        val name = n(kind)
        val where =
            when (spot) {
                Spot.HOOK -> "$name সাধারণত ছাউনির নিচে হুকে ঝোলানো থাকে"
                Spot.TABLE -> "$name সাধারণত দোকানের টেবিল আর তাকে রাখা থাকে"
                Spot.GROUND -> "$name সাধারণত গলিপথে মাটিতে রাখা থাকে"
            }
        val look =
            when (side) {
                Side.START -> "বাজারের শুরুতে, বাঁ দিকে"
                Side.MIDDLE -> "বাজারের মাঝামাঝি"
                Side.END -> "বাজারের শেষ মাথায়, ডান দিকে"
            }
        return "$where: দেখুন $look।"
    }

    override fun verdict(
        found: Int,
        helped: Boolean,
        misses: Int,
    ): String {
        val how =
            when {
                helped -> "বাবুর সাহায্যে"
                misses == 0 -> "একটাও ভুল ছাড়া"
                misses == 1 -> "মাত্র একটা ভুলে"
                else -> "${misses}টি ভুলে"
            }
        return "তালিকা সম্পূর্ণ: ${found}টি জিনিস পাওয়া গেছে, $how।"
    }

    private val NOUNS: Map<Kind, String> =
        mapOf(
            Kind.MANGUE to "আম",
            Kind.ANANAS to "আনারস",
            Kind.BANANES to "কলার কাঁদি",
            Kind.PASTEQUE to "তরমুজ",
            Kind.COCO to "নারকেল",
            Kind.PAGNE to "আফ্রিকান কাপড়ের থান",
            Kind.BOBINE to "সুতোর রিল",
            Kind.CISEAUX to "কাঁচি",
            Kind.CHAPEAU to "খড়ের টুপি",
            Kind.SANDALES to "স্যান্ডেল",
            Kind.CALEBASSE to "লাউয়ের খোল",
            Kind.LOUCHE to "বড় হাতা",
            Kind.THEIERE to "চায়ের কেটলি",
            Kind.MORTIER to "হামানদিস্তা",
            Kind.POISSON to "ধোঁয়ায় শুকানো মাছ",
            Kind.CANARI to "মাটির কলসি",
            Kind.DJEMBE to "জেম্বে ঢোল",
            Kind.PANIER to "বোনা ঝুড়ি",
            Kind.COLLIER to "পুঁতির মালা",
            Kind.EVENTAIL to "হাতপাখা",
            Kind.RADIO to "রেডিও",
            Kind.LANTERNE to "হ্যারিকেন",
            Kind.REVEIL to "অ্যালার্ম ঘড়ি",
            Kind.LUNETTES to "চশমা",
            Kind.CLE to "বড় চাবি",
            Kind.CADENAS to "তালা",
            Kind.TELEPHONE to "পুরোনো টেলিফোন",
            Kind.BALLON to "বল",
        )

    private val RIDDLES: Map<Kind, String> =
        mapOf(
            Kind.MANGUE to "ভেতরে কমলা, বড় চ্যাপ্টা আঁটি; খোসা ছাড়িয়ে তবেই কামড় দিন।",
            Kind.ANANAS to "পাতার মুকুট পরি, তবু আমি রাজা নই।",
            Kind.BANANES to "আমরা থোকায় একসঙ্গে ঝুলি, আর একে একে খোসা ছাড়ানো হয়।",
            Kind.PASTEQUE to "বাইরে সবুজ, ভেতরে লাল, কালো বিচিতে ভরা।",
            Kind.COCO to "বাইরে শক্ত আর আঁশে ঢাকা, ভেতরে মিষ্টি জল।",
            Kind.PAGNE to "টেবিলে গুটিয়ে থাকি, আমায় খুলে উৎসবের পোশাক সেলাই হয়।",
            Kind.BOBINE to "সবাই আমার সুতো টানে, তবু আমি কখনো রাগ করি না।",
            Kind.CISEAUX to "দুটো ফলা, যারা একসঙ্গে ছাড়া কাটতে পারে না।",
            Kind.CHAPEAU to "খড়ে বোনা, আমি আপনার মাথায় ছায়া দিই।",
            Kind.SANDALES to "সবসময় জোড়ায় জোড়ায়, আমাদের পায়ে পরা হয়।",
            Kind.CALEBASSE to "মাঠে জন্মাই, তারপর আমায় দুভাগ করে বাটি বানানো হয়।",
            Kind.LOUCHE to "লম্বা হাতল, গভীর খোল: আমি ঝোল পরিবেশন করি।",
            Kind.THEIERE to "আমার নল আছে কিন্তু কথা বলি না; উঁচু থেকে চা ঢালি।",
            Kind.MORTIER to "আমায় পিটিয়ে বাজরা বা লঙ্কা গুঁড়ো করা হয়।",
            Kind.POISSON to "আমি সাঁতার কাটতাম, তারপর ধোঁয়ায় শুকিয়েছি।",
            Kind.CANARI to "পোড়া মাটির পেট, জল ঠান্ডা রাখি।",
            Kind.DJEMBE to "আমায় পেটায়, তবু কাঁদি না: সবাইকে নাচাই।",
            Kind.PANIER to "আঁশ দিয়ে বোনা, হাতল ধরে আমায় বাজারে নিয়ে যায়।",
            Kind.COLLIER to "গাঁথা পুঁতি, আমি গলা ঘিরে থাকি।",
            Kind.EVENTAIL to "গরমে আমায় নেড়ে হাওয়া খায়।",
            Kind.RADIO to "আমার অ্যান্টেনা দিয়ে আমি গান গাই আর খবর শোনাই।",
            Kind.LANTERNE to "কাচের ভেতর একটা শিখা: কারেন্ট গেলে আমি আলো দিই।",
            Kind.REVEIL to "আমার দুটো কাঁটা, আর আমি সকালে বাজি।",
            Kind.LUNETTES to "নাকের ওপর দুটো কাচ, ভালো করে পড়ার জন্য।",
            Kind.CLE to "আমি মুখ খুলি না, দরজা খুলি।",
            Kind.CADENAS to "দরজা নই, তবু বন্ধ করি, আর আমার চাবি লাগে।",
            Kind.TELEPHONE to "আমার গায়ে বোতাম, কেউ আপনাকে ডাকলে আমি বেজে উঠি।",
            Kind.BALLON to "একদম গোল, উঠোনে আমায় লাথি মারা হয়।",
        )
}
