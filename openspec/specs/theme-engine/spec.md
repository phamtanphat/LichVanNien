# Hệ Thống Giao Diện Động, Hình Nền & Tài Nguyên (`theme-engine`)

## Context & Entry

Phân hệ Theme Engine (`app.lunaya.lichviet` v1.0.16) là bộ máy giao diện hướng dữ liệu (Data-Driven Theme DSL) điều khiển toàn bộ tờ lịch ngày (`TodayScreen.kt`, `LayoutRenderer.kt`), kho hình nền và biểu tượng ứng dụng thay thế.

### Routes (`app.lunaya.calendar.ui.nav.*`) & UI Screens
- `ThemeGalleryDestination` → `ui.theme/ThemeGalleryScreen.kt`: Kho 49 giao diện dựng sẵn + giao diện người dùng cài đặt (hỗ trợ sáng/tối `isDark`, `darkVariant`, và tự chọn theme khớp màu vỏ máy).
- `ThemeCustomizeDestination` → `ui.theme/ThemeCustomizeScreen.kt`: Tùy biến giao diện hiện tại (`ThemeCustomization.kt`: màu sắc, 11 font chữ, 5 họa tiết nền, hiệu ứng giấy cũ, hình nền cá nhân/ngày lễ).
- `ThemeEditorDestination` → `ui.theme.editor/ThemeEditorScreen.kt` (`ThemeEditorHost.kt`, `GridEditor.kt`): Trình biên tập bố cục lưới 12×24 (Theme Studio) cho phép kéo-thả, đổi kích thước (`colSpan`, `rowSpan`) và căn chỉnh 15 loại khối nội dung.
- `DailyBackgroundGalleryDestination` → `ui.settings/DailyBackgroundGallery.kt`: Bộ sưu tập hình nền theo ngày (`DailyBackground.kt`, `HolidayBackground.kt`, `UserBackground.kt`, `RemoteBackgrounds.kt`, `StoreBackgrounds`).

### Tích hợp nền tảng, Deep Links & Endpoints
- **Remote Config**: `https://vanvolabs.com/lunaya/config` — kiểm tra phiên bản mới (`KiemBanMoi.kt`) và điều phối tải tài nguyên qua `DownloadGate` / `ToolArtDownloads`.
- **CDN Hình nền**: `https://art.vanvolabs.com/v1/bg/` — phục vụ 1.524 hình nền `.webp` từ `background_catalog.json` (`ThemeDownload.kt`, `ThemeDownload_ios.kt`).
- **iOS Alternate Icons**: `AppIconAlt_ios.kt` (`IosAppIconAlt` → `UIApplication.setAlternateIconName`) hỗ trợ 13+ biểu tượng thay thế: `AppIcon-do-man`, `cam-vu-tru`, `xanh-tham`, `bang-song`, `cat-titan`, `titan-lam`, `titan-moc`, `tim-tham`, `lam-suong`, `luc-tung`, `lam-dai-duong`, `luc-dem`, `xanh-ngoc-bich` (khớp bảng màu thiết bị).
- **Deep Links & Launch Actions (`LaunchActionBridge.kt`)**: `lunaya://theme`, `lunaya://import`, `IMPORT_THEME` (nhập gói `.lunayatheme` từ Files/AirDrop qua `incoming.lunayatheme` / `lunaya-import.lunayatheme`), và `RESET_THEME` (Quick Action khôi phục giao diện mặc định khi theme lỗi).

## Workflow & Rules

### 1. Giải mã, Kiểm định & Kế thừa Theme (`core.theme`)
- **Kế thừa (`basedOn`)**: Theme có thể khai báo `"basedOn": "<id>"` (vd: `do-tet.json` → `giay-cu`, `buu-thiep-dem.json` → `buu-thiep`) để chỉ ghi đè `colors` hoặc `texture` mà không cần lặp lại toàn bộ `layout`.
- **Chống Zip Bomb (`ThemeArchive.readZip`)**: Đếm số byte thực tế trong luồng đọc khi giải nén `.lunayatheme` thay vì tin kích thước khai báo trong header ZIP (`ERR_ARCHIVE_ENTRY_TOO_LARGE`).
- **Chuẩn hóa & Kẹp giá trị (`ThemeValidator.kt`, `theme-rules.json`)**: Thay vì từ chối theme vượt biên cấu hình nhẹ, app tự động kẹp giá trị (`clamps`) và phát cảnh báo `WARN_VALUE_CLAMPED`:
  - `typography.scale.dayNumber` & `body`: `[0.7, 1.4]`
  - `texture.grainAlpha` & `stainAlpha`: `[0.0, 0.25]`; `inkBleed`: `[0.0, 1.0]`
  - `texture.patternAlpha`: `[0.0, 0.12]`; `patternScale`: `[0.5, 2.5]`
  - `shapes.cornerRadius`: `[0, 24]`; `borderWidth` & `dividerWidth`: `[0, 4]`
  - `component.style.scale`: `[0.7, 1.4]`; `opacity`: `[0.2, 1.0]`
- **Kiểm định tương phản WCAG (`OkLab.kt`)**: Ngưỡng đạt `pass = 4.5` (dưới 4.5:1 → `WARN_CONTRAST_LOW`), ngưỡng cảnh báo nặng `warn = 3.0` (dưới 3.0:1 → `WARN_CONTRAST_VERY_LOW`).
- **Giải mã & Di trú (`ThemeResolver`, `ThemeMapping.kt`, `GridLayout.kt`, `GridMigration.kt`)**: Nâng cấp bố cục v1 → v2 và lưu vào `ResolvedThemeStore` để `LunayaTheme.kt` (`PaperTexture.kt`, `TornPaper.kt`, `DecorFrame.kt`, `DecorGlyph.kt`) render.

