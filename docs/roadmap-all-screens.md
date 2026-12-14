# Lich Van Nien — Complete Screen Roadmap

> One numbering only: **Phase 1..67**. **Phase 1 is the foundation (already done). Every other phase = exactly one screen** (66 screens). Section headings below are plain labels, not a second level of planning.
> Screen inventory: 4 top tabs + 57 sub-destinations + 4 overlay/sub-screens + 1 split Settings section (`Profile` / `Account & Sync`) = **66 screen phases** (see [screen-navigation-flow.md](./screen-navigation-flow.md)).
> Cx (S/M/L) are planning estimates, not measurements.

## Rules

1. **One screen per phase.** A phase never builds a second screen.
2. Each phase ships: design spec + HTML preview + only the data/domain/platform work that screen needs + live Compose UI + unit tests + runnable APK.
3. **Prerequisites live inside the first phase that needs them** (no separate "foundation" phases after Phase 1). Big phases are split into ordered checkpoints (each builds and passes tests) but stay one phase.
4. **Scope guard:** a phase may only build the screen listed for it here. After every 5 phases the user reviews shipped screens against this file before continuing.
5. Android-first (Windows host). `iosMain` stays compiling. iOS-only APIs map to Android equivalents (see Platform Mapping).
6. Spec authority: each screen cites `openspec/specs/<cluster>/spec.md`. If code and spec disagree, fix the spec first.

## Phase List

| Phase | Screen (Route) | Cluster | Cx | Needs phase | Notes / first-use prerequisites |
|---|---|---|---|---|---|
| 1 | KMP foundation (build, assets, fonts) | 12 | M | — | **Completed** |

> Master technical plan (all 67 phases in one folder): [plans/261210-2240-full-67-phases-plan/plan.md](../plans/261210-2240-full-67-phases-plan/plan.md)

### Core calendar
| Phase | Screen (Route) | Cluster | Cx | Needs | Notes |
|---|---|---|---|---|---|
| 2 | Today tear-off (`TopDestination.Today`) | 01 | L | 1 | **Completed** — lunar engine, theme v1→v2 migration, nav shell, `AutoLayout`, DataStore, Detekt & CI |
| 3 | Month dual grid (`TopDestination.Month`) | 01 | M | 2 | **Completed** — SQLDelight v36 (27 tables, `event_meta_full`, 11 indexes), `BuildMonthGrid`, `MonthScreen` + `DayEventsPanel` |
| 4 | Day detail (`DayDetailDestination`) | 01 | L | 3 | Brings: full almanac, 28 mansions, stars |
| 5 | Converter (`ConvertDestination`) | 01 | M | 4 | ConvertResult validation, date math |
| 6 | Settings tab + theme presets (`TopDestination.Settings`) | 09/12 | M | 5 | 49 presets, dark mode, locale, QA gate |

### Calendar completion
| Phase | Screen (Route) | Cluster | Cx | Needs | Notes |
|---|---|---|---|---|---|
| 7 | Holidays (`HolidaysDestination`) | 01 | S | 6 | 74 holidays, countdown, pin |
| 8 | Hours lookup (`HoursDestination`) | 01 | S | 6 | 12 hours + Lục Nhâm for any date |
| 9 | Week (`WeekDestination`) | 01 | M | 6 | |
| 10 | Year (`YearDestination`) | 01 | M | 6 | `BuildYearGrid` |
| 11 | Tools hub (`ToolsDestination`) | 01 | S | 6 | Entries enable as screens ship; `FrequentTools` ranking formula unknown |

### Events, plans, reminders
| Phase | Screen (Route) | Cluster | Cx | Needs | Notes |
|---|---|---|---|---|---|
| 12 | Events tab (`TopDestination.Events`) | 02 | M | 6 | Brings: notification engine (Android WorkManager/AlarmManager; iOS 64-pending cap) |
| 13 | Event edit (`EventEditDestination`) | 02 | L | 12 | Solar/lunar recurrence, This/Following/All, 11 plan templates. **Decision D2** |
| 14 | Event view (`EventViewDestination`) | 02 | M | 13 | Checklist, share via URL fragment |
| 15 | Past events (`PastEventsDestination`) | 02 | S | 13 | |
| 16 | Alarm clock (`AlarmClockDestination`) | 02 | M | 12 | AlarmManager exact alarms |
| 17 | Alarm edit (`AlarmEditDestination`) | 02 | S | 16 | |

