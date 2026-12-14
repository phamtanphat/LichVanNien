# Mind Map Luồng Đi Vào 66 Màn Hình — Lịch Vạn Niên

> Sơ đồ nhánh trực quan (**Mind Map dạng cây trái → phải**) mô tả toàn bộ **đường đi vào từng màn hình** (`Screen 01` → `Screen 66`, tương ứng **Phases 02–67**) cùng đường dẫn mở từng file mockup HTML riêng trong thư mục `preview/`.
> Tài liệu ma trận chi tiết tham số & Back-stack: [docs/screen-navigation-flow.md](../../../docs/screen-navigation-flow.md).

---

## 1. Mind Map Tổng Thể (Từ Cổng Khởi Chạy → 4 Tab Chính → 10 Cụm Màn Hình)

```mermaid
flowchart LR
    ROOT["Lịch Vạn Niên App"] --> GATE{"StartGate"}
    GATE -->|"Lần đầu mở app"| S61["61 Onboarding"]
    GATE -->|"Đã dùng / Bỏ qua"| SHELL["Thanh Điều Hướng 4 Tab"]
    GATE -->|"OS Shortcuts / File Intents"| OS["Lối Vào Hệ Điều Hành"]

    OS -->|"Shortcut CONVERT"| B_CAL["04 Đổi Ngày"]
    OS -->|"Shortcut NEW_EVENT"| B_EVT["12 Tạo Sự Kiện"]
    OS -->|"Mở file .ics"| B_ICS["22 Nhập .ics"]
    OS -->|"Mở .lunayatheme"| B_THM["54 Kho Giao Diện"]
    OS -->|"Mở .lunayabackup"| B_BKP["65 Sao Lưu Backup"]

    SHELL --> T1["Tab 1: 01 Hôm Nay (Today)"]
    SHELL --> T2["Tab 2: 02 Lịch Tháng (Month)"]
    SHELL --> T3["Tab 3: 11 Sự Kiện (Events)"]
    SHELL --> T4["Tab 4: 05 Cài Đặt (Settings)"]

    T1 -->|"Chạm ngày / Can Chi"| C1["Nhánh 1: Lịch Cốt Lõi (03, 04, 06-09)"]
    T1 -->|"Nút ☰ Tiện Ích"| HUB["10 Tools Hub (30+ Công Cụ)"]
    T2 -->|"Chi tiết / Năm / Tuần"| C1
    T3 -->|"Tạo / Xem / Báo thức / .ics"| C2["Nhánh 2: Sự Kiện & Lịch Ngoài (12-16, 22-24)"]
    T4 -->|"Hồ sơ / Theme / E2EE / Backup"| C5["Nhánh 5: Cài Đặt, Theme Studio & Bảo Mật (32, 54-57, 61-66)"]

    HUB --> C3A["Nhánh 2B: Ghi Chú, Ký Ức & Tìm Kiếm (17-21)"]
    HUB --> C3B["Nhánh 3: Văn Hóa, Văn Khấn, Phong Thủy & Gia Phả (25-41)"]
    HUB --> C4["Nhánh 4: Tử Vi, 12 Cung, Tarot, Kinh Dịch & Huyền Học (42-53)"]
    HUB --> C5B["Nhánh 5B: Xưởng Tạo Thiệp & Đếm Ngược (58-60)"]
```

---

## 2. Nhánh 1 — Lịch Cốt Lõi & Tiện Ích Lịch (`Screens 01–10`)

```mermaid
flowchart LR
    S01["01 Hôm Nay (Today)"] -->|"Chạm số ngày / Âm lịch"| S03["03 Chi Tiết Ngày (16 Khối)"]
    S01 -->|"Chạm Giờ Hoàng Đạo"| S07["07 Tra Giờ Hoàng Đạo"]
    S01 -->|"Chạm Danh ngôn"| S25["25 Kho Danh Ngôn"]
    S01 -->|"Nút ↑ Chia sẻ"| S59["59 Thiết Kế Thiệp"]
    S01 -->|"Nút ☰ Sheet"| S10["10 Tools Hub"]
    S01 -->|"☰ → Đổi ngày"| S04["04 Đổi Ngày Âm-Dương"]
    S01 -->|"☰ → Ngày lễ"| S06["06 74 Ngày Lễ & Đếm Ngược"]
    S01 -->|"☰ → Tuần / Năm"| S08["08 Lịch Tuần"]
    S01 -->|"☰ → Xem năm"| S09["09 Lịch Năm 12 Tháng"]

    S02["02 Lịch Tháng (Month)"] -->|"Nút Chi tiết →"| S03
    S02 -->|"Nút ⇄ Header"| S04
    S02 -->|"Chạm tiêu đề Năm"| S09
    S02 -->|"Chuyển xem Tuần"| S08
    S02 -->|"Tìm kiếm"| S21["21 Tìm Kiếm Toàn Cục"]

    S04 -->|"Xem chi tiết ngày"| S03
    S04 -->|"DateJumpState → Mở Tháng"| S02
    S06 -->|"Chạm ngày lễ"| S03
    S09 -->|"Chạm 1 tháng → DateJumpState"| S02
```

