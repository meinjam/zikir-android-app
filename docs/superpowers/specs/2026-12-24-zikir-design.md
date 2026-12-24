# Zikir — Design Specification

**Date:** 2026-12-24  
**App Name:** Zikir (যিকির)  
**Package Name:** `com.zikir.app`  
**Platform:** Android (`minSdk = 26`, `compileSdk = 35`, `targetSdk = 35`)  
**Status:** Ready for User Approval (Builder Check passed & resolved)

---

## 1. Intent & Why

Build a personal, **100% offline, instant-launch, smooth-scrolling** Android Islamic companion app tailored for everyday use in Bangladesh. The user does not write code manually — an AI agent builds and tests everything via Ubuntu CLI (no Android Studio) and delivers a lean, fast release APK (~4–8 MB).

## 2. Goals, Non-Goals & Anti-Goals

### Goals
- **100% offline runtime:** Zero `INTERNET` permission, zero remote API calls at runtime, zero ads/analytics/telemetry.
- **Prayer Times:** Offline calculation using Bangladesh standard (`CalculationMethod.KARACHI`, `Madhab.HANAFI`) via `com.batoulapps.adhan:adhan2:0.0.7`. Shows 5 daily waqt + Sunrise + live countdown + active waqt highlight. *(Builder call: fixed to Karachi/Hanafi in MVP UI to keep Settings uncluttered, while `PrayerTimeEngine` accepts method/madhab parameters for future extensibility.)*
- **Location:** Offline dropdown of all 64 districts of Bangladesh (default: `dhaka`) **plus** an optional one-tap GPS refresh button (caches resolved lat/lng offline).
- **Three Calendars:** Gregorian (English), Revised Bangla Academy (2019 Bangladesh reform), and Hijri (Arabic) with configurable `-1 / 0 / +1` day offset and **transition timing toggle** (default: **after Maghrib**; alternative: **midnight**).
- **Selected Surahs & Ayat (20 items):** Clean reader view for prayer/daily recitation — **not** the full Quran.
- **Masnun Duas (5 initial items, extensible schema):** Categorized list with an optional Repeat Counter (tap-to-count, subtle haptic feedback, reset).
- **Language Rules:**
  - Arabic + Bangla translation are **always shown** on Duas and Surahs.
  - English translation is **toggleable ON/OFF** from Settings.
  - **No Bangla transliteration (উচ্চারণ)** anywhere.
  - App UI language switches instantaneously between **Bangla (বাংলা)** and **English** without Activity recreation.
- **Reading Comfort & Theming:** Separate font size sliders for Arabic and translation/body text; **System / Light / Dark** theme switch using the approved **Soft Botanical Sage** Material 3 palette.
- **Optional Prayer Notifications:** OFF by default; per-waqt toggles (Fajr, Dhuhr, Asr, Maghrib, Isha) using standard system notification sound (no bundled MP3s).
- **Home Screen Prayer Time Widget:** Jetpack Glance `AppWidget` showing live prayer times offline on the Android home screen.
- **Performance & Size:** Instant cold start, smooth `LazyColumn` scrolling, release APK target **~4–8 MB** (`arm64-v8a`, R8 minify + shrinkResources).

### Non-Goals
- Full 114-surah Quran, Mushaf page view, or Tajweed audio/MP3 recitations.
- Adhan audio playback files.
- Qibla compass, mosque finder, or social/cloud sync features.
- Bangla transliteration text.
- Android Studio project templates or multi-module architecture.

### Anti-Goals (Failure Conditions)
- Including `INTERNET` permission or Google Play Services bloat (`play-services-location`).
- Exceeding ~10 MB release APK size (e.g., from `material-icons-extended`, audio files, or unneeded ABIs).
- Hand-typing or guessing Quranic Arabic text from memory — all Quranic verses MUST be fetched/verified from an authoritative open Quran dataset at **build time** and bundled statically into `assets/data/surahs.json`.

---

## 3. Approaches Considered & Selected

| Approach | Summary | Trade-off | Verdict |
|---|---|---|---|
| **Single-Module MVVM + Bundled JSON + Manual `AppContainer`** | Static JSON assets parsed once & cached in memory (`kotlinx.serialization`), Preferences DataStore, `adhan2:0.0.7`, native `LocationManager`, Jetpack Glance, ~15 vector drawables. | Smallest APK (~4–8 MB), fastest CLI Gradle builds, zero annotation-processing overhead (no KSP/Hilt/Room needed). | **Selected** |
| **Multi-Module + Room + Hilt** | Full Clean Architecture with SQLite DB, KSP, and DI graph. | Adds ~2–4 MB, slower CLI builds, unnecessary complexity for ~25 static items that never mutate. | Rejected |
| **Flutter / React Native** | Cross-platform UI toolkit. | Exceeds 4–8 MB APK target and does not use requested Kotlin + Jetpack Compose + Material 3 stack. | Rejected |

