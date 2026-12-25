package com.zikir.app.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Light palette: crisp Ocean Cyan-Teal matching the hero card family without green cast
val OceanPrimaryLight = Color(0xFF0B7091)
val OceanOnPrimaryLight = Color(0xFFFFFFFF)
val OceanPrimaryContainerLight = Color(0xFFD8F0F8)
val OceanOnPrimaryContainerLight = Color(0xFF063547)
val OceanSecondaryLight = Color(0xFF189AB4)
val OceanOnSecondaryLight = Color(0xFFFFFFFF)
val OceanSecondaryContainerLight = Color(0xFFE1F3F8)
val OceanOnSecondaryContainerLight = Color(0xFF0B7091)
val OceanTertiaryLight = Color(0xFF966404)
val OceanOnTertiaryLight = Color(0xFFFFFFFF)
val OceanTertiaryContainerLight = Color(0xFFFFF1D2)
val OceanOnTertiaryContainerLight = Color(0xFF4A3200)
val OceanBackgroundLight = Color(0xFFF5FAFC)
val OceanOnBackgroundLight = Color(0xFF0F2530)
val OceanSurfaceLight = Color(0xFFFFFFFF)
val OceanOnSurfaceLight = Color(0xFF0F2530)
val OceanSurfaceVariantLight = Color(0xFFE9F3F7)
val OceanOnSurfaceVariantLight = Color(0xFF4E6570)
val OceanOutlineLight = Color(0xFFB8CFD9)
val OceanOutlineVariantLight = Color(0xFFD8E7EE)

// Dark palette: deep ocean-navy surfaces harmonized with the ocean cyan-teal hero sky
val OceanPrimaryDark = Color(0xFF4DC4E0)
val OceanOnPrimaryDark = Color(0xFF032D3A)
val OceanPrimaryContainerDark = Color(0xFF123E52)
val OceanOnPrimaryContainerDark = Color(0xFFC5EEF9)
val OceanSecondaryDark = Color(0xFF7AD8EC)
val OceanOnSecondaryDark = Color(0xFF04313D)
val OceanSecondaryContainerDark = Color(0xFF143545)
val OceanOnSecondaryContainerDark = Color(0xFFBCEBF7)
val OceanTertiaryDark = Color(0xFFF5C45A)
val OceanOnTertiaryDark = Color(0xFF3B2800)
val OceanTertiaryContainerDark = Color(0xFF3D2E10)
val OceanOnTertiaryContainerDark = Color(0xFFFFE3A0)
val OceanBackgroundDark = Color(0xFF0A131A)
val OceanOnBackgroundDark = Color(0xFFE6F2F7)
val OceanSurfaceDark = Color(0xFF101D26)
val OceanOnSurfaceDark = Color(0xFFE6F2F7)
val OceanSurfaceVariantDark = Color(0xFF182A36)
val OceanOnSurfaceVariantDark = Color(0xFF8FAAB8)
val OceanOutlineDark = Color(0xFF4D6B7A)
val OceanOutlineVariantDark = Color(0xFF203442)

val PrayerDotAmber = Color(0xFFF5B83D)

val SkyFajr = listOf(Color(0xFF10283D), Color(0xFF174863), Color(0xFF1C657D))
val SkyMorning = listOf(Color(0xFF0A5873), Color(0xFF0F6D8A), Color(0xFF127A94))
val SkyDhuhr = listOf(Color(0xFF0A546E), Color(0xFF0E6882), Color(0xFF12788E))
val SkyAsr = listOf(Color(0xFF14425C), Color(0xFF1F5B73), Color(0xFF184C63))
val SkyMaghrib = listOf(Color(0xFF1E2242), Color(0xFF4D344E), Color(0xFF18394F))
val SkyIsha = listOf(Color(0xFF081B29), Color(0xFF0E3045), Color(0xFF071722))

val ForbiddenTitleLight = Color(0xFFC83A3E)
val ForbiddenPillBgLight = Color(0xFFFDE8E6)
val ForbiddenTitleDark = Color(0xFFFF9490)
val ForbiddenPillBgDark = Color(0xFF2E1A1B)
val ForbiddenHeroRed = Color(0xFFFF9490)

