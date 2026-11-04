# Mise: cook from what you already have

Mise is an Android app that suggests meal recipes based on the ingredients in your kitchen. Type what you have, tap a quick-add suggestion, or share a grocery list from Instacart. Mise searches an open recipe library and ranks dinners by how much of each recipe you already own.

## Download

**[Download the latest APK](https://github.com/harishraoyadagiri/mise-recipes/releases/latest)** from Releases. Under **Assets**, tap `mise-1.0.0.apk` on your Android phone (Android 8.0 or newer), open it, and allow installs from unknown sources if asked.

## Features

- **Pantry**: add ingredients by typing (commas work too), use quick-add chips, and remove items with a tap. Your pantry is stored on the device.
- **Recipes ranked by match**: each recipe shows "4 of 6 in your pantry". Recipes you can cook right now come first. Matching handles plurals ("eggs" / "egg") and qualifiers ("chicken" / "chicken thighs"), but won't count "rice" as "rice vinegar".
- **Count the basics**: salt, pepper, oil and water can be treated as always on hand (toggle on the Pantry screen).
- **Recipe detail**: a match meter, have and need ingredient chips with measures, step-by-step method, and links to the video and original source.
- **Saved recipes**: tap the heart to keep a recipe.
- **Instacart, both directions**:
  - *In*: in the Instacart app, share a list or cart, then pick **Add to Mise pantry** in the Android share sheet. Mise reads the item names, strips quantities, prices and units, and lets you review them before adding. You can also paste any grocery list.
  - *Out*: tap a missing ingredient to search for it on Instacart, or copy the whole missing list.

> **Why share instead of automatic sync?** Instacart has no public API that lets a third-party app read a shopper's cart or order history, so Mise can't pull your cart silently. Android's share sheet is the supported way to hand that data over. If Instacart's share sends only a link, Mise tells you and asks you to paste the item names instead.

## Design

The UI follows the **Mise design system**: dark-first warm cream on near-black, a single herb-green accent, Instrument Serif headlines with Manrope UI text, pill-shaped actions, and photo-led 28dp recipe cards. Its rules are derived from the craft guidance in [Motionsites-AI/claude-skill](https://github.com/Motionsites-AI/claude-skill). Tokens live in `ui/theme/Theme.kt` and mirror the design system's `tokens.json`, with light and dark themes that follow the system setting.

## Tech

- Kotlin, Jetpack Compose (Material 3), a single activity, and a ViewModel with Compose state
- [TheMealDB](https://www.themealdb.com/api.php) free API for recipes, so no API key is needed
- Coil for images; `HttpURLConnection` plus `org.json` for networking (no extra HTTP stack)
- minSdk 26, targetSdk 35

## Build

Requirements: JDK 17 and the Android SDK (platform 35).

```bash
./gradlew testDebugUnitTest assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. Install it with `adb install app/build/outputs/apk/debug/app-debug.apk`, or copy it to a phone and open it (allow installs from unknown sources).

## Project layout

```
app/src/main/java/com/mise/recipes/
  MainActivity.kt          share-intent entry point
  data/                    models, TheMealDB client, matching + list parsing, local storage
  ui/MiseViewModel.kt      pantry, search, detail, saved, import state
  ui/components/           design-system components (buttons, chips, cards, meter, nav)
  ui/screens/              Pantry, Recipes, Detail, Saved, Import sheet
  ui/theme/Theme.kt        Mise tokens, fonts, type scale
```

## Credits

- Recipe data and photos come from [TheMealDB](https://www.themealdb.com/).
- The Instrument Serif and Manrope fonts are licensed under the SIL Open Font License 1.1 (see `FONTS-OFL.txt`).
- Instacart is a trademark of Maplebear Inc. Mise is not affiliated with Instacart.
