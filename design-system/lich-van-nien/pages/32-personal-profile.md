# Screen 32 — Settings: Personal Birth Profile (`SettingsSectionDestination("profile")`)

## Purpose
Captures the user's optional personal birth profile (`Hồ sơ của tôi`: display name, Solar/Lunar birth date, optional 2-hour birth branch, and gender) stored strictly locally in `NoBackup` DataStore, and computes live 4-Pillar *Bát Tự*, *Mệnh Nạp Âm*, and *Cung Phi Bát Trạch* to autofill downstream Feng Shui, Horoscope, Tử Vi, and Numerology tools.

## Visual & Privacy Rules
- **Palette:** Calm Modern Heritage (`colors.paper`, `colors.surface`, `colors.ink`, `colors.inkFaint`, `colors.vermilion`, `colors.gold`, `colors.jade`, `colors.seal`, `colors.divider`). Zero hardcoded hex colors or emojis.
- **Privacy Note:** Explicitly informs users that birth data stays strictly local on-device in `NoBackup` storage and can be cleared anytime via `Xóa hồ sơ trên thiết bị`.
- **Flexible Birth Hour:** Supports `Không rõ giờ sinh` cleanly without blocking save.
- **Live Identity Preview:** Immediately computes Lunar birth date, *Năm / Tháng / Ngày / Giờ Can Chi*, *Nạp Âm*, and *Cung Phi* (*Đông / Tây Tứ Mệnh*).
