# Phase 29 — Screen 28: Traditional Prayers (Van Khan) (`VanKhanDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 28 Design Spec (created in this phase): `design-system/lich-van-nien/pages/28-van-khan.md`
- [Cluster Technical Spec](../../openspec/specs/van-hoa-thiep/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-28-van-khan.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P1
- **Status:** Completed
- **Complexity:** M
- **Blocked By:** Phase 11
- **Blocks:** Phase 30, Phase 31, Phase 44
- **Scope:** **1 Screen Only (`VanKhanScreen`)** presenting the 8-category traditional Vietnamese prayer library (`files/van_khan.json`) merged with user custom prayers (`prayer` SQLDelight table), auto-filling today's Lunar Can Chi date into ritual placeholders, plus hands-free Keep-Screen-On reading mode.

## Key Insights
- **Ritual Ergonomics (`KeepScreenAwake`):** Users read *Văn Khấn* while holding incense; the reader MUST support `KeepScreenAwake` (`FLAG_KEEP_SCREEN_ON` on Android / `UIApplication.idleTimerDisabled` on iOS) and large `18..28.sp` typography.
- **Dynamic Date Auto-Fill:** Replace template placeholders like `ngày ... tháng ... năm ...` optionally with today's resolved Can Chi string (`ngày Giáp Tý, tháng Bính Tý, năm Bính Ngọ`) and household name from DataStore.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\28-van-khan.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-28-van-khan.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: 8 ritual category chips (`Gia tiên`, `Mùng 1 & Rằm`, `Tết Nguyên Đán`, `Thần Tài`, `Động thổ · Nhập trạch`, `Chùa · Lễ Phật`, `Giải hạn`, `Của tôi`), today's recommended prayer banner (e.g. on Mùng 1/Rằm), hands-free reader view with `Giữ sáng màn hình` toggle, `A-/A+` slider, and `Tạo bài khấn riêng` CTA.
- **Design Sign-Off Checklist:**
  - [x] Reader defaults to `20.sp` (`1.7x` line-height) with high contrast (`>= 7:1` AAA on `giay-do` and `muc-dem`) for dim altar lighting.

## Requirements
### Functional
1. **Data & Platform Slice:** `PrayerRepository` combining bundled `files/van_khan.json` (8 categories) + SQLDelight `prayer` table (`TraditionAndTools.sq`), `PrayerPlaceholderFiller` (injects Lunar date / Can Chi), and `KeepScreenAwakeEffect` (`expect/actual` Compose `DisposableEffect`).
2. **Screen 28 UI (`ui.vankhan.VanKhanScreen`):** `VanKhanViewModel` + `VanKhanScreen` wired into `VanKhanDestination`, `ToolRegistry`, and event checklist `prayer_id` deep-links.

### Non-Functional
- `KeepScreenAwakeEffect` reliably releases wake flag on `onDispose` so battery never drains after leaving the screen.

## Architecture & Data Flow
``mermaid
flowchart LR
    VK["files/van_khan.json (8 Categories)"] --> PR["PrayerRepository"]
    DB["SQLDelight prayer Table"] --> PR
    PR --> PPF["PrayerPlaceholderFiller (Today Lunar Can Chi)"] --> VM["VanKhanViewModel"] --> UI["VanKhanScreen (KeepScreenAwake Reader)"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\sqldelight\app\lichvannien\db\TraditionAndTools.sq (add `prayer` CRUD queries)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tools\ToolRegistry.kt (enable `van-khan`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\28-van-khan.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-28-van-khan.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\data\culture\{PrayerRepository,PrayerPlaceholderFiller}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\platform\KeepScreenAwake.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidMain\kotlin\app\lichvannien\platform\KeepScreenAwake.android.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\iosMain\kotlin\app\lichvannien\platform\KeepScreenAwake.ios.kt`
- **Create (Screen 28 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\vankhan\{VanKhanUiState,VanKhanViewModel,VanKhanScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidUnitTest\kotlin\app\lichvannien\data\culture\PrayerRepositoryTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\vankhan\VanKhanViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/28-van-khan.md` and `preview/screen-28-van-khan.html`.
2. **Implement `PrayerRepository`, `PrayerPlaceholderFiller` & `KeepScreenAwake`:** Parse `van_khan.json` + SQLDelight `prayer` queries.
3. **Build `VanKhanViewModel` & `VanKhanScreen`:** Wire category filter, search, auto-fill date banner, and reader controls.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-28-van-khan.html`); refine `pages/28-van-khan.md` only if edge cases arise during coding
- [x] Implement `PrayerRepository`, `PrayerPlaceholderFiller`, and `KeepScreenAwake` (`androidMain`/`iosMain`)
- [x] Implement `VanKhanViewModel` and `VanKhanScreen`
- [x] Pass `PrayerRepositoryTest`, `VanKhanViewModelTest`, and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `PrayerRepositoryTest` (all 8 categories from `van_khan.json` loaded) and `VanKhanViewModelTest`.
- `:androidApp:assembleDebug` succeeds with working `VanKhanScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Wake lock leaking after user navigates back | Low × Medium | Clear `WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON` inside `DisposableEffect.onDispose`. |

## Security Considerations
- Household name / address auto-fill tokens stay strictly local on device.

## Next Steps
- Proceed to **Phase 30** (`phase-30-screen-van-khan-edit.md`) for Screen 29 (`PrayerEditScreen`).
