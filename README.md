# Lịch Vạn Niên — Đặc tả Kiến trúc (OpenSpec) & Bộ Khung Khởi đầu (KMP + CMP)

Dự án xây dựng ứng dụng **Lịch Vạn Niên** đa nền tảng (**Android & iOS**) trên nền **Kotlin Multiplatform (KMP) + Compose Multiplatform (CMP)** theo triết lý **Spec-Driven Development (OpenSpec)** và **Offline-First**.

Hiện tại, repository đã hoàn thiện **100% bộ đặc tả kỹ thuật (13 OpenSpec + 12 tài liệu phân tích cụm tính năng)** cùng **Starter Kit (SQLite Schema v36 + Dữ liệu JSON/ICS/Theme Spec + i18n)**, sẵn sàng bước vào giai đoạn dựng khung mã nguồn theo lộ trình **Phase P0 → P3**.

---

## 1. Cấu trúc Thư mục Dự án

```text
lich-van-nien/
├── openspec/                        # Nguồn sự thật duy nhất (Single Source of Truth) cho phát triển
│   ├── config.yaml                  # Cấu hình OpenSpec cho KMP + CMP (Android & iOS)
│   ├── trust-audit.md               # Báo cáo kiểm định độ tin cậy của đặc tả (Trust Audit v3)
│   ├── specs/
│   │   ├── overview/spec.md         # Tổng quan kiến trúc hệ thống, điều hướng & danh mục tài nguyên
│   │   ├── lich-van-nien/spec.md    # Cụm 01: Động cơ Âm Dương lịch, Can Chi, Tiết Khí, Giờ Hoàng Đạo
│   │   ├── su-kien-ke-hoach/spec.md # Cụm 02: Sự kiện Âm/Dương, Nhắc việc, Todo, Checklist & Plan
│   │   ├── dong-bo-lich-ngoai/      # Cụm 03: Đồng bộ Apple/Google Calendar & QuickJS + ICAL.js
│   │   ├── ghi-chu-memory-ai/       # Cụm 04: RichNote v1, Kỷ niệm "Ngày này năm xưa" & AI Trợ lý
│   │   ├── gia-pha/                 # Cụm 05: Cây Gia Phả đa thế hệ, Tự động xưng hô Việt Nam & Ngày giỗ
│   │   ├── phong-thuy-chon-ngay/    # Cụm 06: Chọn ngày tốt xấu (Hiệp Kỷ), La bàn Phong Thuỷ, Xông đất
│   │   ├── tu-vi-huyen-hoc/         # Cụm 07: Lá số Tử Vi, Tarot, Thần số học & Nhịp sinh học
│   │   ├── van-hoa-thiep/           # Cụm 08: Văn khấn, Văn tế, Xin xăm & Thiết kế Thiệp chúc
│   │   ├── theme-engine/            # Cụm 09: Theme Engine v2 (Slots, Haze Glassmorphism, 49+ Presets)
│   │   ├── tai-khoan-e2ee-sync-backup/ # Cụm 10: Firebase Auth/Firestore, Mã hoá đầu cuối E2EE & Backup
│   │   ├── he-sinh-thai-apple/      # Cụm 11: 13 iOS Native Bridges, WidgetKit, App Intents & Spotlight
│   │   └── ha-tang-nen-tang/        # Cụm 12: SQLDelight v36, Koin DI, DataStore, PerfTier & Bảo mật
│   └── changes/                     # Lịch sử các đợt thay đổi/đề xuất OpenSpec
├── docs/                            # Tài liệu kiến trúc tổng thể & lộ trình triển khai
│   ├── app-logic.md                 # Bức tranh tổng thể luồng nghiệp vụ & kiến trúc ứng dụng
│   ├── spec-and-roadmap.md          # Bản đồ đặc tả & Lộ trình xây dựng P0 → P3
│   └── clusters/                    # 12 tài liệu phân tích chi tiết từng phân hệ (01..12)
├── starter-kit/                     # Bộ khung dữ liệu & Schema sẵn sàng đưa vào KMP
│   ├── README.md                    # Hướng dẫn ánh xạ sang KMP & lưu ý bản quyền dữ liệu
│   ├── db/
│   │   ├── schema-latest.sql        # Schema SQLite v36 sạch (27 bảng, 1 view, 11 index - đã test sqlite3)
│   │   └── all-sqldelight-queries.sql # 299 câu lệnh SQL truy vấn & migration tham chiếu
│   ├── data/                        # 19 file JSON dữ liệu tĩnh, calendar/ (ICAL.js + TZ) & spec/ (Theme)
│   └── i18n/                        # Từ điển chuỗi giao diện song ngữ Việt - Anh (.tsv)
└── references/                      # Thư mục tham chiếu cục bộ (đã được .gitignore)
    ├── artifacts/                   # Gói binary gốc phục vụ đối chiếu kỹ thuật
    └── assets-preview/              # Hình ảnh minh hoạ trích xuất để tham khảo thị giác
```

---

## 2. Kiến trúc Mục tiêu (Kotlin Multiplatform + Compose Multiplatform)

