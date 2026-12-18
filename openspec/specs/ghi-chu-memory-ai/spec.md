# Ghi Chú Theo Ngày, Sổ Ghi Nhanh (Memory) & Trợ Lý AI

## Context & Entry

### Routes & Màn hình (`app.lunaya.calendar.ui.nav.*`, `Destinations.kt`)
| Route Destination | File UI chính | Vai trò |
|---|---|---|
| `NotesDestination` | `ui.notes/NotesScreen.kt` | Sổ ghi chú theo ngày (Rich Text) |
| `NoteEditDestination` | `ui.notes/NoteEditScreen.kt` | Trình soạn thảo Rich Note (`ui.notes.editor/*`) |
| `MemoryListDestination` | `ui.memory/MemoryScreens.kt` | Sổ ghi nhanh / Ký ức / Câu chuyện có phân tích AI |
| `MemoryEditDestination` | `ui.memory/MemoryScreens.kt` | Tạo/sửa mục ghi nhanh (Quick Note / Memory) |

- **Điểm vào phụ & Điều hướng liên quan**:
  - `DayDetailDestination` (`detail_them_ghi_chu`, `detail_mo_ghi_chu`), `SearchDestination` (`SearchHit.NoteHit`), `EventEditDestination` (AI tạo nháp sự kiện & checklist), `ui.common/AiUi.kt`.
  - Deep link & Launch Actions: `lunaya://tool/memory-new`, `LaunchActionBridge.kt`.
  - iOS AppIntents & Widgets (`LunayaWidget.appex`, `Metadata.appintents`): `OpenQuickNoteIntent`, `WriteMemoryIntent`, `DreamNoteControl` (iOS 18 `ControlWidget`).
- **Tệp xử lý Rich Editor & Domain/Data**:
  - `ui.notes.editor/*`: `RichNoteEditor.kt`, `RichNoteText.kt`, `RichNoteStyles.kt`, `NoteToolbar.kt`, `EditorDoc.kt`, `EditorHistory`, `EditorSnapshot`.
  - `domain.note`: `RichNote.kt`, `NoteBlock`, `BlockType`, `InlineSpan`, `FormatBlock`, `StoredNote`, `NoteCodec.kt` (`NoteCodecKt`), `NoteFormat.kt` (`NoteFormatKt`), `NoteMergePlan.kt`.
  - `domain.ai` & `data.repository`: `AiClient`, `AiConfig`, `AiPrefs`, `AiResult`, `EventDraftAi`, `ChecklistSuggestion`, `GreetingTone`, `GreetingBatch`, `LinkGroup`, `LinkMap`, `StoryAnalysis`, `StoryItem`, `StoryStep`, `AppCheckSource`, `AppCheckTokens`, `DayNoteRepository.kt`, `MemoryAnalyses.kt`, `MemoryNotes.kt`, `StoredStory`, `QuickNoteWords.kt`, `QuickNoteSuggester.kt`, `NoteBackupAdapter`.
- **Native Bridges (Swift `iosApp` ↔ Kotlin `Shared*`) & Network Endpoints**:
  - `AppCheckSourceImpl` (`LunayaAppCheckProviderFactory` — Firebase AppCheck iOS SDK).
  - `FirestoreBridgeImpl` + `CryptoBridgeImpl` phục vụ `NoteSyncService` → `RemoteNoteStore` (`RemoteNoteStore_iosKt`, collection `notes`, cursor `notes:` / `notes-full:`).
  - **AI Proxy Endpoint** (`Info.plist`): `LunayaAiUrl` = `https://lunaya-ai-proxy.unfreezehq.workers.dev` (Cloudflare Workers), xác thực `Authorization: Bearer <REDACTED>` (`LunayaAiToken`) và header `X-Firebase-AppCheck`.

## Workflow & Rules

### 1. Ghi chú theo ngày & Rich Text (`NoteToolbar.kt`, `NoteCodecKt`, `NoteFormatKt`)
- Tạo, sửa, xóa mềm (`deleted = 1`) ghi chú gắn `date_key`; hỗ trợ tìm kiếm toàn cục (`SearchHit.NoteHit`), sao lưu ngoại tuyến (`NoteBackupAdapter`) và đồng bộ E2EE (`NoteSyncService` → `RemoteNoteStore`).
- Thanh công cụ Rich Text hỗ trợ: Hoàn tác (`Undo`), Làm lại (`Redo`), `note_tool_heading1`, `note_tool_heading2`, Đậm (`Bold`), Nghiêng (`Italic`), Gạch chân (`Underline`), Gạch ngang (`Strike`), Danh sách (`Bullets`), Danh sách số (`Numbers`), Danh sách việc (`Checklist` với `[ ] ` / `[x] `).

