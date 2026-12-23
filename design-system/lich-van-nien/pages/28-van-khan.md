# Screen 28 — Traditional Prayers (`VanKhanDestination`)

## Purpose
Hands-free liturgical reader presenting the 8 traditional Vietnamese prayer categories from `files/van_khan.json` alongside user-authored custom prayers (`prayer` SQLDelight table), with live Lunar Can Chi auto-fill and Keep-Screen-On ritual ergonomics.

## Visual & Ergonomic Rules
- **Palette:** Calm Modern Heritage (`colors.paper`, `colors.surface`, `colors.ink`, `colors.inkFaint`, `colors.vermilion`, `colors.gold`, `colors.jade`, `colors.divider`). Zero hardcoded hex colors or emojis.
- **Catalog View:**
  - Today's Lunar Can Chi recommendation banner highlighting matching rituals on Mùng 1, Rằm, 23 tháng Chạp, Giao thừa, or Tết.
  - 8 ritual category chips (`Tất cả`, 8 categories from `van_khan.json`, plus `Của tôi`).
  - Optional household auto-fill bar (`Tên tín chủ`, `Địa chỉ ngụ tại`) stored strictly locally on device.
- **Hands-Free Reader View:**
  - Defaults to `20.sp` (`1.7x` line-height), adjustable across `18..28.sp` via `A-` / `A+`.
  - `Giữ sáng màn hình` toggle backed by `KeepScreenAwakeEffect` (`View.keepScreenOn` on Android / `UIApplication.idleTimerDisabled` on iOS), always released in `DisposableEffect.onDispose`.
  - Multi-part prayers (e.g. `Ngoài trời` / `Trong nhà`, `Thần linh` / `Gia tiên`) expose segmented part tabs.