---

## 4. Technical Stack, Permissions & Build Constraints

- **Language & UI:** Kotlin, Jetpack Compose (BOM), Material 3, `enableEdgeToEdge()` (API 35 compliant insets).
- **DI:** Manual `AppContainer` instantiated in `ZikirApp : Application`.
- **Serialization & Prefs:** `kotlinx.serialization-json`, Jetpack `DataStore<Preferences>`.
- **Prayer Engine:** `com.batoulapps.adhan:adhan2:0.0.7` (`minSdk = 26` gives native `java.time` without core library desugaring bloat).
- **Widget & Background Work:** `androidx.glance:glance-appwidget` + `androidx.work:work-runtime-ktx` (periodic + event-driven refresh).
- **Build Environment (Ubuntu CLI only):** OpenJDK 17 + Android Command-line Tools (`sdkmanager` installing `platform-tools`, `platforms;android-35`, `build-tools;35.0.0`).
- **Release Optimization:**
  - `abiFilters += "arm64-v8a"`
  - `isMinifyEnabled = true`, `isShrinkResources = true` (R8 full mode, audited via `r8-analyzer` skill)
  - Custom lightweight `res/drawable/*.xml` vector icons (~15 icons) — **do NOT** add `material-icons-extended`.
- **Release APK Signing:** *(Builder call)* Generate a dedicated local release keystore (`keystore/zikir-release.jks` + `keystore.properties`, strictly `.gitignore`d) for personal release builds so future updates install in-place without clearing DataStore preferences. Never commit keys or passwords to git.
- **Minimal Permissions (`AndroidManifest.xml`):**
  - **NO** `android.permission.INTERNET`
  - `android.permission.ACCESS_COARSE_LOCATION` — requested at runtime **only** when the user taps the GPS button; uses native `android.location.LocationManager` (no Play Services). Coordinates are cached in DataStore for offline prayer calculation. *(Builder call: `ACCESS_COARSE_LOCATION` gives district/city-level accuracy sufficient for prayer times within <15 seconds, avoids fine-GPS battery drain and strict Play policy prompts; `ACCESS_FINE_LOCATION` is not needed.)*
  - `android.permission.POST_NOTIFICATIONS` — requested at runtime on API 33+ **only** when the user enables Prayer Notifications.
  - `android.permission.RECEIVE_BOOT_COMPLETED` — reschedules prayer notifications and triggers Glance widget refresh after device reboot.
  - *Builder call on alarms:* Use `AlarmManager.setAndAllowWhileIdle()` as the default reliable offline path (and optionally `setExactAndAllowWhileIdle()` only if `canScheduleExactAlarms()` is already true), so users are never forced into a disruptive system "Alarms & reminders" permission dialog.

---

## 5. Brand Identity, Theme & Typography (Locked)

### App Icon (`Nuqta Dhal` — Concept A)
Source masters already verified and stored in `design/logo/kit/android/`:
- `ic_launcher_background.svg` → solid `#2D6A4F`
- `ic_launcher_foreground.svg` → `#FFFFFF` `ذ` body + `#B7E4C7` diamond nuqta (`108dp` canvas, `66dp` safe zone)
- `ic_launcher_monochrome.svg` → `#000000` single-color API 33+ Material You themed icon

### Color Tokens — Soft Botanical Sage (`Material 3`)
Supports `ThemeMode.SYSTEM` (default), `ThemeMode.LIGHT`, and `ThemeMode.DARK`, persisted in DataStore:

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

