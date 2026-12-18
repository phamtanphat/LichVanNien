# Phase 13 — Screen 12: Event Create/Edit & Lunar Recurrence (`EventEditDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 12 Design Spec (created in this phase): `design-system/lich-van-nien/pages/12-event-edit.md`
- [Cluster Technical Spec](../../openspec/specs/su-kien-ke-hoach/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-12-event-edit.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P1
- **Status:** Completed
- **Complexity:** L
- **Blocked By:** Phase 12
- **Blocks:** Phase 14, Phase 15, Phase 22, Phase 23, Phase 34, Phase 41
- **Scope:** **1 Screen Only (`EventEditScreen`)** supporting Solar & Lunar event creation/editing, recurrence rules (`NONE`, `DAILY`, `WEEKLY` bitmask, `MONTHLY`, `YEARLY`, `NthWeekday`), `This / Following / All` series edits, 11 `plan_templates.json` checklists, people tags, and Android `NEW_EVENT` quick action.

## Key Insights
- **Decision D2 Must Be Locked First:** Before coding `EventOccurrences.kt`, lock the exact Lunar recurrence rule in `openspec/specs/su-kien-ke-hoach/spec.md` (recommended rule: yearly Lunar event on day `30` falls back to day `29` in 29-day months; yearly Lunar event fires in the base non-leap month by default, with optional `Bao gồm tháng nhuận` toggle).
- **Series Mutation (`RecurringEditService`):** Editing a recurring occurrence prompts `Chỉ lần này` (`excluded_occurrences` + detached child row with `series_id` & `original_occurrence`), `Từ lần này trở đi` (`repeat_until_days` split), or `Tất cả chuỗi`.
- **11 Bundled Plan Templates (`plan_templates.json`):** Selecting a template (e.g., *Chuẩn bị cúng Giỗ*, *Tết Nguyên Đán*) pre-populates `event_checklist_item` + `checklist_item_meta` (`offset_days`).

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\12-event-edit.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-12-event-edit.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Solar/Lunar calendar mode switch, date/time & all-day toggles, recurrence builder sheet (`Hàng năm Âm lịch`, weekly weekday chips, end date), multi-tier reminder chips, Plan Template picker (11 templates), Countdown pin toggle, and `Sửa chuỗi lặp (Chỉ lần này / Từ lần này / Tất cả)` modal.
- **Design Sign-Off Checklist:**
  - [ ] Form sections use progressive disclosure so basic 1-off event creation fits on one screen without overwhelming fields.
  - [ ] All switches, weekday chips, and Save/Cancel buttons meet `>= 48dp`.

## Requirements
### Functional
1. **Domain & Persistence Slice:** `EventOccurrences` (Solar + Lunar `D2` recurrence resolver), `RecurringEditService` (`THIS_ONLY`, `THIS_AND_FOLLOWING`, `ALL_IN_SERIES`), `PlanTemplateRepository` (`files/plan_templates.json` + `plan_template` table), `ChecklistRepository`, `AcquaintanceRepository` & `ItemPeopleRepository` (`acquaintance`, `item_people`), plus auxiliary event tables (`event_meta`, `event_month_day`, `event_nudge`, `event_auto_reminders`, `plan_template_event`), `updated_at` LWW & `deleted = 1` soft-delete.
2. **Screen 12 UI (`ui.events.EventEditScreen`):** `EventEditViewModel` + `EventEditScreen` + `NEW_EVENT` Android static shortcut (`shortcuts.xml`) + `ReminderPlanner` reschedule hook on save/delete.

### Non-Functional
- 12-month occurrence projection for 200 recurring events completes in `< 15ms`.

## Architecture & Data Flow
``mermaid
flowchart TD
    TPL["plan_templates.json (11 Templates)"] --> VM["EventEditViewModel"]
    UI["EventEditScreen"] --> VM --> RES["RecurringEditService + EventRepository + ChecklistRepository"]
    RES --> RP["ReminderPlanner -> NotificationScheduler"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\openspec\specs\su-kien-ke-hoach\spec.md (record locked Decision D2 rule)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\data\events\EventRepository.kt`
  - `c:\Users\PC\Desktop\LichVanNien\androidApp\src\main\res\xml\shortcuts.xml (add `NEW_EVENT` shortcut)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\12-event-edit.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-12-event-edit.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\domain\events\{EventOccurrences,RecurringEditService}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\data\events\{ChecklistRepository,PlanTemplateRepository,AcquaintanceRepository,ItemPeopleRepository}.kt`
- **Create (Screen 12 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\events\{EventEditUiState,EventEditViewModel,EventEditScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\domain\events\{EventOccurrencesD2Test,RecurringEditServiceTest}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\events\EventEditViewModelTest.kt`

## Implementation Steps
1. **Lock Decision D2 & Design First:** Confirm D2 in `openspec/specs/su-kien-ke-hoach/spec.md`, author `pages/12-event-edit.md` and `preview/screen-12-event-edit.html`.
2. **Implement Occurrence & Series Engine:** Build `EventOccurrences`, `RecurringEditService`, `PlanTemplateRepository`, and `ChecklistRepository`.
3. **Build `EventEditViewModel` & `EventEditScreen`:** Connect from `EventsScreen`, `MonthScreen` (`DayEventsPanel`), and Android `NEW_EVENT` shortcut.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Document locked Decision D2 in `openspec/specs/su-kien-ke-hoach/spec.md`
- [x] Approved HTML mockup ready (`preview/screen-12-event-edit.html`); refine `pages/12-event-edit.md` only if edge cases arise during coding
- [x] Implement `EventOccurrences` (Solar + Lunar D2) and `RecurringEditService` (This/Following/All)
- [x] Implement `PlanTemplateRepository` (11 templates) and `ChecklistRepository`
- [x] Implement `EventEditViewModel`, `EventEditScreen`, and Android `NEW_EVENT` shortcut
- [x] Pass `EventOccurrencesD2Test`, `RecurringEditServiceTest`, `EventEditViewModelTest`, and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `EventOccurrencesD2Test` (leap-year & 29-day lunar month recurrences), `RecurringEditServiceTest`, and `EventEditViewModelTest`.
- `:androidApp:assembleDebug` succeeds; creating a Lunar `Giỗ` event immediately surfaces on `MonthScreen` and `EventsScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| `THIS_ONLY` edit corrupting parent recurrence rule | Medium × High | Append ISO occurrence key to parent `excluded_occurrences` inside a single SQLDelight transaction while inserting the override row. |

## Security Considerations
- Use UUIDv4 primary keys and soft-delete (`deleted = 1, updated_at = now`) so future E2EE sync (Phase 63) works without migration.

## Next Steps
- Proceed to **Phase 14** (`phase-14-screen-event-view.md`) for Screen 13 (`EventViewScreen`).
