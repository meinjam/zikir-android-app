package com.zikir.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zikir.app.data.engine.ArabicDisplayFormatter
import com.zikir.app.data.engine.TajweedEngine
import com.zikir.app.data.engine.TajweedRule
import com.zikir.app.ui.theme.IndoPakFont
import com.zikir.app.ui.theme.TajweedGhunnahDark
import com.zikir.app.ui.theme.TajweedGhunnahLight
import com.zikir.app.ui.theme.TajweedIdghamGhunnahDark
import com.zikir.app.ui.theme.TajweedIdghamGhunnahLight
import com.zikir.app.ui.theme.TajweedIdghamNoGhunnahDark
import com.zikir.app.ui.theme.TajweedIdghamNoGhunnahLight
import com.zikir.app.ui.theme.TajweedIkhfaDark
import com.zikir.app.ui.theme.TajweedIkhfaLight
import com.zikir.app.ui.theme.TajweedIqlabDark
import com.zikir.app.ui.theme.TajweedIqlabLight
import com.zikir.app.ui.theme.TajweedQalqalahDark
import com.zikir.app.ui.theme.TajweedQalqalahLight

fun tajweedRuleColor(rule: TajweedRule, isDark: Boolean): Color = when (rule) {
    TajweedRule.GHUNNAH -> if (isDark) TajweedGhunnahDark else TajweedGhunnahLight
    TajweedRule.IKHFA -> if (isDark) TajweedIkhfaDark else TajweedIkhfaLight
    TajweedRule.IDGHAM_GHUNNAH -> if (isDark) TajweedIdghamGhunnahDark else TajweedIdghamGhunnahLight
    TajweedRule.IDGHAM_NO_GHUNNAH -> if (isDark) TajweedIdghamNoGhunnahDark else TajweedIdghamNoGhunnahLight
    TajweedRule.IQLAB -> if (isDark) TajweedIqlabDark else TajweedIqlabLight
    TajweedRule.QALQALAH -> if (isDark) TajweedQalqalahDark else TajweedQalqalahLight
}

@Composable
fun ArabicText(
    text: String,
    fontSizeSp: Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface,
    textAlign: TextAlign = TextAlign.Right,
    tajweedEnabled: Boolean = false
) {
    val size: TextUnit = fontSizeSp.sp
    val lineHeight: TextUnit = (fontSizeSp * 1.68f).sp
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val arabicStyle = TextStyle(
        fontFamily = IndoPakFont,
        fontSize = size,
        lineHeight = lineHeight,
        color = color,
        textAlign = textAlign,
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        lineHeightStyle = LineHeightStyle(
            alignment = LineHeightStyle.Alignment.Proportional,
            trim = LineHeightStyle.Trim.Both
        )
    )

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        if (tajweedEnabled) {
            val annotated = remember(text, isDark) {
                val formatted = ArabicDisplayFormatter.formatForIndoPakDisplay(
                    text = text,
                    spans = TajweedEngine.analyze(text)
                )
                buildAnnotatedString {
                    append(formatted.text)
                    for (span in formatted.spans) {
                        addStyle(
                            style = SpanStyle(color = tajweedRuleColor(span.rule, isDark)),
                            start = span.start,
                            end = span.end
                        )
                    }
                }
            }
            Text(
                text = annotated,
                modifier = modifier.fillMaxWidth(),
                style = arabicStyle
            )
        } else {
            val formattedText = remember(text) {
                ArabicDisplayFormatter.formatForIndoPakDisplay(text).text
            }
            Text(
                text = formattedText,
                modifier = modifier.fillMaxWidth(),
                style = arabicStyle
            )
        }
    }
}

@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun <T> SegmentedOptionRow(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        for ((value, label) in options) {
            val isSelected = value == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 40.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
                    )
                    .clickable { onSelect(value) }
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1
                )
            }
        }
    }
}