### Local Bundled Fonts (Copied from `fonts/` into `app/src/main/res/font/`)
- **Arabic (Qur'an & Duas):** `fonts/IndoPak.ttf` → `res/font/indopak.ttf` (`CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl)`, `lineHeight >= 2.0f * fontSize`, `TextAlign.End` or `Center` cleanly without clipping harakat/diacritics).
- **Bangla UI & Translations:** `fonts/SolaimanLipi.ttf` → `res/font/solaimanlipi.ttf` (generous lineHeight ≥ 1.45× so Bangla vowel signs never clip).
- **English UI & Numerals:** `fonts/PlusJakartaSans.ttf` → `res/font/plus_jakarta_sans.ttf`.
- *(Note: Verify Compose `FontFamily` handles Bangla/Arabic glyphs cleanly with the active UI language and explicit per-text-block font families so Bangla never falls back to PlusJakartaSans and English numerals stay crisp.)*

---

## 6. Core Feature Specifications & Data Schemas

### 6.1 Offline Prayer Times (`PrayerTimeEngine`)
- Uses `com.batoulapps.adhan:adhan2:0.0.7` with `CalculationMethod.KARACHI` and `Madhab.HANAFI` (parameterized in engine, fixed in MVP Settings UI).
- Outputs `Fajr`, `Sunrise`, `Dhuhr`, `Asr`, `Maghrib`, `Isha` in device timezone (`Asia/Dhaka` fallback if unset).
- **Active Waqt & Countdown State Machine** *(Builder call — standard Bangladesh convention)*:
  - `Fajr → Sunrise`: active = `Fajr`, countdown targets **`Sunrise`** (labeled Fajr ends / সূর্যোদয়).
  - `Sunrise → Dhuhr`: active = **none** (morning / Ishraq-Duha), countdown targets **`Dhuhr`**.
  - `Dhuhr → Asr`: active = `Dhuhr`, countdown targets `Asr`.
  - `Asr → Maghrib`: active = `Asr`, countdown targets `Maghrib`.
  - `Maghrib → Isha`: active = `Maghrib`, countdown targets `Isha`.
  - `Isha → tomorrow's Fajr`: active = `Isha`, countdown targets tomorrow's `Fajr`.
- Localizes digits to Bangla (`০–৯`) when UI language is `bn` and Latin (`0–9`) when `en`.
- **Location Resolution:**
  - `LocationSource.DISTRICT` (default: `dhaka`, `23.8103, 90.4125`) — loads from `assets/data/bd_districts.json` (all 64 districts of Bangladesh).
  - `LocationSource.GPS` — stores `gpsLat`, `gpsLng`, and reverse-mapped **nearest district name** computed offline via Haversine distance against `bd_districts.json` *(builder call: avoids network-dependent Android `Geocoder` so GPS labels work 100% offline!)*.

### 6.2 Three-Calendar Engine
- **Script Rule** *(Builder call — keeps bundled `IndoPak.ttf` strictly for Qur'an/Duas and ensures Glance widget system-font compatibility)*: All three dates follow the active UI language (`bn` or `en`):
  - `bn`: `২৪ ডিসেম্বর ২০২৬` · `১০ পৌষ ১৪৩৩` · `১৪ রজব ১৪৪৮`
  - `en`: `24 Dec 2026` · `10 Poush 1433` · `14 Rajab 1448`
- **Gregorian (`java.time.LocalDate`):** Localized month names & digits.
- **Bangla Calendar (`BanglaCalendarEngine`):** Implements the **2019 Revised Bangla Academy calendar** (official in Bangladesh):
  - `1 Boishakh` = April 14.
  - Boishakh, Jyoishtho, Asharh, Shraban, Bhadro, Ashwin = 31 days each.
  - Kartik, Ogrohayon, Poush, Magh, Choitro = 30 days each.
  - Falgun = 29 days (30 days in Gregorian leap years).
- **Hijri Calendar (`HijriCalendarEngine`):**
  - Uses `java.time.chrono.HijrahDate.from(effectiveGregorianDate)`.
  - `effectiveGregorianDate` = `today + 1 day` if `hijriTransition == HijriTransition.MAGHRIB && currentTime >= todayMaghrib`, else `today`.
  - Applies user's manual `hijriOffsetDays` (`-1`, `0`, or `+1`).
  - Default: `HijriTransition.MAGHRIB`, `hijriOffsetDays = 0`. Both configurable in Settings.

### 6.3 Content Data — 5 Initial Masnun Duas (`assets/data/duas.json`)
Extensible category-based schema so adding more duas later only requires editing JSON:

```json
{
  "version": 1,
  "categories": [
    { "id": "all", "titleBn": "সব দোয়া", "titleEn": "All Duas" },
    { "id": "dhikr", "titleBn": "যিকির ও আশ্রয়", "titleEn": "Dhikr & Seeking Refuge" },
    { "id": "protection", "titleBn": "রক্ষা ও তাওয়াক্কুল", "titleEn": "Protection & Trust" },
    { "id": "provision", "titleBn": "অনুগ্রহ ও রিযিক", "titleEn": "Grace & Provision" }
  ],
  "duas": [
    {
      "id": "dua_ya_hayyu",
      "categoryIds": ["dhikr", "protection"],
      "titleBn": "বিপদ ও সাহায্যের দোয়া",
      "titleEn": "Seeking Mercy & Help",
      "ar": "...",
      "bn": "হে চিরঞ্জীব, হে সর্ব-পরিচালক! আমি আপনার রহমতের অসিলায় সাহায্য প্রার্থনা করছি।",
      "en": "O Ever-Living, O Sustainer! In Your mercy I seek relief.",
      "repeatCount": 1,
      "referenceBn": "সুনানে তিরমিযী ৩৫২৪ / হিসনুল মুসলিম",
      "referenceEn": "Jami' at-Tirmidhi 3524"
    }
  ]
}
```

Exact 5 initial Duas (**zero transliteration in UI titles** — pure descriptive Bangla/English titles; Arabic text MUST be sourced/verified from authoritative sources during Phase 2, never hand-typed from memory):
1. `dua_ya_hayyu`: **সাহায্য ও রহমত প্রার্থনার দোয়া** / *Seeking Mercy & Relief* — short canonical form (*Jami' at-Tirmidhi 3524 / Hisn al-Muslim*) matching user's Bangla text: *"হে চিরঞ্জীব, হে সর্ব-পরিচালক! আমি আপনার রহমতের অসিলায় সাহায্য প্রার্থনা করছি"*
2. `dua_ajirni_minannar`: **জাহান্নাম থেকে মুক্তির দোয়া** / *Protection from Hellfire* — *Sunan Abi Dawud 5079* (default `repeatCount: 7`): *"হে আল্লাহ! আমাকে জাহান্নামের আগুন থেকে রক্ষা করুন"*
3. `dua_min_fadlik`: **আল্লাহর অনুগ্রহ প্রার্থনার দোয়া** / *Seeking Allah's Bounty* — *Sahih Muslim 713 / Hisn al-Muslim*: *"হে আল্লাহ, আমি আপনার অনুগ্রহ প্রার্থনা করছি"*
4. `dua_hasbiyallah`: **তাওয়াক্কুল ও নির্ভরতার দোয়া** / *Reliance on Allah* — Quran **9:129** excerpt (fetched from Quran.com `text_indopak`, default `repeatCount: 7`): *"আমার জন্য আল্লাহই যথেষ্ট। তিনি ছাড়া কোনো সত্য উপাস্য নেই। আমি তাঁরই ওপর ভরসা করেছি, আর তিনি মহান আরশের অধিপতি"*
5. `dua_rabbi_inni_lima`: **কল্যাণ ও রিযিক প্রার্থনার দোয়া** / *In Need of Allah's Good* — Quran **28:24** excerpt (fetched from Quran.com `text_indopak`): *"হে আমার প্রভু! তুমি আমার প্রতি যে অনুগ্রহ নাজিল করবে, নিশ্চয় আমি তার মুখাপেক্ষী"*

### 6.4 Content Data — 20 Selected Surahs & Ayat (`assets/data/surahs.json`)

```json
{
  "version": 1,
  "surahs": [
    {
      "id": "surah_001",
      "surahNumber": 1,
      "type": "surah",
      "nameAr": "...",
      "nameBn": "সূরা আল-ফাতিহা",
      "nameEn": "Surah Al-Fatihah",
      "revelationBn": "মক্কী",
      "revelationEn": "Meccan",
      "ayahRange": "1-7",
      "showBismillah": false,
      "ayahs": [
        { "number": 1, "ar": "...", "bn": "...", "en": "..." }
      ]
    }
  ]
}
```

Exact 20 locked items:
1. **সূরা আল-ফাতিহা** (`1:1–7`)
2. **আয়াতুল কুরসি** (`2:255`, `type: "ayat"`)
3. **সুবহানা রাব্বিকা রাব্বিল ইয্‌যাতি** (`37:180–182`, `type: "ayat"`)
4. **সূরা আল-হাশর (শেষ ৩ আয়াত)** (`59:22–24`, `type: "ayat"`)
5. **ইয়া আইয়্যাতুহান নাফসুল মুতমাইন্নাহ** (`89:27–30`, `type: "ayat"`)
6. **সূরা আদ-দুহা** (`93:1–11`)
7. **সূরা আত-ত্বীন** (`95:1–8`)
8. **সূরা আল-ক্বদর** (`97:1–5`)
9. **আফালা ইয়া'লামু ইযা...** (`100:9–11`, `type: "ayat"`)
10. **সূরা আল-আসর** (`103:1–3`)
11. **সূরা আল-ফীল** (`105:1–5`)
12. **সূরা আল-কুরাইশ** (`106:1–4`)
13. **সূরা আল-মাঊন** (`107:1–7`)
14. **সূরা আল-কাওসার** (`108:1–3`)
15. **সূরা আল-কাফিরুন** (`109:1–6`)
16. **সূরা আন-নাসর** (`110:1–3`)
17. **সূরা আল-মাসাদ (লাহাব)** (`111:1–5`)
18. **সূরা আল-ইখলাস** (`112:1–4`)
19. **সূরা আল-ফালাক** (`113:1–5`)
20. **সূরা আন-নাস** (`114:1–6`)

**Data Integrity Rule:** During build/data preparation (Phase 2), fetch the exact Arabic text (preferring **IndoPak** script from Quran.com API v4 `text_indopak`, matching the bundled `IndoPak.ttf` font), authoritative Bangla translation (e.g., *Taisirul Quran* or *Bayaan Foundation*), and English translation (e.g., *Sahih International*), verify ayah counts and non-empty fields via automated script + unit tests, and bundle the static JSON in `app/src/main/assets/data/surahs.json`.

### 6.5 UI Screens & Navigation
Simple 4-tab bottom navigation bar (flat clean M3 `NavigationBar` with custom VectorDrawables):
1. **Home:** Compact Soft Botanical Sage header (3 dates: Bangla, English, Hijri + active Location chip), prominent Next Prayer countdown card, 5-waqt + Sunrise schedule card (highlighting active waqt), and quick shortcuts to Duas & Surahs.
2. **Dua:** Category filter chips, clean list of Duas, and `DuaDetailScreen` featuring Arabic (`IndoPak.ttf`), Bangla (`SolaimanLipi.ttf`), optional English (`PlusJakartaSans.ttf`), reference badge, and an **optional Repeat Counter** (shown when `showRepeatCounter == true`, tap area + haptic feedback + reset button + completion highlight).
3. **Surah:** Fast scrollable list (`key`ed `LazyColumn`) showing Surah number badge, Arabic name, Bangla/English name, ayah range, and `SurahDetailScreen` with optional Bismillah header (disabled for Surah 1 where Bismillah is ayah 1, and disabled for `type == "ayat"` excerpts), clean Arabic/Bangla/(optional English) ayah cards, and Prev/Next buttons.
4. **Settings:**
   - Theme Mode: `System` / `Light` / `Dark`
   - App UI Language: `বাংলা` / `English` (instant switch via `CompositionLocal`)
   - Show English Translation: ON / OFF
   - Show Repeat Counter: ON / OFF
   - Arabic Font Size slider (`22sp`–`40sp`, default `30sp`) with live preview
   - Translation Font Size slider (`14sp`–`24sp`, default `17sp`) with live preview
   - Location: 64-district searchable dropdown + "Use GPS" button
   - Hijri Date Transition: `After Maghrib` (default) / `Midnight`
   - Hijri Date Offset: `-1` / `0` / `+1`
   - Prayer Notifications: Master toggle + per-waqt switches (`Fajr`, `Dhuhr`, `Asr`, `Maghrib`, `Isha`)

### 6.6 Optional Prayer Notifications (`PrayerAlarmScheduler`)
- Disabled by default (`notificationsEnabled = false`).
- When enabled, requests `POST_NOTIFICATIONS` on API 33+, registers a single `prayer_times` notification channel (default sound, `IMPORTANCE_HIGH`), and schedules upcoming enabled prayers for the next 24 hours via `AlarmManager`.
- `PrayerAlarmReceiver` posts the notification (localized in BN/EN) and chains/reschedules the next day's alarms.
- `BootReceiver` reschedules notifications and refreshes the Glance widget after `ACTION_BOOT_COMPLETED` / `ACTION_TIME_CHANGED` / `ACTION_TIMEZONE_CHANGED`.

### 6.7 Home Screen Prayer Time Widget (Jetpack Glance)
- Implemented with `androidx.glance:glance-appwidget` using `SizeMode.Responsive` (following `glance-canonical-layouts` & `glance-appwidget-updates-and-memory` skills):
  - **Compact (`140dp × 100dp` / 2×2 or 4×1):** Soft Botanical Sage surface (respecting system dark/light), app mark (`Nuqta Dhal`), next prayer name + time + location label.
  - **Expanded (`250dp × 130dp` / 4×2+):** Header with Hijri date + location, next prayer highlight, and compact row/grid of all 5 waqt times.
- State stays lightweight (computed directly from DataStore settings + `PrayerTimeEngine` inside `provideGlance` and refreshed via `WorkManager` periodic/one-shot worker whenever settings, location, date, or time change, plus `updateAll()` immediately after user edits Settings).
- Tapping the widget opens `MainActivity`.
- Note: Uses pure Glance shapes/text/colors (zero large bitmaps) so memory usage stays negligible and APK size stays within 4–8 MB.

---

## 7. Project Folder Structure

```text
zikir/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradle/libs.versions.toml
├── fonts/                               # Original user fonts (kept untouched)
├── design/logo/                         # Logo exploration & finalized kit
├── docs/superpowers/{specs,plans}/
└── app/
    ├── build.gradle.kts
    ├── proguard-rules.pro
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── assets/data/
        │   │   ├── surahs.json          # 20 verified Surahs & Ayat
        │   │   ├── duas.json            # 5 initial Masnun Duas (extensible)
        │   │   └── bd_districts.json    # All 64 Bangladesh districts (lat/lng)
        │   ├── res/
        │   │   ├── font/                # indopak.ttf, solaimanlipi.ttf, plus_jakarta_sans.ttf
        │   │   ├── drawable/            # ~15 custom lightweight vector icons + widget preview
        │   │   ├── mipmap-anydpi-v26/   # Adaptive icon xml (bg, fg, monochrome)
        │   │   ├── xml/                 # prayer_widget_info.xml
        │   │   └── values/              # strings.xml, themes.xml, colors.xml
        │   └── java/com/zikir/app/
        │       ├── ZikirApp.kt
        │       ├── MainActivity.kt
        │       ├── di/AppContainer.kt
        │       ├── data/
        │       │   ├── model/           # ContentModels.kt, SettingsModels.kt
        │       │   ├── repository/      # ContentRepository.kt, SettingsRepository.kt
        │       │   └── engine/          # PrayerTimeEngine.kt, BanglaCalendarEngine.kt, HijriCalendarEngine.kt, LocationHelper.kt
        │       ├── notification/        # PrayerAlarmScheduler.kt, PrayerAlarmReceiver.kt, BootReceiver.kt
        │       ├── widget/              # PrayerWidget.kt, PrayerWidgetReceiver.kt, PrayerWidgetUpdateWorker.kt
        │       └── ui/
        │           ├── theme/           # Color.kt, Type.kt, Theme.kt
        │           ├── i18n/            # AppStrings.kt (BN / EN)
        │           ├── navigation/      # ZikirNavHost.kt
        │           ├── components/      # Shared UI cards, RepeatCounter, FontPreview
        │           ├── home/
        │           ├── dua/
        │           ├── surah/
        │           └── settings/
        └── test/java/com/zikir/app/
            ├── PrayerTimeEngineTest.kt
            ├── BanglaCalendarEngineTest.kt
            ├── HijriCalendarEngineTest.kt
            └── ContentRepositoryTest.kt
```

---

## 8. What's Left to the Builder & Verification Criteria

Left to builder judgment (implementation details that do not alter user experience):
- Exact Gradle / AGP / Kotlin / Compose BOM stable versions compatible with OpenJDK 17 & Android SDK 35.
- Exact `proguard-rules.pro` keep rules for `kotlinx.serialization` and `adhan2`, audited with `r8-analyzer`.
- Minor visual padding/spacing and subtle Compose animations.
- Exact Bangla/English formatting helper utilities and `kotlinx.serialization` DTO naming.

**Definition of Done:**
1. All unit tests pass (`./gradlew testDebugUnitTest`), covering Karachi/Hanafi Dhaka prayer times, Revised Bangla Academy dates (including leap-year Falgun 30th & Pohela Boishakh), Hijri Maghrib vs Midnight + `-1/0/+1` offset, and JSON schema/integrity checks for all 20 Surahs/Ayat, 5 Duas, and 64 districts.
2. `surahs.json` Arabic text verified against an authoritative Quran dataset (not hand-typed).
3. `deslop` code cleanliness review completed.
4. Release APK (`./gradlew assembleRelease`) builds cleanly with R8 minify + shrinkResources + `arm64-v8a` and verified **≤ 8 MB** (with size breakdown reported).
