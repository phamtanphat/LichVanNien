# Phase 67 — Screen 66: Dedicated OSS Licenses Inspector (`LicensesDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 66 Design Spec (created in this phase): `design-system/lich-van-nien/pages/66-oss-licenses.md`
- [Cluster Technical Spec](../../openspec/specs/ha-tang-nen-tang/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-66-oss-licenses.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P2
- **Status:** Pending
- **Complexity:** S
- **Blocked By:** Phase 06
- **Blocks:** None (Completes Full 67-Phase Roadmap)
- **Scope:** **1 Screen Only (`LicensesScreen`)** providing the full searchable Open-Source Software & Font Attribution screen (`366+` entries from `files/licenses.json` + full license texts from `files/licenses/*`, `OFL.txt`, and `MPL-2.0`), followed by the **Final 67-Phase Roadmap Audit & Release Readiness Gate**.

## Key Insights
- **Replaces Phase 06 Quick Sheet with Full Dedicated Route:** Upgrades the Phase 06 summary sheet into the standalone `LicensesDestination` screen with search, license-type filter chips (`Apache-2.0`, `MIT`, `MPL-2.0`, `SIL OFL 1.1`, `BSD-3-Clause`), artifact coordinates, and full verbatim license reader.
- **Final 67-Phase Audit (`FullAppRoadmapAuditTest`):** Verifies all 66 screen destinations in `Destinations.kt` & `LichVanNienNavHost.kt` resolve in Koin, zero `app-cu` or reference copyrighted prose exists in `composeResources/files/*_authored.json`, all bundled themes pass `ThemeValidator`, and zero raw `Color(0x...)` leaks exist across `ui/`.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\66-oss-licenses.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-66-oss-licenses.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Search input (`Kotlin, Compose, SQLDelight, ICAL.js, Playfair Display...`), license family filter pills with count badges, expandable dependency cards (version, author, SPDX tag, full license text modal), and app build/attribution footer.
- **Design Sign-Off Checklist:**
  - [ ] Full license legal texts render in clean readable `13.sp` monospace / `Be Vietnam Pro` inside a scrollable detail pane.

## Requirements
### Functional
1. **Data Slice (`LicenseRepository`):** Parse `files/licenses.json` (audited/updated to match actual shipped Gradle & font dependencies) + lazy-load full license body texts from `files/licenses/*` & `font/OFL.txt`.
2. **Screen 66 UI (`ui.licenses.LicensesScreen`):** `LicensesViewModel` + `LicensesScreen` wired into `LicensesDestination` from `SettingsScreen`.
3. **Final Release Audit Test:** `FullAppRoadmapAuditTest` validating all 66 routes, Koin DI graph, IP cleanliness, and design-system hygiene.

### Non-Functional
- 366+ entries filter in `< 2ms`; lazy `LazyColumn` scroll at 60fps.

## Architecture & Data Flow
``mermaid
flowchart LR
    LJ["files/licenses.json (366+ Entries) + files/licenses/* + OFL.txt"] --> LR["LicenseRepository"]
    LR --> VM["LicensesViewModel"] --> UI["LicensesScreen (Search + SPDX Filter + Full Text Reader)"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\settings\SettingsScreen.kt (navigate to `LicensesDestination`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\66-oss-licenses.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-66-oss-licenses.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\data\licenses\LicenseRepository.kt`
- **Create (Screen 66 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\licenses\{LicensesUiState,LicensesViewModel,LicensesScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidUnitTest\kotlin\app\lichvannien\data\licenses\LicenseRepositoryTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\licenses\LicensesViewModelTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidUnitTest\kotlin\app\lichvannien\integration\FullAppRoadmapAuditTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/66-oss-licenses.md` and `preview/screen-66-oss-licenses.html`.
2. **Implement `LicenseRepository`, `LicensesViewModel` & `LicensesScreen`:** Wire into `LicensesDestination` from `SettingsScreen`.
3. **Run Final 67-Phase Audit (`FullAppRoadmapAuditTest`):** Verify all 66 screens (`Phases 02–67`), Koin DI bindings, IP hygiene, and design-system rules.
4. **Final Verification:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug :androidApp:assembleRelease`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-66-oss-licenses.html`); refine `pages/66-oss-licenses.md` only if edge cases arise during coding
- [ ] Implement `LicenseRepository`, `LicensesViewModel`, and `LicensesScreen`
- [ ] Wire `LicensesDestination` from `SettingsScreen`
- [ ] Implement and pass `FullAppRoadmapAuditTest` across all 66 screens
- [ ] Pass `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug` and complete Final Review Gate #13

## Success Criteria
- `:shared:testDebugUnitTest` passes `LicenseRepositoryTest`, `LicensesViewModelTest`, and `FullAppRoadmapAuditTest` with 100% pass rate.
- `:androidApp:assembleDebug` builds cleanly with all **66 screens** (`Phases 02–67`) live, tested, and verified against `docs/roadmap-all-screens.md`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Shipped font or library missing from `licenses.json` | Medium × Medium | Cross-check `gradle/libs.versions.toml` and `composeResources/font/` against `licenses.json` inside `LicenseRepositoryTest`. |

## Security Considerations
- Open external project homepage URLs only upon explicit user tap with `https://` scheme validation.

## Next Steps
- **Completes all 67 Phases of Lich Van Nien** — ready for production Play Store / macOS Xcode iOS App Store release packaging.
