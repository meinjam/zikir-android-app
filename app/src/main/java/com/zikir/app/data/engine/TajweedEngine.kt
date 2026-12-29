package com.zikir.app.data.engine

enum class TajweedRule {
    GHUNNAH,
    IKHFA,
    IDGHAM_GHUNNAH,
    IDGHAM_NO_GHUNNAH,
    IQLAB,
    QALQALAH
}

data class TajweedSpan(
    val start: Int,
    val end: Int,
    val rule: TajweedRule
)

/**
 * Pure-Kotlin Tajweed rule analyzer tuned for IndoPak & standard Uthmani Arabic texts.
 *
 * Every returned [TajweedSpan] covers a complete base-letter + diacritic grapheme cluster
 * so HarfBuzz keeps glyphs joined and never detaches diacritics. Spaces and waqf signs
 * are strictly excluded from highlight ranges.
 */
object TajweedEngine {
    private const val SHADDA = '\u0651'
    private const val TATWEEL = '\u0640'
    private const val HAMZA_ABOVE = '\u0654'
    private const val HAMZA_BELOW = '\u0655'

    private val SUKUN_MARKS = setOf('\u0652', '\u06E1')
    private val TANWEEN_MARKS = setOf('\u064B', '\u064C', '\u064D')
    private val VOWEL_MARKS = setOf(
        '\u064E', '\u064F', '\u0650', // Fatha, Damma, Kasra
        '\u064B', '\u064C', '\u064D', // Fathatan, Dammatan, Kasratan
        '\u0656', '\u0657', '\u0670'  // Subscript Alef, Inverted Damma, Superscript Alef
    )
    private val DIACRITIC_MARKS = (0x064B..0x065F).map { it.toChar() }.toSet() + setOf(
        '\u0670', '\u06E1', '\u06E4'
    )
    // Pause stops where cross-word Tajweed assimilation/hiding should NOT apply
    // Includes official indopak.ttf inline waqf signs U+E01E (قف) and U+E01F (وقفة)
    private val STRONG_WAQF_MARKS = setOf('\u0615', '\u06D7', '\u06D8', '\uE01E', '\uE01F')
    private val ALL_WAQF_MARKS = setOf(
        '\u0615', '\u06D6', '\u06D7', '\u06D8',
        '\u06D9', '\u06DA', '\u06DB', '\u06DC',
        '\uE01A', '\uE01B', '\uE01C', '\uE01D',
        '\uE01E', '\uE01F', '\uE020'
    )

    private val QALQALAH_LETTERS = setOf('ق', 'ط', 'ب', 'ج', 'د')
    private val IDGHAM_GHUNNAH_LETTERS = setOf('ي', 'ن', 'م', 'و')
    private val IDGHAM_NO_GHUNNAH_LETTERS = setOf('ل', 'ر')
    private val IKHFA_LETTERS = setOf(
        'ت', 'ث', 'ج', 'د', 'ذ',
        'ز', 'س', 'ش', 'ص', 'ض',
        'ط', 'ظ', 'ف', 'ق', 'ك'
    )

    private data class Cluster(
        val base: Char,
        val marks: String,
        val start: Int,
        val highlightEnd: Int,
        val wordIndex: Int,
        var hasStrongWaqf: Boolean = false
    ) {
        val hasShadda: Boolean get() = SHADDA in marks
        val hasSukun: Boolean get() = marks.any { it in SUKUN_MARKS }
        val hasTanween: Boolean get() = marks.any { it in TANWEEN_MARKS }
        val hasVowel: Boolean get() = marks.any { it in VOWEL_MARKS }
        val hasHamzaMark: Boolean get() = HAMZA_ABOVE in marks || HAMZA_BELOW in marks
    }

