package com.zikir.app.data.engine

data class FormattedArabicText(
    val text: String,
    val spans: List<TajweedSpan>
)

/**
 * Formats IndoPak Arabic text for display with our bundled `indopak.ttf`.
 *
 * Measured `indopak.ttf` glyph geometry:
 * - Left-projecting zero-width waqf marks (`U+0615` ط, `U+06D6` صلے, `U+06D7` ق,
 *   `U+06D8` م, `U+06D9` لا, `U+06DA` ج, `U+06DB` ؞) have `advance = 0` and
 *   negative `xMin/xMax` (`-0.16em` to `-0.54em`), so they naturally draw to the
 *   left of the preceding word. Adding `CARRIER_GAP` (`"\u2060 \u2060"`) *after*
 *   them (before whitespace or end-of-string) centers them between words without
 *   colliding with the following word or breaking onto the next line.
 * - Positive-width inline PUA waqf marks (`U+E01D..U+E020`: صل, قف, وقفة, ك)
 *   have `xMin ≈ 0` and positive advance, so adding `CARRIER_GAP` *before* them
 *   keeps them clear of the preceding word while reusing the existing space after.
 * - Mixed PUA waqf marks (`U+E01A..U+E01C`: ز, ص, ق) have both positive advance
 *   and negative `xMin (-0.30em)`, so they need `CARRIER_GAP` on *both* sides.
 * - In-word saktah (`U+06DC` ۜ, e.g. بِمُصَۜيْطِرٍ) sits directly above its letter
 *   and must remain untouched with no added space before or after.
 */
object ArabicDisplayFormatter {
    private const val WORD_JOINER = '\u2060'
    private const val CARRIER_GAP = "\u2060 \u2060"

    private val LEFT_PROJECTING_WAQF = setOf(
        '\u0615', '\u06D6', '\u06D7', '\u06D8',
        '\u06D9', '\u06DA', '\u06DB'
    )
    private val POSITIVE_WIDTH_WAQF = setOf(
        '\uE01D', '\uE01E', '\uE01F', '\uE020'
    )
    private val MIXED_PUA_WAQF = setOf(
        '\uE01A', '\uE01B', '\uE01C'
    )

    fun formatForIndoPakDisplay(
        text: String,
        spans: List<TajweedSpan> = emptyList()
    ): FormattedArabicText {
        if (text.isEmpty()) return FormattedArabicText(text, spans)

        val out = StringBuilder(text.length + 16)
        val startMap = IntArray(text.length + 1)
        val endMap = IntArray(text.length + 1)

        for (i in text.indices) {
            val ch = text[i]
            val needsGapBefore = (ch in POSITIVE_WIDTH_WAQF || ch in MIXED_PUA_WAQF) &&
                out.isNotEmpty() &&
                !out.last().isWhitespace() &&
                out.last() != WORD_JOINER

            if (needsGapBefore) {
                out.append(CARRIER_GAP)
            }

            startMap[i] = out.length
            out.append(ch)
            endMap[i + 1] = out.length

            val nextCh = if (i + 1 < text.length) text[i + 1] else null
            val needsGapAfter = (ch in LEFT_PROJECTING_WAQF || ch in MIXED_PUA_WAQF) &&
                (nextCh == null || nextCh.isWhitespace())

            if (needsGapAfter) {
                out.append(CARRIER_GAP)
            }
        }
        startMap[text.length] = out.length

        if (out.length == text.length || spans.isEmpty()) {
            return FormattedArabicText(out.toString(), spans)
        }

        val remapped = spans.map { span ->
            TajweedSpan(
                start = startMap[span.start],
                end = endMap[span.end],
                rule = span.rule
            )
        }
        return FormattedArabicText(out.toString(), remapped)
    }
}
