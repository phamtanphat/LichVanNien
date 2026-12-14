# Phase 01 — KMP Gradle Matrix & Starter Assets

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- [Platform Infrastructure Spec](../../openspec/specs/ha-tang-nen-tang/spec.md)
- [Starter Kit Asset Mapping & IP Guidelines](../../starter-kit/README.md)

## Overview
- **Priority:** P1 (Blocker for all subsequent phases)
- **Status:** Completed (verified: `:shared:testDebugUnitTest` 1/1 pass, `:androidApp:assembleDebug` OK, `androidApp-debug.apk` 10.8 MB; deviations: no committed `.xcodeproj` (macOS only), Playfair Display uses 2 variable-font files)
- **Complexity:** M
- **Blocked By:** None
- **Blocks:** Phase 02
- **Summary:** Replace the broken Gradle 9 / `:app` Android-only skeleton with a reproducible Kotlin Multiplatform (`:shared`, `:androidApp`, `iosApp/`) workspace pinned to Gradle `8.11.1`, Kotlin `2.1.20`, AGP `8.7.3`, and Compose Multiplatform `1.7.3`. Hydrate `composeResources` with `starter-kit` static JSONs, Theme v2 specs, SIL OFL fonts (`Playfair Display`, `Be Vietnam Pro`), and clean bilingual (`vi`/`en`) UI strings.

## Key Insights
- `gradle/wrapper/gradle-wrapper.properties` currently points to `gradle-9.0.0-bin.zip`, which breaks AGP `8.7.x` and SQLDelight `2.0.2`. Downgrading wrapper to `8.11.1` guarantees plugin compatibility with JDK 21.
- `$env:ANDROID_HOME` is unset on the Windows host, while Android SDK `platforms/android-35` and `build-tools/36.0.0` exist at `C:\Users\PC\AppData\Local\Android\Sdk`. `local.properties` must declare `sdk.dir=C:\\Users\\PC\\AppData\\Local\\Android\\Sdk` and remain gitignored.
- Legacy `app/build.gradle.kts` references `compileSdk = 37` and a missing version catalog; deleting `app/` completely avoids stale module collisions.
- `starter-kit/i18n/*.tsv` contains editorial strings from a reference build; per `starter-kit/README.md` IP rules, author clean, original `strings.xml` entries for P0 screens (`values/` = Vietnamese default, `values-en/` = English).

## Requirements
### Functional
1. Multiplatform modules `:shared` (`androidTarget`, `iosX64`, `iosArm64`, `iosSimulatorArm64`) and `:androidApp`, plus `iosApp/` SwiftUI host wrapper calling `MainViewController()`.
2. Centralized `gradle/libs.versions.toml` pinning:
   - `kotlin = "2.1.20"`, `agp = "8.7.3"`, `compose-multiplatform = "1.7.3"`
   - `navigation-compose = "2.8.0-alpha10"`, `lifecycle = "2.8.4"`
   - `sqldelight = "2.0.2"`, `koin = "4.0.2"`, `datastore = "1.1.3"`, `okio = "3.9.1"`
   - `kotlinx-serialization = "1.7.3"`, `kotlinx-datetime = "0.6.2"`, `kotlinx-coroutines = "1.9.0"`
3. Copy `starter-kit/data/*.json`, `starter-kit/data/calendar/*`, and `starter-kit/data/spec/**` into `shared/src/commonMain/composeResources/files/`.
4. Bundle SIL Open Font License `.ttf` weights in `shared/src/commonMain/composeResources/font/`:
   - `playfair_display_semibold.ttf` (600), `playfair_display_bold.ttf` (700), `playfair_display_italic.ttf` (400 italic)
   - `be_vietnam_pro_regular.ttf` (400), `be_vietnam_pro_medium.ttf` (500), `be_vietnam_pro_semibold.ttf` (600), `be_vietnam_pro_bold.ttf` (700)
