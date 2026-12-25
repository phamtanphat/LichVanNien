# Screen 34 — Auspicious Date Picker by Task (`ChonNgayDestination`)

## Design Intent
Calm Modern Heritage screen for Vietnamese auspicious date selection (`Chọn ngày lành theo việc`) scanning 30 / 60 / 90 days across the 12 traditional tasks from `files/chon_ngay.json` with transparent pros/cons reasoning and optional owner birth-year clash filtering.

## Layout Hierarchy
1. **Top App Bar:** Back chevron, title `Chọn ngày tốt`, and window badge (`60 ngày tới`).
2. **12-Task Horizontal Chip Selector:** All 12 traditional tasks (*Cưới hỏi, Khai trương, Động thổ, Dựng cột, Nhập trạch, Xuất hành, Ký hợp đồng, Cầu tài, An sàng, Tế tự, An táng, Trồng trọt*).
3. **Filter Controls Card:**
   - Scan window pills (`30 ngày`, `60 ngày`, `90 ngày`) + `Quét tiếp 60 ngày sau` / `Về hôm nay`.
   - Switch `Ẩn ngày Bách Kỵ (Tam Nương · Nguyệt Kỵ · Sát Chủ · Thọ Tử)`.
   - Optional owner birth-year filter (`Lọc hợp tuổi gia chủ`, autofilled from `ProfileRepository`).
4. **Ranked Candidate Day Cards:**
   - Solar + Lunar date, Can Chi day, `tabular-nums` score (`XX/100`), suitability pill (`Đại Cát`, `Bình thường`, `Nên tránh`).
   - Explicit positive (`jade`) and caution (`vermilion`) reason tags (Hoàng Đạo, Trực, Cát Tinh, Hung Tinh, Taboo, Xung tuổi).
   - Top 3 Giờ Hoàng Đạo line.
   - Two action buttons: `Xem chi tiết` (`DayDetailDestination`) and `Tạo sự kiện` (`EventEditDestination`).

## Design Rules
- Zero raw `Color(0x...)` literals; use `LocalLichTheme.current.colors`.
- Zero emojis; use `LichIcons`.
- Clamp all scan dates to `1900..2199` and window to `<= 180` days.
