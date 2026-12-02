# Cụm 5: Gia Phả & Quan Hệ Họ Hàng

> **Phạm vi & Phương pháp**: Phân tích tĩnh dựa trên `sql.txt`, `strings-vi-family.tsv` (317 chuỗi), `utf16-full.txt`, `symbols-by-package.md` và `objc-shared-classes.txt`. Phân tách rõ **Quan sát**, **Suy luận** và **Chưa rõ**.

---

## 1. Tóm tắt nghiệp vụ

### Quan sát
1. **Đa cây gia phả (`family_tree`)**:
   - Người dùng có thể tạo nhiều cây gia phả riêng biệt (`family_tree_new`, mặc định `Gia phả của tôi`), đổi tên (`family_tree_rename`), nhân bản (`family_tree_clone`: `%1$s (bản sao)`), và xóa cây (`family_tree_delete`).
2. **Quản lý thành viên & Trường thông tin mở rộng (`family_member`, `family_member_field`)**:
   - Mỗi thành viên có: Họ tên (`name`), Tên húy (`birth_name`), Tên gọi ở nhà (`home_name`), Giới tính (`gender`: Nam / Nữ / Chưa rõ), Ngày & Giờ sinh (`birth_date`, `birth_time`), Cờ đã mất (`deceased`), Ngày & Giờ mất (`death_date`, `death_time`), Nơi thường trú (`location`), Ghi chú (`notes`).
   - Hỗ trợ **Thông tin thêm** (`family_more_info`, section `PERSONAL`) với các mục dựng sẵn: Tiểu sử (`biography`), Trình độ học vấn (`education`: Tiểu học → Tiến sĩ), Nghề nghiệp (`occupation`), Quê quán (`hometown`), Sở thích (`hobby`), Tính cách (`personality`), và Mục khác (`custom`).
   - Hỗ trợ **Mục Tang lễ** (section `FUNERAL`, 10 mốc dựng sẵn): Nhập quan, Phát tang, Đưa tang, An táng, Nơi an táng, Lễ 49 ngày, Lễ 100 ngày, Giỗ đầu, Giỗ hết, Cải táng, Trừ phục — kèm gợi ý tính ngày tự động theo lịch âm.
3. **Đồ thị quan hệ & Chống vòng lặp (`family_relation`)**:
   - Hỗ trợ 2 loại quan hệ: Cha/Mẹ–Con (`PARENT`) và Vợ/Chồng (`PARTNER`).
   - Cấm tạo quan hệ trùng hoặc tạo vòng tổ tiên (`family_invalid_relation`: `Quan hệ này đã có hoặc tạo vòng tổ tiên.`).
   - Có thể chọn **Người làm mốc** (`reference`) để suy luận cách xưng hô tự động với mọi người trong cây, và chọn **Tôi trong gia phả này** (`family_self`) để đồng bộ ngày sinh/giới tính với Hồ sơ cá nhân ở Cài đặt (`SelfConfirmation`, `DoiChieuHoSo`).
4. **Xưng hô theo 3 vùng miền (`FamilyRegion`)**:
   - Hỗ trợ tùy chọn cách gọi theo vùng **Bắc** (`NORTH`), **Trung** (`CENTRAL`), **Nam** (`SOUTH`) — ví dụ: `Bố`/`Ba`/`Cha`, `Mẹ`/`Má`/`Mẹ (mạ)`, `Cô`/`Cô (o)`, `Chú`/`Chú (dượng)`.
5. **Nhắc giỗ & Sinh nhật hàng loạt (`BulkReminders`)**:
   - Tạo/cập nhật/áp lại hàng loạt sự kiện nhắc **Sinh nhật** (theo lịch dương) và **Giỗ** (lặp hằng năm theo ngày âm của ngày mất) cho cả cây gia phả.
   - Hỗ trợ giới hạn năm `1900–2199` (`family_birthday_out_of_range`, `family_memorial_out_of_range`) và tự động dọn nhắc sinh nhật nếu người đó được đánh dấu đã mất (`family_bulk_delete_birthdays`).
