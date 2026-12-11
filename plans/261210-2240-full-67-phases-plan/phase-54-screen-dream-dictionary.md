# Phase 54 — Screen 53: Dream Dictionary & Symbol Lookup (`GiaiMongDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 53 Design Spec (created in this phase): `design-system/lich-van-nien/pages/53-dream-dictionary.md`
- [Cluster Technical Spec](../../openspec/specs/tu-vi-huyen-hoc/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-53-dream-dictionary.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P3
- **Status:** Pending
- **Complexity:** M
- **Blocked By:** Phase 21, Phase 22
- **Blocks:** None
- **Scope:** **1 Screen Only (`DreamDictionaryScreen`)** providing an original authored Vietnamese dream symbol encyclopedia (`files/giai_mong_authored.json` — 180+ cultural & psychological dream symbols per **Decision D7**), instant diacritic-insensitive search, category chips, and 1-tap `Lưu vào Sổ Ký Ức / Giấc mơ` (`MemoryEditDestination`).

## Key Insights
- **Wholesome Cultural & Reflective Tone (`Decision D7`):** Author `files/giai_mong_authored.json` focusing strictly on folk symbolism and mindful psychological reflection (*Ý nghĩa biểu tượng & Tâm lý*), intentionally omitting gambling/lottery superstition numbers (*số đề*) so the app meets Google Play & App Store content policies.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\53-dream-dictionary.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-53-dream-dictionary.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Search bar (`Mơ thấy nước, bay, người thân, rắn...`), 8 symbol category chips (`Thiên nhiên`, `Động vật`, `Con người`, `Hành trình`, `Nhà cửa`, `Lễ hội`...), symbol detail sheet with folk meaning + psychological reflection, bookmark, and `Ghi chép giấc mơ sáng nay →` CTA.
- **Design Sign-Off Checklist:**
  - [ ] Zero gambling/lottery references anywhere in `giai_mong_authored.json` or UI.

## Requirements
### Functional
1. **Authored Content & Repo Slice:** Original `files/giai_mong_authored.json` (180+ entries) + `DreamDictionaryRepository` (reusing `VietnameseTextNormalizer` for fast accent-insensitive search).
2. **Screen 53 UI (`ui.giaimong.DreamDictionaryScreen`):** `DreamDictionaryViewModel` + `DreamDictionaryScreen` wired into `GiaiMongDestination` and `ToolRegistry`.

### Non-Functional
- Search over 180+ entries `< 2ms`.

## Architecture & Data Flow
``mermaid
flowchart LR
    GM["files/giai_mong_authored.json (180+ Clean Symbols)"] --> DDR["DreamDictionaryRepository"]
    DDR --> VM["DreamDictionaryViewModel"] --> UI["DreamDictionaryScreen -> MemoryEditDestination"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tools\ToolRegistry.kt (enable `giai-mong`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\53-dream-dictionary.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-53-dream-dictionary.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\composeResources\files\giai_mong_authored.json`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\data\divination\DreamDictionaryRepository.kt`
- **Create (Screen 53 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\giaimong\{DreamDictionaryUiState,DreamDictionaryViewModel,DreamDictionaryScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidUnitTest\kotlin\app\lichvannien\data\divination\DreamDictionaryRepositoryTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\giaimong\DreamDictionaryViewModelTest.kt`

## Implementation Steps
1. **Design & Content Authoring:** Author `pages/53-dream-dictionary.md`, `preview/screen-53-dream-dictionary.html`, and `files/giai_mong_authored.json`.
2. **Build `DreamDictionaryRepository`, `DreamDictionaryViewModel` & `DreamDictionaryScreen`:** Wire into `GiaiMongDestination` and `ToolRegistry`.
3. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-53-dream-dictionary.html`); refine `pages/53-dream-dictionary.md` only if edge cases arise during coding
- [ ] Author original policy-clean `files/giai_mong_authored.json` (180+ entries, zero lottery content)
- [ ] Implement `DreamDictionaryRepository`, `DreamDictionaryViewModel`, and `DreamDictionaryScreen`
- [ ] Pass `DreamDictionaryRepositoryTest`, `DreamDictionaryViewModelTest`, and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `DreamDictionaryRepositoryTest` and `DreamDictionaryViewModelTest`.
- `:androidApp:assembleDebug` succeeds with working `DreamDictionaryScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| App store rejection if dream entries mention lottery/gambling numbers | Low × High | Assert zero lottery/gambling terms in `DreamDictionaryRepositoryTest`. |

## Security Considerations
- Static local content only.

## Next Steps
- Proceed to **Phase 55** (`phase-55-screen-theme-gallery.md`) for Screen 54 (`ThemeGalleryScreen`).
