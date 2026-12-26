package com.zikir.app.ui.dua

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zikir.app.R
import com.zikir.app.data.model.AppLanguage
import com.zikir.app.data.model.DuaItem
import com.zikir.app.data.model.UserSettings
import com.zikir.app.ui.components.ArabicText
import com.zikir.app.ui.components.RepeatCounterCard
import com.zikir.app.ui.components.SectionCard
import com.zikir.app.ui.i18n.LocalAppStrings
import com.zikir.app.ui.theme.PlusJakartaFont
import com.zikir.app.ui.theme.BanglaFont

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DuaDetailScreen(
    dua: DuaItem,
    settings: UserSettings,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val lang = settings.appLanguage
    val title = if (lang == AppLanguage.BANGLA) dua.titleBn else dua.titleEn
    val reference = if (lang == AppLanguage.BANGLA) dua.referenceBn else dua.referenceEn
    val repeatNote = if (lang == AppLanguage.BANGLA) dua.repeatNoteBn else dua.repeatNoteEn
    val benefits = if (lang == AppLanguage.BANGLA) dua.benefitsBn else dua.benefitsEn
    var count by rememberSaveable(dua.id, dua.repeatCount) { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_back),
                            contentDescription = "Back",
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(innerPadding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = innerPadding.calculateTopPadding() + 12.dp,
                bottom = innerPadding.calculateBottomPadding() + 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "content", contentType = "content") {
                SectionCard {
                    ArabicText(
                        text = dua.ar,
                        fontSizeSp = settings.arabicFontSizeSp,
                        textAlign = TextAlign.Right,
                        tajweedEnabled = settings.tajweedColorEnabled
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    if (settings.showBanglaPronunciation && dua.bnPronunciation.isNotBlank()) {
                        Text(
                            text = dua.bnPronunciation,
                            fontFamily = BanglaFont,
                            fontSize = (settings.translationFontSizeSp - 0.5f).coerceAtLeast(13f).sp,
                            lineHeight = (settings.translationFontSizeSp * 1.45f).sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    Text(
                        text = dua.bn,
                        fontFamily = BanglaFont,
                        fontSize = settings.translationFontSizeSp.sp,
                        lineHeight = (settings.translationFontSizeSp * 1.5f).sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (settings.showEnglishTranslation) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 10.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        )
                        Text(
                            text = dua.en,
                            fontFamily = PlusJakartaFont,
                            fontSize = (settings.translationFontSizeSp - 1f).coerceAtLeast(12f).sp,
                            lineHeight = (settings.translationFontSizeSp * 1.4f).sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(
                                text = reference,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (repeatNote.isNotBlank() || benefits.isNotEmpty()) {
                item(key = "benefits", contentType = "benefits") {
                    SectionCard {
                        if (repeatNote.isNotBlank()) {
                            Text(
                                text = strings.repeatRuleLabel,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = repeatNote,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (repeatNote.isNotBlank() && benefits.isNotEmpty()) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                        }
                        if (benefits.isNotEmpty()) {
                            Text(
                                text = strings.benefitsLabel,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                benefits.forEach { benefit ->
                                    Text(
                                        text = "• $benefit",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (settings.showRepeatCounter) {
                item(key = "counter", contentType = "counter") {
                    RepeatCounterCard(
                        count = count,
                        target = dua.repeatCount,
                        language = lang,
                        onIncrement = { count += 1 },
                        onReset = { count = 0 }
                    )
                }
            }
        }
    }
}
