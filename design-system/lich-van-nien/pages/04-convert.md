# Screen 04 — Lunar ↔ Solar Converter & Date Math (`ConvertDestination`)

> Inherits all tokens and rules from [MASTER.md](../MASTER.md). Covers `ConvertScreen.kt`, `ConvertModes.kt`, and `DateDistance.kt` within strict domain bounds `1900..2199`.

## 1. Purpose & Primary User Jobs
- **Mode 1 — Đổi ngày (Âm ↔ Dương):** Convert any Solar date to Vietnamese Lunar (`Asia/Ho_Chi_Minh`, `1900–2199`) or any Lunar date (including Leap Months) back to Solar, then jump straight to `DayDetailDestination`.
- **Mode 2 — Khoảng cách ngày:** Compute exact days/weeks/months between two dates or add/subtract `N` days (useful for 49-day / 100-day memorial calculations).
- **Mode 3 — Năm đồng Can Chi:** Look up all Gregorian years in `1900–2199` matching a chosen 60-year Sexagenary cycle (e.g., *Bính Ngọ*: `1906, 1966, 2026, 2086`).

## 2. Layout Anatomy

### A. Top App Bar & Mode Segmented Control
- Back button (`←`, `48×48dp`) + Title **`Đổi ngày & Tra cứu`**.
- **3-Segment Pill Switcher (`paperShade` track, `surface` active thumb):**
  1. `Âm ↔ Dương` (Default)
  2. `Khoảng cách`
  3. `Tra Can Chi`

### B. Mode 1 (`Âm ↔ Dương`) — Bidirectional Converter Card
- **Direction Toggle Header:**
  - **`Dương lịch → Âm lịch`** vs **`Âm lịch → Dương lịch`** with a central **`⇅` Swap Button** (`48×48dp` hit target) that swaps input/output while preserving the currently converted date.
- **3-Column Input Steppers / Wheel-Ready Fields (`Ngày` · `Tháng` · `Năm`):**
  - Large `tabular-nums` inputs (`20sp SemiBold`) with `+ / −` quick steppers and direct keyboard entry (`1900–2199`).
  - **Conditional Leap Month Switch (`Tháng nhuận`):** Visible/enabled when direction is **`Âm lịch → Dương lịch`**. Automatically displays whether the entered Lunar year actually has a leap month (e.g., *"Năm 2025 Ất Tỵ có tháng 6 nhuận"* vs *"Năm 2026 không có tháng nhuận"*).
  - Quick preset chips: `Hôm nay`, `Tết Bính Ngọ`, `Rằm tháng này`.

### C. Inline Validation Banner (`ConvertResult` Sealed States)
Never silently roll over invalid lunar dates! Render explicit, accessible inline feedback right below the inputs:
- `ConvertResult.Ok` → Instant live result card below (no extra "Submit" click needed).
- `ConvertResult.NoSuchLeapMonth` → `seal` inline alert: *"Năm Bính Ngọ (2026) không có tháng 11 nhuận. Bỏ chọn 'Tháng nhuận' để xem tháng 11 thường."* (with 1-tap fix button).
- `ConvertResult.DayTooLarge` → `seal` inline alert: *"Tháng này là tháng thiếu (chỉ có 29 ngày), không có ngày 30."* (with 1-tap `Chọn ngày 29` fix button).
- `ConvertResult.OutOfRange` → `seal` inline alert: *"Hỗ trợ tra cứu chính xác trong khoảng năm 1900 – 2199."*

### D. Live Conversion Result Card (`surface` card with `jade` / `vermilion` accents)
- Large converted date headline (Solar + Weekday, or Lunar + Leap status).
- **4-Pillar Can Chi & Almanac Mini-Summary:**
  - `Năm Bính Ngọ • Tháng Canh Tý • Ngày Giáp Tý`
  - `Ngày Hoàng Đạo (Thanh Long) • Tiết Đại Tuyết • JDN 2461384`
- **Primary Actions Row:**
  - **`Xem chi tiết ngày →`** (Primary `vermilion` button → navigates to `DayDetailDestination`).
  - **`Mở trên Lịch Tháng`** (Secondary `paperShade` button → jumps `MonthScreen` to that date).
