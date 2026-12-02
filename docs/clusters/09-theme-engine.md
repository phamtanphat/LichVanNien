# Cụm 9: Hệ Thống Giao Diện Động (Theme DSL Engine), Hình Nền & Tài Nguyên

> **Phạm vi & Phương pháp**: Phân tích tĩnh từ `spec/slots.json`, `spec/slots.v2.json`, `spec/theme-rules.json`, `spec/builtin-index.json`, các tệp `spec/builtin/*.json`, `background_catalog.json`, `utf16-full.txt`, `objc-shared-classes.txt`. Tách bạch rõ **Quan sát**, **Suy luận** và **Chưa rõ**.

---

## 1. Tóm tắt nghiệp vụ

**Quan sát**: Cụm 9 là bộ máy giao diện hướng dữ liệu (Data-Driven Theme DSL) điều khiển toàn bộ tờ lịch ngày (`TodayScreen`), hình nền và biểu tượng ứng dụng:
1. **Kho 49 giao diện dựng sẵn (`ThemeGalleryDestination`)**: Gồm các theme thuần bảng màu (kế thừa qua `basedOn`) và các theme có bố cục tùy biến riêng (`buu-thiep`, `giay-cu`, `do-tet`...), hỗ trợ chế độ sáng/tối (`isDark`, `darkVariant`) và tự động chọn theme mặc định khớp màu vỏ máy (`builtin-index.json` mục `devices`).
2. **Tùy biến giao diện (`ThemeCustomizeDestination`)**: Đổi màu sắc, font chữ (11 font), họa tiết nền (5 pattern), hiệu ứng giấy cũ (`grainAlpha`, `stainAlpha`, `inkBleed`, `tornEdge`), hoặc dùng hình nền cá nhân/hình nền ngày lễ.
3. **Theme Studio / Trình biên tập lưới (`ThemeEditorDestination`)**: Cho phép kéo-thả, đổi kích thước (`colSpan`, `rowSpan`) và căn chỉnh 15 loại khối nội dung trên lưới 12×24 (`GridEditor.kt`, `slots.v2.json`).
4. **Tự động đổi giao diện theo dịp lễ (`OccasionTheme`)**: Tự chuyển theme khi đến ngày lễ (`AutoOccasionSwitch`, `OccasionThemeStep`) và lưu lại theme trước đó (`ThemeBeforeOccasion`) để khôi phục sau lễ.
5. **Nhập/Xuất gói giao diện (`.lunayatheme`)**: Hỗ trợ mở file `.lunayatheme` (ZIP) hoặc JSON trần từ bên ngoài (`lunaya-import.lunayatheme`, `ThemeArchive`), kèm kiểm định bảo mật và tương phản màu WCAG.
6. **Hình nền & Biểu tượng ứng dụng**: Quản lý 1.524 hình nền từ xa (`background_catalog.json`) + 87 hình nền đóng gói sẵn; đổi 13+ biểu tượng ứng dụng thay thế trên iOS (`AppIconAlt`) và bộ icon con giáp (`ZodiacIconStyles`).

---

## 2. Kiến trúc kỹ thuật

### 2.1. Packages & Thành phần chính
**Quan sát** từ `objc-shared-classes.txt` và `app-logic.md`:
- **Core Theme Engine (`core.theme`)**: `ThemeDto.kt`, `ThemeRules`, `ThemeValidator.kt`, `ThemeResolver`, `ThemeMapping.kt`, `ThemeArchive`, `OkLab.kt` (tính toán không gian màu Oklab/tương phản), `GridLayout.kt`, `GridMigration.kt` (nâng cấp bố cục v1 → v2).
- **Data & Stores**: `ThemeRepository.kt`, `InstalledThemeStore`, `ResolvedThemeStore`, `ThemeBackupTable`, `BackgroundCatalog.kt`, `RemoteBackgrounds.kt`, `StoreBackgrounds`, `DownloadGate`.
- **UI & Rendering (`ui.theme`, `ui.theme.editor`)**: `LunayaTheme.kt`, `ThemeGalleryScreen.kt`, `ThemeCustomizeScreen.kt`, `ThemeEditorScreen.kt`, `GridEditor.kt`, `PaperTexture.kt`, `TornPaper.kt`, `DecorFrame.kt`, `DecorGlyph.kt`, `AppIconAlt_ios.kt`.

### 2.2. Luồng giải mã & kiểm định Theme

