# Candy Slide Puzzle - Android game with Google AdMob

Kotlin + Jetpack Compose. Slide numbered tiles into order. 
Levels get bigger (3x3 -> 4x4 -> 5x5) and harder. Features: move counter, best score, undo, restart, smooth animations.

## Ads included
| Ad | Where |
|----|-------|
| Banner (adaptive) | Bottom of game screen |
| Interstitial | After every 3rd completed level |
| Rewarded video | "Skip (Ad)" button - watch an ad to skip a level |
| Consent (GDPR/UMP) | Shown automatically to users in EEA/UK |

## 1. Open and run
1. Install Android Studio (latest). File > Open > select this folder. Let Gradle sync.
2. Run on emulator/phone. You will see TEST ads (safe).

## 2. Make it yours
In `app/build.gradle.kts`: change `applicationId` (must be unique, e.g. `com.yourname.slidepuzzle`), and the app name in `res/values/strings.xml`.

## 3. AdMob IDs (already added)
Your real IDs are in `app/build.gradle.kts` and are used only in RELEASE builds; debug builds use test ads.
1. Create account at https://admob.google.com
2. Apps > Add app > Android. You get an **App ID** (`ca-app-pub-xxx~yyy`).
3. Create 3 ad units: Banner, Interstitial, Rewarded. You get 3 ad unit IDs (`ca-app-pub-xxx/zzz`).
4. Paste all 4 values at the top of `app/build.gradle.kts` (the block marked REPLACE).
5. In AdMob > Privacy & messaging, create a GDPR message and publish it (needed for Europe).
6. IMPORTANT: never click your own ads or use real IDs while testing - Google can ban your account. Use test IDs until release.

## 4. Build for Play Store
1. Build > Generate Signed Bundle / APK > Android App Bundle (.aab). Create a keystore and BACK IT UP.
2. Create a Google Play Console account ($25 one-time): https://play.google.com/console
3. Create app, upload the .aab, fill in:
   - Store listing: title, description, icon 512x512, feature graphic 1024x500, 2+ screenshots
   - **Privacy policy URL** (required because ads use the advertising ID). Free generators work; mention Google AdMob.
   - Data safety form: declare Advertising ID / device identifiers collected for ads.
   - Ads declaration: "Yes, my app contains ads". Content rating questionnaire. Target audience: 13+ (don't pick children, it has stricter ad rules).
4. New personal accounts must run a closed test with 12+ testers for 14 days before production access.
5. Link AdMob to your published app (AdMob > App settings > Link to Google Play) after it is live.
6. Set up payments in AdMob; payout starts after you reach the $100 threshold.

## Ideas to earn more
More levels/modes (image puzzle, timer mode), daily challenge, themes. Retention = revenue.
