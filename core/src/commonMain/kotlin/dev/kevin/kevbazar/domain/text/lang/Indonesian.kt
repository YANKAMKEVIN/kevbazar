package dev.kevin.kevbazar.domain.text.lang

import dev.kevin.kevbazar.domain.model.Clue
import dev.kevin.kevbazar.domain.model.Kind
import dev.kevin.kevbazar.domain.model.Spot
import dev.kevin.kevbazar.domain.text.Side
import dev.kevin.kevbazar.domain.text.Voice

/** Babou berbahasa Indonesia. */
object Indonesian : Voice() {
    private fun n(kind: Kind): String = checkNotNull(NOUNS[kind])

    override fun name(kind: Kind): String = n(kind)

    override fun riddle(kind: Kind): String = checkNotNull(RIDDLES[kind])

    override val known = "Sudah ada di keranjangmu!"
    override val zone = "Babou sudah mengendus daerahnya: cari di dalam lingkaran. Makin dekat, makin merah warnanya."
    override val masked = "Hanya sedikit yang kelihatan: intip di balik orang lewat, karung, dan kain."
    override val camouflage = "Warnanya menyatu dengan lapak: andalkan bentuknya."

    private val cheers = listOf("Jeli: %s!", "Dapat: %s!", "Masuk keranjang: %s!", "Ketemu: %s!")

    override fun found(
        kind: Kind,
        cheer: Int,
    ): String = cheers[cheer % cheers.size].replace("%s", n(kind))

    override fun half(kind: Kind): String = "Satu dari dua! Cari satu lagi: ${n(kind)}."

    override fun missed(decoy: Kind?): String = decoy?.let { "Itu ${n(it)}: tidak ada di daftarmu." } ?: "Tidak ada apa-apa di sini."

    override fun slips(left: Int): String =
        if (left == 1) "Awas: salah sekali lagi, penjualnya membereskan semuanya." else "Masih boleh salah $left kali."

    override fun lost(patience: Int): String =
        "$patience kali menyentuh asal-asalan: penjualnya menutup lapak. Cari dulu dengan mata, baru sentuh. " +
            "Temuanmu tetap ada di keranjang."

    override fun ask(
        kind: Kind,
        clue: Clue,
        count: Int,
    ): String =
        when (clue) {
            Clue.PICTURE -> if (count == 2) "Cari dua: ${n(kind)}." else "Cari ${n(kind)}."
            Clue.SILHOUETTE -> if (count == 2) "Cari dua benda dengan bentuk ini." else "Cari benda dengan bentuk ini."
            Clue.RIDDLE -> "Teka-teki: “${riddle(kind)}”"
        }

    override fun reveal(
        kind: Kind,
        clue: Clue,
    ): String =
        when (clue) {
            Clue.RIDDLE -> "Teka-teki itu tentang ${n(kind)}."
            Clue.SILHOUETTE -> "Bentuk ini adalah ${n(kind)}."
            Clue.PICTURE -> ""
        }

    override fun spot(
        kind: Kind,
        spot: Spot,
        side: Side,
    ): String {
        val name = n(kind).capitalized()
        val where =
            when (spot) {
                Spot.HOOK -> "$name biasanya digantung di kait, di bawah tenda"
                Spot.TABLE -> "$name biasanya ditaruh di meja dan rak lapak"
                Spot.GROUND -> "$name biasanya diletakkan di tanah, di lorong"
            }
        val look =
            when (side) {
                Side.START -> "di awal pasar, sebelah kiri"
                Side.MIDDLE -> "sekitar tengah pasar"
                Side.END -> "ke ujung pasar, sebelah kanan"
            }
        return "$where: lihat $look."
    }

    override fun verdict(
        found: Int,
        helped: Boolean,
        misses: Int,
    ): String {
        val how =
            when {
                helped -> "dengan bantuan Babou"
                misses == 0 -> "tanpa satu kesalahan pun"
                misses == 1 -> "dengan satu kesalahan saja"
                else -> "dengan $misses kesalahan"
            }
        return "Daftar lengkap: $found barang didapat, $how."
    }

