# Flowra — Setup Instructions

**Package:** `com.koasac.flowra`
**Min SDK:** 24 (Android 7.0)
**Target SDK:** 35
**Stack:** Kotlin · Jetpack Compose · Room · DataStore · Navigation Compose

---

## 1. Prerequisites

| Tool | Version |
|------|---------|
| Android Studio | Iguana (2023.2.1) or later — Koala / Ladybug recommended |
| JDK | 17 (bundled with current Android Studio) |
| Android SDK | API 35 platform installed via SDK Manager |
| Gradle | 8.9 (provided by the wrapper; do not change manually) |
| AGP | 8.7.2 (declared in `gradle/libs.versions.toml`) |
| Kotlin | 2.0.21 (declared in `gradle/libs.versions.toml`) |

No additional services, accounts, API keys, or Google services configuration
is required. Flowra is fully offline.

---

## 2. Open the project

1. Unzip the project.
2. In Android Studio: **File → Open…** and select the `Flowra/` folder
   (the directory that contains `settings.gradle.kts`).
3. When prompted, choose **Trust Project**.
4. Wait for Gradle Sync to finish. The first sync downloads the AGP, Kotlin,
   Compose BOM, Room, and DataStore artifacts (around 200 MB on a cold
   machine). All artifacts come from Google Maven and Maven Central.
5. If sync fails, run **File → Invalidate Caches → Invalidate and Restart**,
   then sync again.

---

## 3. Run on a device or emulator

1. Create an emulator (or connect a device) running **Android 7.0 (API 24)
   or higher**. Recommended: Pixel 6, API 34.
2. Choose the **app** run configuration in the toolbar.
3. Press **▶ Run** (or Shift+F10).
4. The app launches with no permission prompts because Flowra requests none.

To verify no permissions are requested, inspect `AndroidManifest.xml`. The
`<application>` block is preceded by no `<uses-permission>` entries.

---

## 4. Build a release APK / AAB

```bash
# From the project root:
./gradlew assembleRelease            # APK in app/build/outputs/apk/release/
./gradlew bundleRelease              # AAB in app/build/outputs/bundle/release/
```

Release builds run R8 (`isMinifyEnabled = true`) and resource shrinking
(`isShrinkResources = true`). ProGuard rules for Room entities are already
included in `app/proguard-rules.pro`.

You'll need to configure your own signing config before shipping to the Play
Store. Add a `signingConfigs` block to `app/build.gradle.kts` referencing a
`keystore.properties` file (not committed). Example:

```kotlin
signingConfigs {
    create("release") {
        // load from keystore.properties
    }
}
buildTypes {
    release {
        signingConfig = signingConfigs.getByName("release")
        // ... existing config
    }
}
```

---

## 5. Project layout

```
Flowra/
├── app/
│   ├── build.gradle.kts          # module config
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml   # ZERO permissions declared
│       ├── java/com/koasac/flowra/
│       │   ├── FlowraApplication.kt
│       │   ├── MainActivity.kt
│       │   ├── data/             # Room + DataStore
│       │   ├── di/               # ServiceLocator (manual DI, no Hilt)
│       │   ├── domain/model/     # Category, TaskFilter
│       │   └── ui/
│       │       ├── theme/        # FlowraTheme, gradients, typography
│       │       ├── navigation/   # FlowraNavGraph
│       │       ├── components/   # AnimatedFab, TaskCard, Chips, etc.
│       │       ├── screens/      # home, addedit, detail, about, privacy
│       │       └── util/         # DateFormatter
│       └── res/                  # mipmaps, drawables, themes, strings
├── brand/                        # source PNGs + logo generator
│   ├── make_logo.py
│   ├── flowra_logo.png           # 1024×1024 launcher logo (rounded)
│   ├── flowra_logo_transparent.png
│   ├── flowra_icon_192.png
│   └── play_store_icon.png       # 512×512 Play Store listing
├── docs/
│   ├── about_us.md               # long-form About content
│   ├── privacy_policy_inapp.md   # plain text version
│   └── privacy_policy_google_sites.html  # decorated, paste-ready
├── gradle/
│   └── libs.versions.toml        # version catalog
└── settings.gradle.kts
```

---

## 6. Regenerating the logo

The launcher icon comes from two sources:

- **Adaptive vector icon** (`res/drawable/ic_launcher_foreground.xml` +
  `ic_launcher_background.xml`, wired up by
  `res/mipmap-anydpi-v26/ic_launcher.xml`). This is what Android 8+ uses.
- **PNG fallbacks** for older Android versions, generated for every density
  by `brand/make_logo.py`.

To regenerate the PNGs after tweaking the design:

```bash
pip install Pillow numpy
cd brand/
python3 make_logo.py
```

This rewrites:
- `brand/flowra_logo.png`, `flowra_logo_transparent.png`, `play_store_icon.png`
- `app/src/main/res/mipmap-*/ic_launcher.png` (all five densities)
- `app/src/main/res/mipmap-*/ic_launcher_round.png` (all five densities)

If you change the visual design, update both the vector drawables and
`make_logo.py` together so the two paths stay consistent.

---

## 7. Privacy policy

For the Play Store, host
**`docs/privacy_policy_google_sites.html`** at a public URL and link it from
your Play Console listing.

1. Create a free Google Sites page at https://sites.google.com.
2. Open `docs/privacy_policy_google_sites.html` in a browser and copy the
   rendered content into your Google Sites page (Sites supports embedded
   HTML via the *Embed → Embed code* option for full fidelity).
3. Publish the site and copy the public URL.
4. In Play Console → App content → Privacy Policy, paste the URL.

The same content (plain-text) is shown in-app on the Privacy Policy screen,
so users can read it without leaving the app.

---

## 8. Notes on the package name

The package name is fixed: **`com.koasac.flowra`**. It is used in:

- `app/build.gradle.kts` → `namespace` and `applicationId`
- `AndroidManifest.xml` → all activity references via `.MainActivity` etc.
- Every Kotlin file's `package` declaration

You can rename the *display name* freely by editing
`res/values/strings.xml` → `<string name="app_name">`, but the package name
should remain stable.

---

## 9. Troubleshooting

**Gradle sync fails on first open** — make sure you have JDK 17 selected
under **File → Settings → Build, Execution, Deployment → Build Tools →
Gradle → Gradle JDK**.

**KSP errors about Room** — ensure `libs.versions.toml` keeps
`ksp = "2.0.21-1.0.25"` aligned with `kotlin = "2.0.21"`. KSP version must
match the Kotlin version's minor.

**Adaptive icon shows a generic robot** — that means the IDE didn't pick up
`mipmap-anydpi-v26/ic_launcher.xml`. Clean (Build → Clean Project) and
re-run.

**No data shows up** — Flowra creates the database lazily on first task add.
If a debug build keeps losing tasks, ensure `fallbackToDestructiveMigration`
hasn't been triggered by a schema change you forgot to bump.

---

© 2025 Koasac. All rights reserved.