5. Restore root `README.md` documenting architecture, prerequisites, and build commands.

### Non-Functional
- Cold Gradle configuration + `:shared:testDebugUnitTest` + `:androidApp:assembleDebug` succeeds offline after initial dependency cache warm-up.
- Strict Kotlin compiler flags (`progressiveMode = true`, explicit opt-ins for `ExperimentalResourceApi`).

## Architecture & Data Flow
```mermaid
flowchart LR
    SK["starter-kit/data/**"] -->|Copy into| CR["shared/src/commonMain/composeResources/files/"]
    GF["Google Fonts OFL (.ttf)"] -->|Bundle into| CF["shared/src/commonMain/composeResources/font/"]
    SH[":shared (commonMain / androidMain / iosMain)"] -->|Embeds UI| AA[":androidApp (MainActivity)"]
    SH -->|FrameworkMainViewController| IA["iosApp/ (SwiftUI Host)"]
```
- **Data In:** `starter-kit/data/*.json` (19 datasets), `starter-kit/data/spec/**` (53 JSON specs/themes), OFL font binaries, Gradle catalog versions.
- **Transformation:** Compose Multiplatform Resource Generator produces `Res.font.*`, `Res.string.*`, and `Res.readBytes("files/...")` accessors in `app.lichvannien.shared.generated.resources`.
- **Data Out:** Runnable minimal root `LichVanNienApp()` composable rendered inside `:androidApp` (`MainActivity.kt`) and `iosApp` (`MainViewController.kt`).

## Related Code Files
> **Exclusive Ownership:** Root build configs, `gradle/`, `androidApp/`, `iosApp/`, `shared/build.gradle.kts`, `shared/src/commonMain/composeResources/**`, and minimal entry points.

- **Delete:**
  - `c:\Users\PC\Desktop\LichVanNien\app\` (entire legacy `:app` directory)
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\gradle\wrapper\gradle-wrapper.properties` (pin `gradle-8.11.1-bin.zip`)
  - `c:\Users\PC\Desktop\LichVanNien\settings.gradle.kts` (`include(":shared", ":androidApp")`, plugin repositories)
  - `c:\Users\PC\Desktop\LichVanNien\build.gradle.kts` (root plugin declarations `apply false`)
  - `c:\Users\PC\Desktop\LichVanNien\gradle.properties` (JVM args `-Xmx4g`, `kotlin.mpp.androidSourceSetLayoutVersion=2`, AndroidX & Jetifier flags)
  - `c:\Users\PC\Desktop\LichVanNien\.gitignore` (ensure `local.properties`, `.gradle/`, `build/`, `.kotlin/` ignored)
