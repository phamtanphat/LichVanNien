# Phase 19 — Screen 18: Rich Note fmt v1 Editor (`NoteEditDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 18 Design Spec (created in this phase): `design-system/lich-van-nien/pages/18-note-edit.md`
- [Cluster Technical Spec](../../openspec/specs/ghi-chu-memory-ai/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-18-note-edit.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P1
- **Status:** Completed
- **Complexity:** L
- **Blocked By:** Phase 18
- **Blocks:** Phase 22, Phase 66
- **Scope:** **1 Screen Only (`NoteEditScreen`)** implementing the Rich Note `fmt` v1 editor (`day_note.content` + `day_note.format` JSON) with Bold, Italic, Underline, Highlight, Heading, Bullet/Checkbox lists, UTF-16 surrogate-safe span shifting, bounded Undo/Redo stack, and debounced auto-save.

## Key Insights
- **`day_note.format` (`fmt` v1 Contract — `openspec/specs/ghi-chu-memory-ai/spec.md`):** Plain text lives in `content` (`NULL` `format` = legacy plain text); rich formatting stores `{ "v": 1, "spans": [...], "blocks": [...] }` with UTF-16 code-unit offsets `[start, end)` matching Kotlin `String.length`.
- **Emoji / Surrogate Pair Span Integrity:** Inserting or deleting multi-code-unit characters (Vietnamese combining marks or surrogate pairs) must shift `[start, end)` offsets by exact UTF-16 `Char` delta and clamp/coalesce adjacent spans so deserialization never throws `IndexOutOfBoundsException`.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\18-note-edit.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-18-note-edit.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Date & Lunar almanac subheader (`09/12/2026 · 1/11 Bính Ngọ`), rich formatting toolbar above keyboard (`H1`, `B`, `I`, `U`,Highlight, Bullet list, Checklist, `↶ Undo`, `↷ Redo`), live formatted editor surface, auto-save status pill (`Đã lưu`), and plain-text share.
- **Design Sign-Off Checklist:**
  - [ ] Formatting toolbar buttons are `>= 44×48dp` horizontally scrollable above the IME (`imePadding()`).
  - [ ] Editor body uses `16.sp` `Inter` with `1.6x` line height on `paper` background.

## Requirements
### Functional
1. **Domain Slice (`domain.note`):** `RichNote`, `NoteFormat` (`fmt` v1 serializer/deserializer with clamping guard), `SpanShifter` (UTF-16 edit-diff span adjuster + merge), `EditorHistory` (50-step Undo/Redo ring buffer), and `NoteMergePlan` (LWW conflict helper).
2. **Screen 18 UI (`ui.notes.NoteEditScreen`):** `NoteEditViewModel(isoDate)` with `500ms` debounced auto-save + save-on-dispose (`DayNoteRepository`), `RichNoteTextField`, and `FormattingToolbar`.

### Non-Functional
- Keystroke span update + `AnnotatedString` rebuild `< 2ms` for 10,000-character notes.

## Architecture & Data Flow
``mermaid
flowchart LR
    KEY["User Keystroke / Toolbar Toggle"] --> ED["SpanShifter + EditorHistory (Undo/Redo)"]
    ED --> FMT["NoteCodec (content + fmt v1 JSON)"]
    FMT -->|500ms Debounce| DNR["DayNoteRepository (day_note)"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\18-note-edit.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-18-note-edit.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\domain\note\{RichNote,NoteFormat,NoteCodec,SpanShifter,EditorHistory}.kt`
- **Create (Screen 18 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\notes\editor\{FormattingToolbar,RichNoteTextField}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\notes\{NoteEditUiState,NoteEditViewModel,NoteEditScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\domain\note\{NoteCodecAndSpanShifterTest,EditorHistoryTest}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\notes\NoteEditViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/18-note-edit.md` and `preview/screen-18-note-edit.html`.
2. **Implement `domain.note` Engine:** Build `NoteFormat` (`fmt` v1), `SpanShifter` (UTF-16 safe), `NoteCodec`, and `EditorHistory`.
3. **Build `NoteEditViewModel` & `NoteEditScreen`:** Connect from `NotesScreen`, `DayDetailScreen`, and `MonthScreen`.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-18-note-edit.html`); refine `pages/18-note-edit.md` only if edge cases arise during coding
- [x] Implement `NoteFormat` (`fmt` v1), `NoteCodec`, `SpanShifter`, and `EditorHistory`
- [x] Pass `NoteCodecAndSpanShifterTest` (Vietnamese diacritics, surrogate pairs, corrupted span clamping)
- [x] Implement `FormattingToolbar`, `RichNoteTextField`, `NoteEditViewModel`, and `NoteEditScreen`
- [x] Pass `NoteEditViewModelTest` and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `NoteCodecAndSpanShifterTest`, `EditorHistoryTest`, and `NoteEditViewModelTest`.
- `:androidApp:assembleDebug` succeeds; formatting, undo/redo, and auto-saving a daily note persists cleanly across navigation.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Corrupted or out-of-range span offsets crashing `AnnotatedString` builder | Medium × High | Clamp every loaded span `[start.coerceIn(0, len), end.coerceIn(0, len)]` and drop zero-length spans in `NoteCodec.decode`. |

## Security Considerations
- Ignore unknown JSON keys in `fmt` v1 gracefully (`ignoreUnknownKeys = true`).

## Next Steps
- Proceed to **Phase 20** (`phase-20-screen-memory-list.md`) for Screen 19 (`MemoryListScreen`).
