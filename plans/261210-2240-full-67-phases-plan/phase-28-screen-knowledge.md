# Phase 28 — Screen 27: Calendar & Cultural Knowledge (`KienThucDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 27 Design Spec (created in this phase): `design-system/lich-van-nien/pages/27-knowledge.md`
- [Cluster Technical Spec](../../openspec/specs/van-hoa-thiep/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-27-knowledge.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P3
- **Status:** Completed
- **Complexity:** S
- **Blocked By:** Phase 11
- **Blocks:** None
- **Scope:** **1 Screen Only (`KnowledgeScreen`)** serving as a calm book-like Vietnamese reader of original authored articles explaining Lunar-Solar astronomy (*Sóc, Trung khí, Tháng nhuận*), 24 *Tiết Khí*, *Can Chi Ngũ Hành*, and traditional Vietnamese customs (**Decision D7**).

## Key Insights
- **Educational Companion to the Almanac:** Demystifies why `2025` has Leap Month 6 or why *Tết Mậu Thân 1968* differed by timezone, turning raw almanac terms on `DayDetailScreen` into approachable cultural knowledge.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\27-knowledge.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-27-knowledge.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Topic filter (`Lịch pháp & Thiên văn`, `24 Tiết khí`, `Can Chi & Ngũ hành`, `Phong tục Việt`), article cards with reading-time badge (`3 phút đọc`), book-like article reader sheet/pane with `A- / A+` font-size control, and bookmark toggle.
- **Design Sign-Off Checklist:**
  - [x] Long-form prose uses `16..20.sp` `Inter` with `1.65x` line-height and `<= 68ch` max column width on tablets.

## Requirements
### Functional
1. **Authored Content & Repo Slice:** Create original `files/knowledge_articles_authored.json` (20+ structured articles) + `KnowledgeRepository`.
2. **Screen 27 UI (`ui.kienthuc.KnowledgeScreen`):** `KnowledgeViewModel` + `KnowledgeScreen` (list + inline/detail reader state within the single destination, font scale control, search, bookmarks).

### Non-Functional
- Instant offline loading (`< 20ms` JSON parse).

## Architecture & Data Flow
``mermaid
flowchart LR
    KJ["files/knowledge_articles_authored.json"] --> KR["KnowledgeRepository"]
    KR --> VM["KnowledgeViewModel"] --> UI["KnowledgeScreen (Catalog + Book Reader)"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tools\ToolRegistry.kt (enable `kien-thuc`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\27-knowledge.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-27-knowledge.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\composeResources\files\knowledge_articles_authored.json`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\data\culture\KnowledgeRepository.kt`
- **Create (Screen 27 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\kienthuc\{KnowledgeUiState,KnowledgeViewModel,KnowledgeScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidUnitTest\kotlin\app\lichvannien\data\culture\KnowledgeRepositoryTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\kienthuc\KnowledgeViewModelTest.kt`

## Implementation Steps
1. **Design & Content Authoring:** Author `pages/27-knowledge.md`, `preview/screen-27-knowledge.html`, and `files/knowledge_articles_authored.json`.
2. **Build `KnowledgeRepository`, `KnowledgeViewModel` & `KnowledgeScreen`:** Wire into `KienThucDestination` and `ToolRegistry`.
3. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-27-knowledge.html`); refine `pages/27-knowledge.md` only if edge cases arise during coding
- [x] Author original `files/knowledge_articles_authored.json` (20+ Vietnamese astronomy & culture articles)
- [x] Implement `KnowledgeRepository`, `KnowledgeViewModel`, and `KnowledgeScreen`
- [x] Pass `KnowledgeRepositoryTest`, `KnowledgeViewModelTest`, and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `KnowledgeRepositoryTest` and `KnowledgeViewModelTest`.
- `:androidApp:assembleDebug` succeeds with working `KnowledgeScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Back gesture exiting `KnowledgeScreen` instead of closing open article view | Medium × Low | Intercept `BackHandler` when an article is open so Back returns to the article catalog first. |

## Security Considerations
- Static bundled read-only content.

## Next Steps
- Proceed to **Phase 29** (`phase-29-screen-van-khan.md`) for Screen 28 (`VanKhanScreen`).