6. **Xuất & Nhập gia phả**:
   - Xuất ảnh sơ đồ **PNG** (dạng lưới tile `FamilyExportTile`; nếu cây quá lớn báo `FamilyPngTooLarge` và chuyển sang xuất **PDF** khổ A4), tùy chọn ẩn ngày sinh người còn sống (`family_export_hide_living_birth`), chỉ hiện năm, hiện tuổi, ngày âm của ngày mất, xưng hô, thống kê.
   - Xuất/Nhập file **JSON** (`FamilyFile`, `FamilyDebugExport`): Khi nhập luôn tạo một **gia phả MỚI**, không trộn vào cây đang mở (`family_import_hint`).

---

## 2. Kiến trúc kỹ thuật

### Quan sát
- **Packages & Files chính** (`symbols-by-package.md`, `objc-shared-classes.txt`, `app-logic.md`):
  - `domain.model`: `FamilyTree`, `FamilyMember`, `FamilyMemberField`, `FamilyRelation`, `FamilySelf`, `FamilyGender`, `FamilyRelationKind`, `FamilyFieldSection`.
  - `domain.usecase`: `FamilyKinship`, `FamilyKinshipResolver`, `FamilyKinshipKind`, `FamilyRegion`, `FamilySide`, `FamilyAffinity`, `FamilySortMode`, `LayoutFamilyGraph.kt`, `FamilyGraphLayout`, `FamilyTreeRows.kt`, `FamilyCodec.kt`, `FamilyImport.kt`, `FamilyExportPlan.kt`, `FamilyDebugExport.kt`, `FamilyDebugView`, `FamilyDebugDump`, `FamilyStats.kt`, `FamilyHoSo.kt`, `FamilyMoc.kt`, `FamilyCopy.kt`, `BulkReminders.kt`, `SelfBirthdayCandidate.kt`, `SolarAge.kt`, `SinhNhat.kt`.
  - `data.repository` & `domain.sync`: `FamilyRepository`, `FamilyActions`, `FamilySyncService`, `FamilyBackupAdapter`, `RemoteFamilyStore` (`RemoteFamilyStore_iosKt`).
  - `ui.family`: `FamilyScreen.kt`, `FamilyRelationsScreen.kt`, `FamilyBrowser.kt`, `FamilyMemberEditor.kt`, `FamilyBulkReminders.kt`, `FamilyExportButton.kt`.

```mermaid
flowchart TD
    UI["FamilyScreen / FamilyRelationsScreen"] --> Actions["FamilyActions + FamilyRepository"]
    Actions --> DB["SQLDelight (5 bảng family_*)"]
    UI --> Layout["LayoutFamilyGraph (Sơ đồ cây + Pan/Zoom)"]
    UI --> Kin["FamilyKinshipResolver (BFS/DFS + FamilyRegion)"]
    UI --> Bulk["FamilyBulkReminders -> EventRepository"]
    UI --> Export["FamilyExportPlan (PNG Tiles / PDF A4 / JSON)"]
    DB --> Sync["FamilySyncService (E2EE)"] --> FS["RemoteFamilyStore (Firestore)"]
```

---

## 3. Mô hình dữ liệu

### 3.1. Các bảng SQLDelight (`sql.txt` dòng 1073–1138)

| Bảng | Khóa chính | Các cột chính & Ý nghĩa |
|---|---|---|
| `family_tree` | `id` (`TEXT`) | `name`, `sort_order`, `updated_at`, `deleted`. Cây mặc định sinh khi migrate có `id = ''`. |
| `family_member` | `id` (`TEXT`) | `tree_id`, `name`, `birth_name`, `home_name`, `gender` (`DEFAULT 'UNKNOWN'`), `birth_date`, `birth_time`, `death_date`, `death_time`, `deceased` (`DEFAULT 0`), `location`, `notes`, `sort_order`, `updated_at`, `deleted`. |
| `family_relation` | `id` (`TEXT`) | `tree_id`, `from_id`, `to_id`, `kind` (`PARENT` / `PARTNER`), `updated_at`, `deleted`. |
| `family_self` | `tree_id` (`TEXT`) | `member_id`, `updated_at`, `deleted`. Lưu thành viên được đánh dấu là "Tôi" trên từng cây. |
| `family_member_field` | `id` (`TEXT`) | `member_id`, `tree_id`, `section` (`PERSONAL` / `FUNERAL`), `preset`, `label`, `value`, `date`, `lunar` (`INTEGER DEFAULT 0`), `sort_order`, `updated_at`, `deleted`. Index: `family_field_member_idx(member_id) WHERE deleted = 0`. |

