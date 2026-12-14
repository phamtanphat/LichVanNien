# Lịch Vạn Niên

Vietnamese perpetual calendar built with Kotlin Multiplatform and Compose Multiplatform (Android + iOS), offline-first.

## Modules
- `shared/` — common code (`commonMain`) plus `androidMain` / `iosMain`; UI, engines, data.
- `androidApp/` — Android entry point (`MainActivity`).
- `iosApp/` — SwiftUI host. The Xcode project must be generated on macOS (see `iosApp/README.md`).
- `starter-kit/` — reference schema, static data, theme specs (copied into `shared/.../composeResources/files`).
- `openspec/`, `docs/`, `design-system/`, `plans/` — 3-pillar documentation (**Business · Design · Logic**); start at [docs/DOCS-MAP.md](./docs/DOCS-MAP.md).

## Prerequisites
- JDK 21, Android SDK with platform 35 (`local.properties` with `sdk.dir`, not committed).

## Build and test
```powershell
.\gradlew.bat detekt
.\gradlew.bat :shared:testAndroidHostTest
.\gradlew.bat :androidApp:assembleDebug
```
iOS targets only compile on macOS; on Windows they are skipped.
