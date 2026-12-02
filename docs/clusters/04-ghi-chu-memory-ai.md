# Cụm 4: Ghi Chú Theo Ngày, Sổ Ghi Nhanh (Memory) & Trợ Lý AI

> **Phạm vi & Phương pháp**: Phân tích tĩnh dựa trên `sql.txt`, `utf16-full.txt`, `symbols-by-package.md`, `objc-shared-classes.txt`, `strings-vi-strings.tsv`, `lunaya-strings.txt` và `Info.plist`. Phân tách rõ **Quan sát** (trích trực tiếp từ bằng chứng), **Suy luận** (suy ra từ cấu trúc/tên lớp/chuỗi) và **Chưa rõ** (cần dịch ngược thân hàm hoặc quan sát runtime/server).

---

## 1. Tóm tắt nghiệp vụ

### Quan sát
1. **Ghi chú theo ngày (`NotesScreen` / `NoteEditScreen`)**:
   - Người dùng có thể tạo, sửa, xoá ghi chú gắn với một ngày cụ thể (`note_edit_title`: `Ghi chú ngày %1$s`, `note_pick_day`: `Ngày`, `detail_them_ghi_chu`: `Thêm ghi chú`, `detail_mo_ghi_chu`: `Xem mọi ghi chú đã viết →`).
   - Hỗ trợ **Rich Text** đầy đủ qua thanh công cụ (`NoteToolbar.kt`): Hoàn tác (`Undo`), Làm lại (`Redo`), Tiêu đề 1 (`note_tool_heading1`), Tiêu đề 2 (`note_tool_heading2`), Đậm (`Bold`), Nghiêng (`Italic`), Gạch chân (`Underline`), Gạch ngang (`Strike`), Danh sách (`Bullets`), Danh sách số (`Numbers`), Danh sách việc (`Checklist` với `[ ] ` / `[x] `).
   - Hỗ trợ tìm kiếm toàn cục (`SearchHit.NoteHit`) và sao lưu/đồng bộ E2EE (`NoteSyncService`, `NoteBackupAdapter`).
2. **Sổ ghi nhanh / Ký ức (`MemoryScreens.kt`)**:
   - Cho phép ghi nhanh (`memory_new`: `+ Ghi mới`, `memory_text`: `Ghi lại`) hoặc nhập bằng giọng nói (`memory_dictate`: `Nói`).
   - Có tính năng **gợi ý từ khóa** (`QuickNoteSuggester`, `QuickNoteWords`, `memory_add_word`: `Thêm chữ`, `memory_expand`: `Mở rộng gợi ý`).
   - Có 2 luồng phân tích AI trên các bản ghi:
     - **Tìm liên hệ (`link` / `link2`)**: `memory_link_all` (`Liên kết tất cả`), `memory_link_confirm` (`Gửi %1$d bản ghi tới OpenAI để tìm liên hệ?`), phân nhóm `memory_related` (`Liên quan`) và `memory_link_standalone` (`Đứng riêng`).
     - **Phân tích câu chuyện (`analyze` / `analyze2`)**: `memory_story_confirm` (`Gửi %1$d bản ghi tới OpenAI để phân tích?`), trả về mạch chuyện theo các chiều: Người (`memory_story_people`), Nơi (`memory_story_places`), Diễn biến (`memory_story_timeline`), Lặp lại (`memory_story_patterns`), Bỏ ngỏ (`memory_story_open`).
3. **Trợ lý AI đa tính năng (`AiClient`)**:
   - Ngoài Sổ ghi nhanh, AI còn phục vụ: tạo nháp sự kiện (`EventDraftAi`), gợi ý checklist chuẩn bị (`ChecklistSuggestion`), và sinh lời chúc theo dịp/giọng điệu (`GreetingBatch`, `GreetingTone`: `FORMAL`, `WARM`, `FUNNY`).
   - **Đồng thuận quyền riêng tư**: Trước khi gửi, hiển thị hộp thoại xác nhận (`ai_consent_title`: `Gửi nội dung này tới OpenAI?`, `ai_consent_body`: `Phần chữ đang mở được gửi tới OpenAI qua máy chủ của Lunaya. Chỉ gửi khi bạn bấm.`), lưu trạng thái vào `AiPrefs` (`aiConsent`).
   - **Xử lý hạn mức & từ chối**: Hiển thị số lượt còn lại (`ai_remaining`: `Còn %1$d lượt hôm nay`), hết lượt (`ai_quota_exceeded`: `Hết lượt hôm nay. Mai dùng tiếp.`), từ chối nội dung (`ai_refused`: `Không gợi ý được cho nội dung này.`), mất kết nối (`ai_unavailable`: `Chưa kết nối được.`), và cho phép báo cáo nội dung AI (`ai_report`: `Báo cáo nội dung`).

