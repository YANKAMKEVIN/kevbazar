package dev.kevin.kevbazar.domain.text.lang

import dev.kevin.kevbazar.domain.model.Clue
import dev.kevin.kevbazar.domain.model.Kind
import dev.kevin.kevbazar.domain.model.Spot
import dev.kevin.kevbazar.domain.text.Side
import dev.kevin.kevbazar.domain.text.Voice

/** بابو بالعربية. الأفعال بصيغة المتكلمين (« نعلّق ») كي لا تتغير مع جنس الاسم؛ « هذا/هذه » تتبع جنسه. */
object Arabic : Voice() {
    /** اسم الشيء معرّفًا ([the]) ونكرة ([a])، وجنسه. */
    private class N(
        val the: String,
        val a: String,
        val feminine: Boolean,
    )

    private fun n(kind: Kind): N = checkNotNull(NOUNS[kind])

    override fun name(kind: Kind): String = n(kind).the

    override fun riddle(kind: Kind): String = checkNotNull(RIDDLES[kind])

    override val known = "إنه في سلتك بالفعل!"
    override val zone = "شمّ بابو المكان: ابحث داخل الدائرة. كلما اقتربت، ازداد احمرارًا."
    override val masked = "لا يظهر منه إلا طرف صغير: انظر خلف المارة والأكياس والأقمشة."
    override val camouflage = "ألوانه تذوب في ألوان البسطة: اعتمد على شكله."

    private val cheers = listOf("عين ثاقبة: %s!", "غنيمة: %s!", "إلى السلة: %s!", "أحسنت: %s!")

    /** [n] مرة، بصيغة العدد الصحيحة. */
    private fun times(n: Int): String = ArabicForms("$n مرة", "مرة واحدة", "مرتين", "$n مرات", "$n مرة", "$n مرة").of(n)

    override fun found(
        kind: Kind,
        cheer: Int,
    ): String = cheers[cheer % cheers.size].replace("%s", n(kind).the)

    override fun half(kind: Kind): String = "واحد من اثنين! ابحث عن القطعة الثانية: ${n(kind).the}."

    override fun missed(decoy: Kind?): String =
        decoy?.let {
            val n = n(it)
            if (n.feminine) "هذه ${n.a}، وليست في قائمتك." else "هذا ${n.a}، وليس في قائمتك."
        } ?: "لا شيء هنا يستحق الأخذ."

    override fun slips(left: Int): String =
        when (left) {
            1 -> "انتبه: خطأ واحد آخر ويجمع البائع كل شيء."
            2 -> "يمكنك أن تخطئ مرتين أخريين."
            else -> "يمكنك أن تخطئ ${times(left)} أخرى."
        }

    override fun lost(patience: Int): String =
        "لمستَ عشوائيًا ${times(patience)}: البائع يجمع بسطته. ابحث بعينيك أولًا، ثم المس. " +
            "ما وجدته يبقى في سلتك."

    override fun ask(
        kind: Kind,
        clue: Clue,
        count: Int,
    ): String =
        when (clue) {
            Clue.PICTURE -> if (count == 2) "ابحث عن قطعتين: ${n(kind).the}." else "ابحث عن ${n(kind).a}."
            Clue.SILHOUETTE -> if (count == 2) "ابحث عن الشيئين اللذين لهما هذا الشكل." else "ابحث عن الشيء الذي له هذا الشكل."
            Clue.RIDDLE -> "لغز: «${riddle(kind)}»"
        }

