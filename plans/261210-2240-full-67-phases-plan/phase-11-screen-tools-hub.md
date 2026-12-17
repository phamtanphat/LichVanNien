# Phase 11 — Screen 10: Tools Hub & Frequent Tools (`ToolsDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 10 Design Spec (created in this phase): `design-system/lich-van-nien/pages/10-tools-hub.md`
- [Cluster Technical Spec](../../openspec/specs/ha-tang-nen-tang/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-10-tools-hub.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P1
- **Status:** Completed
- **Complexity:** S
- **Blocked By:** Phase 07, Phase 08, Phase 09, Phase 10
- **Blocks:** Phase 16, Phase 18, Phase 26, Phase 27, Phase 28, Phase 29, Phase 34, Phase 37, Phase 38, Phase 39, Phase 41, Phase 43, Phase 45, Phase 46, Phase 51, Phase 52, Phase 53
- **Scope:** **1 Screen Only (`ToolsScreen`)** serving as the categorized utility launcher for all calendar, feng shui, astrology, culture, and family tools — dynamically enabling shipped screens while marking upcoming phases cleanly, plus local `FrequentTools` ranking.

## Key Insights
- **Progressive Enablement Across Phases 12–67:** Define a declarative `ToolRegistry` catalog where each tool entry declares `isAvailable: Boolean`. Shipped tools (`Convert`, `Holidays`, `Hours`, `Week`, `Year`) launch live; future tools show a subtle `Sắp ra mắt` badge without building their screens early (strictly honoring the Roadmap Scope Guard).
- **Deterministic `FrequentTools` Formula:** Since the reference binary stripped the exact decay constant, use clean deterministic scoring: `score = pinnedBonus(1000) + openCount * 10 + recencyBonus(lastOpenedDaysAgo <= 7 ? 25 : 0)` stored in DataStore `SettingsRepository`.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\10-tools-hub.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-10-tools-hub.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Top `Hay dùng / Đã ghim` horizontal quick-access grid, search filter input, categorized tool cards (`Lịch & Tra cứu`, `Văn hóa & Văn khấn`, `Phong thủy & Xem tuổi`, `Tử vi & Huyền học`, `Gia phả & Thiệp`), pin-to-top toggle, and active vs `Sắp ra mắt` badge preview.
- **Design Sign-Off Checklist:**
  - [x] Every tool icon uses custom `1.75dp` stroke `ImageVector` from `LichIcons` — zero emojis.
  - [x] Tool cards meet `>= 56dp` touch height with clear active vs upcoming state contrast.

## Requirements
### Functional
1. **Domain Slice (`ToolRegistry` & `ToolUsageStore`):** Catalog of tools grouped by domain category + DataStore-backed usage counter & manual pin list (`FrequentTools`).
2. **Screen 10 UI (`ui.tools`):** `ToolsViewModel` + `ToolsScreen` with search filter, `Hay dùng` strip (up to 6 tools), category sections, long-press/button pin toggle, and navigation dispatch recording `recordToolOpen(toolId)`.
3. **5-Phase Review Gate (#2):** Audit Phases 07–11 against `docs/roadmap-all-screens.md` and lock **Decision D2** (Lunar leap/day-30 recurrence rule) before Phase 13.

### Non-Functional
- Instant `< 1ms` search filtering across tool titles and Vietnamese diacritic-insensitive keywords.

## Architecture & Data Flow
``mermaid
flowchart LR
    REG["ToolRegistry (Shipped vs Upcoming)"] --> VM["ToolsViewModel"]
    DS["ToolUsageStore (DataStore Counts + Pins)"] --> VM
    VM --> UI["ToolsScreen -> Live Tool Destinations"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\data\settings\SettingsRepository.kt (add tool usage & pin keys)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\Destinations.kt (add `ToolsDestination`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\LichVanNienNavHost.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\10-tools-hub.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-10-tools-hub.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tools\{ToolRegistry,FrequentTools}.kt`
- **Create (Screen 10 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tools\{ToolsUiState,ToolsViewModel,ToolsScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\tools\{FrequentToolsTest,ToolsViewModelTest}.kt`

## Implementation Steps
1. **Design First:** Author `pages/10-tools-hub.md` and `preview/screen-10-tools-hub.html`.
2. **Implement `ToolRegistry` & `FrequentTools`:** Diacritic-insensitive search + DataStore usage/pin persistence.
3. **Build `ToolsViewModel` & `ToolsScreen`:** Wire from `TodayToolsSheet` (`Xem tất cả tiện ích`) into `ToolsDestination`.
4. **Verify & Run Review Gate #2:** Execute `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`, verify zero Phase 12+ screens were built early, and confirm Decision `D2` with user.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-10-tools-hub.html`); refine `pages/10-tools-hub.md` only if edge cases arise during coding
- [x] Implement `ToolRegistry` and `FrequentTools` ranking + diacritic search
- [x] Implement `ToolsViewModel` and `ToolsScreen`
- [x] Pass `FrequentToolsTest`, `ToolsViewModelTest`, and `:androidApp:assembleDebug`
- [x] Complete 5-Phase Scope Review Gate (Phases 07–11) & lock Decision D2 before Phase 13

## Success Criteria
- `:shared:testDebugUnitTest` passes `FrequentToolsTest` and `ToolsViewModelTest`.
- `:androidApp:assembleDebug` succeeds; `ToolsScreen` opens all shipped Phase 05–10 tools and cleanly badges upcoming phases.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Vietnamese search without accents (`doi ngay`) failing to match `Đổi ngày` | Medium × Medium | Include lightweight Vietnamese diacritic folder (`đ->d`, combining marks stripped) in `ToolRegistry.matches(query)`. |

## Security Considerations
- Store only tool slug IDs and integer counts in DataStore.

## Next Steps
- After 5-Phase Review Gate sign-off, proceed to **Phase 12** (`phase-12-screen-events-tab.md`) for `TopDestination.Events`.