### Suy luận
- Sổ ghi nhanh (Memory) nhiều khả năng lưu chung bảng `day_note` (xem `DayNoteRepository$memories$2` trong `utf16-full.txt` dòng 59808) và phân biệt bằng quy ước `id` hoặc `date_key`/nội dung, trong khi kết quả phân tích AI được cache riêng trong DataStore `memory-analysis.preferences_pb`.

---

## 2. Kiến trúc kỹ thuật

### Quan sát
- **Packages chính** (`symbols-by-package.md`, `utf16-full.txt`):
  - `app.lunaya.calendar.domain.ai`: `AiConfig`, `AiClient`, `AiPrefs`, `AiResult` (`Ok`, `QuotaExceeded`, `Refused`, `Unavailable`), `EventDraftAi`, `ChecklistSuggestion`, `GreetingTone`, `GreetingBatch`, `LinkGroup`, `LinkMap`, `StoryAnalysis`, `StoryItem`, `StoryStep`, `AppCheckSource`, `AppCheckTokens`.
  - `app.lunaya.calendar.domain.note`: `RichNote`, `NoteBlock`, `BlockType`, `InlineSpan`, `FormatBlock`, `StoredNote`, `NoteCodecKt`, `NoteFormatKt`, `NoteMergePlan`.
  - `app.lunaya.calendar.data.repository`: `DayNoteRepository`, `MemoryAnalyses`, `StoredStory`, `QuickNoteWords`, `QuickNoteSuggester`, `NoteBackupAdapter`.
  - `app.lunaya.calendar.domain.sync` / `data.remote`: `NoteSyncService`, `RemoteNoteStore`, `RemoteNoteStore_iosKt`.
  - `app.lunaya.calendar.ui.notes` & `ui.notes.editor`: `NotesScreen.kt`, `NoteEditScreen.kt`, `RichNoteEditor.kt`, `RichNoteText.kt`, `RichNoteStyles.kt`, `NoteToolbar.kt`, `EditorDoc.kt`, `EditorHistory`, `EditorSnapshot`.
  - `app.lunaya.calendar.ui.memory`: `MemoryScreens.kt`.
  - `app.lunaya.calendar.ui.common`: `AiUi.kt`.

```mermaid
flowchart LR
    UI_Note["NotesScreen / NoteEditScreen"] --> Rich["RichNoteEditorState + NoteCodec"]
    Rich --> Repo["DayNoteRepository (SQLite: day_note)"]
    Repo --> Sync["NoteSyncService (E2EE)"] --> FS["RemoteNoteStore (Firestore)"]

    UI_Mem["MemoryScreens"] --> Repo
    UI_Mem --> QNS["QuickNoteSuggester + QuickNoteWords"]
    UI_Mem --> MemAn["MemoryAnalyses (memory-analysis.preferences_pb)"]
    UI_Mem --> AI["AiClient"]
    UI_Ev["EventEdit / Card"] --> AI

    AI -->|"Bearer + X-Firebase-AppCheck"| Proxy["LunayaAiUrl (Cloudflare Worker)"]
    Proxy --> OpenAI["OpenAI API (Server-side)"]
```

---

## 3. Mô hình dữ liệu

### 3.1. Bảng SQLDelight `day_note` (`sql.txt` dòng 963–971)