    fun analyze(text: String): List<TajweedSpan> {
        if (text.isEmpty()) return emptyList()
        val clusters = tokenize(text)
        if (clusters.isEmpty()) return emptyList()

        val spans = ArrayList<TajweedSpan>()
        for (i in clusters.indices) {
            val c = clusters[i]
            var rule: TajweedRule? = null

            val isNoonSakinah = c.base == 'ن' && (c.hasSukun || (!c.hasVowel && !c.hasShadda))
            val isMeemSakinah = c.base == 'م' && (c.hasSukun || (!c.hasVowel && !c.hasShadda))

            // 1. Noon Sakinah & Tanween rules
            if (isNoonSakinah || c.hasTanween) {
                val nxt = nextPronouncedIndex(clusters, i)
                if (nxt != null) {
                    val nextC = clusters[nxt]
                    val sameWord = nextC.wordIndex == c.wordIndex
                    if (sameWord || !c.hasStrongWaqf) {
                        rule = when {
                            nextC.base == 'ب' -> TajweedRule.IQLAB
                            nextC.base in IDGHAM_GHUNNAH_LETTERS && !sameWord -> TajweedRule.IDGHAM_GHUNNAH
                            nextC.base in IDGHAM_NO_GHUNNAH_LETTERS && !sameWord -> TajweedRule.IDGHAM_NO_GHUNNAH
                            nextC.base in IKHFA_LETTERS -> TajweedRule.IKHFA
                            else -> null
                        }
                    }
                }
            } else if (isMeemSakinah) {
                // 2. Meem Sakinah rules (Idgham Shafawi & Ikhfa Shafawi)
                val nxt = nextPronouncedIndex(clusters, i)
                if (nxt != null) {
                    val nextC = clusters[nxt]
                    val sameWord = nextC.wordIndex == c.wordIndex
                    if (sameWord || !c.hasStrongWaqf) {
                        rule = when (nextC.base) {
                            'م' -> TajweedRule.IDGHAM_GHUNNAH
                            'ب' -> TajweedRule.IKHFA
                            else -> null
                        }
                    }
                }
            }

            // 3. Ghunnah Mushaddadah (نّ / مّ)
            if (rule == null && (c.base == 'ن' || c.base == 'م') && c.hasShadda) {
                rule = TajweedRule.GHUNNAH
            }

            // 4. Qalqalah (ق ط ب ج د with sukun), suppressed when assimilated
            if (rule == null && c.base in QALQALAH_LETTERS && c.hasSukun) {
                val nxt = nextPronouncedIndex(clusters, i)
                val isAssimilated = if (nxt != null) {
                    val nextC = clusters[nxt]
                    val assimilatedShadda = nextC.hasShadda && (
                        c.base == nextC.base ||
                            (c.base == 'د' && nextC.base == 'ت') ||
                            (c.base == 'ط' && nextC.base == 'ت') ||
                            (c.base == 'ق' && nextC.base == 'ك') ||
                            (c.base == 'ب' && nextC.base == 'م')
                        )
                    val idghamNaqis = c.base == 'ط' && nextC.base == 'ت'
                    assimilatedShadda || idghamNaqis
                } else {
                    false
                }
                if (!isAssimilated) {
                    rule = TajweedRule.QALQALAH
                }
            }

            if (rule != null && c.highlightEnd > c.start) {
                spans.add(TajweedSpan(start = c.start, end = c.highlightEnd, rule = rule))
            }
        }
        return spans
    }

    private fun tokenize(text: String): List<Cluster> {
        val clusters = ArrayList<Cluster>()
        var wordIndex = 0
        var i = 0
        val n = text.length

        while (i < n) {
            val ch = text[i]
            if (ch.isWhitespace()) {
                wordIndex += 1
                i += 1
                continue
            }

            // Standalone waqf marks after whitespace do not form a letter cluster
            if (ch in ALL_WAQF_MARKS) {
                if (ch in STRONG_WAQF_MARKS && clusters.isNotEmpty()) {
                    clusters[clusters.lastIndex].hasStrongWaqf = true
                }
                i += 1
                continue
            }

            // Orphan diacritic marks (defensive): fold into previous cluster if present
            if (ch in DIACRITIC_MARKS) {
                if (clusters.isNotEmpty()) {
                    val prev = clusters[clusters.lastIndex]
                    clusters[clusters.lastIndex] = prev.copy(
                        marks = prev.marks + ch,
                        highlightEnd = i + 1
                    )
                }
                i += 1
                continue
            }

            val start = i
            i += 1
            val marksBuilder = StringBuilder()
            var highlightEnd = i

            while (i < n && text[i] in DIACRITIC_MARKS) {
                marksBuilder.append(text[i])
                i += 1
                highlightEnd = i
            }

            var hasStrongWaqf = false
            while (i < n && text[i] in ALL_WAQF_MARKS) {
                if (text[i] in STRONG_WAQF_MARKS) {
                    hasStrongWaqf = true
                }
                i += 1
            }

            clusters.add(
                Cluster(
                    base = ch,
                    marks = marksBuilder.toString(),
                    start = start,
                    highlightEnd = highlightEnd,
                    wordIndex = wordIndex,
                    hasStrongWaqf = hasStrongWaqf
                )
            )
        }
        return clusters
    }

    private fun nextPronouncedIndex(clusters: List<Cluster>, idx: Int): Int? {
        val currentWord = clusters[idx].wordIndex
        var j = idx + 1
        while (j < clusters.size) {
            val c = clusters[j]
            if (c.base == TATWEEL) {
                j += 1
                continue
            }

            // Skip silent Alif / Alif Maksura (no vowel, shadda, sukun, or hamza)
            val isBareAlif = (c.base == 'ا' || c.base == 'ى') &&
                !c.hasVowel && !c.hasShadda && !c.hasSukun && !c.hasHamzaMark
            if (isBareAlif) {
                // Silent carrier alif within the same word (e.g., fathatan carrier or plural alif)
                if (c.wordIndex == currentWord) {
                    j += 1
                    continue
                }
                // Hamzat al-Wasl at start of the next word (e.g., ال before sukun/shadda/lam)
                if (j + 1 < clusters.size) {
                    val nextC = clusters[j + 1]
                    if (nextC.wordIndex == c.wordIndex &&
                        (nextC.hasSukun || nextC.hasShadda || nextC.base == 'ل')
                    ) {
                        j += 1
                        continue
                    }
                }
            }

            // Skip silent Lam of Al-Shamsiyyah (bare ل followed by shadda in the same word)
            if (c.base == 'ل' && c.marks.isEmpty() && j + 1 < clusters.size) {
                val nextC = clusters[j + 1]
                if (nextC.wordIndex == c.wordIndex && nextC.hasShadda) {
                    j += 1
                    continue
                }
            }

            return j
        }
        return null
    }
}
