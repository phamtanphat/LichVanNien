# Screen 29 — Custom Prayer Editor (`VanKhanEditDestination`)

## Purpose
Allows families to create personal prayers from scratch, clone and customize any builtin *Văn khấn* template into a user-owned SQLDelight `prayer` row (with ancestral names, home address, and dynamic placeholders), preview the live auto-filled text, or soft-delete (`deleted = 1`) custom entries.

## Visual & Ergonomic Rules
- **Palette:** Calm Modern Heritage (`colors.paper`, `colors.surface`, `colors.ink`, `colors.inkFaint`, `colors.vermilion`, `colors.gold`, `colors.divider`). Zero hardcoded hex colors or emojis.
- **Editor Mode:**
  - Title & occasion fields with quick-select occasion chips.
  - Quick-insert placeholder chips (`{{NgayAmHomNay}}`, `{{CanChiNgay}}`, `{{TinChu}}`, `{{DiaChi}}`) with `>= 44dp` height.
  - Multi-line liturgical editor supporting up to `20,000` characters.
- **Preview Mode:**
  - Live toggle rendering exact `PrayerPlaceholderFiller.fill(...)` output with today's Lunar Can Chi date and saved household info before saving.
- **Safe Builtin Immutability:**
  - Opening a builtin template always creates a new UUIDv4 row in `prayer`; builtin JSON templates are never mutated in place.
