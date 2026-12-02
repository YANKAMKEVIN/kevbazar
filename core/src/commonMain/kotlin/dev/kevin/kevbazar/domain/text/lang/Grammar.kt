package dev.kevin.kevbazar.domain.text.lang

/** Première lettre en majuscule, pour un nom placé en tête de phrase. */
internal fun String.capitalized(): String = replaceFirstChar { it.uppercaseChar() }

/** Pluriel russe (CLDR) : 1, 21… → [one] ; 2-4, 22-24… → [few] ; sinon [many]. */
internal fun ruPlural(
    n: Int,
    one: String,
    few: String,
    many: String,
): String {
    val tens = n % 100
    val units = n % 10
    return when {
        units == 1 && tens != 11 -> one
        units in 2..4 && tens !in 12..14 -> few
        else -> many
    }
}

/** Les formes du nombre en arabe : 0, 1, 2, 3-10, 11-99, puis 100, 101-102… (CLDR). */
internal class ArabicForms(
    val zero: String,
    val one: String,
    val two: String,
    val few: String,
    val many: String,
    val other: String,
) {
    fun of(n: Int): String {
        val tens = n % 100
        return when {
            n == 0 -> zero
            n == 1 -> one
            n == 2 -> two
            tens in 3..10 -> few
            tens in 11..99 -> many
            else -> other
        }
    }
}

/** Genre et nombre d'un nom (espagnol, portugais) : les accords des phrases en dépendent. */
internal enum class G {
    M,
    F,
    MP,
    FP,
    ;

    val plural: Boolean get() = this == MP || this == FP

    fun pick(
        m: String,
        f: String,
        mp: String,
        fp: String,
    ): String =
        when (this) {
            M -> m
            F -> f
            MP -> mp
            FP -> fp
        }

    /** Singulier ou pluriel seulement. */
    fun number(
        one: String,
        many: String,
    ): String = if (plural) many else one
}

/** Un nom à genre : forme définie (« la sandía »), indéfinie (« una sandía ») et accord. */
internal class Gendered(
    val the: String,
    val a: String,
    val g: G,
)
