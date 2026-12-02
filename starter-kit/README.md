# Starter Kit — Schema, Dữ liệu tĩnh & Đa ngôn ngữ

Thư mục này chứa bộ khung dữ liệu khởi đầu đã được làm sạch và kiểm chứng cú pháp để phục vụ quá trình xây dựng ứng dụng **Lịch Vạn Niên** bằng **Kotlin Multiplatform (KMP) + Compose Multiplatform (CMP)**.

---

## 1. Cấu trúc thư mục & Ánh xạ sang KMP Module

| Đường dẫn trong `starter-kit/` | Nội dung | Vị trí đích khi khởi tạo code KMP |
|---|---|---|
| `db/schema-latest.sql` | Schema SQLite chuẩn (v36): **27 bảng chính**, **1 view (`event_meta_full`)**, **11 index** (đã loại bỏ 4 bảng tạm thời của migration và kiểm chứng bằng `sqlite3 :memory:`). | Tách thành các file `.sq` trong `shared/src/commonMain/sqldelight/app/lichvannien/db/` |
| `db/all-sqldelight-queries.sql` | Toàn bộ **299 câu lệnh SQL** (queries + migrations tham chiếu) giúp đối chiếu nhanh tên truy vấn, điều kiện lọc và join. | Tham khảo khi viết query trong các file `.sq` |
| `data/*.json` | 19 file JSON dữ liệu tĩnh: ngày lễ (`holidays.json`), sao tốt/xấu (`sao_tot.json`, `sao_xau.json`), Nhị Thập Bát Tú (`nhi_thap_bat_tu.json`), chọn ngày (`chon_ngay.json`), văn khấn/văn tế (`van_khan.json`, `van_te.json`), mẫu kế hoạch (`plan_templates.json`), thần số học, tarot, danh mục catalog... | `shared/src/commonMain/composeResources/files/` |
| `data/calendar/` | Bộ máy parse lịch ICS chạy trên QuickJS/Zipline (`ical.es5.min.cjs` - MPL 2.0, `import-calendar.js`), bảng múi giờ IANA (`timezones.json`) và `vendor.json`. | `shared/src/commonMain/composeResources/files/calendar/` |
| `data/spec/` | Cấu hình Theme Engine v2: `slots.json`, `slots.v2.json`, `theme-rules.json`, `builtin-index.json` và 49 preset giao diện mẫu (`builtin/*.json`). | `shared/src/commonMain/composeResources/files/spec/` |
| `data/licenses/` | Thông tin giấy phép mã nguồn mở (`licenses.json` và các bản văn giấy phép). | Tham chiếu pháp lý OSS |
| `i18n/*.tsv` | Bộ từ điển đối chiếu chuỗi giao diện song ngữ Việt – Anh (`strings-vi-strings.tsv`, `strings-en-strings.tsv`, `strings-vi-family.tsv`, `strings-en-family.tsv`). | Chuyển đổi sang `composeResources/values/strings.xml` & `values-vi/strings.xml` |

> **Lưu ý về tài nguyên hình ảnh tham khảo**: Các thư mục hình ảnh minh hoạ trích xuất từ bản gốc (`backgrounds/`, `tarot/`, `zodiac/`, `holiday-icons/`, v.v.) được tách riêng vào `../references/assets-preview/` và đã được loại trừ trong `.gitignore` để giữ Git repository nhẹ, sạch và không trộn lẫn tài sản đồ hoạ bản quyền vào mã nguồn.

---

## 2. Phân loại Bản quyền & Hướng dẫn Sử dụng An toàn (IP Guidelines)

Khi phát triển sản phẩm thương mại hoặc phát hành lên App Store / Google Play, cần phân biệt rõ 3 nhóm dữ liệu dưới đây:

1. **Dữ liệu tri thức công cộng & Mã nguồn mở (Dùng trực tiếp an toàn)**:
   - Quy tắc Can Chi, Tiết Khí, Trực, Nhị Thập Bát Tú, Ngọc Hạp Thông Thư / *Hiệp Kỷ Biện Phương Thư* (`chon_ngay.json`, `sao_tot.json`, `sao_xau.json`, `nhi_thap_bat_tu.json` — nên rà soát lại phần mô tả diễn giải để biên tập theo văn phong riêng).
   - Dữ liệu múi giờ IANA (`calendar/timezones.json`) và thư viện `ICAL.js` (`calendar/ical.es5.min.cjs` — giữ nguyên thông báo bản quyền Mozilla Public License 2.0).
   - Danh sách ngày lễ truyền thống & quốc lễ Việt Nam (`holidays.json`).
2. **Cấu trúc kỹ thuật / Schema (Tái hiện sạch theo đặc tả)**:
   - Thiết kế bảng SQL (`db/schema-latest.sql`), cấu trúc slot màu sắc (`spec/slots.v2.json`, `spec/theme-rules.json`), định dạng RichNote JSON và giao thức mã hoá E2EE.
3. **Nội dung biên tập & Tài sản sáng tạo (Chỉ dùng làm mẫu tham chiếu — cần biên soạn mới trước khi phát hành)**:
   - Câu chữ diễn giải chi tiết trong `tarot_meanings.json`, `numerology_readings.json`, `quotes.json`, `holiday_quotes.json` và chuỗi UI trong `i18n/*.tsv`.
   - Bộ hình ảnh minh hoạ trong `references/assets-preview/` (cần tự thiết kế hoặc tạo bộ minh hoạ riêng cho thương hiệu mới).
