# Screen 30 — Ceremonial Oration (`VanTeDestination`)

## Purpose
Calm liturgical reader for the 3 classical Vietnamese *Văn Tế* texts in `files/van_te.json`, pairing stanza-by-stanza cadence formatting, traditional Sino-Vietnamese footnotes, Keep-Screen-On reading, and offline Vietnamese Text-To-Speech (`PlatformSpeaker`).

## Visual & Ergonomic Rules
- **Palette:** Calm Modern Heritage (`colors.paper`, `colors.surface`, `colors.ink`, `colors.inkFaint`, `colors.vermilion`, `colors.gold`, `colors.divider`). Zero hardcoded hex colors or emojis.
- **Active Stanza Highlight:** The currently spoken stanza renders with a subtle `gold` `10%` background tint and a `2dp` left accent bar (`colors.gold`).
- **TTS Player Bar:** Play/Stop controls use crisp vector icons (`LichIcons.Play`, `LichIcons.Stop`) inside `>= 48×48dp` targets alongside cadence speed chips (`0.75x`, `0.9x`, `1.0x`).
- **Lifecycle Safety:** Leaving `VanTeScreen` immediately stops speech synthesis and releases the keep-screen-on flag.