    private val NOUNS: Map<Kind, String> =
        mapOf(
            Kind.MANGUE to "mangga",
            Kind.ANANAS to "nanas",
            Kind.BANANES to "setandan pisang",
            Kind.PASTEQUE to "semangka",
            Kind.COCO to "kelapa",
            Kind.PAGNE to "gulungan kain Afrika",
            Kind.BOBINE to "gulungan benang",
            Kind.CISEAUX to "gunting",
            Kind.CHAPEAU to "topi jerami",
            Kind.SANDALES to "sandal",
            Kind.CALEBASSE to "labu air",
            Kind.LOUCHE to "centong sayur",
            Kind.THEIERE to "teko teh",
            Kind.MORTIER to "lesung dan alu",
            Kind.POISSON to "ikan asap",
            Kind.CANARI to "tempayan tanah liat",
            Kind.DJEMBE to "djembe",
            Kind.PANIER to "keranjang anyaman",
            Kind.COLLIER to "kalung manik-manik",
            Kind.EVENTAIL to "kipas tangan",
            Kind.RADIO to "radio",
            Kind.LANTERNE to "lampu badai",
            Kind.REVEIL to "jam weker",
            Kind.LUNETTES to "kacamata",
            Kind.CLE to "kunci besar",
            Kind.CADENAS to "gembok",
            Kind.TELEPHONE to "telepon tua",
            Kind.BALLON to "bola",
        )

    private val RIDDLES: Map<Kind, String> =
        mapOf(
            Kind.MANGUE to "Oranye di dalam, bijiku besar dan pipih; aku dikupas sebelum digigit.",
            Kind.ANANAS to "Aku bermahkota daun, tapi aku bukan raja.",
            Kind.BANANES to "Kami bergantung bersama, lalu dikupas satu per satu.",
            Kind.PASTEQUE to "Hijau di luar, merah di dalam, penuh biji hitam.",
            Kind.COCO to "Keras dan berbulu di luar, berisi santan di dalam.",
            Kind.PAGNE to "Tergulung di meja, aku dibentangkan untuk dijahit jadi baju pesta.",
            Kind.BOBINE to "Benangku ditarik-tarik, tapi aku tak pernah marah.",
            Kind.CISEAUX to "Dua bilah yang hanya bisa memotong bersama.",
            Kind.CHAPEAU to "Dianyam dari jerami, aku meneduhkan kepalamu.",
            Kind.SANDALES to "Selalu berpasangan, kami dipakai di kaki.",
            Kind.CALEBASSE to "Aku tumbuh di ladang, lalu dibelah dua untuk jadi mangkuk.",
            Kind.LOUCHE to "Gagang panjang, cekungan dalam: aku menuang kuah.",
            Kind.THEIERE to "Aku punya cerat tapi tak bisa bicara; aku menuang teh dari tinggi.",
            Kind.MORTIER to "Aku ditumbuk dengan tongkat untuk menghaluskan jewawut atau cabai.",
            Kind.POISSON to "Dulu aku berenang, lalu dikeringkan dengan asap.",
            Kind.CANARI to "Perutku dari tanah bakar, aku menjaga air tetap sejuk.",
            Kind.DJEMBE to "Aku dipukul tapi tak menangis: aku membuat orang menari.",
            Kind.PANIER to "Dianyam dari serat, aku punya pegangan untuk ke pasar.",
            Kind.COLLIER to "Manik-manik yang dironce, aku melingkari leher.",
            Kind.EVENTAIL to "Saat panas, aku dikibaskan untuk membuat angin.",
            Kind.RADIO to "Dengan antenaku, aku bernyanyi dan membawa kabar berita.",
            Kind.LANTERNE to "Api di balik kaca: aku menyala saat listrik padam.",
            Kind.REVEIL to "Aku punya dua jarum dan berbunyi di pagi hari.",
            Kind.LUNETTES to "Dua lensa bertengger di hidung, supaya bisa membaca lebih jelas.",
            Kind.CLE to "Aku tak membuka mulut, aku membuka pintu.",
            Kind.CADENAS to "Aku mengunci tanpa jadi pintu, dan aku butuh kunci.",
            Kind.TELEPHONE to "Aku punya tombol, dan aku berdering saat ada yang meneleponmu.",
            Kind.BALLON to "Bulat sempurna, aku ditendang-tendang di halaman.",
        )
}