- **Create:**
  - `c:\Users\PC\Desktop\LichVanNien\local.properties` (local untracked `sdk.dir=C\:\\Users\\PC\\AppData\\Local\\Android\\Sdk`)
  - `c:\Users\PC\Desktop\LichVanNien\gradle\libs.versions.toml`
  - `c:\Users\PC\Desktop\LichVanNien\README.md`
  - `c:\Users\PC\Desktop\LichVanNien\shared\build.gradle.kts`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\LichVanNienApp.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\platform\PlatformInfo.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidMain\kotlin\app\lichvannien\platform\PlatformInfo.android.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\iosMain\kotlin\app\lichvannien\platform\PlatformInfo.ios.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\iosMain\kotlin\app\lichvannien\MainViewController.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\composeResources\files\**` (copied from `starter-kit/data/**`, excluding `starter-kit/data/licenses/` only if moved under `files/licenses/` per `ha-tang-nen-tang` spec — copy `licenses/` too so all assets are available)
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\composeResources\font\*.ttf` (7 font files + `OFL.txt`)
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\composeResources\values\strings.xml`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\composeResources\values-en\strings.xml`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\SmokeBuildTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\androidApp\build.gradle.kts`
  - `c:\Users\PC\Desktop\LichVanNien\androidApp\src\main\AndroidManifest.xml`
  - `c:\Users\PC\Desktop\LichVanNien\androidApp\src\main\kotlin\app\lichvannien\android\MainActivity.kt`
  - `c:\Users\PC\Desktop\LichVanNien\androidApp\src\main\kotlin\app\lichvannien\android\LichVanNienApplication.kt`
  - `c:\Users\PC\Desktop\LichVanNien\iosApp\Configuration\Config.xcconfig`
  - `c:\Users\PC\Desktop\LichVanNien\iosApp\iosApp\Info.plist`
  - `c:\Users\PC\Desktop\LichVanNien\iosApp\iosApp\iOSApp.swift`
  - `c:\Users\PC\Desktop\LichVanNien\iosApp\iosApp\ContentView.swift`
  - `c:\Users\PC\Desktop\LichVanNien\iosApp\iosApp.xcodeproj\project.pbxproj`

## Implementation Steps
1. **Clean Legacy Stub & Pin Wrapper:**
   - Remove `app/` directory.
   - Update `gradle/wrapper/gradle-wrapper.properties` distributionUrl to `https\://services.gradle.org/distributions/gradle-8.11.1-bin.zip`.
   - Write `local.properties` with `sdk.dir=C\:\\Users\\PC\\AppData\\Local\\Android\\Sdk` and verify `.gitignore` excludes `local.properties`.
2. **Author `gradle/libs.versions.toml`, `settings.gradle.kts`, and root `build.gradle.kts`:**
   - Declare all plugins (`androidApplication`, `androidLibrary`, `kotlinMultiplatform`, `kotlinAndroid`, `kotlinSerialization`, `composeMultiplatform`, `composeCompiler`, `sqldelight`) and libraries (`koin-core`, `koin-android`, `koin-compose`, `koin-compose-viewmodel`, `sqldelight-android`, `sqldelight-native`, `sqldelight-sqlite-driver`, `sqldelight-coroutines`, `datastore-preferences-core`, `okio`, `kotlinx-datetime`, `kotlinx-serialization-json`, `kotlinx-coroutines-core`, `kotlinx-coroutines-test`, `kotlin-test`).
   - Configure `:shared` (`com.android.library`, `namespace = "app.lichvannien.shared"`, `compileSdk = 35`, `minSdk = 26`) with `jvmToolchain(17)` (runs cleanly on JDK 21 while targeting JVM 17 bytecode required by Android 35).
   - Configure `:androidApp` (`com.android.application`, `applicationId = "app.lichvannien"`, `compileSdk = 35`, `targetSdk = 35`, `minSdk = 26`, edge-to-edge `enableEdgeToEdge()`).
3. **Populate `composeResources`:**
   - Copy `starter-kit/data/*.json`, `starter-kit/data/calendar/**`, `starter-kit/data/spec/**`, and `starter-kit/data/licenses/**` into `shared/src/commonMain/composeResources/files/`.
   - Download official SIL OFL `.ttf` files for `Playfair Display` (`600`, `700`, `400 Italic`) and `Be Vietnam Pro` (`400`, `500`, `600`, `700`) from Google Fonts repository into `shared/src/commonMain/composeResources/font/` using lowercase underscore filenames required by Compose resource codegen.
   - Create clean, original `values/strings.xml` (`vi`) and `values-en/strings.xml` (`en`) covering navigation tabs (`Hôm nay`, `Tháng`, `Sự kiện`, `Cài đặt`), weekdays (`Thứ Hai..Chủ Nhật`, `T2..CN`), Almanac headings, and converter labels.
4. **Scaffold Entry Points & iOS Host:**
   - Create `PlatformInfo` (`expect/actual` exposing `platformName`, `physicalRamBytes` for `PerfTier` `3.5 GiB` threshold).
   - Create `LichVanNienApp()` placeholder surface, Android `MainActivity` + `LichVanNienApplication`, iOS `MainViewController.kt`, and `iosApp/` Xcode project skeleton (`BUNDLE_ID = app.lichvannien`, `INFOPLIST_KEY_CFBundleDisplayName = "Lịch Vạn Niên"`).
   - Write `README.md` with module map, setup instructions, and verification commands.
5. **Verify Build & Smoke Test:**
   - Add `SmokeBuildTest.kt` in `commonTest` verifying Kotlin test runner and `kotlinx-datetime` `TimeZone.of("Asia/Ho_Chi_Minh")` resolution.
   - Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Delete legacy `app/` directory and pin Gradle wrapper to `8.11.1`
- [x] Generate gitignored `local.properties` pointing to Android SDK 35
- [x] Author `gradle/libs.versions.toml`, `settings.gradle.kts`, root `build.gradle.kts`, and `gradle.properties`
- [x] Configure `:shared` KMP targets (`androidTarget`, `iosX64`, `iosArm64`, `iosSimulatorArm64`) and `compose.resources` public package
- [x] Copy `starter-kit/data/**` into `shared/src/commonMain/composeResources/files/`
- [x] Bundle `Playfair Display` and `Be Vietnam Pro` OFL `.ttf` fonts into `composeResources/font/`
- [x] Author original `values/strings.xml` (`vi`) and `values-en/strings.xml` (`en`)
- [x] Create `:androidApp` (`MainActivity`, `LichVanNienApplication`, `AndroidManifest.xml`) and `iosApp/` SwiftUI Xcode host *(note: `.xcodeproj` deferred to macOS)*
- [x] Restore root `README.md` and pass `SmokeBuildTest`

## Success Criteria
- `.\gradlew.bat :shared:testDebugUnitTest` exits `0` with `SmokeBuildTest` passing.
- `.\gradlew.bat :androidApp:assembleDebug` exits `0` and outputs `androidApp/build/outputs/apk/debug/androidApp-debug.apk`.
- `shared/src/commonMain/composeResources/files/spec/slots.v2.json`, `holidays.json`, and 49 `spec/builtin/*.json` files exist and are packaged into debug build assets.
- `git status --ignored` confirms `local.properties` is ignored by Git.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Font filenames with hyphens fail Compose `Res.font` codegen | Medium × High | Enforce `^[a-z0-9_]+\.ttf$` snake_case naming (`be_vietnam_pro_regular.ttf`) before running codegen. |
| Compose Navigation / Lifecycle version mismatch with CMP `1.7.3` | Medium × High | Pin JetBrains official coordinates `org.jetbrains.androidx.navigation:navigation-compose:2.8.0-alpha10` and `org.jetbrains.androidx.lifecycle:lifecycle-viewmodel-compose:2.8.4`. |
| Windows long path / daemon OOM during multiplatform resource merge | Low × Medium | Set `org.gradle.jvmargs=-Xmx4g -Dfile.encoding=UTF-8` in `gradle.properties`. |

## Backwards Compatibility & Rollback
- **Backwards Compatibility:** Greenfield replacement of non-compiling `:app` stub; preserves `starter-kit/`, `openspec/`, and `design-system/` untouched.
- **Rollback Plan:** `git checkout -- gradle/ settings.gradle.kts build.gradle.kts gradle.properties` and remove newly added `:shared`, `:androidApp`, `iosApp/` directories.

## Security Considerations
- Never commit `local.properties` (contains local Windows username path) or keystore credentials.
- Verify bundled fonts carry SIL Open Font License 1.1 (`OFL.txt`) and `ical.es5.min.cjs` retains MPL-2.0 header.
- Respect IP boundaries in `starter-kit/README.md`: author clean UI strings rather than verbatim copying proprietary `i18n/*.tsv` copy.

## Next Steps
- Unblocks **Phase 02** (`phase-02-screen-today-tear-off.md`) to build Screen 01 (`TodayScreen`) with its minimal Data, Lunar, Theme, and Navigation slice.
