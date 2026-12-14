# Phase 47 — Screen 46: Tarot Card Meaning Detail (`TarotCardDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 46 Design Spec (created in this phase): `design-system/lich-van-nien/pages/46-tarot-card.md`
- [Cluster Technical Spec](../../openspec/specs/tu-vi-huyen-hoc/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-46-tarot-card.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P2
- **Status:** Pending
- **Complexity:** S
- **Blocked By:** Phase 46
- **Blocks:** Phase 48
- **Scope:** **1 Screen Only (`TarotCardScreen`)** displaying full Upright (*Xuôi*) and Reversed (*Ngược*) interpretations, keywords, career/love/mindfulness guidance, and 78-card deck browser backed by **100% original authored Vietnamese copy** (**Decision D7**).

## Key Insights
- **Mandatory Content Rewrite (`Decision D7`):** Per `starter-kit/README.md` §2.3, prose inside `tarot_meanings.json` is reference editorial copy and MUST NOT be shipped verbatim. Author `files/tarot_meanings_authored.json` (all 78 cards matching canonical Waite-Smith public-domain symbolism written in clean original Vietnamese) and read exclusively from `tarot_meanings_authored.json`.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\46-tarot-card.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-46-tarot-card.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Hero `TarotVectorCard` with `Xuôi / Ngược` interactive rotation toggle, 3 keyword pills, tabbed sections (`Tổng quan`, `Công việc`, `Tình cảm`, `Lời khuyên`), and `‹ Lá trước / Lá sau ›` 78-card encyclopedia stepper.
- **Design Sign-Off Checklist:**
  - [ ] Body copy uses `15.sp` `Inter` with `1.6x` line-height and clear Upright (`jade`) vs Reversed (`seal`) indicator pill.

## Requirements
### Functional
1. **Authored Content & Repo Slice:** Author `files/tarot_meanings_authored.json` (78 cards: `slug`, `nameVi`, `nameEn`, `keywordsUpright`, `keywordsReversed`, `overview`, `work`, `love`, `advice`) + `TarotMeaningsRepository`.
2. **Screen 46 UI (`ui.tarot.TarotCardScreen`):** `TarotCardViewModel(slug, initialReversed)` + `TarotCardScreen` wired from `TarotScreen`.

### Non-Functional
- 78-card authored JSON parses and caches in `< 20ms`.

## Architecture & Data Flow
``mermaid
flowchart LR
    TM["files/tarot_meanings_authored.json (78 Rewritten Cards)"] --> TMR["TarotMeaningsRepository"]
    TMR --> VM["TarotCardViewModel(slug, reversed)"] --> UI["TarotCardScreen"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\46-tarot-card.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-46-tarot-card.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\composeResources\files\tarot_meanings_authored.json`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\data\divination\TarotMeaningsRepository.kt`
- **Create (Screen 46 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tarot\{TarotCardUiState,TarotCardViewModel,TarotCardScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidUnitTest\kotlin\app\lichvannien\data\divination\TarotMeaningsIpAndCoverageTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\tarot\TarotCardViewModelTest.kt`

## Implementation Steps
1. **Design & Content Authoring:** Author `pages/46-tarot-card.md`, `preview/screen-46-tarot-card.html`, and 100% original `files/tarot_meanings_authored.json`.
2. **Implement `TarotMeaningsRepository`, `TarotCardViewModel` & `TarotCardScreen`:** Wire from `TarotScreen` tapped cards.
3. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-46-tarot-card.html`); refine `pages/46-tarot-card.md` only if edge cases arise during coding
- [ ] Author original 78-card `files/tarot_meanings_authored.json` (Decision D7)
- [ ] Pass `TarotMeaningsIpAndCoverageTest` (all 78 slugs covered + zero verbatim string overlap with reference `tarot_meanings.json`)
- [ ] Implement `TarotCardViewModel` and `TarotCardScreen` and pass `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `TarotMeaningsIpAndCoverageTest` (78/78 slugs + IP cleanliness check) and `TarotCardViewModelTest`.
- `:androidApp:assembleDebug` succeeds; tapping any drawn Tarot card opens `TarotCardScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Slug mismatch between `TarotDeckCatalog` and `tarot_meanings_authored.json` | Medium × High | Assert 1-to-1 set equality of all 78 slugs in `TarotMeaningsIpAndCoverageTest`. |

## Security Considerations
- Fallback gracefully to card title if an unknown slug is passed via deep link.

## Next Steps
- Proceed to **Phase 48** (`phase-48-screen-tarot-history.md`) for Screen 47 (`TarotHistoryScreen`).