### Notes, memory, search
| Phase | Screen (Route) | Cluster | Cx | Needs | Notes |
|---|---|---|---|---|---|
| 18 | Notes (`NotesDestination`) | 04 | S | 6 | `day_note` list |
| 19 | Note edit (`NoteEditDestination`) | 04 | L | 18 | RichNote `fmt` v1, undo/redo |
| 20 | Memory list (`MemoryListDestination`) | 04 | M | 18 | Local only; AI analysis needs **D6** |
| 21 | Memory edit (`MemoryEditDestination`) | 04 | M | 20 | Voice dictation, word suggestions |
| 22 | Global search (`SearchDestination`) | 04 | M | 13, 19 | Events, holidays, notes, tools, jump-to-date |

### External calendars
| Phase | Screen (Route) | Cluster | Cx | Needs | Notes |
|---|---|---|---|---|---|
| 23 | Event import (`EventImportDestination`) | 03 | L | 13 | **Decision D5**; 2 MiB / 200k-step caps |
| 24 | Calendar sources (`CalendarSourcesDestination`) | 03 | M | 23 | Subscriptions, 7 suggested feeds |
| 25 | Imported events (`ImportedEventsDestination`) | 03 | S | 23 | |

### Culture content
| Phase | Screen (Route) | Cluster | Cx | Needs | Notes |
|---|---|---|---|---|---|
| 26 | Quotes (`QuotesDestination`) | 08 | M | 6 | 350 quotes minus `app-cu`; favorites |
| 27 | Greetings (`LoiChucDestination`) | 08 | S | 6 | **Content must be authored** |
| 28 | Knowledge (`KienThucDestination`) | 08 | S | 6 | **Content must be authored** |
| 29 | Văn khấn (`VanKhanDestination`) | 08 | M | 6 | `van_khan.json` (8 categories) |
| 30 | Văn khấn edit (`VanKhanEditDestination`) | 08 | S | 29 | `prayer` table |
| 31 | Văn tế (`VanTeDestination`) | 08 | M | 6 | `van_te.json` (3), TTS |
| 32 | Lời Phật dạy (`LoiPhatDayDestination`) | 08 | M | 6 | **Content must be authored** |

### Feng shui and age compatibility
| Phase | Screen (Route) | Cluster | Cx | Needs | Notes |
|---|---|---|---|---|---|
| 33 | Settings › Personal profile (`SettingsSectionDestination`, slice 1) | 12 | S | 6 | Birth data used by all age tools |
| 34 | Age compatibility (`XemTuoiDestination`) | 06 | L | 33 | **Decision D3** |
| 35 | Date picker (`ChonNgayDestination`) | 06 | L | 34 | 12 tasks, 60-day scan |
| 36 | House-building age (`LamNhaDestination`) | 06 | M | 33 | Year boundary open (**D3**) |
| 37 | Lỗ Ban ruler (`LoBanDestination`) | 06 | M | 6 | 52.2 / 42.9 / 38.8 cm |
| 38 | Feng shui plants (`CayDestination`) | 06 | S | 33 | **Content must be authored** |
| 39 | Compass (`CompassDestination`) | 06 | L | 33 | Android SensorManager |
| 40 | Geomancy (`GeomancyDestination`) | 06 | L | 39 | 8 rings, Bát Trạch, 60 Thấu Địa |

### Family tree
| Phase | Screen (Route) | Cluster | Cx | Needs | Notes |
|---|---|---|---|---|---|
| 41 | Family tree (`FamilyDestination`) | 05 | L | 13, 33 | Graph layout, cycle check, kinship (3 regions), bulk reminders, export |
| 42 | Family relations (`FamilyRelationsScreen`) | 05 | M | 41 | |

### Tử vi, astrology, divination
| Phase | Screen (Route) | Cluster | Cx | Needs | Notes |
|---|---|---|---|---|---|
| 43 | Zodiac signs (`ZodiacDestination`) | 07 | M | 33 | **Content must be authored** |
| 44 | Horoscope / Cửu Diệu (`HoroscopeDestination`) | 07 | M | 33 | |
| 45 | Tử vi chart (`LaSoDestination`) | 07 | L | 33 | **Decision D4** |
| 46 | Tarot (`TarotDestination`) | 07 | L | 6 | `tarot_draw`; deck download needs **D6** |
| 47 | Tarot card (`TarotCardDestination`) | 07 | S | 46 | Meanings are copyrighted reference: **rewrite** |
| 48 | Tarot history (`TarotHistoryDestination`) | 07 | S | 46 | |
| 49 | Playing cards (`BaiTayDestination`) | 07 | M | 46 | Shares `tarot_draw` (101/103) |
| 50 | Playing cards history (`BaiTayHistoryDestination`) | 07 | S | 49 | |
| 51 | I Ching (`GieoQueDestination`) | 07 | M | 6 | 64 hexagrams |
| 52 | Numerology (`ThanSoHocDestination`) | 07 | M | 33 | Readings are reference: **rewrite** |
| 53 | Palmistry (`TuongTayDestination`) | 07 | M | 6 | **Content must be authored** |
| 54 | Dream dictionary (`GiaiMongDestination`) | 07 | M | 6 | **Content must be authored** |

