# Phase 27 — Screen 26: Seasonal Greetings Library (`LoiChucDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 26 Design Spec (created in this phase): `design-system/lich-van-nien/pages/26-greetings.md`
- [Cluster Technical Spec](../../openspec/specs/van-hoa-thiep/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-26-greetings.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P2
- **Status:** Completed
- **Complexity:** S
- **Blocked By:** Phase 11, Phase 14
- **Blocks:** Phase 59
- **Scope:** **1 Screen Only (`GreetingsScreen`)** providing an original authored library of Vietnamese seasonal & milestone greetings (`Tết Nguyên Đán`, `Mừng Thọ`, `Khai Trương`, `Tân Gia`, `Cưới Hỏi`, `Trung Thu`, `Vu Lan`, `Sinh Nhật`) filtered by occasion, recipient, and tone (**Decision D7**).

## Key Insights
- **Original Authored Content (`Decision D7`):** Since no clean `greetings.json` exists in `starter-kit/data/`, author `composeResources/files/greetings_authored.json` (90+ original culturally authentic Vietnamese greetings across 8 occasions × 3 tones: *Trang trọng*, *Thân tình*, *Thơ/Câu đối*).

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\26-greetings.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-26-greetings.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Occasion tabs (`Tết`, `Mừng thọ`, `Khai trương`, `Tân gia`, `Vu Lan`...), recipient/tone chips (`Ông bà · Cha mẹ`, `Đối tác`, `Bạn bè`), 1-tap `Sao chép` + `Chia sẻ` actions, and favorites filter.
- **Design Sign-Off Checklist:**
  - [ ] Couplet/poetry greetings (*câu đối Tết*) preserve centered line breaks and generous vertical rhythm.

## Requirements
### Functional
1. **Authored Content & Repo Slice:** Create original `files/greetings_authored.json` + `GreetingsRepository` (occasion/tone filter, search, DataStore favorites).
2. **Screen 26 UI (`ui.loichuc.GreetingsScreen`):** `GreetingsViewModel` + `GreetingsScreen` with clipboard copy (`ClipboardManager`) and `PlatformShareSheet`.

### Non-Functional
- Cold JSON load `< 15ms`; zero external network dependencies.

## Architecture & Data Flow
``mermaid
flowchart LR
    GJ["files/greetings_authored.json (90+ Original Greetings)"] --> GR["GreetingsRepository"]
    GR --> VM["GreetingsViewModel"] --> UI["GreetingsScreen -> Copy / ShareSheet"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tools\ToolRegistry.kt (enable `loi-chuc`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\26-greetings.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-26-greetings.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\composeResources\files\greetings_authored.json`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\data\culture\GreetingsRepository.kt`
- **Create (Screen 26 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\loichuc\{GreetingsUiState,GreetingsViewModel,GreetingsScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidUnitTest\kotlin\app\lichvannien\data\culture\GreetingsRepositoryTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\loichuc\GreetingsViewModelTest.kt`

## Implementation Steps
1. **Design & Content Authoring:** Author `pages/26-greetings.md`, `preview/screen-26-greetings.html`, and original `files/greetings_authored.json`.
2. **Implement `GreetingsRepository`, `GreetingsViewModel` & `GreetingsScreen`:** Wire into `LoiChucDestination` and `ToolRegistry`.
3. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-26-greetings.html`); refine `pages/26-greetings.md` only if edge cases arise during coding
- [x] Author original `files/greetings_authored.json` (8 occasions × 3 tones, 100% original Vietnamese copy)
- [x] Implement `GreetingsRepository`, `GreetingsViewModel`, and `GreetingsScreen`
- [x] Pass `GreetingsRepositoryTest`, `GreetingsViewModelTest`, and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `GreetingsRepositoryTest` (schema & non-empty categories) and `GreetingsViewModelTest`.
- `:androidApp:assembleDebug` succeeds with working `GreetingsScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Repetitive or generic greeting copy | Low × Medium | Include authentic traditional Sino-Vietnamese four-word blessings (*An Khang Thịnh Vượng*, *Phúc Lộc Thọ Toàn*) with clear modern notes. |

## Security Considerations
- 100% static local JSON; zero network/PII.

## Next Steps
- Proceed to **Phase 28** (`phase-28-screen-knowledge.md`) for Screen 27 (`KnowledgeScreen`).
