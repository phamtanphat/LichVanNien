# Phase 32 — Screen 31: Buddhist Teachings (Loi Phat Day) (`LoiPhatDayDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 31 Design Spec (created in this phase): `design-system/lich-van-nien/pages/31-loi-phat-day.md`
- [Cluster Technical Spec](../../openspec/specs/van-hoa-thiep/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-31-loi-phat-day.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P3
- **Status:** Completed
- **Complexity:** M
- **Blocked By:** Phase 31
- **Blocks:** None
- **Scope:** **1 Screen Only (`LoiPhatDayScreen`)** featuring public-domain *Kinh Pháp Cú* (Dhammapada) verses & contemplative Buddhist teachings (`files/phap_cu_authored.json` per **Decision D7**), chapter (*Phẩm*) browser, daily verse on Uposatha (*Trai giới Mùng 1/14/15/30 Âm*), favorites, and verse share card.

## Key Insights
- **Public-Domain & Respectful Curation (`Decision D7`):** Author `files/phap_cu_authored.json` with clean public-domain Dhammapada verses organized by traditional *Phẩm* (*Phẩm Song Yếu, Phẩm Không Phóng Dật, Phẩm Tâm, Phẩm Hoa...*) with verse number citations.
- **Uposatha (*Ngày Trai*) Highlight:** Automatically badges *Ngày Trai* (`1, 8, 14, 15, 18, 23, 24, 28, 29, 30 Âm`) in the header for mindful observance.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\31-loi-phat-day.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-31-loi-phat-day.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: `Kệ Pháp Cú hôm nay` lotus/bodhi vector card, *Ngày Trai* lunar indicator, *Phẩm* chapter filter pills, search, favorite bookmark, TTS read-aloud button (reusing `PlatformSpeaker` from Phase 31), and contemplative share preview.
- **Design Sign-Off Checklist:**
  - [x] Calm, spacious layout (`paper` + `gold` subtle ornament, zero flashy badges) honoring contemplative reading.

## Requirements
### Functional
1. **Content & Repo Slice:** Original `files/phap_cu_authored.json` + `PhapCuRepository` (deterministic daily verse by JDN, chapter filter, search, DataStore favorites).
2. **Screen 31 UI (`ui.phatday.LoiPhatDayScreen`):** `LoiPhatDayViewModel` + `LoiPhatDayScreen` wired to `LoiPhatDayDestination` and `ToolRegistry`.

### Non-Functional
- Cold JSON load `< 15ms`.

## Architecture & Data Flow
``mermaid
flowchart LR
    PC["files/phap_cu_authored.json"] --> PCR["PhapCuRepository"]
    PCR --> VM["LoiPhatDayViewModel"] --> UI["LoiPhatDayScreen (Daily Verse + Chapter Browser + Share)"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tools\ToolRegistry.kt (enable `loi-phat-day`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\31-loi-phat-day.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-31-loi-phat-day.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\composeResources\files\phap_cu_authored.json`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\data\culture\PhapCuRepository.kt`
- **Create (Screen 31 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\phatday\{LoiPhatDayUiState,LoiPhatDayViewModel,LoiPhatDayScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidUnitTest\kotlin\app\lichvannien\data\culture\PhapCuRepositoryTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\phatday\LoiPhatDayViewModelTest.kt`

## Implementation Steps
1. **Design & Content Authoring:** Author `pages/31-loi-phat-day.md`, `preview/screen-31-loi-phat-day.html`, and `files/phap_cu_authored.json`.
2. **Build `PhapCuRepository`, `LoiPhatDayViewModel` & `LoiPhatDayScreen`:** Wire into `LoiPhatDayDestination` and `ToolRegistry`.
3. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-31-loi-phat-day.html`); refine `pages/31-loi-phat-day.md` only if edge cases arise during coding
- [x] Author clean `files/phap_cu_authored.json` organized by Dhammapada chapters
- [x] Implement `PhapCuRepository`, `LoiPhatDayViewModel`, and `LoiPhatDayScreen`
- [x] Pass `PhapCuRepositoryTest`, `LoiPhatDayViewModelTest`, and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `PhapCuRepositoryTest` and `LoiPhatDayViewModelTest`.
- `:androidApp:assembleDebug` succeeds with live `LoiPhatDayScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Short 29-day lunar month shifting *Ngày Trai cuối tháng* from 30 -> 29 | Medium × Low | Check `LunarCalendar` month length so 29-day months treat `28, 29 Âm` as month-end observance days. |

## Security Considerations
- Static local content + DataStore integer favorites.

## Next Steps
- Proceed to **Phase 33** (`phase-33-screen-personal-profile.md`) for Screen 32 (`PersonalProfileScreen`).