- **Mockup riêng lẻ:** [01 Today](./screen-01-today.html) · [02 Month](./screen-02-month.html) · [03 Day Detail](./screen-03-day-detail.html) · [04 Converter](./screen-04-convert.html) · [05 Settings](./screen-05-settings.html) · [06 Holidays](./screen-06-holidays.html) · [07 Hours](./screen-07-hours-lookup.html) · [08 Week](./screen-08-week.html) · [09 Year](./screen-09-year.html) · [10 Tools Hub](./screen-10-tools-hub.html)

---

## 3. Nhánh 2 — Sự Kiện, Báo Thức, Ghi Chú, Ký Ức, Tìm Kiếm & `.ics` (`Screens 11–24`)

```mermaid
flowchart LR
    S11["11 Tab Sự Kiện (Events)"] -->|"+ FAB Tạo mới"| S12["12 Tạo / Sửa Sự Kiện (Âm-Dương)"]
    S11 -->|"Chạm sự kiện"| S13["13 Chi Tiết Sự Kiện & Checklist"]
    S11 -->|"Icon Lịch sử"| S14["14 Sự Kiện Đã Qua"]
    S11 -->|"Báo thức Âm"| S15["15 Danh Sách Báo Thức"]
    S11 -->|"Nhập .ics"| S22["22 Nhập File / URL .ics"]
    S11 -->|"Nguồn lịch ngoài"| S23["23 Nguồn Lịch Ngoài (7 Feeds)"]

    S13 -->|"Chỉnh sửa"| S12
    S13 -->|"Mở bài Văn khấn gắn kèm"| S28["28 Văn Khấn"]
    S13 -->|"Chia sẻ ảnh đếm ngược"| S60["60 Thẻ Đếm Ngược"]
    S14 -->|"Chạm sự kiện cũ"| S13
    S15 -->|"+ / Chạm báo thức"| S16["16 Tạo / Sửa Báo Thức"]
    S23 -->|"Xem sự kiện đã tải"| S24["24 Sự Kiện Lịch Ngoài"]
    S24 -->|"Sao chép sang cá nhân"| S12

    HUB["10 Tools Hub"] --> S17["17 Sổ Ghi Chú Ngày"]
    HUB --> S19["19 Sổ Ký Ức (Memory)"]
    S17 -->|"+ / Chạm ghi chú"| S18["18 Soạn Rich Note (fmt v1)"]
    S19 -->|"+ / Chạm ký ức"| S20["20 Soạn Ký Ức & Giọng Nói"]
    S21["21 Tìm Kiếm Toàn Cục"] -->|"Nhảy ngày"| S03["03 Chi Tiết Ngày"]
    S21 -->|"Mở sự kiện"| S13
    S21 -->|"Mở ghi chú"| S18
```

- **Mockup riêng lẻ:** [11 Events](./screen-11-events-tab.html) · [12 Event Edit](./screen-12-event-edit.html) · [13 Event View](./screen-13-event-view.html) · [14 Past Events](./screen-14-past-events.html) · [15 Alarm Clock](./screen-15-alarm-clock.html) · [16 Alarm Edit](./screen-16-alarm-edit.html) · [17 Notes](./screen-17-notes.html) · [18 Note Edit](./screen-18-note-edit.html) · [19 Memory List](./screen-19-memory-list.html) · [20 Memory Edit](./screen-20-memory-edit.html) · [21 Global Search](./screen-21-global-search.html) · [22 Event Import](./screen-22-event-import.html) · [23 Calendar Sources](./screen-23-calendar-sources.html) · [24 Imported Events](./screen-24-imported-events.html)

