package com.zikir.app.ui.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.zikir.app.R
import com.zikir.app.data.engine.LocationHelper
import com.zikir.app.data.engine.NumberFormatter
import com.zikir.app.data.engine.TajweedRule
import com.zikir.app.data.model.AppLanguage
import com.zikir.app.data.model.District
import com.zikir.app.data.model.HijriTransition
import com.zikir.app.data.model.LocationSource
import com.zikir.app.data.model.PrayerName
import com.zikir.app.ui.components.ArabicText
import com.zikir.app.ui.components.SectionCard
import com.zikir.app.ui.components.SegmentedOptionRow
import com.zikir.app.ui.components.tajweedRuleColor
import com.zikir.app.ui.i18n.LocalAppStrings
import com.zikir.app.ui.theme.PlusJakartaFont
import com.zikir.app.ui.theme.BanglaFont
import com.zikir.app.ui.theme.ThemeMode

private val NOTIFIABLE_PRAYERS = listOf(
    PrayerName.FAJR,
    PrayerName.DHUHR,
    PrayerName.ASR,
    PrayerName.MAGHRIB,
    PrayerName.ISHA
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
    contentPadding: PaddingValues
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val settings = state.settings
    val lang = settings.appLanguage

    var showDistrictSheet by remember { mutableStateOf(false) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.refreshGpsLocation(context)
        } else {
            viewModel.setGpsPermissionDenied()
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.setNotificationsEnabled(true)
        } else {
            viewModel.setNotificationPermissionDenied()
        }
    }

    val activeDistrict = state.districts.firstOrNull { it.id == settings.selectedDistrictId }
    val activeLocationText = when {
        settings.locationSource == LocationSource.GPS && settings.gpsLat != null -> {
            val label = if (lang == AppLanguage.BANGLA) settings.gpsLabelBn else settings.gpsLabelEn
            "${label ?: activeDistrict?.nameBn ?: "Dhaka"} (${strings.gpsBadge})"
        }
        activeDistrict != null -> if (lang == AppLanguage.BANGLA) activeDistrict.nameBn else activeDistrict.nameEn
        else -> if (lang == AppLanguage.BANGLA) "ঢাকা" else "Dhaka"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .consumeWindowInsets(contentPadding),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 14.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "title", contentType = "title") {
            Text(
                text = strings.settingsTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item(key = "appearance", contentType = "card") {
            SectionCard {
                SectionTitle(strings.appearanceSection)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = strings.themeMode,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                SegmentedOptionRow(
                    options = listOf(
                        ThemeMode.SYSTEM to strings.themeSystem,
                        ThemeMode.LIGHT to strings.themeLight,
                        ThemeMode.DARK to strings.themeDark
                    ),
                    selected = settings.themeMode,
                    onSelect = viewModel::setThemeMode
                )
            }
        }

        item(key = "language", contentType = "card") {
            SectionCard {
                SectionTitle(strings.languageSection)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = strings.appLanguage,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                SegmentedOptionRow(
                    options = listOf(
                        AppLanguage.BANGLA to "বাংলা",
                        AppLanguage.ENGLISH to "English"
                    ),
                    selected = settings.appLanguage,
                    onSelect = viewModel::setAppLanguage
                )
                Spacer(modifier = Modifier.height(12.dp))
                ToggleRow(
                    title = strings.showBanglaPronunciation,
                    checked = settings.showBanglaPronunciation,
                    onCheckedChange = viewModel::setShowBanglaPronunciation
                )
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                )
                ToggleRow(
                    title = strings.showEnglishTranslation,
                    checked = settings.showEnglishTranslation,
                    onCheckedChange = viewModel::setShowEnglishTranslation
                )
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                )
                ToggleRow(
                    title = strings.showRepeatCounter,
                    checked = settings.showRepeatCounter,
                    onCheckedChange = viewModel::setShowRepeatCounter
                )
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                )
                ToggleRow(
                    title = strings.showTajweedColors,
                    checked = settings.tajweedColorEnabled,
                    onCheckedChange = viewModel::setTajweedColorEnabled
                )
                if (settings.tajweedColorEnabled) {
                    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
                    val legendItems = listOf(
                        TajweedRule.GHUNNAH to strings.tajweedGhunnah,
                        TajweedRule.IKHFA to strings.tajweedIkhfa,
                        TajweedRule.IDGHAM_GHUNNAH to strings.tajweedIdghamGhunnah,
                        TajweedRule.IDGHAM_NO_GHUNNAH to strings.tajweedIdghamNoGhunnah,
                        TajweedRule.IQLAB to strings.tajweedIqlab,
                        TajweedRule.QALQALAH to strings.tajweedQalqalah
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = strings.tajweedLegendTitle,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            legendItems.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    pair.forEach { (rule, label) ->
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(9.dp)
                                                    .clip(CircleShape)
                                                    .background(tajweedRuleColor(rule, isDark))
                                            )
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                    if (pair.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                            )
                            ArabicText(
                                text = "مِنَّا  •  اَنْتَ  •  سِنَةٌ وَّلَا  •  يَلِدْ",
                                fontSizeSp = 22f,
                                textAlign = TextAlign.Center,
                                tajweedEnabled = true
                            )
                        }
                    }
                }
            }
        }

        item(key = "fonts", contentType = "card") {
            SectionCard {
                SectionTitle(strings.fontSizeSection)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(strings.arabicFontSize, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "${NumberFormatter.localizeDigits(settings.arabicFontSizeSp.toInt().toString(), lang)} sp",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = settings.arabicFontSizeSp,
                    onValueChange = viewModel::setArabicFontSize,
                    valueRange = 22f..40f,
                    steps = 8
                )

                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(strings.translationFontSize, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "${NumberFormatter.localizeDigits(settings.translationFontSizeSp.toInt().toString(), lang)} sp",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = settings.translationFontSizeSp,
                    onValueChange = viewModel::setTranslationFontSize,
                    valueRange = 14f..24f,
                    steps = 9
                )

                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = strings.fontPreviewLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        ArabicText(
                            text = "اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِيْنَ",
                            fontSizeSp = settings.arabicFontSizeSp,
                            textAlign = TextAlign.Right,
                            tajweedEnabled = settings.tajweedColorEnabled
                        )
                        if (settings.showBanglaPronunciation) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${strings.pronunciationLabel}: আলহামদু লিল্লাহি রাব্বিল আলামীন।",
                                fontFamily = BanglaFont,
                                fontSize = (settings.translationFontSizeSp - 0.5f).coerceAtLeast(13f).sp,
                                lineHeight = (settings.translationFontSizeSp * 1.45f).sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "সকল প্রশংসা জগতসমূহের প্রতিপালক আল্লাহর জন্য।",
                            fontFamily = BanglaFont,
                            fontSize = settings.translationFontSizeSp.sp,
                            lineHeight = (settings.translationFontSizeSp * 1.45f).sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (settings.showEnglishTranslation) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "All praise is due to Allah, Lord of the worlds.",
                                fontFamily = PlusJakartaFont,
                                fontSize = (settings.translationFontSizeSp - 1f).coerceAtLeast(12f).sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item(key = "location", contentType = "card") {
            SectionCard {
                SectionTitle(strings.locationSection)
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(
                            if (settings.locationSource == LocationSource.GPS) R.drawable.ic_gps
                            else R.drawable.ic_location
                        ),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = activeLocationText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showDistrictSheet = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(strings.chooseDistrict, maxLines = 1)
                    }
                    Button(
                        onClick = {
                            if (LocationHelper.hasCoarseLocationPermission(context)) {
                                viewModel.refreshGpsLocation(context)
                            } else {
                                locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(strings.useGps, maxLines = 1)
                    }
                }

                val noticeText = when (state.notice) {
                    SettingsNotice.GPS_UPDATED -> strings.gpsUpdated
                    SettingsNotice.GPS_UNAVAILABLE -> strings.gpsUnavailable
                    SettingsNotice.GPS_PERMISSION_DENIED -> strings.gpsPermissionDenied
                    SettingsNotice.NOTIFICATION_PERMISSION_DENIED -> strings.notificationPermissionDenied
                    SettingsNotice.NONE -> null
                }
                if (noticeText != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = noticeText,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        item(key = "hijri", contentType = "card") {
            SectionCard {
                SectionTitle(strings.hijriSection)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = strings.hijriTransition,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                SegmentedOptionRow(
                    options = listOf(
                        HijriTransition.MAGHRIB to strings.transitionMaghrib,
                        HijriTransition.MIDNIGHT to strings.transitionMidnight
                    ),
                    selected = settings.hijriTransition,
                    onSelect = viewModel::setHijriTransition
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = strings.hijriOffset,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                SegmentedOptionRow(
                    options = listOf(
                        -1 to NumberFormatter.localizeDigits("-1", lang),
                        0 to NumberFormatter.localizeDigits("0", lang),
                        1 to NumberFormatter.localizeDigits("+1", lang)
                    ),
                    selected = settings.hijriOffsetDays,
                    onSelect = viewModel::setHijriOffsetDays
                )
            }
        }

        item(key = "notifications", contentType = "card") {
            SectionCard {
                SectionTitle(strings.notificationsSection)
                Spacer(modifier = Modifier.height(6.dp))
                ToggleRow(
                    title = strings.enableNotifications,
                    subtitle = strings.notificationsSubtitle,
                    checked = settings.notificationsEnabled,
                    onCheckedChange = { enable ->
                        if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                viewModel.setNotificationsEnabled(true)
                            } else {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        } else {
                            viewModel.setNotificationsEnabled(enable)
                        }
                    }
                )
                if (settings.notificationsEnabled) {
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (prayer in NOTIFIABLE_PRAYERS) {
                            val selected = prayer in settings.enabledPrayers
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.togglePrayerNotification(prayer, !selected) },
                                label = { Text(strings.prayerLabel(prayer)) },
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = MaterialTheme.colorScheme.outline
                                )
                            )
                        }
                    }
                }
            }
        }

        item(key = "privacy_footer", contentType = "footer") {
            Text(
                text = strings.offlinePrivacyNote,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
            )
        }
    }

    if (showDistrictSheet) {
        DistrictPickerSheet(
            districts = state.districts,
            selectedId = settings.selectedDistrictId,
            language = lang,
            onSelect = {
                viewModel.selectDistrict(it.id)
                showDistrictSheet = false
            },
            onDismiss = { showDistrictSheet = false }
        )
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
private fun ToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                uncheckedBorderColor = MaterialTheme.colorScheme.outline
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DistrictPickerSheet(
    districts: List<District>,
    selectedId: String,
    language: AppLanguage,
    onSelect: (District) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }

    val filtered = remember(districts, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) districts
        else districts.filter {
            it.nameEn.lowercase().contains(q) || it.nameBn.contains(q)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .imePadding()
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = strings.chooseDistrict,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(strings.searchDistrictHint) },
                leadingIcon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_search),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(
                    items = filtered,
                    key = { it.id },
                    contentType = { "district" }
                ) { district ->
                    val isSelected = district.id == selectedId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(district) }
                            .padding(vertical = 12.dp, horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (language == AppLanguage.BANGLA) {
                                "${district.nameBn} (${district.nameEn})"
                            } else {
                                district.nameEn
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface
                        )
                        if (isSelected) {
                            Text(
                                text = "✓",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                }
            }
        }
    }
}
