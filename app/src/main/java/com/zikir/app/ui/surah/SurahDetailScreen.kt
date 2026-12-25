package com.zikir.app.ui.surah

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zikir.app.R
import com.zikir.app.data.engine.NumberFormatter
import com.zikir.app.data.model.AppLanguage
import com.zikir.app.data.model.SurahItem
import com.zikir.app.data.model.UserSettings
import com.zikir.app.ui.components.ArabicText
import com.zikir.app.ui.components.SectionCard
import com.zikir.app.ui.i18n.LocalAppStrings
import com.zikir.app.ui.theme.PlusJakartaFont
import com.zikir.app.ui.theme.BanglaFont

private const val BISMILLAH_AR = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahDetailScreen(
    surah: SurahItem,
    settings: UserSettings,
    hasPrevious: Boolean,
    hasNext: Boolean,
    onBack: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    val strings = LocalAppStrings.current
    val lang = settings.appLanguage
    val title = if (lang == AppLanguage.BANGLA) surah.nameBn else surah.nameEn
    val rev = if (lang == AppLanguage.BANGLA) surah.revelationBn else surah.revelationEn
    val rangeText = NumberFormatter.localizeDigits(surah.ayahRange, lang)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1
                        )
                        Text(
                            text = "$rev · ${strings.ayatCountLabel} $rangeText",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "surah_header", contentType = "header") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        ArabicText(
                            text = surah.nameAr,
                            fontSizeSp = 30f,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${surah.nameEn} • ${surah.nameBn}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            if (surah.showBismillah) {
                item(key = "bismillah", contentType = "bismillah") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp, horizontal = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            ArabicText(
                                text = BISMILLAH_AR,
                                fontSizeSp = (settings.arabicFontSizeSp - 2f).coerceAtLeast(22f),
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center,
                                tajweedEnabled = settings.tajweedColorEnabled
                            )
                            if (settings.showBanglaPronunciation) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "বিসমিল্লাহির রাহমানির রাহীম",
                                    fontFamily = BanglaFont,
                                    fontSize = (settings.translationFontSizeSp - 2f).coerceAtLeast(13f).sp,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            items(
                items = surah.ayahs,
                key = { "${surah.id}_${it.number}" },
                contentType = { "ayah" }
            ) { ayah ->
                SectionCard {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = NumberFormatter.localizeDigits(ayah.number.toString(), lang),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    ArabicText(
                        text = ayah.ar,
                        fontSizeSp = settings.arabicFontSizeSp,
                        textAlign = TextAlign.Right,
                        tajweedEnabled = settings.tajweedColorEnabled
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    if (settings.showBanglaPronunciation && ayah.bnPronunciation.isNotBlank()) {
                        Text(
                            text = ayah.bnPronunciation,
                            fontFamily = BanglaFont,
                            fontSize = (settings.translationFontSizeSp - 0.5f).coerceAtLeast(13f).sp,
                            lineHeight = (settings.translationFontSizeSp * 1.45f).sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    Text(
                        text = ayah.bn,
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
                            text = ayah.en,
                            fontFamily = PlusJakartaFont,
                            fontSize = (settings.translationFontSizeSp - 1f).coerceAtLeast(12f).sp,
                            lineHeight = (settings.translationFontSizeSp * 1.4f).sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item(key = "nav_footer", contentType = "footer") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onPrevious,
                        enabled = hasPrevious,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_chevron_left),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.previous)
                    }
                    OutlinedButton(
                        onClick = onNext,
                        enabled = hasNext,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(strings.next)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            painter = painterResource(R.drawable.ic_chevron_right),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