---

## 4. Nhánh 3 — Văn Hóa, Văn Khấn, Phong Thủy, La Kinh & Gia Phả (`Screens 25–41`)

```mermaid
flowchart LR
    HUB["10 Tools Hub"] --> CULT["Cụm Văn Hóa & Tâm Linh"]
    HUB --> FS["Cụm Phong Thủy & Kiến Trúc"]
    HUB --> FAM["Cụm Gia Phả"]

    CULT --> S25["25 Danh Ngôn & Thư Pháp"] -->|"Làm thiệp"| S59["59 Thiết Kế Thiệp"]
    CULT --> S26["26 Kho Lời Chúc"] -->|"Làm thiệp"| S59
    CULT --> S27["27 Kiến Thức Lịch Pháp"]
    CULT --> S28["28 Văn Khấn (8 Chủ Đề)"] -->|"+ Tạo / Nhân bản"| S29["29 Soạn Bài Văn Khấn Riêng"]
    CULT --> S30["30 Văn Tế Cổ Truyền (TTS)"]
    CULT --> S31["31 Lời Phật Dạy (Pháp Cú)"]

    S05["05 Cài Đặt"] --> S32["32 Hồ Sơ Bản Mệnh (Bát Tự + Cung Phi)"]
    S32 -. "Tự điền ngày sinh" .-> FS

    FS --> S33["33 Xem Tuổi Hợp (Đôi & Nhóm)"]
    FS --> S34["34 Chọn Ngày Tốt (12 Việc)"] -->|"Xem ngày / Tạo lịch"| S03["03 Chi Tiết Ngày"]
    FS --> S35["35 Xem Tuổi Làm Nhà"] -->|"Chọn ngày động thổ"| S34
    FS --> S36["36 Thước Lỗ Ban 3 Hệ"]
    FS --> S37["37 Cây Phong Thủy Theo Mệnh"]
    FS --> S38["38 La Bàn Cảm Biến (24 Sơn)"] -->|"Khóa góc → La Kinh"| S39["39 La Kinh 8 Vòng Bát Trạch"]

    FAM --> S40["40 Cây Gia Phả 2D & Nhắc Giỗ"] -->|"Tra xưng hô 3 miền"| S41["41 Bảng Quan Hệ Họ Hàng"]
```

- **Mockup riêng lẻ:** [25 Quotes](./screen-25-quotes.html) · [26 Greetings](./screen-26-greetings.html) · [27 Knowledge](./screen-27-knowledge.html) · [28 Van Khan](./screen-28-van-khan.html) · [29 Van Khan Edit](./screen-29-van-khan-edit.html) · [30 Van Te](./screen-30-van-te.html) · [31 Loi Phat Day](./screen-31-loi-phat-day.html) · [32 Personal Profile](./screen-32-personal-profile.html) · [33 Age Compat](./screen-33-age-compatibility.html) · [34 Date Picker](./screen-34-auspicious-date-picker.html) · [35 House Building](./screen-35-house-building-age.html) · [36 Lo Ban](./screen-36-lo-ban-ruler.html) · [37 Plants](./screen-37-feng-shui-plants.html) · [38 Compass](./screen-38-compass.html) · [39 Geomancy](./screen-39-geomancy.html) · [40 Family Tree](./screen-40-family-tree.html) · [41 Family Relations](./screen-41-family-relations.html)

---

## 5. Nhánh 4 — Tử Vi, Chiêm Tinh, Tarot, Bài Tây, Kinh Dịch & Huyền Học (`Screens 42–53`)

```mermaid
flowchart LR
    HUB["10 Tools Hub"] --> AST["Chiêm Tinh & Tử Vi"]
    HUB --> DIV["Huyền Học & Tra Cứu"]

    AST --> S42["42 12 Cung Hoàng Đạo"]
    AST --> S43["43 12 Con Giáp & Cửu Diệu"] -->|"Văn khấn dâng sao"| S28["28 Văn Khấn"]
    AST --> S44["44 Lá Số Tử Vi 12 Cung"]

    DIV --> S45["45 Trải Bài Tarot (78 Lá)"]
    S45 -->|"Chạm lá bài"| S46["46 Giải Nghĩa Lá Tarot"]
    S45 -->|"Xem lịch sử"| S47["47 Lịch Sử Tarot"] --> S46

    DIV --> S48["48 Bói Bài Tây (52 / 32 Lá)"] -->|"Xem lịch sử"| S49["49 Lịch Sử Bài Tây"]
    DIV --> S50["50 Gieo Quẻ Kinh Dịch (64 Quẻ)"]
    DIV --> S51["51 Thần Số Học (Biểu Đồ 3×3)"]
    DIV --> S52["52 Xem Tướng Tay (Bàn Tay Vẽ)"]
    DIV --> S53["53 Từ Điển Giải Mộng"] -->|"Ghi chép giấc mơ"| S20["20 Soạn Ký Ức"]
```

