# Phase 58 — Screen 57: 12x24 Grid Drag-and-Drop Theme Studio (`ThemeEditorDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 57 Design Spec (created in this phase): `design-system/lich-van-nien/pages/57-theme-editor.md`
- [Cluster Technical Spec](../../openspec/specs/theme-engine/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-57-theme-editor.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P2
- **Status:** Pending
- **Complexity:** L
- **Blocked By:** Phase 56
- **Blocks:** None
- **Scope:** **1 Screen Only (`ThemeEditorScreen`)** providing an interactive visual **12×24 Grid Layout Studio** (`GridEditor`) to drag, resize, add/remove (up to 12 components from `slots.v2.json`'s 15 component types), rotate (`0°/90°/180°/270°`), style per-slot tokens, undo/redo edits, and save/export valid v2 `.lunayatheme` manifests.

## Key Insights
- **Real-Time `slots.v2.json` Constraint Solver (`GridEditorEngine`):**
  - Shaded `2×2` top corners `(0..1, 0..1)` & `(10..11, 0..1)` reject drop placements with visual `seal` flash (`ERR_GRID_FORBIDDEN_CELL`).
  - Enforces per-type `minColSpan` & `minRowSpan` from `slots.v2.json` (e.g. `day-number` `minColSpan=4, minRowSpan=4`), zero component overlap, and `<= 12` components.
  - `divider` and `spacer` lock rotation to `0°` per `ThemeValidator`.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\57-theme-editor.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-57-theme-editor.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Interactive `12×24` grid canvas with live Today data, cross-hatched `2×2` forbidden `☰` / `↑` corner zones, component selection handles (drag move + bottom-right resize handle), `+ Thêm thành phần (9/12)` drawer, per-slot inspector (`Màu`, `Phông`, `Cỡ chữ`, `Căn lề`, `Xoay 90°`), `↶/↷` Undo/Redo, and `Xem thử / Lưu giao diện`.
- **Design Sign-Off Checklist:**
  - [ ] Resize handles and toolbar buttons provide `>= 48×48dp` touch hit zones even when a component spans `1` row (`16dp` visual height).

## Requirements
### Functional
1. **Domain Slice (`GridEditorEngine`):** Pure immutable `GridEditorState` supporting `moveSlot`, `resizeSlot`, `addSlot` (auto-finding first free valid rectangle!), `removeSlot`, `updateSlotStyle`, `undo`/`redo` (30 steps), and exporting clean `formatVersion = 2` `ThemeManifestDto`.
2. **Screen 57 UI (`ui.theme.editor.ThemeEditorScreen`):** `ThemeEditorViewModel` + `GridEditorCanvas` + `SlotStyleInspector` + `ThemeEditorScreen` wired from `ThemeCustomizeScreen` and `ThemeGalleryScreen`.

### Non-Functional
- Grid collision & snap calculation `< 0.2ms` per drag frame (60fps pointer tracking).

## Architecture & Data Flow
``mermaid
flowchart LR
    PTR["Drag / Resize / Add Slot"] --> GEE["GridEditorEngine (12x24 Snap + Forbidden 2x2 + Zero Overlap)"]
    SPEC["slots.v2.json + theme-rules.json"] --> GEE
    GEE --> VM["ThemeEditorViewModel (Undo/Redo)"] --> ITS["InstalledThemeStore / ThemeArchive"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\57-theme-editor.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-57-theme-editor.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\core\theme\editor\GridEditorEngine.kt`
- **Create (Screen 57 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\theme\editor\{GridEditorCanvas,SlotStyleInspector,ThemeEditorUiState,ThemeEditorViewModel,ThemeEditorScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\core\theme\editor\GridEditorEngineTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\theme\editor\ThemeEditorViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/57-theme-editor.md` and `preview/screen-57-theme-editor.html`.
2. **Implement `GridEditorEngine`:** Test forbidden `2×2` corners, overlap snap-back, auto-placement of new slots, `minColSpan`/`minRowSpan`, and Undo/Redo.
3. **Build `GridEditorCanvas`, `SlotStyleInspector` & `ThemeEditorScreen`:** Wire into `ThemeEditorDestination`.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-57-theme-editor.html`); refine `pages/57-theme-editor.md` only if edge cases arise during coding
- [ ] Implement `GridEditorEngine` and pass `GridEditorEngineTest`
- [ ] Implement `GridEditorCanvas`, `SlotStyleInspector`, `ThemeEditorViewModel`, and `ThemeEditorScreen`
- [ ] Pass `ThemeEditorViewModelTest` and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `GridEditorEngineTest` (100% invariant compliance with `ThemeValidator`) and `ThemeEditorViewModelTest`.
- `:androidApp:assembleDebug` succeeds; dragging/resizing Today slots in Studio saves a v2 theme that renders identically on `TodayScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Invalid drag leaving overlapping slots when finger lifts | Medium × High | Keep `lastValidGrid` committed and render invalid drag preview in `seal` outline; on pointer release, snap back to `lastValidGrid` if collision exists. |

## Security Considerations
- Sanitize user-entered theme name/author strings and run `ThemeValidator` before persisting JSON.

## Next Steps
- Proceed to **Phase 59** (`phase-59-screen-card-hub.md`) for Screen 58 (`CardHubScreen`).