// Color-coded Tajweed semantic palette (verified for contrast on Light #FFFFFF & Dark #101D26)
val TajweedGhunnahLight = Color(0xFFC25E00)
val TajweedGhunnahDark = Color(0xFFFB923C)
val TajweedIkhfaLight = Color(0xFF1D6CE0)
val TajweedIkhfaDark = Color(0xFF60A5FA)
val TajweedIdghamGhunnahLight = Color(0xFF15803D)
val TajweedIdghamGhunnahDark = Color(0xFF4ADE80)
val TajweedIdghamNoGhunnahLight = Color(0xFF768791)
val TajweedIdghamNoGhunnahDark = Color(0xFF7C93A1)
val TajweedIqlabLight = Color(0xFF7C3AED)
val TajweedIqlabDark = Color(0xFFC084FC)
val TajweedQalqalahLight = Color(0xFFCC2936)
val TajweedQalqalahDark = Color(0xFFF87171)

val ZikirLightColorScheme = lightColorScheme(
    primary = OceanPrimaryLight,
    onPrimary = OceanOnPrimaryLight,
    primaryContainer = OceanPrimaryContainerLight,
    onPrimaryContainer = OceanOnPrimaryContainerLight,
    secondary = OceanSecondaryLight,
    onSecondary = OceanOnSecondaryLight,
    secondaryContainer = OceanSecondaryContainerLight,
    onSecondaryContainer = OceanOnSecondaryContainerLight,
    tertiary = OceanTertiaryLight,
    onTertiary = OceanOnTertiaryLight,
    tertiaryContainer = OceanTertiaryContainerLight,
    onTertiaryContainer = OceanOnTertiaryContainerLight,
    background = OceanBackgroundLight,
    onBackground = OceanOnBackgroundLight,
    surface = OceanSurfaceLight,
    onSurface = OceanOnSurfaceLight,
    surfaceVariant = OceanSurfaceVariantLight,
    onSurfaceVariant = OceanOnSurfaceVariantLight,
    outline = OceanOutlineLight,
    outlineVariant = OceanOutlineVariantLight,
    surfaceContainerLowest = OceanSurfaceLight,
    surfaceContainerLow = Color(0xFFEFF7FA),
    surfaceContainer = OceanSurfaceVariantLight,
    surfaceContainerHigh = Color(0xFFDFECF2),
    surfaceContainerHighest = Color(0xFFD0E2EA)
)

val ZikirDarkColorScheme = darkColorScheme(
    primary = OceanPrimaryDark,
    onPrimary = OceanOnPrimaryDark,
    primaryContainer = OceanPrimaryContainerDark,
    onPrimaryContainer = OceanOnPrimaryContainerDark,
    secondary = OceanSecondaryDark,
    onSecondary = OceanOnSecondaryDark,
    secondaryContainer = OceanSecondaryContainerDark,
    onSecondaryContainer = OceanOnSecondaryContainerDark,
    tertiary = OceanTertiaryDark,
    onTertiary = OceanOnTertiaryDark,
    tertiaryContainer = OceanTertiaryContainerDark,
    onTertiaryContainer = OceanOnTertiaryContainerDark,
    background = OceanBackgroundDark,
    onBackground = OceanOnBackgroundDark,
    surface = OceanSurfaceDark,
    onSurface = OceanOnSurfaceDark,
    surfaceVariant = OceanSurfaceVariantDark,
    onSurfaceVariant = OceanOnSurfaceVariantDark,
    outline = OceanOutlineDark,
    outlineVariant = OceanOutlineVariantDark,
    surfaceContainerLowest = Color(0xFF060D12),
    surfaceContainerLow = OceanSurfaceDark,
    surfaceContainer = Color(0xFF152530),
    surfaceContainerHigh = Color(0xFF1C303E),
    surfaceContainerHighest = Color(0xFF243B4B)
)