- **Mockup riêng lẻ:** [42 Zodiac](./screen-42-zodiac-signs.html) · [43 Horoscope](./screen-43-horoscope-cuu-dieu.html) · [44 Tu Vi](./screen-44-tu-vi-chart.html) · [45 Tarot](./screen-45-tarot.html) · [46 Tarot Card](./screen-46-tarot-card.html) · [47 Tarot History](./screen-47-tarot-history.html) · [48 Bai Tay](./screen-48-playing-cards.html) · [49 Bai Tay History](./screen-49-playing-cards-history.html) · [50 I Ching](./screen-50-i-ching.html) · [51 Numerology](./screen-51-numerology.html) · [52 Palmistry](./screen-52-palmistry.html) · [53 Dream Dictionary](./screen-53-dream-dictionary.html)

---

## 6. Nhánh 5 — Cài Đặt, Theme Studio `12×24`, Xưởng Thiệp, E2EE & Backup (`Screens 54–66`)

```mermaid
flowchart LR
    S05["05 Tab Cài Đặt (Settings)"] -->|"Kho 49+ giao diện"| S54["54 Kho Giao Diện (.lunayatheme)"]
    S54 -->|"Tùy biến màu & 11 font"| S55["55 Tùy Biến Giao Diện (OkLab)"]
    S54 -->|"Hình nền theo ngày"| S56["56 Kho Hình Nền & Scrim"]
    S55 -->|"Mở trình kéo-thả"| S57["57 Theme Studio Lưới 12×24"]
    S56 -->|"Áp dụng"| S01["01 Tờ Lịch Hôm Nay"]
    S57 -->|"Lưu theme v2"| S01

    HUB["10 Tools Hub"] --> S58["58 Trung Tâm Tạo Thiệp"]
    S58 -->|"Thiết kế thiệp chúc"| S59["59 Trình Thiết Kế Thiệp (PNG)"]
    S58 -->|"Tạo thẻ đếm ngược"| S60["60 Thẻ Đếm Ngược Sự Kiện"]

    S05 -->|"Xem lại hướng dẫn"| S61["61 Onboarding 3 Bước"]
    S05 -->|"Tài khoản & Đồng bộ"| S62["62 Tài Khoản & Sync (dayNotes)"]
    S62 -->|"Bật mã hóa đầu cuối"| S63["63 Mã Khôi Phục E2EE (FLAG_SECURE)"]
    S62 -->|"Mở khóa thiết bị mới"| S64["64 Nhập Mã Khôi Phục (FLAG_SECURE)"]
    S05 -->|"Sao lưu & Khôi phục"| S65["65 File .lunayabackup (600k PBKDF2)"]
    S05 -->|"Bản quyền OSS"| S66["66 366+ Giấy Phép Mã Nguồn Mở"]
```

- **Mockup riêng lẻ:** [54 Theme Gallery](./screen-54-theme-gallery.html) · [55 Theme Customize](./screen-55-theme-customize.html) · [56 Daily Backgrounds](./screen-56-daily-backgrounds.html) · [57 Theme Studio](./screen-57-theme-editor.html) · [58 Card Hub](./screen-58-card-hub.html) · [59 Card Maker](./screen-59-card-maker.html) · [60 Countdown Card](./screen-60-countdown-card.html) · [61 Onboarding](./screen-61-onboarding.html) · [62 Account & Sync](./screen-62-account-and-sync.html) · [63 Recovery Code](./screen-63-recovery-code.html) · [64 Code Entry](./screen-64-code-entry.html) · [65 Backup](./screen-65-backup.html) · [66 OSS Licenses](./screen-66-oss-licenses.html)