Khi khởi tạo mã nguồn ở **Phase P0**, dự án sẽ được tổ chức theo cấu trúc module chuẩn KMP:

- **`shared/`**: Chứa toàn bộ Domain Engine, Data Layer (`SQLDelight`, `DataStore`, `Ktor`), Dependency Injection (`Koin`), Navigation & UI (`Compose Multiplatform` + `Material 3` + `Theme Engine v2`).
  - `commonMain/`: Mã dùng chung 100% giữa Android và iOS (bao gồm thuật toán Âm lịch Hồ Ngọc Đức, Can Chi, Chọn ngày, Gia phả, E2EE `HKDF-SHA256` + `AES-256-GCM`, Backup `.lunayabackup`).
  - `androidMain/`: Driver SQLite Android, thông báo hệ thống, Google Sign-In, La bàn cảm biến, App Widgets (Glance).
  - `iosMain/`: NativeSqliteDriver, các interface `Shared*Bridge` kết nối sang Swift.
- **`androidApp/`**: Entry point Android (`MainActivity`, cấu hình Gradle packaging, Firebase Android).
- **`iosApp/`**: Entry point SwiftUI mỏng, cài đặt 13 `Shared*Bridge` (EventKit, CoreMotion, StoreKit/Auth, Spotlight, ShareSheet...) và target `WidgetExtension` (`WidgetKit`).

---

## 3. Lộ trình Xây dựng (Build Roadmap `P0 → P3`)

Chi tiết đầy đủ xem tại [spec-and-roadmap.md](docs/spec-and-roadmap.md):

1. **Phase P0 — Nền tảng & Lịch Vạn Niên Cốt lõi (MVP Core)**:
   - Khởi tạo Gradle KMP + CMP (`shared`, `androidApp`, `iosApp`), Koin DI, SQLDelight từ `starter-kit/db/schema-latest.sql`, DataStore và Theme Engine v2 cơ bản.
   - Hiện thực `LunarEngine` (JDN Fliegel–Van Flandern / Hồ Ngọc Đức, Can Chi, Tiết Khí, Giờ Hoàng Đạo, Trực, Sao Tốt/Xấu) kèm bộ Unit Test đối chiếu lịch chuẩn 1900–2100.
   - Xây dựng màn hình Lịch Tháng, Lịch Ngày (xem chi tiết ngày) và Đổi Ngày Âm ↔ Dương.
2. **Phase P1 — Sự kiện, Kế hoạch, Ghi chú & Đồng bộ Lịch ngoài**:
   - CRUD Sự kiện lặp theo Âm lịch / Dương lịch (xử lý tháng nhuận), Todo, Checklist, Mẫu kế hoạch (`plan_templates.json`), Nhắc nhở cục bộ.
   - Trình soạn thảo `RichNote` (`fmt` v1 JSON) và tính năng Kỷ niệm.
   - Tích hợp import/đồng bộ lịch `.ics` & lịch thiết bị (EventKit / Android CalendarContract).
3. **Phase P2 — Gia Phả, Văn hoá Việt, Chọn Ngày & Phong Thuỷ**:
   - Cây Gia Phả đa thế hệ, bộ máy suy luận xưng hô họ hàng tiếng Việt, tự động sinh sự kiện Ngày giỗ Âm lịch.
   - Phân hệ Chọn ngày tốt xấu theo 26 việc, Văn khấn / Văn tế, La bàn Phong Thuỷ & Xông đất.
4. **Phase P3 — Tài khoản, Đồng bộ Đám mây E2EE, Backup, Huyền học & Widget**:
   - Đồng bộ đám mây mã hoá đầu cuối E2EE (`HKDF-SHA256` + `AES-256-GCM` với Recovery Seed Base32) và xuất/nhập file sao lưu mã hoá.
   - Các tiện ích mở rộng (Lá số Tử Vi, Tarot, Thần số học, Nhịp sinh học, Thiệp chúc, AI Trợ lý) và hệ thống Home/Lock Screen Widgets trên iOS & Android.

---

## 4. Quy trình Làm việc với OpenSpec

Mở thư mục `/Users/phatdroid94/Desktop/lich-van-nien` làm workspace chính trong IDE/Antigravity, sau đó sử dụng quy trình OpenSpec cho từng chặng phát triển:

1. **Đề xuất thay đổi mới (ví dụ bắt đầu Phase P0)**:
   - Dùng kỹ năng `openspec-propose` (hoặc yêu cầu *"openspec propose phase-p0-foundation-and-lunar-core"*) để sinh trọn bộ `proposal.md`, `design.md`, delta `specs/` và `tasks.md`.
2. **Triển khai mã nguồn theo danh sách task**:
   - Dùng `openspec-apply-change` để thực thi từng task có kiểm chứng (build + unit test).
3. **Đồng bộ đặc tả & lưu trữ sau khi hoàn thành**:
   - Dùng `openspec-archive-change` để gộp delta spec vào `openspec/specs/` và đóng gói đợt thay đổi.
