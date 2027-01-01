package com.zikir.app.ui.dailyamol

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zikir.app.R
import com.zikir.app.data.engine.NumberFormatter
import com.zikir.app.data.model.AppLanguage
import com.zikir.app.data.model.DailyAmolStep
import com.zikir.app.data.model.DailyDhikrFormula
import com.zikir.app.ui.components.ArabicText
import com.zikir.app.ui.components.SectionCard
import com.zikir.app.ui.i18n.LocalAppStrings
import com.zikir.app.ui.theme.BanglaFont

private fun resolveDailyVibrator(context: Context): Vibrator? = runCatching {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }
}.getOrNull()

private fun vibrateTap(vibrator: Vibrator?) {
    if (vibrator == null || !vibrator.hasVibrator()) return
    runCatching {
        val amp = if (vibrator.hasAmplitudeControl()) 125 else VibrationEffect.DEFAULT_AMPLITUDE
        vibrator.vibrate(VibrationEffect.createOneShot(20L, amp))
    }
}

private fun vibrateComplete(vibrator: Vibrator?) {
    if (vibrator == null || !vibrator.hasVibrator()) return
    runCatching {
        val timings = longArrayOf(0L, 45L, 70L, 55L)
        val effect = if (vibrator.hasAmplitudeControl()) {
            VibrationEffect.createWaveform(timings, intArrayOf(0, 160, 0, 185), -1)
        } else {
            VibrationEffect.createWaveform(timings, -1)
        }
        vibrator.vibrate(effect)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyAmolFlowScreen(
    state: DailyAmolUiState,
    initialStep: DailyAmolStep,
    onBack: () -> Unit,
    onOpenOverview: () -> Unit,
    onOpenSurah: (String) -> Unit,
    onMarkQuranDone: () -> Unit,
    onMarkHadithDone: () -> Unit,
    onTapDhikr: (DailyAmolStep, () -> Unit) -> Unit,
    onResetStep: (DailyAmolStep) -> Unit,
    onResetAllToday: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val vibrator = remember(context) { resolveDailyVibrator(context) }

    var activeStep by remember(initialStep) { mutableStateOf(initialStep) }
    var menuExpanded by remember { mutableStateOf(false) }
    var infoFormula by remember { mutableStateOf<DailyDhikrFormula?>(null) }

    val advanceAfter = { currentStep: DailyAmolStep ->
        val next = DailyAmolStep.entries
            .drop(DailyAmolStep.entries.indexOf(currentStep) + 1)
            .firstOrNull { !state.isCompleted(it) }
            ?: state.nextIncompleteStep?.takeIf { it != currentStep }
        if (next != null) {
            activeStep = next
        } else {
            onOpenOverview()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = strings.dailyAmol.dailyAmolBadge,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_back),
                            contentDescription = null
                        )
                    }
                },
                actions = {
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_more_vert),
                                contentDescription = strings.dailyAmol.dailyAmolViewAll
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(strings.dailyAmol.dailyAmolViewAll) },
                                onClick = {
                                    menuExpanded = false
                                    onOpenOverview()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(strings.dailyAmol.dailyAmolResetStep) },
                                onClick = {
                                    menuExpanded = false
                                    onResetStep(activeStep)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(strings.dailyAmol.dailyAmolResetToday) },
                                onClick = {
                                    menuExpanded = false
                                    onResetAllToday()
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
        ) {
            // 5-segment progress indicator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DailyAmolStep.entries.forEach { step ->
                    val isDone = state.isCompleted(step)
                    val isCurrent = step == activeStep
                    val barColor = when {
                        isDone -> MaterialTheme.colorScheme.primary
                        isCurrent -> MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(barColor)
                            .clickable { activeStep = step }
                    )
                }
            }

            when (activeStep) {
                DailyAmolStep.QURAN -> QuranStepContent(
                    state = state,
                    onOpenSurah = onOpenSurah,
                    onMarkDoneAndNext = {
                        if (!state.isCompleted(DailyAmolStep.QURAN)) {
                            onMarkQuranDone()
                            if (state.hapticEnabled) vibrateComplete(vibrator)
                        }
                        advanceAfter(DailyAmolStep.QURAN)
                    }
                )
                DailyAmolStep.HADITH -> HadithStepContent(
                    state = state,
                    onMarkDoneAndNext = {
                        if (!state.isCompleted(DailyAmolStep.HADITH)) {
                            onMarkHadithDone()
                            if (state.hapticEnabled) vibrateComplete(vibrator)
                        }
                        advanceAfter(DailyAmolStep.HADITH)
                    }
                )
                DailyAmolStep.DUROOD,
                DailyAmolStep.ISTIGHFAR,
                DailyAmolStep.ZIKIR -> DhikrStepContent(
                    step = activeStep,
                    state = state,
                    onTap = {
                        if (state.hapticEnabled) vibrateTap(vibrator)
                        onTapDhikr(activeStep) {
                            if (state.hapticEnabled) vibrateComplete(vibrator)
                        }
                    },
                    onOpenInfo = { infoFormula = state.formulaFor(activeStep) },
                    onNextStep = { advanceAfter(activeStep) },
                    onOpenOverview = onOpenOverview
                )
            }
        }
    }

    infoFormula?.let { formula ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val lang = state.settings.appLanguage
        ModalBottomSheet(
            onDismissRequest = { infoFormula = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Text(
                    text = strings.dailyAmol.dailyAmolInfoAndSource,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                ) {
                    Text(
                        text = if (lang == AppLanguage.BANGLA) formula.referenceBn else formula.referenceEn,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (lang == AppLanguage.BANGLA) formula.noteBn else formula.noteEn,
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = { infoFormula = null },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = CircleShape
                ) {
                    Text(
                        text = strings.dailyAmol.dailyAmolReturnToAmol,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun QuranStepContent(
    state: DailyAmolUiState,
    onOpenSurah: (String) -> Unit,
    onMarkDoneAndNext: () -> Unit
) {
    val strings = LocalAppStrings.current
    val lang = state.settings.appLanguage
    val surah = state.todaySurah
    val reflection = state.todayReflection
    val isDone = state.isCompleted(DailyAmolStep.QURAN)

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.ic_surah),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = strings.dailyAmol.dailyAmolTodaysQuran,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (reflection != null) {
                Text(
                    text = if (lang == AppLanguage.BANGLA) reflection.themeBn else reflection.themeEn,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
            if (surah != null) {
                val rangeText = NumberFormatter.localizeDigits(surah.ayahRange, lang)
                val name = if (lang == AppLanguage.BANGLA) surah.nameBn else surah.nameEn
                Text(
                    text = "$name · $rangeText",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(14.dp))

                SectionCard {
                    ArabicText(
                        text = "أَعُوْذُ بِاللّٰهِ مِنَ الشَّيْطٰنِ الرَّجِيْمِ",
                        fontSizeSp = (state.settings.arabicFontSizeSp - 5f).coerceAtLeast(18f),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        tajweedEnabled = false
                    )
                    if (surah.showBismillah) {
                        Spacer(modifier = Modifier.height(6.dp))
                        ArabicText(
                            text = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ",
                            fontSizeSp = (state.settings.arabicFontSizeSp - 3f).coerceAtLeast(20f),
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                            tajweedEnabled = false
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    surah.ayahs.forEachIndexed { idx, ayah ->
                        if (idx > 0) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = NumberFormatter.localizeDigits(ayah.number.toString(), lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        ArabicText(
                            text = ayah.ar,
                            fontSizeSp = state.settings.arabicFontSizeSp,
                            tajweedEnabled = state.settings.tajweedColorEnabled
                        )
                        if (state.settings.showBanglaPronunciation && ayah.bnPronunciation.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = ayah.bnPronunciation,
                                fontFamily = BanglaFont,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.88f)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (lang == AppLanguage.BANGLA) ayah.bn else ayah.en,
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onOpenSurah(surah.id) }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_open_in_new),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.dailyAmol.dailyAmolOpenInSurah,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (reflection != null) {
                Spacer(modifier = Modifier.height(8.dp))
                CalloutTipCard(
                    title = strings.dailyAmol.dailyAmolReflectTitle,
                    body = if (lang == AppLanguage.BANGLA) reflection.reflectBn else reflection.reflectEn
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        BottomActionFooter(
            label = if (isDone) strings.dailyAmol.dailyAmolNextStepCta else strings.dailyAmol.dailyAmolMarkQuranDone,
            iconRes = if (isDone) R.drawable.ic_arrow_right else R.drawable.ic_double_check,
            onClick = onMarkDoneAndNext
        )
    }
}

@Composable
private fun HadithStepContent(
    state: DailyAmolUiState,
    onMarkDoneAndNext: () -> Unit
) {
    val strings = LocalAppStrings.current
    val lang = state.settings.appLanguage
    val hadith = state.todayHadith
    val isDone = state.isCompleted(DailyAmolStep.HADITH)

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.ic_daily_hadith),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = strings.dailyAmol.dailyAmolTodaysHadith,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            if (hadith != null) {
                Text(
                    text = if (lang == AppLanguage.BANGLA) hadith.titleBn else hadith.titleEn,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (lang == AppLanguage.BANGLA) hadith.referenceBn else hadith.referenceEn,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(14.dp))

                SectionCard {
                    Text(
                        text = strings.dailyAmol.dailyAmolHadithExcerpt,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    ArabicText(
                        text = hadith.ar,
                        fontSizeSp = (state.settings.arabicFontSizeSp - 2f).coerceAtLeast(22f),
                        tajweedEnabled = false
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = if (lang == AppLanguage.BANGLA) hadith.bn else hadith.en,
                        style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 26.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                CalloutTipCard(
                    title = strings.dailyAmol.dailyAmolActionTitle,
                    body = if (lang == AppLanguage.BANGLA) hadith.actionTipBn else hadith.actionTipEn
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        BottomActionFooter(
            label = if (isDone) strings.dailyAmol.dailyAmolNextStepCta else strings.dailyAmol.dailyAmolMarkHadithDone,
            iconRes = if (isDone) R.drawable.ic_arrow_right else R.drawable.ic_double_check,
            onClick = onMarkDoneAndNext
        )
    }
}

@Composable
private fun DhikrStepContent(
    step: DailyAmolStep,
    state: DailyAmolUiState,
    onTap: () -> Unit,
    onOpenInfo: () -> Unit,
    onNextStep: () -> Unit,
    onOpenOverview: () -> Unit
) {
    val strings = LocalAppStrings.current
    val lang = state.settings.appLanguage
    val formula = state.formulaFor(step)
    val count = state.countFor(step)
    val target = state.targetFor(step)
    val isDone = state.isCompleted(step)
    val fraction = state.fractionFor(step)

    val animatedProgress by animateFloatAsState(
        targetValue = fraction,
        animationSpec = tween(durationMillis = 200),
        label = "dhikr_progress"
    )
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && !isDone) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "dhikr_press_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(step.iconRes()),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = strings.dailyAmol.dailyAmolDhikrHeader,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (lang == AppLanguage.BANGLA) formula.headlineBn else formula.headlineEn,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenInfo)
                    .padding(vertical = 4.dp, horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_info_circle),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = strings.dailyAmol.dailyAmolInfoAndSource,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        ArabicText(
            text = formula.ar,
            fontSizeSp = state.settings.arabicFontSizeSp.coerceAtMost(32f),
            textAlign = TextAlign.Center,
            tajweedEnabled = false
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = formula.bnPronunciation,
            fontFamily = BanglaFont,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (lang == AppLanguage.BANGLA) formula.bn else formula.en,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(30.dp))

        val trackColor = MaterialTheme.colorScheme.outlineVariant
        val primaryColor = MaterialTheme.colorScheme.primary
        val fillColor = if (isDone) {
            primaryColor.copy(alpha = 0.14f)
        } else {
            MaterialTheme.colorScheme.surface
        }

        Box(
            modifier = Modifier
                .size(216.dp)
                .scale(scale)
                .clip(CircleShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = !isDone,
                    onClick = onTap
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 10.dp.toPx()
                val diameter = size.minDimension - strokeWidth
                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                drawCircle(
                    color = fillColor,
                    radius = diameter / 2f - strokeWidth * 0.25f
                )
                drawArc(
                    color = trackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(diameter, diameter),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                if (animatedProgress > 0f) {
                    drawArc(
                        color = primaryColor,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(diameter, diameter),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = NumberFormatter.localizeDigits(count.toString(), lang),
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 52.sp),
                    fontWeight = FontWeight.Bold,
                    color = if (isDone) primaryColor else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "/ ${NumberFormatter.localizeDigits(target.toString(), lang)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isDone) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.dailyAmol.dailyAmolStepCompletedMsg,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onNextStep,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = CircleShape
            ) {
                Text(
                    text = strings.dailyAmol.dailyAmolNextStepCta,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_right),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        } else {
            Text(
                text = strings.dailyAmol.dailyAmolTapToCount,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.weight(1f, fill = true))
        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onOpenOverview)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.dailyAmol.dailyAmolSeeAllToday,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                painter = painterResource(R.drawable.ic_arrow_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun CalloutTipCard(
    title: String,
    body: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.ic_bulb),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun BottomActionFooter(
    label: String,
    iconRes: Int,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.background,
        tonalElevation = 0.dp
    ) {
        Button(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .height(50.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
