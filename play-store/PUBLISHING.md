# Publishing OpenRecipes on Google Play

Everything the app needs is already in this repo: the signed bundle comes from the build, and the listing text, graphics and privacy policy are in this folder. This page lists the steps that only the account owner can do, along with the exact answers to give.

- **App ID:** `io.github.harishraoyadagiri.openrecipes`. It can never change after the first upload.
- **Privacy policy URL:** https://harishraoyadagiri.github.io/openrecipes-privacy/
- **Upload file:** `app/build/outputs/bundle/release/app-release.aab`, built with `./gradlew bundleRelease` after the upload key exists.

## 1. Developer account (one time)
1. Sign up at https://play.google.com/console/signup and choose a **Personal** account.
2. Pay the US$25 fee and complete identity verification. Google also asks you to verify a phone number and an Android device using the Play Console app.

## 2. Upload key (one time, on this PC)
Run this from the project root and choose a password:

```powershell
powershell -ExecutionPolicy Bypass -File scripts\create-upload-key.ps1
```

Back up the `upload-key/` folder and the password. Both are gitignored.

## 3. Recipe API key (before the public release)
TheMealDB asks shipping apps to use a supporter key. Become a supporter at https://www.themealdb.com/api.php, then add this line to `local.properties`:

```
mealdb.key=YOUR_KEY
```

Rebuild with `./gradlew bundleRelease`. The free key `1` is fine for the closed test.

## 4. Create the app in Play Console
**Create app**, then fill in the fields as follows:
- App name: OpenRecipes
- Default language: English (United States)
- App or game: App
- Free or paid: Free
- Tick the two declarations.

## 5. App content (Policy → App content)

| Form | Answer |
|---|---|
| Privacy policy | https://harishraoyadagiri.github.io/openrecipes-privacy/ |
| App access | All functionality is available without special access |
| Ads | No, my app does not contain ads |
| Content rating | Category: *All other app types*. Answer **No** to violence, sexuality, language, controlled substances, gambling, user interaction, sharing location and digital purchases. If asked about alcohol references, mention that some recipes use wine or beer as a cooking ingredient. The expected rating is Everyone / PEGI 3. |
| Target audience | 13–15, 16–17 and 18+ (do **not** include under 13) |
| News app | No |
| Government app | No |
| Financial features | My app doesn't provide any financial features |
| Health | No health features |
| Data safety | See below |

### Data safety
- Does your app collect or share any of the required user data types? **Yes**
- Is all user data encrypted in transit? **Yes** (HTTPS only)
- Do you provide a way for users to request that their data be deleted? **No**. Nothing is stored off the device, and uninstalling the app removes everything.
- Data types: **App activity → In-app search history** (the ingredient names sent to TheMealDB to look up recipes)
  - Collected: **Yes**. Shared: **No**.
  - Processed ephemerally: **Yes**
  - Required or optional: **Required**
  - Purpose: **App functionality**
- Everything else (location, personal info, contacts, identifiers and so on): not collected.

## 6. Store listing (Grow users → Store presence → Main store listing)
Paste the text from `listing.md`, then upload `graphics/icon-512.png`, `graphics/feature-graphic-1024x500.png` and the six images in `graphics/screenshots/`. Set the category to **Food & Drink** and add a contact email.

## 7. Closed test: 12 testers for 14 days (required for new personal accounts)
1. **Test and release → Testing → Closed testing → Create track**, or use the default "Closed testing - Alpha".
2. **Countries:** pick where your testers live.
3. **Testers:** create an email list with at least **12** Google accounts (friends and family with Android phones).
4. **Create release:** upload `app-release.aab`, paste the release notes from `listing.md`, then **Review release → Start rollout**.
5. Send testers the **opt-in link** shown on the Testers tab. Each tester opens it, taps **Become a tester**, then installs from Play. They must stay opted in for **14 consecutive days**.

## 8. Production
After 14 days, go to **Dashboard → Apply for production** and answer the questions about your test. Google says it replies within about 7 days. Once approved, open **Production → Create release**, upload the same or a newer `.aab`, then **Review → Start rollout to Production**. The first review usually takes a few days.

## Updating later
Increase `versionCode` (and `versionName`) in `app/build.gradle.kts`, run `./gradlew bundleRelease`, and upload the new `.aab` to a new release.
