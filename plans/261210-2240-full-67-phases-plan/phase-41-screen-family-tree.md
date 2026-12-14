# Phase 41 — Screen 40: Visual Family Tree & Kinship Graph (`FamilyDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 40 Design Spec (created in this phase): `design-system/lich-van-nien/pages/40-family-tree.md`
- [Cluster Technical Spec](../../openspec/specs/gia-pha/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-40-family-tree.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P1
- **Status:** Pending
- **Complexity:** L
- **Blocked By:** Phase 11, Phase 13, Phase 33
- **Blocks:** Phase 42, Phase 66
- **Scope:** **1 Screen Only (`FamilyScreen`)** managing multi-tree genealogy (`family_tree`, `family_member`, `family_member_field`, `family_relation`, `family_self`), 2D pan/zoom DAG canvas (`LayoutFamilyGraph`), strict ancestor cycle prevention, 3-region kinship labels (*Bắc / Trung / Nam*), bulk Lunar *Giỗ* & Solar birthday event sync (`BulkReminders`), and JSON/PNG tree export.

## Key Insights
- **Cycle Prevention Invariant (`openspec/specs/gia-pha/spec.md`):** Before inserting any `PARENT_CHILD` relation `(parentId -> childId)`, run BFS reachability check ensuring `parentId` is not already a descendant of `childId` (and `parentId != childId`).
- **3-Region Vietnamese Kinship (`FamilyKinshipResolver`):** Resolves address terms relative to `family_self` across `MIEN_BAC`, `MIEN_TRUNG`, and `MIEN_NAM` (*Bác / Chú / Cậu / Cô / Dì / O / Mệ / Thím / Mợ* distinguishing paternal vs maternal & elder vs younger sibling order `sort_order`).
- **1-Tap Bulk *Giỗ* & Birthday Reminders (`BulkReminders`):** Syncs deceased members' Lunar `death_date` and living members' `birth_date` into `event` (`member_id` foreign link) idempotently without creating duplicates.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\40-family-tree.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-40-family-tree.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Tree switcher + Region pill (`Miền Bắc / Trung / Nam`), 2D pan/zoom generation graph cards (coupled spouses side-by-side, deceased grayscale/lotus border + *Ngày Giỗ Âm*, `Tôi` badge), member add/edit modal sheet, `Đồng bộ ngày Giỗ & Sinh nhật` bulk action, and `Xem bảng xưng hô →` button (Phase 42).
- **Design Sign-Off Checklist:**
  - [ ] Member node cards on canvas maintain `>= 120×64dp` tap area with `>= 4.5:1` contrast and clear generation connectors.
  - [ ] List-view toggle (`Sơ đồ cây` vs `Danh sách đời`) guarantees full accessibility for TalkBack / screen-reader users.

## Requirements
### Functional
1. **Persistence & Graph Domain Slice:** `FamilyRepository` (5 SQLDelight tables in `FamilyAndPeople.sq`), `FamilyCycleChecker`, `LayoutFamilyGraph` (generation layering + spouse pairing + subtree centering), `FamilyKinshipResolver` (3 regions), `BulkReminders` (idempotent `event.member_id` upsert), and `FamilyJsonCodec` (import/export).
2. **Screen 40 UI (`ui.family.FamilyScreen`):** `FamilyViewModel` + 2D pan/zoom `FamilyGraphCanvas` + accessible `FamilyGenerationList` + `FamilyMemberEditorSheet`.

### Non-Functional
- `LayoutFamilyGraph` positions a 300-member tree in `< 20ms`.

## Architecture & Data Flow
``mermaid
flowchart TD
    DB["SQLDelight (family_tree, family_member, family_relation, family_member_field, family_self)"] --> FR["FamilyRepository + FamilyCycleChecker"]
    FR --> LFG["LayoutFamilyGraph + FamilyKinshipResolver (Bắc/Trung/Nam)"]
    FR --> BR["BulkReminders -> EventRepository (member_id)"]
    LFG --> VM["FamilyViewModel"] --> UI["FamilyScreen (2D Tree Canvas + Member Sheet)"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\sqldelight\app\lichvannien\db\FamilyAndPeople.sq (full 5-table family queries)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tools\ToolRegistry.kt (enable `family`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\40-family-tree.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-40-family-tree.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\data\family\FamilyRepository.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\domain\family\{FamilyCycleChecker,LayoutFamilyGraph,FamilyKinshipResolver,BulkReminders,FamilyJsonCodec}.kt`
- **Create (Screen 40 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\family\{FamilyUiState,FamilyViewModel,FamilyGraphCanvas,FamilyMemberEditorSheet,FamilyScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\domain\family\{FamilyCycleAndLayoutTest,FamilyKinshipResolverTest}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidUnitTest\kotlin\app\lichvannien\data\family\FamilyBulkRemindersTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\family\FamilyViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/40-family-tree.md` and `preview/screen-40-family-tree.html`.
2. **Implement Family Engine (`Checkpoints 41.1 & 41.2`):** Build `FamilyRepository`, `FamilyCycleChecker`, `LayoutFamilyGraph`, `FamilyKinshipResolver` (3 regions), and `BulkReminders`.
3. **Build `FamilyScreen` (`Checkpoint 41.3`):** Wire 2D pan/zoom tree canvas, accessible list toggle, member editor sheet, and JSON export.
4. **Verify & Run Review Gate #8:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug` and audit Phases 37–41 against `docs/roadmap-all-screens.md`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-40-family-tree.html`); refine `pages/40-family-tree.md` only if edge cases arise during coding
- [ ] Implement `FamilyRepository` (5 tables) and `FamilyCycleChecker`
- [ ] Implement `LayoutFamilyGraph` and `FamilyKinshipResolver` (Bắc/Trung/Nam)
- [ ] Implement idempotent `BulkReminders` syncing *Giỗ* & birthdays to `EventRepository`
- [ ] Implement `FamilyGraphCanvas`, `FamilyMemberEditorSheet`, `FamilyViewModel`, and `FamilyScreen`
- [ ] Pass `FamilyCycleAndLayoutTest`, `FamilyKinshipResolverTest`, `FamilyBulkRemindersTest`, `:androidApp:assembleDebug`, and Review Gate #8

## Success Criteria
- `:shared:testDebugUnitTest` passes cycle rejection, 3-region kinship cases, bulk reminder idempotency, and `FamilyViewModelTest`.
- `:androidApp:assembleDebug` succeeds with live interactive `FamilyScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Cyclic parent relation causing infinite recursion in graph layout | Medium × Critical | Enforce `FamilyCycleChecker` on write AND visited-set guard inside `LayoutFamilyGraph` on read (corrupted import defense). |

## Security Considerations
- Cap imported family JSON file size to `5 MiB` and soft-delete member/relation rows (`deleted = 1`).

## Next Steps
- After Review Gate #8 sign-off, proceed to **Phase 42** (`phase-42-screen-family-relations.md`) for Screen 41 (`FamilyRelationsScreen`).
