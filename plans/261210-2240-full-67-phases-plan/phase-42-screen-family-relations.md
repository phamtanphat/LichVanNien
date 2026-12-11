# Phase 42 — Screen 41: Family Relations Matrix & Inspector (`FamilyRelationsDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 41 Design Spec (created in this phase): `design-system/lich-van-nien/pages/41-family-relations.md`
- [Cluster Technical Spec](../../openspec/specs/gia-pha/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-41-family-relations.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P2
- **Status:** Pending
- **Complexity:** M
- **Blocked By:** Phase 41
- **Blocks:** None
- **Scope:** **1 Screen Only (`FamilyRelationsScreen`)** tracing the exact blood/marriage kinship chain between any two family tree members (`Person A <-> Person B`) and displaying bidirectional Vietnamese address terms (`A gọi B là gì / B gọi A là gì`) across Northern, Central, and Southern regional dialects.

## Key Insights
- **Practical Holiday Reunion Helper:** During Tết or *Giỗ họ*, younger relatives frequently ask how to address a distant cousin/uncle; picking `Người A (Tôi)` and `Người B` draws the step-by-step path (`Tôi → Cha → Ông nội → Bác hai → Anh họ`) and all 3 regional terms side-by-side.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\41-family-relations.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-41-family-relations.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Dual member picker (`Người A` `⇅` `Người B`, quick `Đặt A = Tôi`), step-by-step visual lineage chain breadcrumb, bidirectional address card (`A gọi B: Chú · B gọi A: Cháu`), 3-region comparison table (`Bắc: Cô · Trung: O · Nam: Cô`), and full kinship directory list relative to `Người A`.
- **Design Sign-Off Checklist:**
  - [ ] Bidirectional callout cards use `Inter` (or active theme display font) `22.sp` for the primary kinship title with unmistakable arrow direction (`A → B` vs `B → A`).

## Requirements
### Functional
1. **Domain Slice (`KinshipPathFinder`):** Shortest undirected BFS path across `PARENT_CHILD` & `SPOUSE` edges annotated with step semantics (`Lên 1 đời nội`, `Ngang hàng anh/em`, `Xuống 1 đời`), feeding `FamilyKinshipResolver.resolvePair(path, region)`.
2. **Screen 41 UI (`ui.family.FamilyRelationsScreen`):** `FamilyRelationsViewModel(treeId, initialMemberA?, initialMemberB?)` + `FamilyRelationsScreen` wired from `FamilyScreen`.

### Non-Functional
- Shortest kinship path in a 500-node tree resolves in `< 2ms`.

## Architecture & Data Flow
``mermaid
flowchart LR
    AB["Person A + Person B (in treeId)"] --> KPF["KinshipPathFinder (BFS Step Chain)"]
    KPF --> FKR["FamilyKinshipResolver (Bắc / Trung / Nam)"]
    FKR --> VM["FamilyRelationsViewModel"] --> UI["FamilyRelationsScreen (Chain + Bidirectional Terms)"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt (add `FamilyRelationsDestination`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\41-family-relations.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-41-family-relations.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\domain\family\KinshipPathFinder.kt`
- **Create (Screen 41 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\family\{FamilyRelationsUiState,FamilyRelationsViewModel,FamilyRelationsScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\domain\family\KinshipPathFinderTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\family\FamilyRelationsViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/41-family-relations.md` and `preview/screen-41-family-relations.html`.
2. **Implement `KinshipPathFinder`:** Bidirectional BFS path + 3-region comparative output.
3. **Build `FamilyRelationsViewModel` & `FamilyRelationsScreen`:** Wire from `FamilyScreen` header & member detail sheet.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-41-family-relations.html`); refine `pages/41-family-relations.md` only if edge cases arise during coding
- [ ] Implement `KinshipPathFinder` and pass `KinshipPathFinderTest` (paternal, maternal, in-laws, disconnected nodes)
- [ ] Implement `FamilyRelationsViewModel` and `FamilyRelationsScreen`
- [ ] Pass `FamilyRelationsViewModelTest` and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `KinshipPathFinderTest` and `FamilyRelationsViewModelTest`.
- `:androidApp:assembleDebug` succeeds with live `FamilyRelationsScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Two members in disconnected subgraphs returning crash/empty | Low × Low | Return `KinshipPathResult.Unconnected` and render a clear `Chưa có liên kết huyết thống/hôn nhân trong cây này` card. |

## Security Considerations
- Filter out soft-deleted `family_member` and `family_relation` edges.

## Next Steps
- Proceed to **Phase 43** (`phase-43-screen-zodiac-signs.md`) for Screen 42 (`ZodiacScreen`).