```mermaid
flowchart LR
    SRC["Builtin JSON (49) / .lunayatheme ZIP / Draft"] --> ARCH["ThemeArchive.readZip (Chống Zip Bomb)"]
    ARCH --> VAL["ThemeValidator (theme-rules.json + slots.v2.json)"]
    VAL -->|"Hợp lệ / Kẹp giá trị (Clamps)"| RES["ThemeResolver (Kế thừa basedOn + OkLab)"]
    RES --> STORE["ResolvedThemeStore / LunayaTheme"]
    STORE -->|"v1 → v2"| MIG["GridMigration"]
    MIG --> UI["TodayScreen / LayoutRenderer / GridEditor"]
```

---

## 3. Mô hình dữ liệu

### 3.1. `spec/slots.v2.json` (`formatVersion: 2`)
**Quan sát**:
- **Hệ lưới (`grid`)**: `cols = 12`, `maxRows = 24`, `maxComponents = 12`, `rowMinHeightDp = 16`.
  - **Ô cấm (`forbidden`)**: `{ col: 0, row: 0, colSpan: 2, rowSpan: 2 }` (vùng nút menu `☰`) và `{ col: 10, row: 0, colSpan: 2, rowSpan: 2 }` (vùng nút chia sẻ `↑`). Ghi chú trong file giải thích 2 nút nằm ngoài cây theme ở `y = 12..52 dp`, vắt qua 2 hàng đầu nên cấm đặt khối đè lên.
- **Thiết bị đích (`targets`)**:
  - `phone`: `canvasMaxDp = 560`.
  - `tablet`: `canvasMaxDp = null` (tràn ngang pane nếu theme khai báo `layout.tablet`; nếu không khai báo vẫn giữ `560 dp`).
- **15 loại thành phần (`components`)**: `day-number`, `weekday`, `month-year`, `lunar-date`, `lunar-day-number`, `can-chi`, `holiday-banner`, `solar-term`, `good-hours`, `quote`, `event-list`, `task-list`, `image`, `divider`, `spacer`.
- **11 Font chữ (`fonts`)**: `be-vietnam-pro`, `playfair-display`, `bitter`, `dancing-script`, `josefin-sans`, `lora`, `montserrat`, `quicksand`, `prata`, `charm`, `pacifico`.
- **11 Color Tokens**: `paper`, `paperShade`, `ink`, `inkFaint`, `vermilion`, `seal`, `jade`, `gold`, `divider`, `surface`, `onSurface`.
- **5 Họa tiết (`patterns`)**: `hoi-van`, `song-nuoc`, `tram-cham`, `mat-vai`, `hoa-thi`.

### 3.2. `spec/theme-rules.json` (`formatVersion: 1`)
**Quan sát**: File luật dùng chung giữa app (Kotlin) và web editor (JS):
- **Giới hạn & Bảo mật gói `.lunayatheme` (`limits`)**:
  - `fileBytes = 2,097,152` (2 MB), `archiveBytes = 2,097,152` (2 MB), `archiveUncompressedBytes = 8,388,608` (8 MB), `archiveMaxEntries = 8`, `archiveMaxEntryBytes = 4,194,304` (4 MB), `manifestBytes = 262,144` (256 KB), `maxImages = 2`, `jsonMaxDepth = 32`.
  - Regex chống Path Traversal: `archiveEntryNamePattern = "^(theme\\.json|assets/[a-z0-9._-]{1,64})$"`.
- **Khoảng kẹp (`clamps`)**: App **tự kẹp (clamp)** giá trị vượt biên thay vì từ chối (kèm cảnh báo `WARN_VALUE_CLAMPED`):
  - `typography.scale.dayNumber` & `body`: `[0.7, 1.4]`
  - `texture.grainAlpha` & `stainAlpha`: `[0.0, 0.25]`; `inkBleed`: `[0.0, 1.0]`
  - `texture.patternAlpha`: `[0.0, 0.12]`; `patternScale`: `[0.5, 2.5]`
  - `shapes.cornerRadius`: `[0, 24]`; `borderWidth` & `dividerWidth`: `[0, 4]`
  - `component.style.scale`: `[0.7, 1.4]`; `opacity`: `[0.2, 1.0]`
- **Tương phản WCAG (`contrast`)**: `pass = 4.5` (`WARN_CONTRAST_LOW` nếu dưới 4.5:1), `warn = 3.0` (`WARN_CONTRAST_VERY_LOW` nếu dưới 3.0:1).
- **33 Mã lỗi/cảnh báo (`errorCodes`)**: Bao gồm các lỗi lưới v2 (`ERR_GRID_MISSING_POSITION`, `ERR_GRID_FORBIDDEN_CELL`, `ERR_GRID_OVERLAP`, `ERR_GRID_TABLET_ONLY`, `ERR_GRID_IMAGE_TEXT_LOW` — khối chữ nằm dưới dải `10/24` chiều cao ảnh).

