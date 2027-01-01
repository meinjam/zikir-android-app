package com.zikir.app.ui.dailyamol

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zikir.app.R
import com.zikir.app.data.engine.NumberFormatter
import com.zikir.app.data.model.AppLanguage
import com.zikir.app.data.model.DailyAmolStep
import com.zikir.app.ui.components.SectionCard
import com.zikir.app.ui.i18n.AppStrings
import com.zikir.app.ui.i18n.LocalAppStrings

internal fun DailyAmolStep.iconRes(): Int = when (this) {
    DailyAmolStep.QURAN -> R.drawable.ic_surah
    DailyAmolStep.HADITH -> R.drawable.ic_daily_hadith
    DailyAmolStep.DUROOD -> R.drawable.ic_daily_heart
    DailyAmolStep.ISTIGHFAR -> R.drawable.ic_daily_leaf
    DailyAmolStep.ZIKIR -> R.drawable.ic_daily_sun
}

internal fun DailyAmolStep.label(strings: AppStrings): String = when (this) {
    DailyAmolStep.QURAN -> strings.dailyAmol.dailyAmolQuran
    DailyAmolStep.HADITH -> strings.dailyAmol.dailyAmolHadith
    DailyAmolStep.DUROOD -> strings.dailyAmol.dailyAmolDurood
    DailyAmolStep.ISTIGHFAR -> strings.dailyAmol.dailyAmolIstighfar
    DailyAmolStep.ZIKIR -> strings.dailyAmol.dailyAmolZikir
}

@Composable
internal fun StepProgressRingIcon(
    iconRes: Int,
    fraction: Float,
    isCompleted: Boolean,
    size: Dp = 52.dp,
    strokeWidth: Dp = 3.dp
) {
    val animatedFraction by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 320),
        label = "daily_amol_ring"
    )
    val trackColor = MaterialTheme.colorScheme.outlineVariant
    val primaryColor = MaterialTheme.colorScheme.primary
    val containerColor = if (isCompleted) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    }

    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
            val diameter = this.size.minDimension - strokePx
            val topLeft = Offset(strokePx / 2f, strokePx / 2f)
            drawCircle(
                color = containerColor,
                radius = diameter / 2f - strokePx * 0.4f
            )
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = Size(diameter, diameter),
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            if (animatedFraction > 0f) {
                drawArc(
                    color = primaryColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedFraction,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(diameter, diameter),
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = primaryColor,
            modifier = Modifier.size(size * 0.42f)
        )
        if (isCompleted) {
            Surface(
                shape = CircleShape,
                color = primaryColor,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(18.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun DailyAmolHomeCard(
    state: DailyAmolUiState,
    onOpenStep: (DailyAmolStep) -> Unit,
    onOpenOverview: () -> Unit,
    onResetToday: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val lang = state.settings.appLanguage
    var menuExpanded by remember { mutableStateOf(false) }

    val completedText = NumberFormatter.localizeDigits("${state.completedCount}/5", lang)
    val nextStep = state.nextIncompleteStep
    val ctaLabel = if (nextStep == null) {
        strings.dailyAmol.dailyAmolAllDoneCta
    } else if (lang == AppLanguage.BANGLA) {
        "${nextStep.label(strings)} ${strings.dailyAmol.dailyAmolStartWithSuffix}"
    } else {
        "${strings.dailyAmol.dailyAmolStartWithSuffix} ${nextStep.label(strings)}"
    }

    SectionCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_daily_leaf),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${strings.dailyAmol.dailyAmolBadge} · $completedText",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_more_vert),
                        contentDescription = strings.dailyAmol.dailyAmolViewAll,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(strings.dailyAmol.dailyAmolViewAll) },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_list_view),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onOpenOverview()
                        }
                    )
                    if (state.completedCount > 0 ||
                        state.progress.duroodCount > 0 ||
                        state.progress.istighfarCount > 0 ||
                        state.progress.zikirCount > 0
                    ) {
                        DropdownMenuItem(
                            text = { Text(strings.dailyAmol.dailyAmolResetToday) },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(R.drawable.ic_reset),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onResetToday()
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = strings.dailyAmol.dailyAmolTitle,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 21.sp,
                lineHeight = 28.sp
            ),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = strings.dailyAmol.dailyAmolSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            DailyAmolStep.entries.forEach { step ->
                val count = NumberFormatter.localizeDigits(state.countFor(step).toString(), lang)
                val target = NumberFormatter.localizeDigits(state.targetFor(step).toString(), lang)
                val stepDone = state.isCompleted(step)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onOpenStep(step) }
                        .padding(vertical = 6.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    StepProgressRingIcon(
                        iconRes = step.iconRes(),
                        fraction = state.fractionFor(step),
                        isCompleted = stepDone,
                        size = 50.dp,
                        strokeWidth = 2.8.dp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = step.label(strings),
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                        fontWeight = if (stepDone) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (stepDone) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "$count/$target",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (nextStep != null) onOpenStep(nextStep) else onOpenOverview()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text(
                text = ctaLabel,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                painter = painterResource(
                    if (nextStep != null) R.drawable.ic_arrow_right else R.drawable.ic_check
                ),
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