| Cột | Kiểu | Ràng buộc / Mặc định | Ý nghĩa (Quan sát từ SQL & comment) |
|---|---|---|---|
| `id` | `TEXT` | `NOT NULL PRIMARY KEY` | UUID định danh ghi chú (migration từ khóa chính `date_key` cũ sang `id` qua bảng tạm `day_note_moi`). |
| `date_key` | `TEXT` | `NOT NULL` | Khóa ngày gắn ghi chú (có index `day_note_date`). |
| `content` | `TEXT` | `NOT NULL` | Nội dung văn bản thuần của ghi chú. |
| `updated_at` | `INTEGER` | `NOT NULL` | Dấu thời gian cập nhật (epoch ms), dùng cho đồng bộ `WHERE updated_at > ?`. |
| `deleted` | `INTEGER` | `NOT NULL DEFAULT 0` | Cờ xóa mềm (tombstone cho đồng bộ). |
| `format` | `TEXT` | `DEFAULT NULL` | Comment SQL: `` `fmt` v1 (chuỗi JSON) khớp `content`; NULL = ghi chú trơn, máy chưa từng có định dạng (26.sqm). `` |

### 3.2. Cấu trúc Rich Note & Editor (`utf16-full.txt` dòng 60980–60993, 90460–90465)
- `RichNote(blocks=...)` gồm danh sách `NoteBlock(type=..., spans=...)` với `BlockType` và `InlineSpan(start=...)`.
- `StoredNote(content=...)` lưu trữ kèm `format`; chuỗi JSON rỗng/mặc định quan sát được là `{"v":1,"l":[]}` (dòng 90465).
- `RichDayNote(note=..., rich=...)` bọc `DayNote(dateKey=...)` cùng đối tượng `RichNote` đã giải mã.

### 3.3. DataStore & DTO của Memory & AI (`utf16-full.txt` dòng 89661–89681, 89986–90064)
- **DataStore `memory-analysis.preferences_pb`**:
  - Lưu `StoredStory(atMs=, signature=, story=, targets=)` với các prefix khóa `story:` và `analysis:` (dòng 89665–89671).
  - `QuickNoteWords` dùng khóa `quickNoteWords` (dòng 89681).
- **DataStore `lunaya.preferences_pb` (`AiPrefs`)**:
  - `aiConsent` (Boolean), `aiInstallId` (String), `aiLastGreetings`, `aiGreetingBatches` (dòng 90028–90031).
- **AI DTOs**:
  - `AiResult`: sealed class gồm `Ok(value=, remaining=)`, `QuotaExceeded`, `Refused`, `Unavailable`.
  - `EventDraftAi(title=, ..., leapMonth=, remindDaysBefore=, checklist=, yearly=)` (JSON keys: `days_before`, `calendar`, `leap_month`, `remind_days_before`, `yearly`).
  - `ChecklistSuggestion(text=, daysBefore=)`.
  - `GreetingBatch(occasion=, tone=, options=)` với `GreetingTone`: `FORMAL` (`formal`), `WARM` (`warm`), `FUNNY` (`funny`).
  - `LinkMap(groups=, standalone=)` với `LinkGroup(theme=, ids=)` (`standalone` là danh sách ID đứng riêng).
  - `StoryAnalysis(thread=, places=, timeline=, open=, remark=)` với `StoryItem(text=...)` và `StoryStep(id=, what=...)`.

---

## 4. Luật nghiệp vụ & thuật toán quan sát được

### Quan sát
1. **Cấu trúc Request tới AI Proxy (`utf16-full.txt` dòng 90034–90064)**:
   - Giao thức POST JSON qua Ktor (`AiClient$request$$inlined$post$3`).
   - Các trường payload quan sát được trong cụm literal của `AiClient`:
     - Định danh & ngữ cảnh: `installId`, `language`, `feature`.
     - Giá trị `feature` quan sát được: `expand` (`expandWords`), `link` / `link2` (`linkGroups`), `analyze` / `analyze2` (`analyzeStory`), `greeting` (`greetings`), `checklist` (`checklist`), `event_draft` (suy luận từ `EventDraftAi`, hoặc dùng trường tương đương).
     - Tham số theo tính năng: `words`, `entries`, `focus`, `existing`, `occasion`, `recipient`, `tone`, `options`.
   - Endpoint báo cáo nội dung: `/report` (`AiClient.report` / `sendReport`).
