package com.zikir.app.ui.surah

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.zikir.app.ui.theme.SolaimanLipiFont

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
            if (surah.showBismillah) {
                item(key = "bismillah", contentType = "bismillah") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    ) {
                        ArabicText(
                            text = BISMILLAH_AR,
                            fontSizeSp = (settings.arabicFontSizeSp - 2f).coerceAtLeast(22f),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp)
                        )
                    }
                }
            }

            items(
                items = surah.ayahs,
                key = { "${surah.id}_${it.number}" },
                contentType = { "ayah" }
            ) { ayah ->
                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = NumberFormatter.localizeDigits(ayah.number.toString(), lang),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    ArabicText(
                        text = ayah.ar,
                        fontSizeSp = settings.arabicFontSizeSp,
                        textAlign = TextAlign.End
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = ayah.bn,
                        fontFamily = SolaimanLipiFont,
                        fontSize = settings.translationFontSizeSp.sp,
                        lineHeight = (settings.translationFontSizeSp * 1.5f).sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (settings.showEnglishTranslation) {
                        Spacer(modifier = Modifier.height(10.dp))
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
