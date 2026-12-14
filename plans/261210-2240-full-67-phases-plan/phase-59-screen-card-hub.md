# Phase 59 — Screen 58: Greeting & Postcard Studio Hub (`CardHubDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 58 Design Spec (created in this phase): `design-system/lich-van-nien/pages/58-card-hub.md`
- [Cluster Technical Spec](../../openspec/specs/van-hoa-thiep/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-58-card-hub.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P2
- **Status:** Pending
- **Complexity:** S
- **Blocked By:** Phase 26, Phase 27
- **Blocks:** Phase 60
- **Scope:** **1 Screen Only (`CardHubScreen`)** acting as the entry showcase for Greeting Cards & Postcards across **8 Vietnamese & Heritage Art Styles** (*Đông Hồ, Sơn mài, Art Deco, Cắt giấy, Kính màu, Thêu, Mosaic, Hiện đại*), seasonal occasion collections, recent user drafts, and entry to `CardMakerDestination` / `CountdownCardDestination`.

## Key Insights
- **8 Procedural Vector Art Styles (`CardArtStyleRenderer`):** Use `files/card_art_catalog.json` style metadata while rendering clean original procedural vector borders, motifs, and color palettes for all 8 styles — zero proprietary raster thumbnails from `references/`.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\58-card-hub.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-58-card-hub.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Featured seasonal banner (*Thiệp Tết Bính Ngọ / Trung Thu*), quick launcher cards (`Tạo thiệp chúc mừng` & `Tạo thẻ đếm ngược sự kiện`), 8 art-style showcase carousel, occasion template grid, and saved local card drafts.
- **Design Sign-Off Checklist:**
  - [ ] Template preview cards maintain `4:5` postcard proportions with crisp vector motifs.

## Requirements
### Functional
1. **Domain Slice (`CardTemplateCatalog` & `CardArtStyleRenderer`):** 8 procedural vector art frame styles + 24 starter card templates linked to `GreetingsRepository` & `QuotesScreen`.
2. **Screen 58 UI (`ui.card.CardHubScreen`):** `CardHubViewModel` + `CardHubScreen` wired into `CardHubDestination` and `ToolRegistry`.

### Non-Functional
- Instant offline loading; 60fps carousel scrolling.

## Architecture & Data Flow
``mermaid
flowchart LR
    CAT["CardTemplateCatalog (8 Procedural Art Styles x Occasions)"] --> VM["CardHubViewModel"]
    VM --> UI["CardHubScreen -> CardMakerDestination / CountdownCardDestination"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tools\ToolRegistry.kt (enable `card-studio`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\58-card-hub.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-58-card-hub.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\domain\card\{CardTemplateCatalog,CardArtStyleRenderer}.kt`
- **Create (Screen 58 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\card\{CardHubUiState,CardHubViewModel,CardHubScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\card\CardHubViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/58-card-hub.md` and `preview/screen-58-card-hub.html`.
2. **Implement `CardTemplateCatalog` & `CardArtStyleRenderer`:** 8 procedural heritage frame styles.
3. **Build `CardHubViewModel` & `CardHubScreen`:** Wire into `CardHubDestination` and `ToolRegistry`.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-58-card-hub.html`); refine `pages/58-card-hub.md` only if edge cases arise during coding
- [ ] Implement `CardTemplateCatalog` and `CardArtStyleRenderer` (8 styles)
- [ ] Implement `CardHubViewModel` and `CardHubScreen`
- [ ] Pass `CardHubViewModelTest` and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `CardHubViewModelTest`.
- `:androidApp:assembleDebug` succeeds with working `CardHubScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Heavy vector shaders slowing list scroll | Low × Medium | Cache static ornament `Path` objects per card size using `remember` / `drawWithCache`. |

## Security Considerations
- Offline vector templates only.

## Next Steps
- Proceed to **Phase 60** (`phase-60-screen-card-maker.md`) for Screen 59 (`CardMakerScreen`).
