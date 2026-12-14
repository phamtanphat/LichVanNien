# Phase 61 — Screen 60: Shareable Event Countdown Card (`CountdownCardDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 60 Design Spec (created in this phase): `design-system/lich-van-nien/pages/60-countdown-card.md`
- [Cluster Technical Spec](../../openspec/specs/van-hoa-thiep/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-60-countdown-card.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P3
- **Status:** Pending
- **Complexity:** M
- **Blocked By:** Phase 60
- **Blocks:** None
- **Scope:** **1 Screen Only (`CountdownCardScreen`)** creating & sharing visual Dual-Calendar Countdown Cards (`Còn 48 Ngày đến Tết Bính Ngọ`, wedding/anniversary/exam countdowns) for any of the 74 Holidays or personal Events (`EventRepository`), reusing Phase 60's `GraphicsLayer` + `PlatformImageSharer`.

## Key Insights
- **Dual Aspect Ratios (`1:1` Post & `9:16` Story):** Users share countdown cards to chat apps and vertical stories; toggling `Vuông 1:1` vs `Dọc 4:5 / 9:16` reflows the hero `tabular-nums` day-count badge cleanly.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\60-countdown-card.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-60-countdown-card.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Target picker (`Chọn từ 74 Ngày Lễ` / `Sự kiện của tôi` / `Nhập ngày bất kỳ`), aspect-ratio toggle (`1:1`, `4:5`, `9:16`), 8 heritage art frames, custom subtitle editor, and `Chia sẻ ảnh đếm ngược` button.
- **Design Sign-Off Checklist:**
  - [ ] Hero countdown digits (`48`) use `Inter` Bold (or active theme display font) `72..88.sp` (`tabular-nums`) with both Solar and Lunar target date lines.

## Requirements
### Functional
1. **Screen 60 UI (`ui.card.CountdownCardScreen`):** `CountdownCardViewModel(initialEventId?, initialHolidayId?)` + `CountdownCardStage` + `CountdownCardScreen` wired from `CardHubScreen`, `EventViewScreen`, and `HolidaysScreen`.

### Non-Functional
- Instant live reflow across aspect ratios; `< 300ms` PNG export.

## Architecture & Data Flow
``mermaid
flowchart LR
    SRC["Holiday (74) / EventRepository / Custom IsoDate"] --> VM["CountdownCardViewModel"]
    VM --> STG["CountdownCardStage (1:1 / 4:5 / 9:16) -> PlatformImageSharer"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\60-countdown-card.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-60-countdown-card.html`
- **Create (Screen 60 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\card\{CountdownCardStage,CountdownCardUiState,CountdownCardViewModel,CountdownCardScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\card\CountdownCardViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/60-countdown-card.md` and `preview/screen-60-countdown-card.html`.
2. **Build `CountdownCardStage`, `CountdownCardViewModel` & `CountdownCardScreen`:** Wire from `CardHubScreen`, `HolidaysScreen`, and `EventViewScreen`.
3. **Verify & Run Review Gate #12:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`, audit Phases 57–61 against `docs/roadmap-all-screens.md`, and lock **Decision D1** (`dayNotes` AAD collection name) before Phase 63.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-60-countdown-card.html`); refine `pages/60-countdown-card.md` only if edge cases arise during coding
- [ ] Implement `CountdownCardStage`, `CountdownCardViewModel`, and `CountdownCardScreen`
- [ ] Wire `CountdownCardDestination` from `CardHubScreen`, `HolidaysScreen`, and `EventViewScreen`
- [ ] Pass `CountdownCardViewModelTest`, `:androidApp:assembleDebug`, and Review Gate #12 (locking Decision D1)

## Success Criteria
- `:shared:testDebugUnitTest` passes `CountdownCardViewModelTest`.
- `:androidApp:assembleDebug` succeeds with working `CountdownCardScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Past date showing negative `-5 ngày` without phrasing change | Low × Low | Format `0 -> Hôm nay`, `> 0 -> Còn N ngày`, `< 0 -> Đã qua N ngày`. |

## Security Considerations
- Reuses sandboxed `shared_cards/` `FileProvider` path.

## Next Steps
- After Review Gate #12 sign-off, proceed to **Phase 62** (`phase-62-screen-onboarding.md`) for Screen 61 (`OnboardingScreen`).
