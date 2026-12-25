package com.zikir.app.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val SagePrimaryLight = Color(0xFF2D6A4F)
val SageOnPrimaryLight = Color(0xFFFFFFFF)
val SagePrimaryContainerLight = Color(0xFFD8F3DC)
val SageOnPrimaryContainerLight = Color(0xFF0F3524)
val SageSecondaryLight = Color(0xFF40916C)
val SageOnSecondaryLight = Color(0xFFFFFFFF)
val SageSecondaryContainerLight = Color(0xFFE6F4EC)
val SageOnSecondaryContainerLight = Color(0xFF1B4332)
val SageBackgroundLight = Color(0xFFF7FAF8)
val SageOnBackgroundLight = Color(0xFF13211B)
val SageSurfaceLight = Color(0xFFFFFFFF)
val SageOnSurfaceLight = Color(0xFF13211B)
val SageSurfaceVariantLight = Color(0xFFEAF2ED)
val SageOnSurfaceVariantLight = Color(0xFF4A5E54)
val SageOutlineLight = Color(0xFFC5D6CC)
val SageOutlineVariantLight = Color(0xFFD5E3DA)

val SagePrimaryDark = Color(0xFF74C69D)
val SageOnPrimaryDark = Color(0xFF0A291C)
val SagePrimaryContainerDark = Color(0xFF1D4231)
val SageOnPrimaryContainerDark = Color(0xFFD8F3DC)
val SageSecondaryDark = Color(0xFFB7E4C7)
val SageOnSecondaryDark = Color(0xFF0E2B1E)
val SageSecondaryContainerDark = Color(0xFF1B3529)
val SageOnSecondaryContainerDark = Color(0xFFD8F3DC)
val SageBackgroundDark = Color(0xFF101714)
val SageOnBackgroundDark = Color(0xFFEDF5F0)
val SageSurfaceDark = Color(0xFF16201C)
val SageOnSurfaceDark = Color(0xFFEDF5F0)
val SageSurfaceVariantDark = Color(0xFF1E2C26)
val SageOnSurfaceVariantDark = Color(0xFF9AB0A5)
val SageOutlineDark = Color(0xFF6B8578)
val SageOutlineVariantDark = Color(0xFF2D4037)

val HeroTopLight = Color(0xFF1B4332)
val HeroBottomLight = Color(0xFF0E291F)
val HeroTopDark = Color(0xFF143326)
val HeroBottomDark = Color(0xFF0B1C15)
val PrayerDotAmber = Color(0xFFE9A825)

val SkyFajr = listOf(Color(0xFF142438), Color(0xFF234656), Color(0xFF355E58))
val SkyMorning = listOf(Color(0xFF174E42), Color(0xFF236B58), Color(0xFF2F7C63))
val SkyDhuhr = listOf(Color(0xFF14524B), Color(0xFF1F6A5F), Color(0xFF2A7A6B))
val SkyAsr = listOf(Color(0xFF25453C), Color(0xFF43593E), Color(0xFF2F4A3B))
val SkyMaghrib = listOf(Color(0xFF231F3A), Color(0xFF533447), Color(0xFF203533))
val SkyIsha = listOf(Color(0xFF0C2019), Color(0xFF143529), Color(0xFF091A14))

val ForbiddenTitleLight = Color(0xFFB33944)
val ForbiddenPillBgLight = Color(0xFFFDF2F3)
val ForbiddenTitleDark = Color(0xFFF28B94)
val ForbiddenPillBgDark = Color(0xFF2B1C1E)
val ForbiddenHeroRed = Color(0xFFFF8A8A)

val ZikirLightColorScheme = lightColorScheme(
    primary = SagePrimaryLight,
    onPrimary = SageOnPrimaryLight,
    primaryContainer = SagePrimaryContainerLight,
    onPrimaryContainer = SageOnPrimaryContainerLight,
    secondary = SageSecondaryLight,
    onSecondary = SageOnSecondaryLight,
    secondaryContainer = SageSecondaryContainerLight,
    onSecondaryContainer = SageOnSecondaryContainerLight,
    background = SageBackgroundLight,
    onBackground = SageOnBackgroundLight,
    surface = SageSurfaceLight,
    onSurface = SageOnSurfaceLight,
    surfaceVariant = SageSurfaceVariantLight,
    onSurfaceVariant = SageOnSurfaceVariantLight,
    outline = SageOutlineLight,
    outlineVariant = SageOutlineVariantLight,
    surfaceContainerLowest = SageSurfaceLight,
    surfaceContainerLow = Color(0xFFF3F8F5),
    surfaceContainer = SageSurfaceVariantLight,
    surfaceContainerHigh = Color(0xFFE2EDE6),
    surfaceContainerHighest = Color(0xFFD9E6DE)
)

val ZikirDarkColorScheme = darkColorScheme(
    primary = SagePrimaryDark,
    onPrimary = SageOnPrimaryDark,
    primaryContainer = SagePrimaryContainerDark,
    onPrimaryContainer = SageOnPrimaryContainerDark,
    secondary = SageSecondaryDark,
    onSecondary = SageOnSecondaryDark,
    secondaryContainer = SageSecondaryContainerDark,
    onSecondaryContainer = SageOnSecondaryContainerDark,
    background = SageBackgroundDark,
    onBackground = SageOnBackgroundDark,
    surface = SageSurfaceDark,
    onSurface = SageOnSurfaceDark,
    surfaceVariant = SageSurfaceVariantDark,
    onSurfaceVariant = SageOnSurfaceVariantDark,
    outline = SageOutlineDark,
    outlineVariant = SageOutlineVariantDark,
    surfaceContainerLowest = Color(0xFF0C1210),
    surfaceContainerLow = SageSurfaceDark,
    surfaceContainer = SageSurfaceVariantDark,
    surfaceContainerHigh = Color(0xFF24342D),
    surfaceContainerHighest = Color(0xFF2C3F36)
)
