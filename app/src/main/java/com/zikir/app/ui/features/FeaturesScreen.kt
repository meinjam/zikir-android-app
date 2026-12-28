package com.zikir.app.ui.features

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zikir.app.R
import com.zikir.app.data.engine.LocationHelper
import com.zikir.app.data.engine.NumberFormatter
import com.zikir.app.data.model.AppLanguage
import com.zikir.app.data.model.LocationSource
import com.zikir.app.data.model.UserSettings
import com.zikir.app.ui.i18n.LocalAppStrings
import kotlin.math.roundToInt

private data class FeatureTile(
    val id: String,
    @DrawableRes val iconRes: Int,
    val title: String,
    val subtitle: String,
    val badge: String? = null,
    val onClick: () -> Unit
)

@Composable
fun FeaturesScreen(
    settings: UserSettings,
    amolCompletedToday: Int,
    amolTotalToday: Int,
    tasbihTotalToday: Int,
    activeHijriMonthLabel: String,
    specialPrayersCount: Int,
    fallbackDistrictCoords: Pair<Double, Double>?,
    contentPadding: PaddingValues,
    onOpenAmolTracker: () -> Unit,
    onOpenTasbih: () -> Unit,
    onOpenAsmaulHusna: () -> Unit,
    onOpenIslamicMonths: () -> Unit,
    onOpenSpecialPrayers: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val lang: AppLanguage = settings.appLanguage

    val launchNearbyMosques: (Boolean) -> Unit = { tryLiveLocation ->
        val liveCoords = if (tryLiveLocation) LocationHelper.getLastKnownCoordinates(context) else null
        val cachedGpsCoords = if (
            settings.locationSource == LocationSource.GPS &&
            settings.gpsLat != null &&
            settings.gpsLng != null
        ) {
            settings.gpsLat to settings.gpsLng
        } else {
            null
        }
        val coords = liveCoords ?: cachedGpsCoords ?: fallbackDistrictCoords
        val opened = NearbyMosqueHelper.openNearbyMosques(context, coords?.first, coords?.second)
        if (!opened) {
            Toast.makeText(context, strings.mosqueMapUnavailable, Toast.LENGTH_SHORT).show()
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        launchNearbyMosques(granted)
    }

    val amolProgress = if (amolTotalToday > 0) {
        (amolCompletedToday.toFloat() / amolTotalToday).coerceIn(0f, 1f)
    } else {
        0f
    }
    val amolPctText = "${NumberFormatter.localizeDigits((amolProgress * 100f).roundToInt().toString(), lang)}%"
    val amolBadge = "${NumberFormatter.localizeDigits(amolCompletedToday.toString(), lang)}/${NumberFormatter.localizeDigits(amolTotalToday.toString(), lang)}"
    val tasbihBadge = if (tasbihTotalToday > 0) {
        "${NumberFormatter.localizeDigits(tasbihTotalToday.toString(), lang)} ${strings.tasbihTodayLabel}"
    } else {
        null
    }

    val toolTiles = listOf(
        FeatureTile(
            id = "tasbih",
            iconRes = R.drawable.ic_tasbih,
            title = strings.featureTasbihTitle,
            subtitle = strings.featureTasbihSubtitle,
            badge = tasbihBadge,
            onClick = onOpenTasbih
        ),
        FeatureTile(
            id = "nearby_mosque",
            iconRes = R.drawable.ic_mosque,
            title = strings.featureNearbyMosqueTitle,
            subtitle = strings.featureNearbyMosqueSubtitle,
            badge = null,
            onClick = {
                if (LocationHelper.hasCoarseLocationPermission(context)) {
                    launchNearbyMosques(true)
                } else {
                    locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                }
            }
        ),
        FeatureTile(
            id = "asmaul_husna",
            iconRes = R.drawable.ic_asmaul_husna,
            title = strings.featureAsmaulHusnaTitle,
            subtitle = strings.featureAsmaulHusnaSubtitle,
            badge = NumberFormatter.localizeDigits("99", lang),
            onClick = onOpenAsmaulHusna
        ),
        FeatureTile(
            id = "islamic_months",
            iconRes = R.drawable.ic_hijri_months,
            title = strings.featureIslamicMonthsTitle,
            subtitle = strings.featureIslamicMonthsSubtitle,
            badge = activeHijriMonthLabel.ifBlank { null },
            onClick = onOpenIslamicMonths
        ),
        FeatureTile(
            id = "special_prayers",
            iconRes = R.drawable.ic_special_prayers,
            title = strings.featureSpecialPrayersTitle,
            subtitle = strings.featureSpecialPrayersSubtitle,
            badge = if (specialPrayersCount > 0) {
                NumberFormatter.localizeDigits(specialPrayersCount.toString(), lang)
            } else {
                null
            },
            onClick = onOpenSpecialPrayers
        )
    )

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxSize()
            .consumeWindowInsets(contentPadding),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 14.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(
            key = "header",
            contentType = "header",
            span = { GridItemSpan(maxLineSpan) }
        ) {
            Column(modifier = Modifier.padding(bottom = 2.dp)) {
                Text(
                    text = strings.featuresTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = strings.featuresSubtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Featured Amol Tracker banner card (Muslim Day style)
        item(
            key = "amol_banner",
            contentType = "banner",
            span = { GridItemSpan(maxLineSpan) }
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                onClick = onOpenAmolTracker
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularPercentRing(
                        progress = amolProgress,
                        label = amolPctText,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.amolTrackTodayTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.tertiaryContainer)
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = amolBadge,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                    Icon(
                        painter = painterResource(R.drawable.ic_chevron_right),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        item(
            key = "tools_title",
            contentType = "section_title",
            span = { GridItemSpan(maxLineSpan) }
        ) {
            Text(
                text = strings.featuresToolsSection,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        items(
            items = toolTiles,
            key = { it.id },
            contentType = { "feature_tile" }
        ) { tile ->
            FeatureTileCard(tile = tile)
        }
    }
}

@Composable
private fun FeatureTileCard(tile: FeatureTile) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(168.dp),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        onClick = tile.onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(tile.iconRes),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(24.dp)
                    )
                }
                if (!tile.badge.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = tile.badge,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = tile.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = tile.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