### 2. Ràng buộc Lưới & Tự động đổi Theme dịp lễ
- **Ô cấm (`forbidden`)**: `{ col: 0, row: 0, colSpan: 2, rowSpan: 2 }` (nút menu `☰`) và `{ col: 10, row: 0, colSpan: 2, rowSpan: 2 }` (nút chia sẻ `↑`) vì 2 nút nằm ngoài cây theme ở `y = 12..52 dp`.
- **Tự động đổi theo lễ (`OccasionTheme.kt`)**: `AutoOccasionSwitch` / `OccasionThemeStep` tự chuyển theme khi đến ngày lễ và lưu `ThemeBeforeOccasion` để khôi phục sau lễ.

## Data & State

### Đặc tả Lưới & Thành phần (`spec/slots.json`, `spec/slots.v2.json` — `formatVersion: 2`)
- **Hệ lưới (`grid`)**: `cols = 12`, `maxRows = 24`, `maxComponents = 12`, `rowMinHeightDp = 16`.
- **Targets**: `phone` (`canvasMaxDp = 560`), `tablet` (`canvasMaxDp = null`, tràn ngang pane nếu khai báo `layout.tablet`; mặc định giữ `560 dp`).
- **15 Components**: `day-number`, `weekday`, `month-year`, `lunar-date`, `lunar-day-number`, `can-chi`, `holiday-banner`, `solar-term`, `good-hours`, `quote`, `event-list`, `task-list`, `image`, `divider`, `spacer`.
- **11 Fonts**: `be-vietnam-pro`, `playfair-display`, `bitter`, `dancing-script`, `josefin-sans`, `lora`, `montserrat`, `quicksand`, `prata`, `charm`, `pacifico`.
- **11 Color Tokens**: `paper`, `paperShade`, `ink`, `inkFaint`, `vermilion`, `seal`, `jade`, `gold`, `divider`, `surface`, `onSurface`.
- **5 Patterns**: `hoi-van`, `song-nuoc`, `tram-cham`, `mat-vai`, `hoa-thi`.

### Luật kiểm định (`spec/theme-rules.json` — `formatVersion: 1`)
- **Giới hạn gói `.lunayatheme` (`limits`)**: `fileBytes = 2,097,152` (2 MB), `archiveBytes = 2,097,152` (2 MB), `archiveUncompressedBytes = 8,388,608` (8 MB), `archiveMaxEntries = 8`, `archiveMaxEntryBytes = 4,194,304` (4 MB), `manifestBytes = 262,144` (256 KB), `maxImages = 2`, `jsonMaxDepth = 32`.
- **Chống Path Traversal**: `archiveEntryNamePattern = "^(theme\\.json|assets/[a-z0-9._-]{1,64})$"`.
- **33 Mã lỗi/cảnh báo (`errorCodes`)**: Bao gồm `ERR_ARCHIVE_ENTRY_TOO_LARGE`, `WARN_VALUE_CLAMPED`, `WARN_CONTRAST_LOW`, `WARN_CONTRAST_VERY_LOW`, `ERR_GRID_MISSING_POSITION`, `ERR_GRID_FORBIDDEN_CELL`, `ERR_GRID_OVERLAP`, `ERR_GRID_TABLET_ONLY`, `ERR_GRID_IMAGE_TEXT_LOW` (khối chữ nằm dưới dải `10/24` chiều cao ảnh).

### Danh mục Builtin, Hình nền & Lưu trữ
- **`spec/builtin-index.json`**: **49 theme** dựng sẵn (`spec/builtin/*.json`) và bảng **`devices`** ánh xạ model phần cứng (iPhone 14 Pro → iPhone 18 Pro, Galaxy S25/S26 Ultra, Pixel 10/11 Pro, Vivo X300, Xiaomi 17 Ultra, Oppo Find X9, Huawei Pura 80 Pro) sang theme màu mặc định (`OsDefaultTheme.kt`, vd: `iPhone 16 Pro` → `palette-cat-titan`, `iPhone 17 Pro` → `palette-cam-vu-tru` / `palette-xanh-tham`).
- **`background_catalog.json`**: `version: 1`, `baseUrl: "https://art.vanvolabs.com/v1/bg/"`, **1.524 mục** ảnh `.webp` đánh index theo `<category>/<slug>` (`sha256`, `bytes`), cộng **87 hình nền** đóng gói sẵn (`BackgroundCatalog.kt`).
- **Stores & Backup**: `ThemeDto.kt`, `ThemeRepository.kt`, `InstalledThemeStore`, `ResolvedThemeStore`, `ThemeBackupTable`, `ZodiacIconStyles.kt`, `ZodiacRaster.kt`.

## Open Questions

1. **Cấu trúc JSON của `https://vanvolabs.com/lunaya/config`** *(cần kiểm tra runtime/dịch ngược)*: Chưa rõ các khóa cấu hình từ xa (bật/tắt tính năng, catalog URL động, ngưỡng `KiemBanMoi.kt`).
2. **Thuật toán `OkLab.kt` & `ThemeResolver`** *(cần dịch ngược)*: Chưa rõ quy tắc tự sinh token màu thiếu (như `paperShade`, `divider`) từ màu gốc và công thức tính độ chói tương đối WCAG trong không gian Oklab.
3. **Danh sách dịp lễ trong `OccasionThemeStep`** *(cần dịch ngược)*: Chưa xác định đầy đủ các ngày lễ kích hoạt tự động đổi theme và thời điểm chính xác để khôi phục `ThemeBeforeOccasion`.