### 3.2. Enums & DTOs quan sát được (`utf16-full.txt` dòng 90266–90282, 91382–91475)
- `FamilyGender`: `MALE`, `FEMALE`, `UNKNOWN` (mặc định SQL).
- `FamilyRelationKind`: `PARENT`, `PARTNER`.
- `FamilyRegion`: `NORTH`, `CENTRAL`, `SOUTH`.
- `FamilySortMode`: `NAME`, `BIRTH`, `FAMILY` (`Thứ tự gia đình` theo `sort_order`).
- `FamilySide`: `PATERNAL` (nội), `MATERNAL` (ngoại).
- `FamilyAffinity`: `REFERENCE_PARTNER`, `TARGET_PARTNER` (quan hệ thông qua vợ/chồng của người mốc hoặc người đích).
- `FamilyKinshipKind` (17 giá trị): `SELF`, `GRANDPARENT`, `ANCESTOR`, `CHILD`, `GRANDCHILD`, `DESCENDANT`, `SIBLING`, `COUSIN`, `UNCLE_AUNT`, `NEPHEW_NIECE`, `PARENT_IN_LAW`, `SIBLING_IN_LAW`, `CHILD_IN_LAW`, `UNCLE_AUNT_IN_LAW`, `RELATIVE`, `UNRELATED`, `CO_PARENT_IN_LAW` (`Sui gia`).
- `FamilyKinship(kind=, side=, elder=, bloodGender=, affinity=)` + `AncestorPath(distance=, firstParent=, branch=)`.
- `FamilySnapshot(members=, relations=, trees=, selves=, fields=)` (dòng 89603) và `FamilyFile(members=...)` (dòng 91435).

---

## 4. Luật nghiệp vụ & thuật toán quan sát được

### Quan sát
1. **Ràng buộc toàn vẹn khi sửa/nhập cây (`utf16-full.txt` dòng 89608–89629)**:
   - Kiểm tra chặt chẽ trước khi ghi: `người không ở cây này`, `người lệch cây`, `id người trùng nhau`, `id quan hệ trùng nhau`, `quan hệ nối hai cây khác nhau`, `quan hệ lệch cây`, `quan hệ trỏ ra ngoài cây`, `"Tôi" không ở cây mới`, `dòng lệch cây`, `dòng trỏ ra ngoài cây`, `cây đã tồn tại`, `không ghi đè cây mặc định`.
   - Kiểm tra ngày hợp lệ: `Ngày mất không thể trước ngày sinh` (`family_invalid_dates`).
   - Kiểm tra đồ thị tổ tiên: không cho phép quan hệ trùng hoặc tạo chu trình (cycle) trên cạnh `PARENT`.
2. **Thuật toán suy luận xưng hô (`FamilyKinshipResolver`)**:
   - Tìm đường đi giữa `referenceId` (người mốc) và đích qua huyết thống (`AncestorPath(distance=, firstParent=, branch=)`) kết hợp `FamilyAffinity` (`REFERENCE_PARTNER` / `TARGET_PARTNER`), `FamilySide` (`PATERNAL` / `MATERNAL`), `elder` (lớn/nhỏ tuổi hơn) và `bloodGender`.
   - Map `FamilyKinship` sang từ xưng hô tiếng Việt tùy biến theo `FamilyRegion` (`NORTH` / `CENTRAL` / `SOUTH`).
   - Tính tuổi: `hưởng thọ` (`family_age_old`) vs `hưởng dương` (`family_age_young`) cho người đã mất.
