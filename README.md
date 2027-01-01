# Find My Age (v2.0)

Modern Kotlin + Jetpack Compose Android app upgrading the Google Play listing **`com.sandeepmaxpayne.sandeep.findmyage`**.

## Key Features
- **Live Exact Age Calculator**: Years, months, days, hours, minutes, and seconds updating live every second, with leap-year (`Feb 29`) support.
- **Next Birthday Countdown**: Animated progress ring, turning age, weekday, and remaining days/months.
- **Life in Numbers**: Total months, weeks, days, hours, minutes, leap days lived, plus fun estimated heartbeats, breaths, and sleep days.
- **Birth Identity Explorer**:
  - **Western Zodiac Sign** (element, modality, ruling planet, strengths, compatibility, lucky numbers)
  - **Birthstone** (primary & alternate stones, color swatch, meaning & lore)
  - **Birth Flower** (primary & secondary blooms, symbolism & season)
  - **Birth Generation** (Silent, Boomer, Gen X, Millennial, Gen Z, Gen Alpha, Gen Beta + Xennial/Zillennial cusp badges)
  - **Lunar-Aware Chinese Zodiac** (exact Lunar New Year table 1924–2030, animal, Yin/Yang polarity, Five Elements)
  - **Birth Weekday** (planetary ruler, traditional rhyme, occurrences lived)
  - **Birth Color** (personalized hex swatch, emotional tone, complementary palette)
  - **Historical Events** (offline curated "On This Day" & birth-era highlights across all 12 months)
  - **Optional Place-Based Horoscope & Season** (curated global cities or custom place; hemisphere-adjusted birth season and local timezone/solar context)
- **Compare & Milestones**: Side-by-side birthday comparison with compatibility score and life milestones timeline (1,000–30,000 days, 1B/2B seconds, Golden Birthday).
- **Saved Profiles (100% Offline)**: Local-only `SharedPreferences` storage, zero cloud upload, zero ads, zero tracking permissions.

## Technical Highlights
- **Language & UI**: Kotlin 2.1, Jetpack Compose, Material 3 (Dark & Light celestial themes)
- **Target SDK**: `compileSdk = 36`, `targetSdk = 36` (Android 16), `minSdk = 24`
- **Google Play Ready**: Edge-to-edge (`enableEdgeToEdge()`), predictive back, adaptive/monochrome launcher icon, R8 full mode (`isMinifyEnabled = true`, `isShrinkResources = true`), zero dangerous permissions.

## Build & Test
```bash
gradle testDebugUnitTest
gradle assembleRelease bundleRelease
```

> **Note for Play Console upload**: Bump `versionCode` in `app/build.gradle.kts` above the highest `versionCode` currently published on Play Console, and sign the release AAB with your Play upload keystore.
