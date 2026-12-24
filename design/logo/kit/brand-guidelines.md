# Zikir — Logo & Color Guidelines

> **Approved Direction:** Concept A (`Nuqta Dhal`) · **Palette:** Soft Botanical Sage · **Themes:** System / Light / Dark

## 1. The logo
- **Idea**: Geometric Arabic letter *Dhal* (`ذ` — the root letter of *Dhikr / Zikir*) constructed on a crisp 45° Qalam cut with a diamond *nuqta* dot above.
- **Versions**:
  - Horizontal (`zikir-horizontal-color.svg`, `zikir-horizontal-dark.svg`)
  - Stacked (`zikir-stacked-color.svg`)
  - Symbol-only (`zikir-symbol-color.svg`, `zikir-symbol-dark.svg`, `zikir-symbol-on-primary.svg`)
  - Wordmark-only (`zikir-wordmark-color.svg`)
  - Android Adaptive Icon layers (`android/ic_launcher_background.svg`, `ic_launcher_foreground.svg`, `ic_launcher_monochrome.svg`)
- **Files**: All master SVGs live in `design/logo/kit/`; exported PNG/SVG variants live in `design/logo/kit/exports/`.

## 2. Clear space
Keep a clear zone of at least **1 × nuqta width** around the symbol or lockup on all sides. The zone scales proportionally with the mark.

## 3. Minimum size
| Version | Screen | Print |
|---|---|---|
| Horizontal lockup | 96 px wide | 25 mm wide |
| Symbol / App Icon | 16 px (use solid icon cut) | 6 mm |

## 4. Colour — Soft Botanical Sage

### Core Brand Palette
| Name | HEX | RGB | CMYK (approx.) | Role |
|---|---|---|---|---|
| Botanical Sage | `#2D6A4F` | 45, 106, 79 | 77, 29, 68, 17 | Light primary, Adaptive icon background |
| Meadow Leaf | `#40916C` | 64, 145, 108 | 72, 16, 62, 2 | Light secondary, symbol nuqta |
| Soft Mint | `#D8F3DC` | 216, 243, 220 | 16, 0, 14, 0 | Light primary container |
| Mist White | `#F7FAF8` | 247, 250, 248 | 3, 0, 2, 0 | Light app background |
| Calm Sage | `#74C69D` | 116, 198, 157 | 55, 0, 44, 0 | Dark primary |
| Pale Mint | `#B7E4C7` | 183, 228, 199 | 29, 0, 23, 0 | Dark secondary, icon nuqta |
| Deep Pine | `#101714` | 16, 23, 20 | 76, 58, 67, 81 | Dark app background |

### Material 3 `ColorScheme` Tokens (App Implementation)

| Token | Light Mode | Dark Mode |
|---|---|---|
| `primary` | `#2D6A4F` | `#74C69D` |
| `onPrimary` | `#FFFFFF` | `#0A291C` |
| `primaryContainer` | `#D8F3DC` | `#1D4231` |
| `onPrimaryContainer` | `#0F3524` | `#D8F3DC` |
| `secondary` | `#40916C` | `#B7E4C7` |
| `onSecondary` | `#FFFFFF` | `#0E2B1E` |
| `secondaryContainer` | `#E6F4EC` | `#1B3529` |
| `onSecondaryContainer` | `#1B4332` | `#D8F3DC` |
| `background` | `#F7FAF8` | `#101714` |
| `onBackground` | `#13211B` | `#EDF5F0` |
| `surface` | `#FFFFFF` | `#16201C` |
| `onSurface` | `#13211B` | `#EDF5F0` |
| `surfaceVariant` | `#EAF2ED` | `#1E2C26` |
| `onSurfaceVariant` | `#4A5E54` | `#9AB0A5` |
| `outline` | `#C5D6CC` | `#2E4239` |

**Theme Switching**: Supports `System`, `Light`, and `Dark` modes (user-selectable in Settings and persisted offline via Jetpack Preferences DataStore).

**Approved logo/background pairs**:
- Light color lockup on `#F7FAF8` or `#FFFFFF`
- Dark color lockup on `#101714` or `#16201C`
- White `ذ` + `#B7E4C7` dot on `#2D6A4F`
- One-color black on white · One-color white on dark/primary

## 5. Typography (Bundled Local Fonts)
- **Arabic (Qur'an & Duas):** `fonts/IndoPak.ttf` (IndoPak script)
- **Bangla UI & Translations:** `fonts/SolaimanLipi.ttf`
- **English UI & Numbers:** `fonts/PlusJakartaSans.ttf`
- **Logo Wordmark (`ZIKIR`):** Custom geometric vector paths (no font dependency)

## 6. Android Adaptive Icon Spec
- Canvas: `108 × 108 dp`, artwork optically centered inside the `66 dp` safe circle (max radius `29.1 dp` from `(54, 54)`).
- Background: Solid `#2D6A4F`.
- Foreground: White `ذ` (`#FFFFFF`) + Pale Mint nuqta (`#B7E4C7`).
- Monochrome (API 33+ Themed Icons): Single-color `#000000` vector.

## 7. Don'ts
Don't stretch or squash · don't recolour outside the Soft Botanical Sage palette · don't rotate · don't add drop shadows, outlines, or gradients · don't rearrange or resize lockup parts · don't re-type the `ZIKIR` wordmark in a font.

## 8. Handover Notes
- Source master files: `design/logo/kit/`
- Exploration drafts preserved in: `design/logo/` (`-v1`, `-v2`, `-v3`)
- All masters contain pure vector paths with zero `<text>`, zero strokes, and zero filters.
