# Phase 30 — Screen 29: Custom Prayer Editor (`VanKhanEditDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 29 Design Spec (created in this phase): `design-system/lich-van-nien/pages/29-van-khan-edit.md`
- [Cluster Technical Spec](../../openspec/specs/van-hoa-thiep/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-29-van-khan-edit.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P2
- **Status:** Completed
- **Complexity:** S
- **Blocked By:** Phase 29
- **Blocks:** Phase 63
- **Scope:** **1 Screen Only (`PrayerEditScreen`)** for creating, cloning from a builtin template, editing, or soft-deleting personal family prayers in the `prayer` SQLDelight table (with ancestral names, home address, and placeholder chips).

## Key Insights
- **Clone-From-Builtin Workflow:** Families often customize a standard *Văn khấn Gia tiên* with specific ancestor names & village address; passing `templateBuiltinId` pre-fills `title`, `occasion`, and `body` into a new user-owned `prayer` row (`UUIDv4`).

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\29-van-khan-edit.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-29-van-khan-edit.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Title & occasion selector, quick-insert placeholder chips (`{{NgayAmHomNay}}`, `{{CanChiNgay}}`, `{{TinChu}}`), multi-line liturgical body editor, live preview toggle, and Save / Soft-Delete actions.
- **Design Sign-Off Checklist:**
  - [x] Placeholder insertion chips sit cleanly above IME (`>= 44×48dp`).
  - [x] Preview mode renders exact auto-filled text before saving.

## Requirements
### Functional
1. **Screen 29 UI (`ui.vankhan.PrayerEditScreen`):** `PrayerEditViewModel(prayerId: String?, templateId: String?)` + `PrayerEditScreen` writing UUIDv4 rows (`updated_at`, `deleted = 0`) via `PrayerRepository`.

### Non-Functional
- Supports prayer bodies up to `20,000` chars with smooth scrolling.

## Architecture & Data Flow
``mermaid
flowchart LR
    TPL["Builtin Template or Existing prayerId"] --> VM["PrayerEditViewModel"]
    UI["PrayerEditScreen (Editor + Placeholder Chips)"] --> VM --> PR["PrayerRepository (SQLDelight prayer)"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\29-van-khan-edit.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-29-van-khan-edit.html`
- **Create (Screen 29 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\vankhan\{PrayerEditUiState,PrayerEditViewModel,PrayerEditScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\vankhan\PrayerEditViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/29-van-khan-edit.md` and `preview/screen-29-van-khan-edit.html`.
2. **Build `PrayerEditViewModel` & `PrayerEditScreen`:** Wire `Tạo bài khấn` and `Tùy chỉnh bản sao` from `VanKhanScreen`.
3. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-29-van-khan-edit.html`); refine `pages/29-van-khan-edit.md` only if edge cases arise during coding
- [x] Implement `PrayerEditViewModel` and `PrayerEditScreen` (create, clone builtin, edit, soft-delete)
- [x] Wire `VanKhanEditDestination` from `VanKhanScreen`
- [x] Pass `PrayerEditViewModelTest` and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `PrayerEditViewModelTest`.
- `:androidApp:assembleDebug` succeeds; cloned/custom prayers appear under `Của tôi` in `VanKhanScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Accidental overwrite of read-only builtin JSON prayer | Low × Medium | Builtin prayers never mutate in place; editing a builtin always creates a new UUID row in `prayer`. |

## Security Considerations
- Soft-delete (`deleted = 1, updated_at = now`) preserves E2EE sync tombstones for Phase 63.

## Next Steps
- Proceed to **Phase 31** (`phase-31-screen-van-te.md`) for Screen 30 (`VanTeScreen`) + **5-Phase Scope Review Gate #6 (Phases 27–31)**.
