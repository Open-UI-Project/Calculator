# OpenUI Calculator

A lightweight, privacy-first calculator for Android built around the Open UI
calculator look, rendered with Kotlin + Jetpack Compose + Material 3.
No Google Mobile Services, no Google Play services, no analytics, no network
permission. The APK stays small and runs smoothly on low-end devices.

* Application ID: `org.openui.calculator`
* Pure Kotlin (no Java sources)
* Min SDK 26, target/compile SDK 37
* Only AndroidX open-source libraries (Compose, Activity, Lifecycle)

## Features

* Open UI-style dark calculator with circular keys and a violet press glow.
* Four complete design languages, switchable instantly across the whole app:
  * **Open UI** — the original look with circular keys and violet press glow.
  * **Material 3 Expressive** — flat tonal keys in the spirit of Google
    Calculator: surface-container digits, secondary-container operators and a
    primary `=` key (no liquid-glass effects on the keypad).
  * **OnePlus** — gradient circular keys, coral accent, expression-first
    display and the hidden **Never Settle** card (`1 + =`).
  * **Nothing** — monochrome circles, red AC/`=` keys, white operator column,
    serif header and the alternative `AC ( ) % ÷ / . 0 ⌫ =` layout.
* Monet toggle: dynamic system colours from the wallpaper on Android 12+
  (works on top of any of the four themes).
* Dark, light or follow-system appearance for every theme (chosen in
  Settings → Theme, saved on the device).
* English and Russian interface (all strings live in `res/values/strings.xml`
  and `res/values-ru/strings.xml`).
* Background personalisation: photo, animated GIF or looping muted video,
  picked through the system document picker (no storage permission).
* Three-dot menu with **Settings** and **About**; number systems live on the
  calculator top bar next to unit conversion and the scientific switch.
* Settings is split into dedicated subsections: Theme, Monet and Background.
  About shows the OpenUI Project logo and a link to
  `github.com/Open-UI-Project/Calculator`.
* Programmer number-system converter: DEC, BIN, OCT and HEX with live
  conversion, bit length, grouped output and copy-to-clipboard.
* Live expression preview + big animated result with a blinking caret.
* Smart contextual percent: `200 + 10% = 220`, `200 × 10% = 20`.
* Scientific mode: sin/cos/tan (Deg/Rad), ln/log, √, |x|, 1/x, e^x, x², x^y,
  π, e, parentheses, ans-style chaining and repeated `=`.
* Unit converter with 12 categories (area, length, temperature, volume, mass,
  time, speed, pressure, data, energy, power, angle) and live conversion.
* Local calculation history grouped by day, tap to reuse, swipe-free deletion,
  clear-all confirmation. Stored only in SharedPreferences as JSON.
* Hardware keyboard support (digits, operators, Enter, Backspace, Esc).
* Long-press the result to copy it to the clipboard.
* Every key/panel/screen transition is animated: springy press, expanding
  glow ring, staggered key reveal, animated value/expression changes,
  shake on errors, accent burst on `=`, crossfade when changing theme.
* AOSP integration: the launcher filter declares
  `android.intent.category.APP_CALCULATOR`, so ROMs and assistants recognize
  the app as a system calculator.

## Screenshots

Store listing artwork lives in the Fastlane metadata structure:

```
fastlane/metadata/android/en-US/images/phoneScreenshots/
fastlane/metadata/android/ru-RU/images/phoneScreenshots/
```

Put PNG or JPG screenshots (1080×2400 or any 9:20-ish portrait, max 8 per
locale) there; F-Droid picks them up automatically.

## Verified

* Debug and release builds succeed (AGP 9.4.1, Gradle 9.8.2, JDK 17).
* JVM unit tests pass (`ExpressionEvaluator`, `NumberFormatter`,
  `UnitCatalog`, `AppIcons`, `BaseConverter`, `Keys`).
* Release APK with R8 + resource shrinking stays around 2.2 MB and declares no
  permissions other than the auto-generated AndroidX receiver guard.

## Build

```bash
./gradlew :app:assembleDebug      # app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleRelease    # app/build/outputs/apk/release/app-release-unsigned.apk
```

APKs are only ever written to `app/build/outputs/apk/…`; nothing is copied to
the project root. `assembleRelease` produces an **unsigned** APK unless a
`keystore.properties` file (git-ignored) with `storeFile`, `storePassword`,
`keyAlias` and `keyPassword` exists next to `settings.gradle.kts`. F-Droid
builds without any keystore and signs the APK with its own key.

Requirements: JDK 17, Android SDK with platform 37 and build-tools 37.0.0.
The build uses AGP 9.4.1, Kotlin 2.4.21 and Compose BOM 2026.05.00, all fetched
from Google Maven / Maven Central (no proprietary SDKs).

## F-Droid

* `fastlane/metadata/android/en-US/` and `.../ru-RU/` contain the store
  listing: title, short/full description, changelog and screenshot folders.
* `org.openui.calculator.yml` for the `fdroiddata` repository is generated
  alongside these instructions.
* No Google services, no analytics, no proprietary binaries: only AndroidX
  (Compose, Activity, Lifecycle) from Google Maven / Maven Central.

## Structure

```
app/src/main/java/org/openui/calculator
├── MainActivity.kt                 edge-to-edge Compose host
├── CalculatorViewModel.kt          state, expression editing, history, settings
├── data/HistoryRepository.kt       local JSON persistence
├── data/BackgroundKind.kt          photo / GIF / video background type
├── math/NumberFormatter.kt         locale-independent number formatting
├── math/ExpressionEvaluator.kt     recursive-descent evaluator
├── units/UnitCatalog.kt            unit definitions + conversions
└── ui/
    ├── CalcApp.kt                  animated navigation + theme crossfade
    ├── theme/Theme.kt              design tokens: 4 themes × dark/light + Monet
    ├── theme/Legacy.kt             Open UI fallback palette/styles
    ├── components/Glow.kt          key/button primitives (glow or flat)
    ├── components/AppIcons.kt      hand-built vector icons
    ├── components/BackgroundLayer.kt  photo/GIF/video wallpaper
    ├── components/NeverSettleCard.kt  OnePlus easter egg
    ├── components/ScreenUi.kt      settings cards/headers
    ├── calculator/                 display, keypad, screen
    ├── converter/                  unit conversion screen
    ├── history/                    history screen
    └── settings/                   settings, themes, Monet, background,
                                    number systems, about
fastlane/metadata/android/          F-Droid store listing (en-US, ru-RU)
LICENSE                             GNU General Public License v3.0
```

## Privacy

The app requests no runtime or sensitive permissions. The only entry in the
merged manifest is AndroidX's internal signature-level
`DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` guard. There is no networking code,
no GMS dependency, no analytics; history, settings, background and preferences
never leave the device and `android:allowBackup="false"`. Wallpaper files are
read through the system document picker, so no storage permission is needed.

Signing material is ignored by `.gitignore` (`*.jks`, `*.keystore`,
`keystore.properties`, `signing.properties`), together with build outputs,
IDE files and APKs.

## License

GNU General Public License v3.0 — see [LICENSE](LICENSE).


