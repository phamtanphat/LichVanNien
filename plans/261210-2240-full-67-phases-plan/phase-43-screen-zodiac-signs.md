# Phase 43 — Screen 42: 12 Western Zodiac Signs (`ZodiacDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 42 Design Spec (created in this phase): `design-system/lich-van-nien/pages/42-zodiac-signs.md`
- [Cluster Technical Spec](../../openspec/specs/tu-vi-huyen-hoc/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-42-zodiac-signs.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P3
- **Status:** Pending
- **Complexity:** M
- **Blocked By:** Phase 11, Phase 33
- **Blocks:** None
- **Scope:** **1 Screen Only (`ZodiacScreen`)** exploring the 12 Western Zodiac constellations (*Bạch Dương..Song Ngư*), solar date lookup (autofilled from `ProfileRepository`), classical element (*Lửa, Đất, Khí, Nước*) & modality (*Thống lĩnh, Kiên định, Linh hoạt*), original authored Vietnamese personality/career/harmony profiles (**Decision D7**), and pairwise sign compatibility.

## Key Insights
- **Clean Original Copy + Vector Constellation Glyphs (`Decision D7`):** Use `files/zodiac_catalog.json` structural slugs while authoring 100% original Vietnamese text in `files/zodiac_profiles_authored.json` and crisp geometric `ImageVector` constellation icons (`ZodiacVectors.kt`) — zero proprietary illustrations from `references/`.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\42-zodiac-signs.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-42-zodiac-signs.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: 12-constellation grid (`3×4` with user's birth sign highlighted), quick birth-date finder, detailed profile tabs (`Tính cách`, `Sự nghiệp`, `Tình cảm`, `Độ hợp 12 cung`), and vector constellation star-map header.
- **Design Sign-Off Checklist:**
  - [ ] Zero Unicode zodiac emojis (`♈..♓`); custom `1.75dp` stroke vector constellation icons only.

## Requirements
### Functional
1. **Authored Content & Domain Slice:** `CungHoangDao` solar date resolver + original `files/zodiac_profiles_authored.json` + `ZodiacVectors.kt`.
2. **Screen 42 UI (`ui.horoscope.ZodiacScreen`):** `ZodiacViewModel` + `ZodiacScreen` wired into `ZodiacDestination` and `ToolRegistry`.

### Non-Functional
- Cold JSON load `< 15ms`.

## Architecture & Data Flow
``mermaid
flowchart LR
    PROF["ProfileRepository (Solar Birth Month/Day)"] --> CHD["CungHoangDao + zodiac_profiles_authored.json"]
    CHD --> VM["ZodiacViewModel"] --> UI["ZodiacScreen (12 Vector Signs + Pair Harmony)"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tools\ToolRegistry.kt (enable `zodiac`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\42-zodiac-signs.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-42-zodiac-signs.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\composeResources\files\zodiac_profiles_authored.json`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\core\astrology\CungHoangDao.kt`
- **Create (Screen 42 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\horoscope\{ZodiacVectors,ZodiacUiState,ZodiacViewModel,ZodiacScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\core\astrology\CungHoangDaoTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\horoscope\ZodiacViewModelTest.kt`

## Implementation Steps
1. **Design & Content Authoring:** Author `pages/42-zodiac-signs.md`, `preview/screen-42-zodiac-signs.html`, and `files/zodiac_profiles_authored.json`.
2. **Implement `CungHoangDao` & `ZodiacVectors`:** 12 sign cusp boundary dates + vector icons.
3. **Build `ZodiacViewModel` & `ZodiacScreen`:** Wire into `ZodiacDestination` and `ToolRegistry`.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-42-zodiac-signs.html`); refine `pages/42-zodiac-signs.md` only if edge cases arise during coding
- [ ] Author original `files/zodiac_profiles_authored.json`
- [ ] Implement `CungHoangDao` and `ZodiacVectors` (12 vector glyphs)
- [ ] Implement `ZodiacViewModel` and `ZodiacScreen`
- [ ] Pass `CungHoangDaoTest`, `ZodiacViewModelTest`, and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `CungHoangDaoTest` (cusp dates across all 12 signs including leap day `29/02`) and `ZodiacViewModelTest`.
- `:androidApp:assembleDebug` succeeds with working `ZodiacScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Capricorn (`Ma Kết`) crossing Dec 22 -> Jan 19 year boundary | Low × Medium | Test `Dec 22`, `Dec 31`, `Jan 01`, and `Jan 19 -> Jan 20` explicitly in `CungHoangDaoTest`. |

## Security Considerations
- Static bundled read-only content.

## Next Steps
- Proceed to **Phase 44** (`phase-44-screen-horoscope-cuu-dieu.md`) for Screen 43 (`HoroscopeScreen`).
