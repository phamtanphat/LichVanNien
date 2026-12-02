# Gia Phả & Quan Hệ Họ Hàng

## Context & Entry

### Routes & Màn hình (`app.lunaya.calendar.ui.nav.*`, `ui.family`)
| Route / Màn hình | File UI chính | Vai trò |
|---|---|---|
| `FamilyDestination` | `ui.family/FamilyScreen.kt` | Cây gia phả trực quan (Pan/Zoom), quản lý đa cây, thành viên, xưng hô, nhắc giỗ/sinh nhật |
| *(Sub-screen nội bộ)* | `ui.family/FamilyRelationsScreen.kt` | Màn hình quan hệ họ hàng / sơ đồ liên kết |
| *(Thành phần UI)* | `FamilyBrowser.kt`, `FamilyMemberEditor.kt`, `FamilyBulkReminders.kt`, `FamilyExportButton.kt` | Duyệt cây, sửa thành viên, tạo nhắc hàng loạt, xuất PNG/PDF/JSON |

- **Lớp Domain & Data (`app.lunaya.calendar.*`)**:
  - `domain.model`: `FamilyTree`, `FamilyMember`, `FamilyMemberField`, `FamilyRelation`, `FamilySelf`, `FamilyGender`, `FamilyRelationKind`, `FamilyFieldSection`.
  - `domain.usecase`: `Family.kt`, `FamilyKinship.kt`, `FamilyKinshipResolver`, `FamilyKinshipKind`, `FamilyRegion`, `FamilySide`, `FamilyAffinity`, `FamilySortMode`, `LayoutFamilyGraph.kt`, `FamilyGraphLayout`, `FamilyTreeRows.kt`, `FamilyCodec.kt`, `FamilyImport.kt`, `FamilyExportPlan.kt`, `FamilyDebugExport.kt`, `FamilyDebugView`, `FamilyDebugDump`, `FamilyStats.kt`, `FamilyHoSo.kt`, `FamilyMoc.kt`, `FamilyCopy.kt`, `BulkReminders.kt`, `SelfBirthdayCandidate.kt`, `SolarAge.kt`, `SinhNhat.kt`.
  - `data.repository` & `domain.sync`: `FamilyRepository`, `FamilyActions`, `FamilySyncService`, `FamilyBackupAdapter`, `RemoteFamilyStore` (`RemoteFamilyStore_iosKt`).
- **Tích hợp nền tảng & Native Bridges**:
  - `FirestoreBridgeImpl` + `CryptoBridgeImpl` (Swift `iosApp`): Đồng bộ E2EE 5 bảng `family_*` lên Firestore (cursor `family:`).
  - `BackupService`: Sao lưu/khôi phục file `.lunayabackup` qua `FamilyBackupAdapter`.
  - Hệ thống Sự kiện & Lịch iOS: `BulkReminders` ghi vào `EventRepository`, kích hoạt `EventSideEffects` đồng bộ Apple Calendar (`EventKit` / `SystemCalendar_ios.kt`) và lên lịch thông báo (`Notifications_ios.kt` / `AlarmKitBridgeImpl`).
  - `ShareSheet_ios.kt`: Chia sẻ file xuất JSON, PNG, PDF khổ A4.
  - Đồng bộ Hồ sơ cá nhân (`HoSoCuaToi.kt`, `SettingsSectionDestination`): Đối chiếu `family_self` qua `SelfConfirmation` và `DoiChieuHoSo`.

## Workflow & Rules

