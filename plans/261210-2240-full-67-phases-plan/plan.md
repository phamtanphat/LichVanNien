---
title: "Lich Van Nien: Full 67-Phase Single-Screen Master Implementation Plan"
description: "Deliver the entire Lich Van Nien KMP/CMP application across 67 sequential vertical phases (Phase 01 KMP foundation + 66 single-screen phases), each shipping Design spec, HTML preview, minimal domain/data slice, Compose UI, and passing tests."
status: in-progress
priority: P1
branch: develop
tags: [feature, infra, database, frontend, design]
blockedBy: []
blocks: []
created: 2026-12-10
updated: 2026-12-14
---

# Lich Van Nien — Full 67-Phase Master Plan (1 Phase = 1 Screen)

## Overview

Unified technical plan for **Lich Van Nien** (Kotlin Multiplatform + Compose Multiplatform targeting Android & iOS) aligned 1-to-1 with [docs/roadmap-all-screens.md](../../docs/roadmap-all-screens.md). **Phase 01** (KMP build matrix & assets) and **Phase 02** (Screen 01 Today Tear-Off + shared viewport-driven `AutoLayout` + Detekt & CI) are `Completed`. Every phase from **Phase 02 to Phase 67** builds **strictly 1 screen** (66 screens total) as a self-contained vertical slice.

## Delivery Contract (Mandatory for Phases 02–67)

1. **One Screen Per Phase:** Never build or scaffold a second screen ahead of its assigned phase.
2. **Approved Design Baseline (Already Completed):** All **66 standalone HTML mockups** (`design-system/lich-van-nien/preview/screen-01..66.html`), the interactive iframe simulator (`preview/app-simulator.html`), the entry mind map (`preview/screen-flow-mindmap.md`), and the v3 Calm Modern Heritage design system (`MASTER.md` — **`Inter` default sans-serif**, airy `20.dp` cards, soft segmented controls, short natural Vietnamese UI copy) are **approved**. Each phase implements directly from its approved HTML mockup (only refining `pages/XX-<slug>.md` if edge-case specs arise).
3. **Minimal Domain/Data/Platform Slice:** Fold prerequisites (SQLite queries, algorithms, `expect/actual` bridges, authored JSON content) into the **first screen phase** that needs them.
4. **Live UI + Verified Build:** Wire into `LichVanNienNavHost` + Koin `AppModule`, and pass `.\gradlew.bat detekt :shared:testAndroidHostTest :androidApp:assembleDebug`.
5. **5-Phase Scope Review Gate:** Pause every 5 phases (`6, 11, 16, 21, 26, 31, 36, 41, 46, 51, 56, 61, 67`) to audit scope against `docs/roadmap-all-screens.md` and lock upcoming decisions (`D1..D7`).

## Phases