2. **Xử lý Quota & HTTP Headers (`utf16-full.txt` dòng 90049–90050, 89987–89988)**:
   - Server trả về 2 header: `X-Quota-Used` và `X-Quota-Limit`.
   - Client tính số lượt còn lại (`remaining = limit - used`), hiển thị qua `ai_remaining` (`Còn %1$d lượt hôm nay`) hoặc trả `AiResult.QuotaExceeded` khi hết lượt.
3. **Không có System Prompt trong binary**:
   - Tìm kiếm `utf16-full.txt` và `lunaya-strings.txt` không thấy bất kỳ system prompt tiếng Anh/Việt nào cho OpenAI, không có tên model (`gpt-*`). **Suy luận**: Toàn bộ prompt engineering và khóa OpenAI API được giữ hoàn toàn phía server tại AI Proxy.
4. **QuickNoteSuggester & MemoryAnalyses**:
   - `QuickNoteSuggester$suggest` dùng `compareByDescending` và `thenBy` để xếp hạng từ gợi ý dựa trên danh sách `QuickNoteWords` (tách từ bằng regex `[\s,.;:!?()]+`, dòng 89575).
   - `MemoryAnalyses` có cơ chế `prune()` để dọn dẹp các phân tích cũ (`MemoryAnalyses.$pruneCOROUTINE$2`) và dùng `signature` trong `StoredStory` để kiểm tra cache có còn khớp tập bản ghi hiện tại hay không.

### Chưa rõ
- Ngưỡng số lượt quota tối đa mỗi ngày (`X-Quota-Limit` do server quy định).
- Chi tiết schema JSON đầy đủ của từng endpoint (`expand`, `link2`, `analyze2`, `eventDraft`) và cơ chế phát hiện `Refused` (HTTP status code hay field `refused` trong JSON trả về).
- Thuật toán tính điểm cụ thể của `QuickNoteSuggester.suggest` và ngưỡng `prune()` của `MemoryAnalyses`.

---

## 5. Tích hợp ngoài / nền tảng

### Quan sát
- **AI Proxy Endpoint** (`Info.plist` dòng 144): `LunayaAiUrl` = `https://lunaya-ai-proxy.unfreezehq.workers.dev` (chạy trên Cloudflare Workers).
- **Xác thực & Chống lạm dụng**:
  - Header `Authorization: Bearer <REDACTED>` lấy từ `Info.plist` key `LunayaAiToken` (đã ẩn giá trị bí mật).
  - Header `X-Firebase-AppCheck` (`utf16-full.txt` dòng 89568) lấy token từ `AppCheckSourceImpl` (Swift) qua `LunayaAppCheckProviderFactory` (Firebase AppCheck iOS SDK).
- **Đồng bộ Cloud (`NoteSyncService` / `RemoteNoteStore`)**:
  - Ghi chú `day_note` được mã hóa đầu cuối (E2EE) và đồng bộ lên Firestore (collection `notes`, cursor `notes:` / `notes-full:`, dòng 90579–90580).
- **iOS System Integration**:
  - `OpenQuickNoteIntent` và `WriteMemoryIntent` (AppIntents) mở nhanh màn hình ghi chú/ký ức; `DreamNoteControl` (iOS 18 ControlWidget trong `LunayaWidget.appex`).
  - Nhập liệu giọng nói (`memory_dictate`) sử dụng bộ gõ/nhận diện giọng nói nền tảng iOS.

---

## 6. Câu hỏi mở & đề xuất phân tích sâu

1. **Schema chính xác của `fmt` v1 trong `day_note.format`**: Chuỗi mẫu `{"v":1,"l":[]}` cho thấy `v` là version và `l` là mảng các line/block; cần dịch ngược `NoteFormatKt` / `NoteCodecKt` để xác định key rút gọn của `BlockType` và `InlineSpan`.
2. **Cách phân biệt Ghi chú ngày và Sổ ghi nhanh (Memory) trong `day_note`**: Cần kiểm tra `DayNoteRepository.memories` xem lọc theo `date_key` đặc biệt hay theo prefix `id`.
3. **Chính sách xử lý lỗi AppCheck trên AI Proxy**: Khi `AppCheckTokens.fetchFrom` thất bại (ví dụ simulator hoặc mất mạng), `AiClient` có gửi request không kèm header `X-Firebase-AppCheck` hay trả ngay `AiResult.Unavailable`?
