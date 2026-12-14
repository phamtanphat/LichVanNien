# Screen 02 — Month Grid & Day Panel (`TopDestination.Month`)

> Inherits all tokens and rules from [MASTER.md](../MASTER.md). Corresponds to `MonthScreen.kt`, `BuildMonthGrid.kt`, and `DayEventsPanel.kt`.

## 1. Purpose & Primary User Jobs
- Scan an entire Solar month alongside **Lunar dates**, **Hoàng Đạo / Hắc Đạo days**, **Vietnamese Holidays**, and **Personal Events** at a glance.
- Tap any date cell to inspect its quick Almanac summary & events in the bottom `DayEventsPanel`; tap **"Chi tiết ngày →"** to open `DayDetailDestination` or **"Đổi ngày"** icon in top bar to open `ConvertDestination`.

## 2. Layout Anatomy

### A. Top Month Header Bar (`56dp` height)
- **Left:** Previous/Next month chevron buttons (`48×48dp` hit targets) flanking tappable **`Tháng 12, 2026`** title (`Inter (or active theme display font) 20sp Bold`) + subtitle `Tháng 10 – 11 Âm lịch (Bính Ngọ)`.
- **Right:**
  - **"Hôm nay"** chip button (visible/highlighted whenever selected date != today).
  - **Đổi ngày (`⇄`)** icon button (`48×48dp`) jumping directly to `ConvertDestination`.

### B. Weekday Header Strip (Monday-First Vietnamese Convention)
- 7 equal columns: `T2`, `T3`, `T4`, `T5`, `T6`, `T7` (`jade` or `inkFaint`), `CN` (`vermilion` SemiBold).

### C. 7×6 Calendar Cell Anatomy (Min Height `52dp`, `4dp` corner radius)
Each cell carries up to 4 non-competing visual signals:
1. **Top-Right / Dot Marker:** Small `5dp` circle — **`jade`** = *Ngày Hoàng Đạo* (auspicious day); hollow/absent = normal/Hắc Đạo (combined with shape/aria label so color is not the sole indicator in Day Panel).
2. **Center Primary Numeral:** Solar day `1..31` (`Inter 15sp SemiBold`, `tabular-nums`). `CN` (Sunday) uses `vermilion`; leading/trailing adjacent-month days use `inkFaint` at `45%` opacity.
3. **Bottom-Right Subscript:** Lunar day (`10sp Medium`, `tabular-nums`).
   - **First day of Lunar Month (`lunarDay == 1`)** or first cell of the grid displays **`1/11`** (or **`1/6N`** for leap month) in **`vermilion` Bold** so month boundaries are unmistakable.
   - **Rằm (`lunarDay == 15`)** highlighted in `gold` / `vermilion` Medium.
4. **Bottom Event Bar / Dot:** `16×2dp` rounded indicator bar below numerals when user events or major national/traditional holidays exist on that date.

### D. Selected vs Today Cell States
- **Today (unselected):** `1.5dp` `vermilion` border outline + subtle `vermilion` `8%` tint.
- **Selected Date:** Solid `vermilion` (or `surface` elevated with `2dp` `vermilion` ring) with high-contrast text (`#FFFFFF` / `paper`) so both "Today" and "Selected Date" remain simultaneously distinguishable.

### E. Bottom Master-Detail `DayEventsPanel` (`surface` card)
- **Header Row:** Selected date summary (`Thứ Tư, 09/12/2026 • Mùng 1/11 Âm`), Can Chi (`Ngày Giáp Tý • Hoàng Đạo`), and **`Chi tiết →`** button opening `DayDetailDestination`.
- **Quick Pills:** Next 3 *Giờ Hoàng Đạo* + *Tiết Khí* badge.
- **Holiday / Events List:** Lists matching `holidays.json` items and user events for that day, plus a compact `+ Thêm sự kiện` action.
