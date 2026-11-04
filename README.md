# OpenRecipes: cook from what you already have

OpenRecipes is an Android app that suggests meal recipes based on the ingredients in your kitchen. Type what you have, tap a quick-add suggestion, or share a grocery list from Instacart. OpenRecipes searches an open recipe library and ranks dinners by how much of each recipe you already own.

## Download

**[Download the latest APK](https://github.com/harishraoyadagiri/OpenRecipes/releases/latest)** from Releases. Under **Assets**, tap `openrecipes-1.1.0.apk` on your Android phone (Android 8.0 or newer), open it, and allow installs from unknown sources if asked.

## Features

- **Pantry**: add ingredients by typing (commas work too), use quick-add chips, and remove items with a tap. Your pantry is stored on the device.
- **Recipes ranked by match**: each recipe shows "4 of 6 in your pantry". Recipes you can cook right now come first. Matching handles plurals ("eggs" / "egg") and qualifiers ("chicken" / "chicken thighs"), but won't count "rice" as "rice vinegar".
- **Count the basics**: salt, pepper, oil and water can be treated as always on hand (toggle on the Pantry screen).
- **Recipe detail**: a match meter, have and need ingredient chips with measures, step-by-step method, and links to the video and original source.
- **Saved recipes**: tap the heart to keep a recipe.
- **Instacart, both directions**:
  - *In*: in the Instacart app, share a list or cart, then pick **Add to OpenRecipes pantry** in the Android share sheet. OpenRecipes reads the item names, strips quantities, prices and units, and lets you review them before adding. You can also paste any grocery list.
  - *Out*: tap a missing ingredient to search for it on Instacart, or copy the whole missing list.

> **Why share instead of automatic sync?** Instacart has no public API that lets a third-party app read a shopper's cart or order history, so OpenRecipes can't pull your cart silently. Android's share sheet is the supported way to hand that data over. If Instacart's share sends only a link, OpenRecipes tells you and asks you to paste the item names instead.

## Design

The UI follows the **OpenRecipes design system**: dark-first warm cream on near-black, a single herb-green accent, Instrument Serif headlines with Manrope UI text, pill-shaped actions, and photo-led 28dp recipe cards. Its rules are derived from the craft guidance in [Motionsites-AI/claude-skill](https://github.com/Motionsites-AI/claude-skill). Tokens live in `ui/theme/Theme.kt` and mirror the design system's `tokens.json`, with light and dark themes that follow the system setting.

## Tech

- Kotlin, Jetpack Compose (Material 3), a single activity, and a ViewModel with Compose state
- [TheMealDB](https://www.themealdb.com/api.php) for recipes. The free test key `1` is used by default; set `mealdb.key=...` in `local.properties` to use a supporter key
- Coil for images; `HttpURLConnection` plus `org.json` for networking (no extra HTTP stack)
- minSdk 26, targetSdk 36 (Android 16)

## Build

Requirements: JDK 17 and the Android SDK (platform 36).

```bash
./gradlew testDebugUnitTest assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. Install it with `adb install app/build/outputs/apk/debug/app-debug.apk`, or copy it to a phone and open it (allow installs from unknown sources).

### Release builds and Google Play

```bash
./gradlew bundleRelease     # app/build/outputs/bundle/release/app-release.aab, for Google Play
./gradlew assembleRelease   # app/build/outputs/apk/release/app-release.apk, for sideloading
```

Release builds are shrunk with R8 and signed with the upload key from `keystore.properties`. Create that file once with `scripts/create-upload-key.ps1`; it and the key are gitignored. If there's no key yet, release builds fall back to the debug key, which Google Play rejects. The listing text, graphics, privacy policy and a step-by-step Play Console checklist are in [`play-store/`](play-store/PUBLISHING.md).

## Project layout

```
app/src/main/java/io/github/harishraoyadagiri/openrecipes/
  MainActivity.kt          share-intent entry point
  data/                    models, TheMealDB client, matching + list parsing, local storage
  ui/OpenRecipesViewModel.kt pantry, search, detail, saved, import state
  ui/components/           design-system components (buttons, chips, cards, meter, nav)
  ui/screens/              Pantry, Recipes, Detail, Saved, Import sheet
  ui/theme/Theme.kt        OpenRecipes tokens, fonts, type scale
```

## Credits

- Recipe data and photos come from [TheMealDB](https://www.themealdb.com/).
- The Instrument Serif and Manrope fonts are licensed under the SIL Open Font License 1.1 (see `FONTS-OFL.txt`).
- Instacart is a trademark of Maplebear Inc. OpenRecipes is not affiliated with Instacart.