3. **Nhắc giỗ & Sinh nhật (`BulkReminders`)**:
   - Giới hạn năm dương/âm hợp lệ: `1900–2199`.
   - Giỗ lặp theo ngày âm của ngày mất (`lunar = true`).
   - Hỗ trợ chế độ `Tạo mới`, `Cập nhật`, `Áp lại cho nhắc đã có` (ghi đè ngày, kiểu lặp và giờ nhắc) và xóa nhắc sinh nhật của người đã mất.
4. **Gợi ý ngày lễ tang (`strings-vi-family.tsv` dòng 218–223)**:
   - Cung cấp các quy tắc gợi ý ngày cho mục `FUNERAL`: `Tính cả ngày mất` / `Tính từ ngày an táng`, `Đủ tháng âm, tính cả tháng nhuận`, `Tròn ngày, cúng hôm sau`, `Cùng ngày âm`, `Sau ba năm` (cho 49 ngày, 100 ngày, Giỗ đầu, Giỗ hết).
5. **Xuất ảnh & Debug**:
   - Xuất ảnh PNG theo từng ô (`FamilyExportTile(x=...)`); nếu vượt ngưỡng kích thước cho phép sẽ báo lỗi `FamilyPngTooLarge` (`Cây quá lớn để xuất PNG. Hãy xuất PDF.`).
   - `FamilyDebugDump` (`format: lunaya-family-debug`) xuất toàn bộ node, `acceptedRelationIds`, `rejectedRelationIds`, `generations`, `view` (`FamilyDebugView`), `visibleNodes`, `allNodes` kể cả bản ghi đã xóa mềm (`family_debug_warning`).

### Chưa rõ
- Ngưỡng tuổi cụ thể phân biệt `hưởng thọ` và `hưởng dương` (thường là 60 hoặc 50 tuổi trong văn hóa Việt).
- Ngưỡng pixel/số node tối đa gây ra `FamilyPngTooLarge`.
- Thuật toán chi tiết xếp vị trí `(x, y)` cho cặp vợ chồng và các nhánh con cháu trong `LayoutFamilyGraph.kt`.

---

## 5. Tích hợp ngoài / nền tảng

### Quan sát
- **Đồng bộ Cloud (`FamilySyncService` / `RemoteFamilyStore`)**: Đồng bộ E2EE 5 bảng `family_*` lên Firestore (cursor `family:`, `utf16-full.txt` dòng 90574).
- **Sao lưu ngoại tuyến (`.lunayabackup`)**: Thông qua `FamilyBackupAdapter`.
- **Liên kết hệ thống Sự kiện & Lịch iOS**: `BulkReminders` tạo sự kiện trong `EventRepository`, từ đó kích hoạt `EventSideEffects` để đồng bộ sang Apple Calendar (EventKit) và lên lịch thông báo (`UserNotifications` / `AlarmKit`).
- **Chia sẻ tệp iOS (`ShareSheet_ios.kt`)**: Xuất và chia sẻ file JSON, PNG, PDF A4.

---

## 6. Câu hỏi mở & đề xuất phân tích sâu

1. **Cách xử lý đa thê / tái hôn trong `LayoutFamilyGraph.kt`**: Khi một người có nhiều quan hệ `PARTNER`, thuật toán bố cục sắp xếp các nhánh con theo thứ tự `sort_order` hay `birth_date` như thế nào?
2. **Chi tiết tính ngày 49 ngày / 100 ngày / Giỗ hết**: Khi chọn `Đủ tháng âm, tính cả tháng nhuận` vs `Cùng ngày âm`, hàm tính trong `FamilyMemberEditor` xử lý tháng nhuận âm lịch ra sao?
3. **Đồng bộ `family_self` với `HoSoCuaToi`**: Khi người dùng có nhiều cây gia phả và mỗi cây có một `family_self` khác nhau, `HoSoToi` xử lý xung đột giữa nhiều cây như thế nào?