### 3.3. `spec/builtin-index.json` & `background_catalog.json`
- **`builtin-index.json`**: Liệt kê **49 theme** dựng sẵn và bảng **`devices`** ánh xạ model phần cứng (iPhone 14 Pro → iPhone 18 Pro, Galaxy S25/S26 Ultra, Pixel 10/11 Pro, Vivo X300, Xiaomi 17 Ultra, Oppo Find X9, Huawei Pura 80 Pro) sang theme màu tương ứng (ví dụ `iPhone 16 Pro` → `palette-cat-titan`, `iPhone 17 Pro` → `palette-cam-vu-tru` / `palette-xanh-tham`).
- **`background_catalog.json`**: `version = 1`, `baseUrl = "https://art.vanvolabs.com/v1/bg/"`, chứa **1.524 mục** ảnh `.webp` đánh index theo `<category>/<slug>` với hash `sha256` và `bytes`.

---

## 4. Luật nghiệp vụ & thuật toán quan sát được

1. **Kế thừa Theme (`basedOn`)** — **Quan sát** (`do-tet.json`, `buu-thiep-dem.json`):
   - Một theme có thể chỉ định `"basedOn": "giay-cu"` hoặc `"buu-thiep"` và chỉ ghi đè `colors` hoặc `texture`, không cần khai báo lại toàn bộ `layout`.
2. **Bảo vệ giải nén Zip (`.lunayatheme`)** — **Quan sát** (`theme-rules.json`):
   - `ERR_ARCHIVE_ENTRY_TOO_LARGE`: *"Một mục giải nén vượt trần (chặn khi đọc, không tin cỡ khai trong zip)"* — khẳng định `ThemeArchive.readZip` đếm byte thực tế trong luồng đọc để chống zip bomb giả mạo header.
3. **Biểu tượng ứng dụng thay thế (`AppIconAlt`)** — **Quan sát** (`utf16-full.txt` dòng 95285–95345):
   - Ít nhất 13 icon thay thế được tham chiếu qua `IosAppIconAlt`: `AppIcon-do-man`, `cam-vu-tru`, `xanh-tham`, `bang-song`, `cat-titan`, `titan-lam`, `titan-moc`, `tim-tham`, `lam-suong`, `luc-tung`, `lam-dai-duong`, `luc-dem`, `xanh-ngoc-bich` (khớp với tên các bảng màu thiết bị).

---

## 5. Tích hợp ngoài / nền tảng

- **Remote Config (`https://vanvolabs.com/lunaya/config`)**: **Quan sát** trong `utf16-full.txt` dòng 86248. **Suy luận**: Dùng để kiểm tra phiên bản mới (`KiemBanMoi.kt`) hoặc cấu hình tải tài nguyên từ xa qua `DownloadGate`.
- **CDN Hình nền (`https://art.vanvolabs.com/v1/bg/`)**: Phục vụ 1.524 hình nền từ `background_catalog.json` (`ThemeDownload_ios.kt`).
- **iOS Alternate Icons (`UIApplication.setAlternateIconName`)**: Thực thi qua `IosAppIconAlt` (`AppIconAlt_ios.kt`).
- **Deep Link & Document Import**: Hỗ trợ mở tệp `.lunayatheme` từ Files/AirDrop (`incoming.lunayatheme`) và Quick Action `RESET_THEME` để khôi phục giao diện mặc định khi theme lỗi.

---

## 6. Câu hỏi mở & đề xuất phân tích sâu

1. **Cấu trúc JSON trả về từ `https://vanvolabs.com/lunaya/config`**: Xác định các khóa cấu hình từ xa (tắt/bật tính năng, catalog URL động hay thông báo cập nhật).
2. **Thuật toán `OkLab.kt` & `ThemeResolver`**: Kiểm tra cách `ThemeResolver` tự sinh màu `paperShade`/`divider` nếu theme thiếu token, và công thức tính độ chói tương đối WCAG trong `OkLab`.
3. **Cơ chế `OccasionThemeStep`**: Xác định danh sách đầy đủ các ngày lễ kích hoạt tự động đổi theme và thời điểm chuyển về `ThemeBeforeOccasion`.