| Phase | Name | Status |
|-------|------|--------|
| 1 | [KMP Gradle Matrix & Starter Assets](./phase-01-kmp-gradle-and-starter-assets.md) | Completed |
| 2 | [Screen 01 — Today Tear-Off Sheet](./phase-02-screen-today-tear-off.md) | Completed |
| 3 | [Screen 02 — Month Dual Grid & Day Panel](./phase-03-screen-month-grid.md) | Completed |
| 4 | [Screen 03 — Day Detail 16-Block Almanac](./phase-04-screen-day-detail.md) | Completed |
| 5 | [Screen 04 — Lunar-Solar Converter & Date Math](./phase-05-screen-converter.md) | Completed |
| 6 | [Screen 05 — Settings Tab & 49-Theme Switcher](./phase-06-screen-settings-and-qa.md) | Completed |
| 7 | [Screen 06 — Holidays & Countdowns](./phase-07-screen-holidays.md) | Completed |
| 8 | [Screen 07 — Auspicious Hours Lookup](./phase-08-screen-hours-lookup.md) | Completed |
| 9 | [Screen 08 — Dual-Calendar Week View](./phase-09-screen-week.md) | Completed |
| 10 | [Screen 09 — 12-Month Year Overview](./phase-10-screen-year.md) | Completed |
| 11 | [Screen 10 — Tools Hub & Frequent Tools](./phase-11-screen-tools-hub.md) | Completed |
| 12 | [Screen 11 — Events, Plans & Countdowns Tab](./phase-12-screen-events-tab.md) | Completed |
| 13 | [Screen 12 — Event Create/Edit & Lunar Recurrence](./phase-13-screen-event-edit.md) | Completed |
| 14 | [Screen 13 — Event Detail, Checklist & Share](./phase-14-screen-event-view.md) | Completed |
| 15 | [Screen 14 — Past Events History](./phase-15-screen-past-events.md) | Completed |
| 16 | [Screen 15 — Alarm Clock List](./phase-16-screen-alarm-clock.md) | Completed |
| 17 | [Screen 16 — Alarm Create & Edit](./phase-17-screen-alarm-edit.md) | Completed |
| 18 | [Screen 17 — Daily Notes Notebook](./phase-18-screen-notes.md) | Completed |
| 19 | [Screen 18 — Rich Note fmt v1 Editor](./phase-19-screen-note-edit.md) | Completed |
| 20 | [Screen 19 — Quick Notes & Memory Journal](./phase-20-screen-memory-list.md) | Completed |
| 21 | [Screen 20 — Memory Editor & Word Suggestions](./phase-21-screen-memory-edit.md) | Completed |
| 22 | [Screen 21 — Global Search & Date Jump](./phase-22-screen-global-search.md) | Completed |
| 23 | [Screen 22 — iCalendar .ics Event Import](./phase-23-screen-event-import.md) | Completed |
| 24 | [Screen 23 — External Calendar Sources & Feeds](./phase-24-screen-calendar-sources.md) | Completed |
| 25 | [Screen 24 — Imported External Events](./phase-25-screen-imported-events.md) | Completed |
| 26 | [Screen 25 — Quotes Library & Calligraphy Card](./phase-26-screen-quotes.md) | Completed |
| 27 | [Screen 26 — Seasonal Greetings Library](./phase-27-screen-greetings.md) | Completed |
| 28 | [Screen 27 — Calendar & Cultural Knowledge](./phase-28-screen-knowledge.md) | Completed |
| 29 | [Screen 28 — Traditional Prayers (Van Khan)](./phase-29-screen-van-khan.md) | Completed |
| 30 | [Screen 29 — Custom Prayer Editor](./phase-30-screen-van-khan-edit.md) | Completed |
| 31 | [Screen 30 — Ceremonial Oration (Van Te) & TTS](./phase-31-screen-van-te.md) | Completed |
| 32 | [Screen 31 — Buddhist Teachings (Loi Phat Day)](./phase-32-screen-loi-phat-day.md) | Completed |
| 33 | [Screen 32 — Settings: Personal Birth Profile](./phase-33-screen-personal-profile.md) | Completed |
| 34 | [Screen 33 — Age Compatibility (Pair & Group)](./phase-34-screen-age-compatibility.md) | Completed |
| 35 | [Screen 34 — Auspicious Date Picker by Task](./phase-35-screen-auspicious-date-picker.md) | Completed |
| 36 | [Screen 35 — House-Building Age Check](./phase-36-screen-house-building-age.md) | Completed |
| 37 | [Screen 36 — Interactive Lo Ban Ruler](./phase-37-screen-lo-ban-ruler.md) | Pending |
| 38 | [Screen 37 — Five-Element Feng Shui Plants](./phase-38-screen-feng-shui-plants.md) | Pending |
| 39 | [Screen 38 — Live Feng Shui Sensor Compass](./phase-39-screen-compass.md) | Pending |
| 40 | [Screen 39 — 8-Ring Bat Trach & Son Huong Geomancy](./phase-40-screen-geomancy.md) | Pending |
| 41 | [Screen 40 — Visual Family Tree & Kinship Graph](./phase-41-screen-family-tree.md) | Pending |
| 42 | [Screen 41 — Family Relations Matrix & Inspector](./phase-42-screen-family-relations.md) | Pending |
| 43 | [Screen 42 — 12 Western Zodiac Signs](./phase-43-screen-zodiac-signs.md) | Pending |
| 44 | [Screen 43 — 12 Eastern Zodiac & Cuu Dieu](./phase-44-screen-horoscope-cuu-dieu.md) | Pending |
| 45 | [Screen 44 — 12-Palace Tu Vi Chart](./phase-45-screen-tu-vi-chart.md) | Pending |
| 46 | [Screen 45 — 78-Card Tarot Spread Table](./phase-46-screen-tarot.md) | Pending |
| 47 | [Screen 46 — Tarot Card Meaning Detail](./phase-47-screen-tarot-card.md) | Pending |
| 48 | [Screen 47 — Tarot Reading History](./phase-48-screen-tarot-history.md) | Pending |
| 49 | [Screen 48 — 52-Card Playing Card Divination](./phase-49-screen-playing-cards.md) | Pending |
| 50 | [Screen 49 — Playing Cards Reading History](./phase-50-screen-playing-cards-history.md) | Pending |
| 51 | [Screen 50 — I Ching Coin Toss & 64 Hexagrams](./phase-51-screen-i-ching.md) | Pending |
| 52 | [Screen 51 — Pythagorean Numerology Profile](./phase-52-screen-numerology.md) | Pending |
| 53 | [Screen 52 — Interactive Palmistry Guide](./phase-53-screen-palmistry.md) | Pending |
| 54 | [Screen 53 — Dream Dictionary & Symbol Lookup](./phase-54-screen-dream-dictionary.md) | Pending |
| 55 | [Screen 54 — Full Theme Gallery & .lunayatheme Import](./phase-55-screen-theme-gallery.md) | Pending |
| 56 | [Screen 55 — Theme Color, Font & Pattern Customizer](./phase-56-screen-theme-customize.md) | Pending |
| 57 | [Screen 56 — Daily & Occasion Background Gallery](./phase-57-screen-daily-backgrounds.md) | Pending |
| 58 | [Screen 57 — 12x24 Grid Drag-and-Drop Theme Studio](./phase-58-screen-theme-editor.md) | Pending |
| 59 | [Screen 58 — Greeting & Postcard Studio Hub](./phase-59-screen-card-hub.md) | Pending |
| 60 | [Screen 59 — Greeting Card Designer & Bitmap Export](./phase-60-screen-card-maker.md) | Pending |
| 61 | [Screen 60 — Shareable Event Countdown Card](./phase-61-screen-countdown-card.md) | Pending |
| 62 | [Screen 61 — First-Run Heritage Onboarding](./phase-62-screen-onboarding.md) | Pending |
| 63 | [Screen 62 — Settings: Account & Cloud Sync](./phase-63-screen-account-and-sync.md) | Pending |
| 64 | [Screen 63 — E2EE Recovery Code & Biometric Setup](./phase-64-screen-recovery-code.md) | Pending |
| 65 | [Screen 64 — E2EE Recovery Code Unlock Entry](./phase-65-screen-code-entry.md) | Pending |
| 66 | [Screen 65 — Encrypted .lunayabackup Export & Restore](./phase-66-screen-backup.md) | Pending |
| 67 | [Screen 66 — Dedicated OSS Licenses Inspector](./phase-67-screen-oss-licenses.md) | Pending |

## Dependencies & Decision Gates

- **Host & Build Baseline:** Windows 10 x86_64, JDK `21`, Android SDK `compileSdk = 35` (`minSdk = 26`, `targetSdk = 35`, build-tools `36.0.0`), Gradle `9.3.1`, AGP `9.1.1` (`com.android.kotlin.multiplatform.library`), Kotlin `2.2.21`, CMP `1.10.0`, SQLDelight `2.3.2`, Detekt `2.0.0-alpha.8`; `iosMain` kept compile-clean every phase.
- **Decisions Locked Before Entry:** `D2` (Lunar leap/day-30 recurrence) before **Phase 13**; `D5` (`.ics` parser engine) before **Phase 23**; `D6` (Backend/AI/CDN offline-first vs self-hosted) before **Phases 20, 46, 57, 60, 63**; `D7` (Original editorial copy rewrite) before **Phases 26–28, 32, 38, 43, 47, 52–54**; `D3` (Age scoring & Tết/Lập Xuân boundary) before **Phases 34, 36**; `D4` (Tử Vi school) before **Phase 45**; `D1` (`dayNotes` AAD collection name) before **Phase 63**.
