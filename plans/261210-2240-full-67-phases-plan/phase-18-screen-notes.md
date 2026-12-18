# Phase 18 — Screen 17: Daily Notes Notebook (`NotesDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 17 Design Spec (created in this phase): `design-system/lich-van-nien/pages/17-notes.md`
- [Cluster Technical Spec](../../openspec/specs/ghi-chu-memory-ai/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-17-notes.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P1
- **Status:** Completed
- **Complexity:** S
- **Blocked By:** Phase 11
- **Blocks:** Phase 19, Phase 20
- **Scope:** **1 Screen Only (`NotesScreen`)** listing date-anchored daily journal notes from the `day_note` SQLDelight table (`date_key` = ISO `YYYY-MM-DD`, excluding `memory:*` keys), grouped by month with Dual Solar–Lunar date headers, snippet preview, search, and swipe/tap actions.

## Key Insights
- **`day_note` Key Partitioning (`openspec/specs/ghi-chu-memory-ai/spec.md`):** Standard daily notes use ISO `date_key = "YYYY-MM-DD"`, whereas Quick Memories (Phase 20) use a distinct prefix/partition. `DayNoteRepository` filters `date_key GLOB '[0-9][0-9][0-9][0-9]-*'` and `deleted = 0`.
- **Soft-Delete & LWW Ready:** Deleting a note sets `deleted = 1` and updates `updated_at` so Phase 63 cloud sync and Phase 66 `.lunayabackup` preserve tombstones.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\17-notes.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-17-notes.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Search input, month filterheaders, paper-textured note cards showing Solar day + Lunar subscript (`15/10 Bính Ngọ`), formatted preview snippet, `Viết ghi chú hôm nay` FAB, and empty-state illustration.
- **Design Sign-Off Checklist:**
  - [ ] Note cards use `surface` fill + `1dp` `divider` border and `1.5x` body line-height for comfortable Vietnamese reading.
  - [ ] FAB and delete actions meet `>= 48dp`.

## Requirements
### Functional
1. **Data Slice (`DayNoteRepository`):** SQLDelight queries on `day_note` (`listDailyNotes`, `getNoteByDateKey`, `upsertDayNote`, `softDeleteDayNote`, `searchDailyNotes`).
2. **Screen 17 UI (`ui.notes.NotesScreen`):** `NotesViewModel` + `NotesScreen` wired to `NotesDestination`, enabled in `ToolRegistry` and linked from `DayDetailScreen` / `MonthScreen` (`DayEventsPanel`).

### Non-Functional
- Querying and rendering 500 daily notes remains smooth (`< 10ms` query, lazy list keys).

## Architecture & Data Flow
``mermaid
flowchart LR
    DB["SQLDelight day_note (ISO date_key, deleted=0)"] --> DNR["DayNoteRepository"]
    DNR --> VM["NotesViewModel"] --> UI["NotesScreen -> NoteEditDestination"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\sqldelight\app\lichvannien\db\DayNoteAndTodo.sq (add full `day_note` queries)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tools\ToolRegistry.kt (enable `notes`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\17-notes.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-17-notes.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\data\notes\DayNoteRepository.kt`
- **Create (Screen 17 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\notes\{NotesUiState,NotesViewModel,NotesScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidUnitTest\kotlin\app\lichvannien\data\notes\DayNoteRepositoryTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\notes\NotesViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/17-notes.md` and `preview/screen-17-notes.html`.
2. **Implement `DayNoteRepository`:** ISO `date_key` CRUD + soft-delete + search.
3. **Build `NotesViewModel` & `NotesScreen`:** Wire into `NotesDestination` and `ToolRegistry`.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-17-notes.html`); refine `pages/17-notes.md` only if edge cases arise during coding
- [x] Implement `DayNoteRepository` and pass `DayNoteRepositoryTest`
- [x] Implement `NotesViewModel` and `NotesScreen`
- [x] Wire `NotesDestination` and pass `NotesViewModelTest` + `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `DayNoteRepositoryTest` and `NotesViewModelTest`.
- `:androidApp:assembleDebug` succeeds with live `NotesScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Collision between daily notes and quick memory entries in `day_note` | Medium × High | Enforce strict ISO `YYYY-MM-DD` validation in `DayNoteRepository` and `memory:<uuid>` namespace for Phase 20 memories. |

## Security Considerations
- Parameterized SQLite `LIKE` queries escaping `%` and `_` wildcards.

## Next Steps
- Proceed to **Phase 19** (`phase-19-screen-note-edit.md`) for Screen 18 (`NoteEditScreen`).