### 1. Quản lý đa cây, Thành viên & Trường mở rộng
- **Đa cây (`family_tree`)**: Tạo nhiều cây (`family_tree_new`, cây mặc định sinh khi migrate có `id = ''`, tên `Gia phả của tôi`), đổi tên (`family_tree_rename`), nhân bản (`family_tree_clone`: `%1$s (bản sao)`), xóa cây (`family_tree_delete`).
- **Thành viên (`family_member`)**: Họ tên (`name`), tên húy (`birth_name`), tên gọi ở nhà (`home_name`), giới tính, ngày/giờ sinh, cờ đã mất (`deceased`), ngày/giờ mất, nơi thường trú, ghi chú.
- **Trường mở rộng (`family_member_field`)**:
  - Section `PERSONAL` (`family_more_info`): `biography`, `education` (Tiểu học → Tiến sĩ), `occupation`, `hometown`, `hobby`, `personality`, `custom`.
  - Section `FUNERAL` (các mốc tang lễ dựng sẵn): Nhập quan, Phát tang, Đưa tang, An táng, Nơi an táng, Lễ 49 ngày, Lễ 100 ngày, Giỗ đầu, Giỗ hết, Cải táng, Trừ phục — kèm gợi ý ngày theo quy tắc âm lịch (`Tính cả ngày mất` / `Tính từ ngày an táng`, `Đủ tháng âm, tính cả tháng nhuận`, `Tròn ngày, cúng hôm sau`, `Cùng ngày âm`, `Sau ba năm`).

### 2. Ràng buộc toàn vẹn & Chống vòng lặp (`FamilyImport.kt`, `FamilyActions`)
- Kiểm tra ngày hợp lệ: `Ngày mất không thể trước ngày sinh` (`family_invalid_dates`).
- Đồ thị quan hệ (`PARENT`, `PARTNER`): Cấm tạo quan hệ trùng hoặc tạo chu trình (cycle) trên cạnh `PARENT` (`family_invalid_relation`).
- Kiểm tra chặt chẽ trước khi ghi/nhập: từ chối `người không ở cây này`, `người lệch cây`, `id người trùng nhau`, `id quan hệ trùng nhau`, `quan hệ nối hai cây khác nhau`, `quan hệ lệch cây`, `quan hệ trỏ ra ngoài cây`, `"Tôi" không ở cây mới`, `dòng lệch cây`, `dòng trỏ ra ngoài cây`, `cây đã tồn tại`, `không ghi đè cây mặc định`.
- Nhập file JSON (`FamilyFile`): Luôn tạo một **gia phả MỚI**, không trộn vào cây đang mở (`family_import_hint`).

### 3. Suy luận xưng hô, Nhắc lịch & Xuất sơ đồ
- **Suy luận xưng hô (`FamilyKinshipResolver`) & Tuổi thọ (`FamilyAge.kt` @ `0x10219584c..0x102195c50`)**: Tìm đường đi giữa `referenceId` và đích qua `AncestorPath(distance, firstParent, branch)` kết hợp `FamilyAffinity`, `FamilySide`, `elder`, `bloodGender`; ánh xạ sang từ xưng hô theo `FamilyRegion` (`NORTH` / `CENTRAL` / `SOUTH`). Ngưỡng phân biệt `hưởng thọ` vs `hưởng dương` được xác thực tại `0x102195c48` (`cmp w25, #0x3b; b.gt`): **`tuổi >= 60`** (`> 59`) dùng `hưởng thọ` (`family_age_old`), **`tuổi < 60`** dùng `hưởng dương` (`family_age_young`), giới hạn kiểm tra hợp lệ `120` tuổi (`0x78`).
- **Nhắc giỗ & Sinh nhật hàng loạt (`BulkReminders.kt`)**: Giới hạn năm `1900–2199` (`family_birthday_out_of_range`, `family_memorial_out_of_range`). Sinh nhật dùng lịch dương; giỗ lặp hằng năm theo ngày âm ngày mất (`lunar = true`). Hỗ trợ `Tạo mới`, `Cập nhật`, `Áp lại cho nhắc đã có` và xóa nhắc sinh nhật người đã mất (`family_bulk_delete_birthdays`).
- **Xuất sơ đồ & Debug (`FamilyExportPlan.kt`, `FamilyDebugExport.kt`)**: Xuất PNG dạng lưới ô (`FamilyExportTile(x=...)`); nếu vượt ngưỡng báo `FamilyPngTooLarge` và chuyển sang **PDF** khổ A4. Tùy chọn ẩn ngày sinh người còn sống (`family_export_hide_living_birth`), chỉ hiện năm, hiện tuổi, ngày âm ngày mất, xưng hô, thống kê. `FamilyDebugDump` (`format: lunaya-family-debug`) xuất toàn bộ node, `acceptedRelationIds`, `rejectedRelationIds`, `generations`, `view` (`FamilyDebugView`), `visibleNodes`, `allNodes` kể cả bản ghi xóa mềm (`family_debug_warning`).