### Themes and card studio
| Phase | Screen (Route) | Cluster | Cx | Needs | Notes |
|---|---|---|---|---|---|
| 55 | Theme gallery (`ThemeGalleryDestination`) | 09 | M | 6 | Full 49 + imported `.lunayatheme` |
| 56 | Theme customize (`ThemeCustomizeDestination`) | 09 | M | 55 | Colors, 11 fonts, 5 patterns |
| 57 | Daily backgrounds (`DailyBackgroundGalleryDestination`) | 09 | M | 55 | 1,524 remote (**D6**) + bundled |
| 58 | Theme editor / Studio (`ThemeEditorDestination`) | 09 | L | 56 | 12×24 drag-drop, zip-safe import |
| 59 | Card hub (`CardHubDestination`) | 08 | S | 26 | |
| 60 | Card maker (`CardMakerDestination`) | 08 | L | 59 | Offscreen render + share; AI greetings need **D6** |
| 61 | Countdown card (`CountdownCardDestination`) | 08 | M | 60 | |

### Account, E2EE, sync, backup
| Phase | Screen (Route) | Cluster | Cx | Needs | Notes |
|---|---|---|---|---|---|
| 62 | Onboarding (`OnboardingScreen`) | 12 | M | 6 | |
| 63 | Settings › Account & Sync (`SettingsSectionDestination`, slice 2) | 10 | L | 62 | Brings: sync engine (LWW + soft delete). Needs own Firebase (**D6**) |
| 64 | Recovery code (`RecoveryCodeScreen`) | 10 | M | 63 | Brings: E2EE crypto + startup self-test; biometric gate |
| 65 | Code entry (`CodeEntryScreen`) | 10 | S | 64 | |
| 66 | Backup (`BackupDestination`) | 10 | L | 13, 19, 41, 64 | `.lunayabackup` 29-byte header, 600k PBKDF2; byte-exact tests |
| 67 | OSS licenses (`LicensesDestination`) | 12 | S | 6 | 366 entries |

## Work folded into screen phases (not separate phases)

| Work | Built inside |
|---|---|
| Notification + alarm engine | Phase 12 |
| AI client (consent, quota, offline fallback) | Phase 20 (Memory analysis), reused in 60 |
| Home widgets (Android Glance) | Added as a feature of Phase 7 and 12 only if you request it; otherwise out of this roadmap |
| Deep links / quick actions | Phase 5 (`CONVERT`), Phase 13 (`NEW_EVENT`) |
| Cloud sync + E2EE | Phases 63–64 |
| iOS parity | Checked per phase by compile only; `.xcodeproj` is created on macOS |

## Platform Mapping (iOS-only in specs → Android)

| Original | Android equivalent |
|---|---|
| AlarmKit | AlarmManager `setAlarmClock` |
| WidgetKit / Live Activity | Jetpack Glance / foreground notification |
| EventKit | CalendarContract |
| Keychain + Face ID | Android Keystore + BiometricPrompt |
| StoreKit | Google Play Billing |
| AVSpeechSynthesizer | Android TextToSpeech |
| Apple Watch | Out of scope |

## Decisions to Lock (before the phase that needs them)

| ID | Decision | Before phase | Proposal (needs user confirmation) |
|---|---|---|---|
| D1 | Notes sync collection: `notes` vs `dayNotes` (spec conflict; name is inside the AES-GCM AAD) | 63 | `dayNotes` (e2ee spec is authority) |
| D2 | Lunar recurrence on leap month / day 30 of a 29-day month | 13 | Spec leaves it open; choose a rule and write it into the spec |
| D3 | Age-compatibility scoring weights; Tết vs Lập Xuân year boundary | 34 | Not recoverable from specs; define our own rules and document |
| D4 | Tử vi school (Bắc/Nam phái) and star tables | 45 | Choose one school |
| D5 | `.ics` parser: QuickJS/Zipline vs native Kotlin | 23 | Evaluate native first; Zipline is the spec baseline |
| D6 | Backend ownership: Firebase, AI proxy, art CDN, remote config | 20, 46, 57, 60, 63 | Original vendor endpoints cannot be reused; self-host or ship offline-only first |
| D7 | Content licensing: tarot/numerology text, quotes `app-cu`, i18n strings | 26, 47, 52 | Author original text (see `starter-kit/README.md`) |

## Review Gate (every 5 phases)

1. Every screen in the last 5 phases runs on Android and its tests pass.
2. No screen from a later phase was built (check against the Phase List).
3. Public contracts (repositories, `DateJumpState`, route classes) match what later phases expect.
4. Open decisions needed by the next phases are resolved and written into `openspec/`.
5. User signs off.
