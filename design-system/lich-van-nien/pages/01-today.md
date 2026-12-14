# Screen 01 — Today Tear-Off Sheet (`TopDestination.Today`)

> Inherits all tokens and rules from [MASTER.md](../MASTER.md). Driven dynamically by `slots.v2.json` and active preset (default `giay-do` / `lich-bloc`).

## 1. Purpose & Primary User Jobs
- Instant (< 1 second) glance at today's **Solar Date**, **Lunar Date**, **Can Chi** (Day/Month/Year), **Hoàng Đạo status**, **Solar Term (*Tiết Khí*)**, **Auspicious Hours (*Giờ Hoàng Đạo*)**, upcoming events, and daily Vietnamese proverb/quote.
- Swipe horizontally (`HorizontalPager`) to flip to previous/next day; tap **"Hôm nay"** pill when off-today to snap back.

## 2. Layout Anatomy (`12×24` Declarative Grid)

| Grid Region (`col`, `row`, `span`) | Component Type (`slots.v2.json`) | Tap Action | Visual Treatment |
|---|---|---|---|
| `(0..1, 0..1)` *(Overlay)* | Floating `☰` Button | Open Tools Hub (Convert, Holidays, Hours) | `40dp` circle (`48dp` hit box), `paperShade` fill, `ink` vector icon |
| `(2..9, 0..1)` | `month-year` | `GO_TO_DATE` (Date Picker / Jump Today) | `THÁNG 12 • 2026` uppercase tracking `+1.5sp`, `vermilion` bold + quick `Hôm nay` badge when viewing another date |
| `(10..11, 0..1)` *(Overlay)* | Floating `↑` Button | Share baked tear-off image | `40dp` circle (`48dp` hit box), `paperShade` fill, `ink` share vector |
| `(0..11, 2..3)` | `weekday` | `NONE` | `THỨ TƯ` (`ink`, `18sp` SemiBold) |
| `(0..11, 4..9)` | `day-number` | `OPEN_DAY_DETAIL` | `09` in `Inter 96sp Bold (or active theme display font)` (`vermilion` on Sunday/Holidays/Bloc, `ink` on weekdays per theme) |
| `(0..11, 10..10)` | `holiday-banner` | `OPEN_HOLIDAY` | Subtle pill/ribbon (`seal` / `vermilion`) when date matches `holidays.json` or countdown to next major holiday |
| `(0..3, 11..14)` | `lunar-day-number` | `OPEN_DAY_DETAIL` | Framed Lunar card (`surface` + `divider` border): large `01` (`Inter Bold 36sp` / active theme font) + `THÁNG 11 ÂM` caption + `jade` Hoàng Đạo badge |
| `(4..11, 11..12)` | `lunar-date` + `solar-term` | `OPEN_DAY_DETAIL` | `Mùng 1 tháng 11 năm Bính Ngọ` + `gold` badge `Tiết Đại Tuyết • Trực Kiến` |
| `(4..11, 13..14)` | `can-chi` | `OPEN_DAY_DETAIL` | 3-line or pill triad in `jade`: `Ngày Giáp Tý • Tháng Canh Tý • Năm Bính Ngọ` |
| `(0..11, 16..18)` | `good-hours` | `OPEN_HOURS` | Horizontal wrap of 6 auspicious hour pills (`Tý 23-01`, `Sửu 01-03`, `Mão 05-07`, `Ngọ 11-13`, `Thân 15-17`, `Dậu 17-19`) with live highlight on current active hour |
| `(0..11, 19..21)` | `event-list` | `OPEN_EVENTS` | Compact card listing up to 2 today reminders/lunar observance (`Ngày Sóc - Ăn chay / Lễ chùa`) |
| `(0..11, 22..23)` | `quote` | `OPEN_QUOTES` | Italic Vietnamese proverb/quote (`inkFaint`, centered, max 2 lines) |

## 3. States & Edge Cases
- **Leap Lunar Month (`isLeap = true`):** Append `" (Nhuận)"` badge in `seal` next to Lunar Month (`Tháng 6 Nhuận`).
- **Taboo Day Warning (*Ngày Kỵ*):** If day hits *Tam Nương* (`3, 7, 13, 18, 22, 27` Âm) or *Nguyệt Kỵ* (`5, 14, 23` Âm), show a subtle `seal` outline tag (`Nguyệt Kỵ`) inside the Almanac summary row—never alarmist red banners.
- **Large Font Accessibility (`fontScale >= 1.3`):** `good-hours` wraps cleanly and `quote` gracefully hides or expands vertically inside scrollable sheet container above the bottom bar.