## Data & State

### 5 Bảng SQLDelight
| Bảng | Khóa chính | Các cột chính & Ràng buộc |
|---|---|---|
| `family_tree` | `id` (`TEXT`) | `name`, `sort_order`, `updated_at`, `deleted` (cây mặc định `id = ''`) |
| `family_member` | `id` (`TEXT`) | `tree_id`, `name`, `birth_name`, `home_name`, `gender` (`DEFAULT 'UNKNOWN'`), `birth_date`, `birth_time`, `death_date`, `death_time`, `deceased` (`DEFAULT 0`), `location`, `notes`, `sort_order`, `updated_at`, `deleted` |
| `family_relation` | `id` (`TEXT`) | `tree_id`, `from_id`, `to_id`, `kind` (`PARENT` / `PARTNER`), `updated_at`, `deleted` |
| `family_self` | `tree_id` (`TEXT`) | `member_id`, `updated_at`, `deleted` |
| `family_member_field` | `id` (`TEXT`) | `member_id`, `tree_id`, `section` (`PERSONAL` / `FUNERAL`), `preset`, `label`, `value`, `date`, `lunar` (`INTEGER DEFAULT 0`), `sort_order`, `updated_at`, `deleted`; index `family_field_member_idx(member_id) WHERE deleted = 0` |

### Enums & DTOs
- `FamilyGender`: `MALE`, `FEMALE`, `UNKNOWN` (mặc định SQL).
- `FamilyRelationKind`: `PARENT`, `PARTNER`.
- `FamilyRegion`: `NORTH`, `CENTRAL`, `SOUTH`.
- `FamilySortMode`: `NAME`, `BIRTH`, `FAMILY` (`Thứ tự gia đình` theo `sort_order`).
- `FamilySide`: `PATERNAL` (nội), `MATERNAL` (ngoại).
- `FamilyAffinity`: `REFERENCE_PARTNER`, `TARGET_PARTNER`.
- `FamilyKinshipKind` (17 giá trị): `SELF`, `GRANDPARENT`, `ANCESTOR`, `CHILD`, `GRANDCHILD`, `DESCENDANT`, `SIBLING`, `COUSIN`, `UNCLE_AUNT`, `NEPHEW_NIECE`, `PARENT_IN_LAW`, `SIBLING_IN_LAW`, `CHILD_IN_LAW`, `UNCLE_AUNT_IN_LAW`, `RELATIVE`, `UNRELATED`, `CO_PARENT_IN_LAW`.
- `FamilyKinship(kind, side, elder, bloodGender, affinity)` và `AncestorPath(distance, firstParent, branch)`.
- `FamilySnapshot(members, relations, trees, selves, fields)` và `FamilyFile(members...)`.

## Open Questions

- **Ngưỡng kích thước `FamilyPngTooLarge`**: Số pixel hoặc số node tối đa khiến `FamilyExportPlan.kt` chuyển từ PNG sang PDF.
- **Bố cục đa thê / tái hôn trong `LayoutFamilyGraph.kt`**: Thuật toán xếp tọa độ `(x, y)` cho cặp vợ chồng và thứ tự nhánh con khi một người có nhiều quan hệ `PARTNER` (theo `sort_order` hay `birth_date`).
- **Tính ngày tang lễ qua tháng nhuận**: Cách `FamilyMemberEditor` xử lý tháng nhuận âm lịch cho các mốc 49 ngày, 100 ngày, Giỗ hết khi chọn `Đủ tháng âm, tính cả tháng nhuận` vs `Cùng ngày âm`.
- **Xung đột `family_self` trên nhiều cây**: Cách `HoSoToi` / `FamilyHoSo.kt` xử lý đồng bộ với `HoSoCuaToi` khi nhiều cây gia phả cùng gắn `family_self` khác nhau.
