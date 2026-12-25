# Zikir — Logo & Color Guidelines

> **Approved Direction:** Concept D (`Mihrab Sanctuary`) · **Palette:** Ocean Cyan-Teal (v3.0) · **Themes:** System / Light / Dark

## 1. The logo
- **Idea**: Stately pointed Islamic *Mihrab* arch emblem with subtly rounded base corners framing a carved negative-space *Hilal* crescent and a four-point dawn star.
- **Versions**:
  - Horizontal (`zikir-horizontal-color.svg`, `zikir-horizontal-dark.svg`)
  - Stacked (`zikir-stacked-color.svg`)
  - Symbol-only (`zikir-symbol-color.svg`, `zikir-symbol-dark.svg`, `zikir-symbol-on-primary.svg`)
  - Wordmark-only (`zikir-wordmark-color.svg`)
  - Android Adaptive Icon layers (`android/ic_launcher_background.svg`, `ic_launcher_foreground.svg`, `ic_launcher_monochrome.svg`)
- **Files**: All master SVGs live in `design/logo/kit/`; exported PNG/SVG variants live in `design/logo/kit/exports/`.

## 2. Clear space
Keep a clear zone of at least **1 × dawn star width** around the symbol or lockup on all sides. The zone scales proportionally with the mark.

## 3. Minimum size
| Version | Screen | Print |
|---|---|---|
| Horizontal lockup | 96 px wide | 25 mm wide |
| Symbol / App Icon | 16 px (use solid icon cut) | 6 mm |

## 4. Colour — Ocean Cyan-Teal

### Core Brand Palette
| Name | HEX | RGB | CMYK (approx.) | Role |
|---|---|---|---|---|
| Ocean Primary | `#0B7091` | 11, 112, 145 | 92, 23, 0, 43 | Light primary, wordmark, Adaptive icon background |
| Lagoon Cyan | `#189AB4` | 24, 154, 180 | 87, 14, 0, 29 | Light secondary, light symbol nuqta |
| Ice Cyan | `#D8F0F8` | 216, 240, 248 | 13, 3, 0, 3 | Light primary container, widget nuqta |
| Sky Mist | `#F5FAFC` | 245, 250, 252 | 3, 1, 0, 1 | Light app background |
| Luminous Cyan | `#4DC4E0` | 77, 196, 224 | 66, 13, 0, 12 | Dark primary, dark symbol body |
| Aqua Glow | `#7AD8EC` | 122, 216, 236 | 48, 8, 0, 7 | Dark secondary, dark & adaptive icon nuqta |
| Deep Ocean | `#0A131A` | 10, 19, 26 | 62, 27, 0, 90 | Dark app background |

### Material 3 `ColorScheme` Tokens (App Implementation)

| Token | Light Mode | Dark Mode |
|---|---|---|
| `primary` | `#0B7091` | `#4DC4E0` |
| `onPrimary` | `#FFFFFF` | `#032D3A` |
| `primaryContainer` | `#D8F0F8` | `#123E52` |
| `onPrimaryContainer` | `#063547` | `#C5EEF9` |
| `secondary` | `#189AB4` | `#7AD8EC` |
| `onSecondary` | `#FFFFFF` | `#04313D` |
| `secondaryContainer` | `#E1F3F8` | `#143545` |
| `onSecondaryContainer` | `#0B7091` | `#BCEBF7` |
| `tertiary` | `#966404` | `#F5C45A` |
| `onTertiary` | `#FFFFFF` | `#3B2800` |
| `tertiaryContainer` | `#FFF1D2` | `#3D2E10` |
| `onTertiaryContainer` | `#4A3200` | `#FFE3A0` |
| `background` | `#F5FAFC` | `#0A131A` |
| `onBackground` | `#0F2530` | `#E6F2F7` |
| `surface` | `#FFFFFF` | `#101D26` |
| `onSurface` | `#0F2530` | `#E6F2F7` |
| `surfaceVariant` | `#E9F3F7` | `#182A36` |
| `onSurfaceVariant` | `#4E6570` | `#8FAAB8` |
| `outline` | `#B8CFD9` | `#4D6B7A` |
| `outlineVariant` | `#D8E7EE` | `#203442` |
| `surfaceContainerLowest` | `#FFFFFF` | `#060D12` |
| `surfaceContainerLow` | `#EFF7FA` | `#101D26` |
| `surfaceContainer` | `#E9F3F7` | `#152530` |
| `surfaceContainerHigh` | `#DFECF2` | `#1C303E` |
| `surfaceContainerHighest` | `#D0E2EA` | `#243B4B` |

**Theme Switching**: Supports `System`, `Light`, and `Dark` modes (user-selectable in Settings and persisted offline via Jetpack Preferences DataStore).

**Approved logo/background pairs**:
- Light color lockup on `#F5FAFC` or `#FFFFFF`
- Dark color lockup on `#0A131A` or `#101D26`
- White `Mihrab Sanctuary` (`#FFFFFF`, `evenOdd` negative-space crescent & star) on `#0B7091`
- One-color black on white · One-color white on dark/primary

## 5. Typography (Bundled Local Fonts)
- **Arabic (Qur'an & Duas):** `res/font/indopak.ttf` (IndoPak script)
- **Bangla UI & Translations:** `res/font/noto_serif_bengali.ttf`
- **English UI & Numbers:** `res/font/plus_jakarta_sans.ttf`
- **Logo Wordmark (`ZIKIR`):** Custom geometric vector paths (no font dependency)

## 6. Android Adaptive Icon Spec
- Canvas: `108 × 108 dp`, artwork optically centered inside the `66 dp` safe circle (max radius `29.1 dp` from `(54, 54)`).
- Background: Solid `#0B7091`.
- Foreground: White `Mihrab Sanctuary` (`#FFFFFF`, `android:fillType="evenOdd"`) carving the crescent and dawn star cleanly in negative space.
- Monochrome (API 33+ Themed Icons): Single-color `#000000` vector (`android:fillType="evenOdd"`).

## 7. Don'ts
Don't stretch or squash · don't recolour outside the Ocean Cyan-Teal palette · don't rotate · don't add drop shadows, outlines, or gradients (except the approved widget tile `#189AB4 → #084C63`) · don't rearrange or resize lockup parts · don't re-type the `ZIKIR` wordmark in a font.

## 8. Handover Notes
- Source master files: `design/logo/kit/`
- Exploration drafts preserved in: `design/logo/` (`-v1`, `-v2`, `-v3`)
- All masters contain pure vector paths with zero `<text>`, zero strokes, and zero filters.