### 2. Sổ ghi nhanh / Memory (`MemoryScreens.kt`, `MemoryNotes.kt`)
- Tạo bản ghi văn bản (`memory_new`, `memory_text`) hoặc nhập giọng nói nền tảng iOS (`memory_dictate`).
- Gợi ý từ khóa (`QuickNoteSuggester`, `QuickNoteWords`): tách từ bằng regex `[\s,.;:!?()]+`, xếp hạng bằng `compareByDescending` và `thenBy`, hỗ trợ thêm từ (`memory_add_word`) và mở rộng gợi ý AI (`memory_expand` / `expandWords`).

### 3. Trợ lý AI (`AiClient`, `AiConfig`, `AiPrefs`, `MemoryAnalyses.kt`)
- **Đồng thuận quyền riêng tư**: Trước khi gửi dữ liệu, hiển thị hộp thoại xác nhận (`ai_consent_title`, `ai_consent_body`) và lưu trạng thái vào `AiPrefs` (`aiConsent`).
- **Giao thức & Payload (`AiClient.initWithHttp:prefs:uid:endpoint:token:appCheck:`)**:
  - Ktor `POST` JSON (`AiClient$request$$inlined$post$3`) gồm các trường chung quan sát được quanh cụm hằng số `AiClient`: `installId`, `language`, `feature`, gửi tới `LunayaAiUrl` kèm `Authorization: Bearer <REDACTED>` và `X-Firebase-AppCheck`.
  - **7 route/feature và các trường JSON tương ứng quan sát được trong UTF-16LE**:
    1. `expand` (`AiClient$expandWords$2`): gửi `words`, `options`.
    2. `link` / `link2` (`AiClient$linkGroups$2`): gửi `entries` → trả `LinkMap(groups, standalone)` với `LinkGroup(theme, ids)`.
    3. `analyze` / `analyze2` (`AiClient$analyzeStory$2`): gửi `entries`, `focus` → trả `StoryAnalysis` (`StoryItem(text)`, `StoryStep(id, what)`).
    4. `greeting` (`AiClient$greetings$2`): gửi `recipient`, `tone` (`FORMAL`/`formal`, `WARM`/`warm`, `FUNNY`/`funny`) → trả `GreetingBatch(occasion, tone, options)`.
    5. `checklist` (`AiClient$checklist$2`): gửi `existing`, `days_before` → trả `ChecklistSuggestion(text, daysBefore)`.
    6. `eventDraft` (`AiClient$eventDraft$2`): hỗ trợ `calendar`, `leap_month`, `remind_days_before`, `yearly`, `checklist` → trả `EventDraftAi`.
    7. `/report` (`AiClient$report$2` / `sendReport`): gửi `installId`, `feature`, `language`.
- **Kiến trúc Proxy**: Không chứa system prompt hay tên model (`gpt-*`) trong binary; toàn bộ prompt engineering và khóa OpenAI API đặt phía Cloudflare Worker proxy.
- **Hai luồng phân tích Memory**:
  - *Tìm liên hệ* (`link` / `link2`, `memory_link_confirm`): phân nhóm `memory_related` (`LinkGroup`) và bản ghi `memory_link_standalone`.
  - *Phân tích câu chuyện* (`analyze` / `analyze2`, `memory_story_confirm`): trả về `StoryAnalysis` theo 5 chiều (`memory_story_people`, `memory_story_places`, `memory_story_timeline`, `memory_story_patterns`, `memory_story_open`).
  - Dùng `signature` trong `StoredStory` để kiểm tra cache khớp tập bản ghi hiện tại và `MemoryAnalyses.prune()` để dọn cache cũ.
- **Quota & Xử lý lỗi**:
  - Đọc header `X-Quota-Used` và `X-Quota-Limit` từ response để tính `remaining = limit - used` (`ai_remaining`).
  - Ánh xạ trạng thái về `AiResult`: `Ok(value, remaining)`, `QuotaExceeded` (`ai_quota_exceeded`), `Refused` (`ai_refused`), `Unavailable` (`ai_unavailable`).

## Data & State

