package com.zikir.app.ui.features

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zikir.app.R
import com.zikir.app.data.engine.NumberFormatter
import com.zikir.app.data.model.AppLanguage
import com.zikir.app.data.model.TASBIH_PRESETS
import com.zikir.app.data.model.TasbihPreset
import com.zikir.app.ui.components.ArabicText
import com.zikir.app.ui.components.SectionCard
import com.zikir.app.ui.i18n.LocalAppStrings

private val QUICK_TARGETS = listOf(33, 34, 99, 100, 1000, 0)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TasbihScreen(
    state: TasbihUiState,
    onBack: () -> Unit,
    onTap: (() -> Unit) -> Unit,
    onSelectPreset: (TasbihPreset) -> Unit,
    onSetTarget: (Int) -> Unit,
    onReset: () -> Unit,
    onToggleHaptic: () -> Unit
) {
    val strings = LocalAppStrings.current
    val lang = state.settings.appLanguage
    val haptics = LocalHapticFeedback.current
    val data = state.data
    val preset = state.activePreset
    var showTargetDialog by remember { mutableStateOf(false) }

    val progressTarget = if (data.target > 0) {
        (data.count.toFloat() / data.target).coerceIn(0f, 1f)
    } else {
        1f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = tween(durationMillis = 180),
        label = "tasbih_arc_progress"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val activeColor = MaterialTheme.colorScheme.primary
    val presetTitle = if (lang == AppLanguage.BANGLA) preset.titleBn else preset.titleEn

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = strings.featureTasbihTitle,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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
                },
                actions = {
                    IconButton(onClick = onToggleHaptic) {
                        Icon(
                            painter = painterResource(R.drawable.ic_vibrate),
                            contentDescription = if (data.hapticEnabled) strings.tasbihVibrationOn else strings.tasbihVibrationOff,
                            tint = if (data.hapticEnabled) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                            },
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(onClick = onReset) {
                        Icon(
                            painter = painterResource(R.drawable.ic_reset),
                            contentDescription = strings.reset,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(
                    top = innerPadding.calculateTopPadding() + 8.dp,
                    bottom = innerPadding.calculateBottomPadding() + 28.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(items = TASBIH_PRESETS, key = { it.id }) { item ->
                    val selected = item.id == preset.id
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectPreset(item) },
                        label = {
                            Text(
                                text = if (lang == AppLanguage.BANGLA) item.titleBn else item.titleEn,
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                SectionCard {
                    if (preset.ar.isNotBlank()) {
                        ArabicText(
                            text = preset.ar,
                            fontSizeSp = state.settings.arabicFontSizeSp.coerceAtMost(32f),
                            textAlign = TextAlign.Center,
                            tajweedEnabled = state.settings.tajweedColorEnabled
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    Text(
                        text = presetTitle,
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Large circular tap counter
            val interactionSource = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null
                    ) {
                        if (data.hapticEnabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onTap {
                            if (data.hapticEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokePx = 12.dp.toPx()
                    drawCircle(
                        color = trackColor,
                        style = Stroke(width = strokePx)
                    )
                    if (data.target > 0) {
                        drawArc(
                            color = activeColor,
                            startAngle = -90f,
                            sweepAngle = animatedProgress * 360f,
                            useCenter = false,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    } else {
                        drawCircle(
                            color = activeColor.copy(alpha = 0.45f),
                            style = Stroke(width = strokePx)
                        )
                    }
                }

                Surface(
                    modifier = Modifier.size(196.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = NumberFormatter.localizeDigits(data.count.toString(), lang),
                            fontSize = 52.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { showTargetDialog = true }
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            val targetLabel = if (data.target > 0) {
                                "${strings.repeatTarget}: ${NumberFormatter.localizeDigits(data.target.toString(), lang)}"
                            } else {
                                strings.tasbihFreeLabel
                            }
                            Text(
                                text = targetLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = strings.tasbihTapHint,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        TasbihStatItem(
                            label = strings.tasbihRoundsLabel,
                            value = NumberFormatter.localizeDigits(data.rounds.toString(), lang),
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(38.dp)
                                .background(MaterialTheme.colorScheme.outlineVariant)
                        )
                        TasbihStatItem(
                            label = strings.tasbihTodayLabel,
                            value = NumberFormatter.localizeDigits(state.displayTodayTotal.toString(), lang),
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(38.dp)
                                .background(MaterialTheme.colorScheme.outlineVariant)
                        )
                        TasbihStatItem(
                            label = strings.tasbihTotalLabel,
                            value = NumberFormatter.localizeDigits(data.allTimeTotal.toString(), lang),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    if (showTargetDialog) {
        var customText by remember {
            mutableStateOf(if (data.target > 0) data.target.toString() else "")
        }
        AlertDialog(
            onDismissRequest = { showTargetDialog = false },
            title = { Text(strings.tasbihTargetDialogTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        QUICK_TARGETS.forEach { t ->
                            FilterChip(
                                selected = data.target == t,
                                onClick = {
                                    onSetTarget(t)
                                    showTargetDialog = false
                                },
                                label = {
                                    Text(
                                        text = if (t == 0) {
                                            strings.tasbihFreeLabel
                                        } else {
                                            NumberFormatter.localizeDigits(t.toString(), lang)
                                        }
                                    )
                                }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = customText,
                        onValueChange = { raw -> customText = raw.filter { it.isDigit() }.take(5) },
                        placeholder = { Text(strings.tasbihCustomTargetHint) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val parsed = customText.toIntOrNull()
                        if (parsed != null && parsed >= 0) {
                            onSetTarget(parsed)
                            showTargetDialog = false
                        }
                    }
                ) {
                    Text(strings.saveLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTargetDialog = false }) {
                    Text(strings.cancelLabel)
                }
            }
        )
    }
}

@Composable
private fun TasbihStatItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