    override fun reveal(
        kind: Kind,
        clue: Clue,
    ): String =
        when (clue) {
            Clue.RIDDLE -> "اللغز يتحدث عن ${n(kind).a}."
            Clue.SILHOUETTE -> "هذا الشكل هو ${n(kind).a}."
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
                Spot.HOOK -> "نعلّق $the على الخطاطيف تحت المظلات"
                Spot.TABLE -> "نضع $the على طاولات البسطات ورفوفها"
                Spot.GROUND -> "نضع $the على الأرض في الممر"
            }
        val look =
            when (side) {
                Side.START -> "في أول السوق، على اليسار"
                Side.MIDDLE -> "نحو وسط السوق"
                Side.END -> "نحو آخر السوق، على اليمين"
            }
        return "$where: انظر $look."
    }

    override fun verdict(
        found: Int,
        helped: Boolean,
        misses: Int,
    ): String {
        val objects =
            ArabicForms(
                "لم تجد شيئًا",
                "وجدت غرضًا واحدًا",
                "وجدت غرضين",
                "وجدت $found أغراض",
                "وجدت $found غرضًا",
                "وجدت $found غرض",
            ).of(found)
        val how =
            when {
                helped -> "بمساعدة بابو"
                misses == 0 -> "دون أي خطأ"
                misses == 1 -> "بخطأ واحد فقط"
                else -> "مع " + ArabicForms("", "", "خطأين", "$misses أخطاء", "$misses خطأً", "$misses خطأ").of(misses)
            }
        return "القائمة كاملة: $objects، $how."
    }

    private val NOUNS: Map<Kind, N> =
        mapOf(
            Kind.MANGUE to N("ثمرة المانجو", "ثمرة مانجو", feminine = true),
            Kind.ANANAS to N("حبة الأناناس", "حبة أناناس", feminine = true),
            Kind.BANANES to N("عنقود الموز", "عنقود موز", feminine = false),
            Kind.PASTEQUE to N("البطيخة", "بطيخة", feminine = true),
            Kind.COCO to N("جوزة الهند", "جوزة هند", feminine = true),
            Kind.PAGNE to N("لفة القماش الأفريقي", "لفة قماش أفريقي", feminine = true),
            Kind.BOBINE to N("بكرة الخيط", "بكرة خيط", feminine = true),
            Kind.CISEAUX to N("المقص", "مقص", feminine = false),
            Kind.CHAPEAU to N("قبعة القش", "قبعة قش", feminine = true),
            Kind.SANDALES to N("الصندل", "صندل", feminine = false),
            Kind.CALEBASSE to N("القرعة اليابسة", "قرعة يابسة", feminine = true),
            Kind.LOUCHE to N("المغرفة", "مغرفة", feminine = true),
            Kind.THEIERE to N("إبريق الشاي", "إبريق شاي", feminine = false),
            Kind.MORTIER to N("الهاون ومدقته", "هاون ومدقته", feminine = false),
            Kind.POISSON to N("السمكة المدخنة", "سمكة مدخنة", feminine = true),
            Kind.CANARI to N("الجرة الفخارية", "جرة فخارية", feminine = true),
            Kind.DJEMBE to N("طبل الجمبي", "طبل جمبي", feminine = false),
            Kind.PANIER to N("السلة المجدولة", "سلة مجدولة", feminine = true),
            Kind.COLLIER to N("عقد الخرز", "عقد خرز", feminine = false),
            Kind.EVENTAIL to N("المروحة اليدوية", "مروحة يدوية", feminine = true),
            Kind.RADIO to N("الراديو", "راديو", feminine = false),
            Kind.LANTERNE to N("فانوس الكيروسين", "فانوس كيروسين", feminine = false),
            Kind.REVEIL to N("المنبه", "منبه", feminine = false),
            Kind.LUNETTES to N("النظارة", "نظارة", feminine = true),
            Kind.CLE to N("المفتاح الكبير", "مفتاح كبير", feminine = false),
            Kind.CADENAS to N("القفل", "قفل", feminine = false),
            Kind.TELEPHONE to N("الهاتف القديم", "هاتف قديم", feminine = false),
            Kind.BALLON to N("الكرة", "كرة", feminine = true),
        )

    private val RIDDLES: Map<Kind, String> =
        mapOf(
            Kind.MANGUE to "برتقالية من الداخل، ولي نواة كبيرة مسطحة؛ يقشرونني ليقضموني.",
            Kind.ANANAS to "ألبس تاجًا من الأوراق، لكنني لست ملكًا.",
            Kind.BANANES to "نتدلى معًا متلاصقين، ويقشروننا واحدة واحدة.",
            Kind.PASTEQUE to "خضراء من الخارج، حمراء من الداخل، مليئة بالبذور السوداء.",
            Kind.COCO to "قاسية ومشعرة من الخارج، وفي داخلي حليب.",
            Kind.PAGNE to "ملفوف على الطاولة، يفردونني ليخيطوا ثوب عيد.",
            Kind.BOBINE to "يسحبون خيطي ولا أغضب أبدًا.",
            Kind.CISEAUX to "شفرتان لا تقصّان إلا معًا.",
            Kind.CHAPEAU to "مجدولة من القش، أظلّل رأسك.",
            Kind.SANDALES to "دائمًا اثنين اثنين، نُلبَس في القدمين.",
            Kind.CALEBASSE to "أنمو في الحقل، ثم يقسمونني نصفين لأصبح وعاءً.",
            Kind.LOUCHE to "مقبض طويل وتجويف عميق: أغرف المرق.",
            Kind.THEIERE to "لي منقار ولا أتكلم؛ أصبّ الشاي من مكان عالٍ.",
            Kind.MORTIER to "يضربونني بعصا ليسحقوا الدخن أو الفلفل الحار.",
            Kind.POISSON to "سبحتُ في الماء، ثم جففوني بالدخان.",
            Kind.CANARI to "بطني من الطين المشوي، أحفظ الماء باردًا.",
            Kind.DJEMBE to "يضربونني فلا أبكي، بل أجعل الناس يرقصون.",
            Kind.PANIER to "مجدولة من الألياف، لي مقبض للذهاب إلى السوق.",
            Kind.COLLIER to "خرزات منظومة، ألتفّ حول العنق.",
            Kind.EVENTAIL to "حين يشتد الحر، يحرّكونني ليصنعوا نسيمًا.",
            Kind.RADIO to "بهوائيّي أغني وأنقل الأخبار.",
            Kind.LANTERNE to "شعلة داخل زجاج: أضيء حين تنقطع الكهرباء.",
            Kind.REVEIL to "لي عقربان، وأرنّ في الصباح.",
            Kind.LUNETTES to "عدستان فوق الأنف، لقراءة أوضح.",
            Kind.CLE to "لا أفتح فمي، بل أفتح الأبواب.",
            Kind.CADENAS to "أُغلق دون أن أكون بابًا، وأحتاج إلى مفتاح.",
            Kind.TELEPHONE to "لي أزرار، وأرنّ حين يتصل بك أحد.",
            Kind.BALLON to "مستديرة تمامًا، يركلونني في الساحة.",
        )
}