### Bảng SQLDelight `day_note`
| Cột | Kiểu | Ràng buộc / Mặc định | Ý nghĩa |
|---|---|---|---|
| `id` | `TEXT` | `NOT NULL PRIMARY KEY` | UUID định danh ghi chú (migrate từ `date_key` qua bảng tạm `day_note_moi`) |
| `date_key` | `TEXT` | `NOT NULL` | Khóa ngày gắn ghi chú (index `day_note_date`) |
| `content` | `TEXT` | `NOT NULL` | Nội dung văn bản thuần |
| `updated_at` | `INTEGER` | `NOT NULL` | Dấu thời gian epoch ms (đồng bộ `WHERE updated_at > ?`) |
| `deleted` | `INTEGER` | `NOT NULL DEFAULT 0` | Cờ xóa mềm (tombstone cho đồng bộ) |
| `format` | `TEXT` | `DEFAULT NULL` | Chuỗi JSON `fmt` v1 khớp `content` (ví dụ rỗng `{"v":1,"l":[]}`); `NULL` = ghi chú trơn |

### Domain Models, Schema `fmt` v1, DataStore & AI DTOs
- **Schema `fmt` v1 trong `day_note.format` (đã xác thực tại `0x10198c724..0x1019934b0`)**:
  - Gốc JSON: `{"v": 1, "l": [...]}` (`v` = phiên bản `1`, `l` = mảng mô tả từng dòng/block khớp `content`).
  - Khóa trong từng phần tử của `l`: `"t"` (kiểu block, gồm 6 giá trị: `"p"`, `"h1"`, `"h2"`, `"ul"` tiền tố `"- "`, `"ol"` tiền tố `". "`, `"todo"` tiền tố `"[ ] "` / `"[x] "`), `"h"`, `"c"` (cờ hoàn thành cho `"todo"`), `"s"` (mảng `InlineSpan(start, end)` với cờ định dạng `"b"`, `"i"`, `"u"`, `"s"`).
- **Domain (`domain.note`)**: `RichNote(blocks, extra)`, `NoteBlock(type, spans)`, `BlockType`, `InlineSpan(start, end)`, `StoredNote(content, format)`, `RichDayNote(note, rich)`, `DayNote(dateKey)`.
- **Fallback `AppCheck` trong `AiClient` (đã xác thực tại `0x1017c11d0` & `0x1017c2154`)**: Nếu `appCheckToken` trả về `null` (`cbz`), `AiClient` **bỏ qua** việc gắn header `X-Firebase-AppCheck` và vẫn tiếp tục gửi request với `Authorization: Bearer <REDACTED>`.
- **DataStore `memory-analysis.preferences_pb`**: `StoredStory(atMs, signature, story, targets)` với prefix khóa `story:` và `analysis:`; `QuickNoteWords` với khóa `quickNoteWords`.
- **DataStore `lunaya.preferences_pb` (`AiPrefs`)**: `aiConsent` (`Boolean`), `aiInstallId` (`String`), `aiLastGreetings`, `aiGreetingBatches`.
- **AI DTOs & Enums (`domain.ai`)**:
  - `AiResult` (sealed): `Ok(value, remaining)`, `QuotaExceeded`, `Refused`, `Unavailable`.
  - `EventDraftAi(title, ..., leapMonth, remindDaysBefore, checklist, yearly)` (JSON keys: `days_before`, `calendar`, `leap_month`, `remind_days_before`, `yearly`).
  - `ChecklistSuggestion(text, daysBefore)`.
  - `GreetingBatch(occasion, tone, options)` với `GreetingTone`: `FORMAL` (`formal`), `WARM` (`warm`), `FUNNY` (`funny`).
  - `LinkMap(groups, standalone)` với `LinkGroup(theme, ids)`.
  - `StoryAnalysis(thread, places, timeline, open, remark)` với `StoryItem(text)` và `StoryStep(id, what)`.

## Open Questions

- **Phía Server Cloudflare Worker (`lunaya-ai-proxy.unfreezehq.workers.dev`)**: System prompt, tên model AI cụ thể, chính sách từ chối khi thiếu `X-Firebase-AppCheck`, và con số `X-Quota-Limit` mặc định nằm hoàn toàn trên Worker server, không tồn tại trong binary iOS.
- **Chi tiết phụ trong `arm64`**: Công thức xếp hạng tần suất từ của `QuickNoteSuggester.suggest` và ngưỡng thời gian dọn cache của `MemoryAnalyses.prune()`.

## Locked Decision D6 (Offline-First AI Policy)

- **Zero Vendor Endpoint Calls:** This application MUST NEVER call `lunaya-ai-proxy.unfreezehq.workers.dev` or any third-party proprietary proxy.
- **Offline-First Default:** `AiClient` defaults to `OfflineHeuristicStoryAnalyzer`, performing 100% local deterministic Vietnamese keyword, topic, and reflection extraction with zero network requests and zero error banners when offline.
- **Optional Future Self-Hosted Endpoint:** Any remote HTTPS AI endpoint is disabled by default and requires explicit user opt-in consent (`AiPrefs.aiConsent == true`) and user-provided configuration.
