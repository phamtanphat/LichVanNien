# Lich Van Nien — Complete Screen Navigation Flow & Logic Specification

> Authoritative navigation and interaction map for all **66 user-facing screens** (`Screen 01` → `Screen 66`, built across **Phases 02–67** of [plans/261210-2240-full-67-phases-plan/plan.md](../plans/261210-2240-full-67-phases-plan/plan.md) atop Phase 01 KMP Foundation).
> Mind-map luồng đi vào 66 màn hình & link từng file mockup HTML riêng: [screen-flow-mindmap.md](../design-system/lich-van-nien/preview/screen-flow-mindmap.md).

---

## 1. Cold-Start Boot Gate, Deep Links & System Entry Flow

Every launch enters through `LichVanNienApp` → `StartGate`, holding the warm `paper` background until the first `SettingsRepository` emission (`< 15ms`, zero Onboarding flash for returning users).

```mermaid
flowchart TD
    LAUNCH["App Launch / OS Intent"] --> SG{"StartGate\n(onboardingCompleted?)"}
    SG -->|"false (First Run)"| S61["Screen 61: OnboardingScreen\n(Theme + Optional DOB + Mùng 1/Rằm)"]
    S61 -->|"Complete / Skip"| ROOT["Adaptive Root Shell\n(FloatingNavBar / SideRail)"]
    SG -->|"true"| INT{"Pending LaunchAction?\n(Deep Link / Shortcut / File)"}
    INT -->|"None"| S01["Screen 01: TodayScreen\n(Default Tab)"]
    INT -->|"CONVERT shortcut"| S04["Screen 04: ConvertScreen"]
    INT -->|"NEW_EVENT shortcut"| S12["Screen 12: EventEditScreen"]
    INT -->|"Open .ics file"| S22["Screen 22: EventImportScreen"]
    INT -->|"Open .lunayatheme"| S54["Screen 54: ThemeGalleryScreen"]
    INT -->|"Open .lunayabackup"| S65["Screen 65: BackupScreen"]
    INT -->|"lichvannien://day/YYYY-MM-DD"| S03["Screen 03: DayDetailScreen"]
    INT -->|"E2EE New Device Sync"| S64["Screen 64: CodeEntryScreen"]
    ROOT --> S01
```

### Supported Deep Links, Shortcuts & Document Intents
| Trigger | Target Screen | Phase | Validation & Guard |
|---|---|---|---|
| Home Shortcut `app.lichvannien.action.CONVERT` | `ConvertDestination` (Screen 04) | 05 | Defaults to `todayInVietnam` |
| Home Shortcut `app.lichvannien.action.NEW_EVENT` | `EventEditDestination` (Screen 12) | 13 | Opens blank Solar/Lunar form |
| `lichvannien://day/<YYYY-MM-DD>` | `DayDetailDestination` (Screen 03) | 04 | Clamped to `1900-01-01..2199-12-31` |
| `lichvannien://event-share#<b64url>` | `EventImportDestination` (Screen 22) | 23 | Max `4096` bytes decoded JSON |
| Document Open `text/calendar` (`.ics`) | `EventImportDestination` (Screen 22) | 23 | Hard `<= 2 MiB`, `<= 200k` RRULE steps |
| Document Open `.lunayatheme` | `ThemeGalleryDestination` (Screen 54) | 55 | Zip-slip check, `<= 10 MiB`, `ThemeValidator` |
| Document Open `.lunayabackup` | `BackupDestination` (Screen 65) | 66 | 29-byte header + AES-GCM auth before DB write |

---

## 2. Adaptive 4-Tab Shell & `DateJumpState` Cross-Tab Contract

- **Phone (`width < 600dp`):** Bottom `FloatingNavBar` (`4` tabs: `Hôm nay`, `Tháng`, `Sự kiện`, `Cài đặt`) hidden automatically on deep child screens (`DayDetail`, `EventEdit`, `ThemeEditor`, etc.).
- **Tablet (`width >= 600dp`):** Left `SideRail` with persistent 4-tab access; `TodayScreen` centers at `maxWidth = 560dp` unless the active theme defines `layout.tablet`.
- **`DateJumpState` Singleton Contract:** Whenever a child screen (`ConvertScreen`, `YearScreen`, `WeekScreen`, `SearchScreen`, `HolidaysScreen`) asks to jump to a date on `Month` or `Today`, it writes `DateJumpState.requestJump(targetDate, targetTab)` and pops/switches to the top-level tab using `launchSingleTop = true` + `restoreState = true` — **never** pushing a duplicate `MonthScreen` onto the back stack.

```mermaid
flowchart LR
    T1["Tab 1: Screen 01 Today"] <--> T2["Tab 2: Screen 02 Month"]
    T2 <--> T3["Tab 3: Screen 11 Events"]
    T3 <--> T4["Tab 4: Screen 05 Settings"]
    T1 -. "☰ TodayToolsSheet" .-> HUB["Screen 10: ToolsHub\n(Central Launcher for 30+ Tools)"]
    S04["Screen 04: Convert"] -. "DateJumpState" .-> T2
    S09["Screen 09: Year"] -. "DateJumpState" .-> T2
    S21["Screen 21: GlobalSearch"] -. "DateJumpState" .-> T1
```

---

## 3. Cluster-by-Cluster Navigation Flowcharts

### 3.1 Core Calendar & Lookup (`Screens 01–10` · Phases 02–11)
```mermaid
flowchart LR
    S01["01 Today"] -->|"Tap Date / Lunar / Can Chi"| S03["03 DayDetail"]
    S01 -->|"☰ Sheet → Đổi ngày"| S04["04 Convert"]
    S01 -->|"☰ Sheet → Ngày lễ"| S06["06 Holidays"]
    S01 -->|"☰ Sheet → Giờ tốt"| S07["07 HoursLookup"]
    S01 -->|"☰ Sheet → Xem tuần / năm"| S08["08 Week"] & S09["09 Year"]
    S01 -->|"☰ Sheet → Tất cả tiện ích"| S10["10 ToolsHub"]
    S02["02 Month"] -->|"Chi tiết →"| S03
    S02 -->|"⇄ Header"| S04
    S02 -->|"Tap Year Title"| S09
    S02 -->|"Week Toggle"| S08
    S03 -->|"⇄ Header"| S04
    S03 -->|"Tap Good Hours"| S07
    S06 -->|"Tap Holiday"| S03
    S04 -->|"Xem chi tiết"| S03
    S04 -->|"Xem trong Tháng"| S02
    S08 -->|"Tap Day"| S03
    S09 -->|"Tap Month"| S02
```

### 3.2 Events, Plans, Reminders & Alarms (`Screens 11–16` · Phases 12–17)
```mermaid
flowchart LR
    S11["11 Events Tab"] -->|"+ FAB"| S12["12 EventEdit"]
    S11 -->|"Tap Event"| S13["13 EventView"]
    S11 -->|"Lịch sử đã qua"| S14["14 PastEvents"]
    S11 -->|"Báo thức"| S15["15 AlarmClock"]
    S13 -->|"Chỉnh sửa"| S12
    S13 -->|"Tạo thẻ đếm ngược"| S60["60 CountdownCard"]
    S14 -->|"Tap Past Event"| S13
    S15 -->|"+ / Tap Alarm"| S16["16 AlarmEdit"]
    S02["02 Month (DayEventsPanel)"] -->|"+ Sự kiện"| S12
    S02 -->|"Tap Event"| S13
```

### 3.3 Notes, Memories & Global Search (`Screens 17–21` · Phases 18–22)
```mermaid
flowchart LR
    S10["10 ToolsHub"] --> S17["17 Notes"] & S19["19 MemoryList"]
    S03["03 DayDetail"] -->|"Ghi chú ngày này"| S18["18 NoteEdit (fmt v1)"]
    S17 -->|"+ / Tap Note"| S18
    S19 -->|"+ / Tap Memory"| S20["20 MemoryEdit"]
    S21["21 GlobalSearch"] -->|"Date / Holiday"| S03
    S21 -->|"Event"| S13["13 EventView"]
    S21 -->|"Note"| S18
    S21 -->|"Tool"| S10
```

### 3.4 External `.ics` & System Calendars (`Screens 22–24` · Phases 23–25)
```mermaid
flowchart LR
    S11["11 Events Tab"] -->|"Nhập .ics"| S22["22 EventImport"]
    S11 -->|"Nguồn lịch ngoài"| S23["23 CalendarSources"]
    S05["05 Settings"] -->|"Đồng bộ lịch ngoài"| S23
    S23 -->|"Xem sự kiện đã nhập"| S24["24 ImportedEvents"]
    S24 -->|"Sao chép sang Cá nhân"| S12["12 EventEdit"]
```

### 3.5 Culture, Prayers & Buddhist Teachings (`Screens 25–31` · Phases 26–32)
```mermaid
flowchart LR
    S01["01 Today (Tap Quote)"] --> S25["25 Quotes + Calligraphy"]
    S10["10 ToolsHub"] --> S25 & S26["26 Greetings"] & S27["27 Knowledge"] & S28["28 VanKhan"] & S30["30 VanTe (TTS)"] & S31["31 LoiPhatDay"]
    S28 -->|"+ Tạo / Nhân bản"| S29["29 VanKhanEdit"]
    S25 -->|"Tạo thiệp"| S59["59 CardMaker"]
    S26 -->|"Tạo thiệp"| S59
```

### 3.6 Personal Profile, Feng Shui, Lo Ban & La Kinh (`Screens 32–39` · Phases 33–40)
```mermaid
flowchart LR
    S05["05 Settings"] -->|"Hồ sơ cá nhân"| S32["32 PersonalProfile\n(Bát Tự + Cung Phi)"]
    S32 -. "Autofill DOB/CungPhi" .-> S33["33 XemTuoi"] & S34["34 ChonNgay"] & S35["35 LamNha"] & S37["37 FengShuiPlants"] & S38["38 Compass"]
    S10["10 ToolsHub"] --> S33 & S34 & S35 & S36["36 LoBan (3 Scales)"] & S37 & S38
    S34 -->|"Xem ngày"| S03["03 DayDetail"]
    S34 -->|"Tạo sự kiện"| S12["12 EventEdit"]
    S35 -->|"Chọn ngày động thổ"| S34
    S38 -->|"La Kinh 8 Vòng →"| S39["39 Geomancy (8 Rings)"]
```

### 3.7 Family Tree & 3-Region Kinship (`Screens 40–41` · Phases 41–42)
```mermaid
flowchart LR
    S10["10 ToolsHub"] --> S40["40 FamilyTree\n(2D DAG + Bulk Giỗ Sync)"]
    S40 -->|"Bảng xưng hô Bắc/Trung/Nam →"| S41["41 FamilyRelations"]
    S40 -. "BulkReminders" .-> S11["11 Events Tab"]
```

### 3.8 Tử Vi, Astrology & Divination (`Screens 42–53` · Phases 43–54)
```mermaid
flowchart LR
    S10["10 ToolsHub"] --> S42["42 Zodiac (12)"] & S43["43 Horoscope / Cửu Diệu"] & S44["44 Tử Vi (12 Palaces)"]
    S10 --> S45["45 Tarot (78)"] & S48["48 Bài Tây (52)"] & S50["50 I Ching (64)"] & S51["51 Numerology"] & S52["52 Palmistry"] & S53["53 DreamDictionary"]
    S43 -->|"Văn khấn dâng sao"| S28["28 VanKhan"]
    S45 -->|"Tap Card"| S46["46 TarotCard Detail"]
    S45 -->|"Lịch sử"| S47["47 TarotHistory"] --> S46
    S48 -->|"Lịch sử"| S49["49 BaiTayHistory"]
    S53 -->|"Ghi chép giấc mơ"| S20["20 MemoryEdit"]
```

### 3.9 Theme Studio `12×24` & Card Studio (`Screens 54–60` · Phases 55–61)
```mermaid
flowchart LR
    S05["05 Settings"] -->|"Kho 49+ giao diện"| S54["54 ThemeGallery (.lunayatheme)"]
    S54 -->|"Tùy biến màu/font"| S55["55 ThemeCustomize"]
    S54 -->|"Hình nền theo ngày"| S56["56 DailyBackgrounds"]
    S55 -->|"Mở Theme Studio 12×24 →"| S57["57 ThemeEditor (Drag & Drop)"]
    S10["10 ToolsHub"] --> S58["58 CardHub (8 Art Styles)"]
    S58 --> S59["59 CardMaker (PNG Export)"] & S60["60 CountdownCard"]
```

### 3.10 Onboarding, Account, E2EE, Backup & Licenses (`Screens 61–66` · Phases 62–67)
```mermaid
flowchart LR
    S05["05 Settings"] -->|"Xem lại giới thiệu"| S61["61 Onboarding"]
    S05 -->|"Tài khoản & Đồng bộ"| S62["62 AccountAndSync (dayNotes)"]
    S62 -->|"Thiết lập E2EE"| S63["63 RecoveryCode (FLAG_SECURE)"]
    S62 -->|"Mở khóa thiết bị mới"| S64["64 CodeEntry (FLAG_SECURE)"]
    S05 -->|"Sao lưu .lunayabackup"| S65["65 Backup (600k PBKDF2)"]
    S05 -->|"Giấy phép OSS"| S66["66 OSS Licenses (366+)"]
```

---

## 4. Complete 66-Screen Transition Matrix (`Screen 01` → `Screen 66`)

| Sc | Ph | Route | Entry Points (From) | Exit Actions (To) | Key Args & State | Back Behavior |
|---|---|---|---|---|---|---|
| **01** | 02 | `TopDestination.Today` | Cold start, Bottom Nav | `03`, `04`, `06..10`, `25`, `TodayToolsSheet` | `DateJumpState`, `LocalLichTheme` | Exits app / closes `TodayToolsSheet` first |
| **02** | 03 | `TopDestination.Month` | Bottom Nav, `DateJumpState` | `03`, `04`, `08`, `09`, `12`, `13`, `21` | `visibleYearMonth`, `selectedDate` | Switches to Tab `01 Today` |
| **03** | 04 | `DayDetailDestination` | `01`, `02`, `04`, `06`, `08`, `21`, `34`, Deep link | `04`, `07`, `18`, `34` | `isoDate: String` (`1900..2199`) | Pops back stack |
| **04** | 05 | `ConvertDestination` | `01`, `02`, `03`, `10`, Shortcut `CONVERT` | `03`, `02` (`DateJumpState`) | `initialIsoDate?`, `initialMode` | Pops back stack |
| **05** | 06 | `TopDestination.Settings` | Bottom Nav | `23`, `32`, `54`, `55`, `56`, `61`, `62`, `65`, `66` | `AppSettings` (DataStore) | Switches to Tab `01 Today` |
| **06** | 07 | `HolidaysDestination` | `01` Sheet, `10` ToolsHub | `03`, `60` | `selectedYear`, `pinnedHolidayIds` | Pops back stack |
| **07** | 08 | `HoursDestination` | `01` Sheet, `03`, `10` | `03` | `initialIsoDate?` | Pops back stack |
| **08** | 09 | `WeekDestination` | `01` Sheet, `02`, `10` | `03`, `02` (`DateJumpState`) | `initialIsoDate?` | Pops back stack |
| **09** | 10 | `YearDestination` | `01` Sheet, `02` Year tap, `10` | `02` (`DateJumpState`) | `initialYear?` | Pops back stack |
| **10** | 11 | `ToolsDestination` | `01` Sheet, `21` GlobalSearch | All 30+ shipped tool screens | `ToolRegistry`, `FrequentTools` | Pops back stack |
| **11** | 12 | `TopDestination.Events` | Bottom Nav | `12`, `13`, `14`, `15`, `21`, `22`, `23` | `EventRepository`, `TodoRepository` | Switches to Tab `01 Today` |
| **12** | 13 | `EventEditDestination` | `11`, `13`, `02`, `24`, `34`, Shortcut `NEW_EVENT` | Pops to caller (reschedules reminders) | `eventId?`, `initialIsoDate?`, `editScope` | Unsaved-changes guard -> Pop |
| **13** | 14 | `EventViewDestination` | `11`, `02`, `14`, `21` | `12`, `60`, `PlatformShareSheet` | `eventId`, `occurrenceIso` | Pops back stack |
| **14** | 15 | `PastEventsDestination` | `11` Header | `13` | `windowMonths = 24` | Pops back stack |
| **15** | 16 | `AlarmClockDestination` | `11`, `10` | `16` | `AlarmRepository` | Pops back stack |
| **16** | 17 | `AlarmEditDestination` | `15` | Pops to `15` (schedules exact alarm) | `alarmId?` | Pops back stack |
| **17** | 18 | `NotesDestination` | `10` | `18` | `DayNoteRepository` (ISO keys) | Pops back stack |
| **18** | 19 | `NoteEditDestination` | `17`, `03`, `02`, `21` | Pops (flushes debounced auto-save) | `isoDate` (`fmt` v1) | Flushes save -> Pop |
| **19** | 20 | `MemoryListDestination` | `10` | `20` | `MemoryRepository` (`memory:*`) | Pops back stack |
| **20** | 21 | `MemoryEditDestination` | `19`, `53` | Pops to caller | `memoryId?`, `initialTag?` | Flushes save -> Pop |
| **21** | 22 | `SearchDestination` | `01`, `02`, `11` | `01`/`02` (`DateJumpState`), `03`, `13`, `18`, `10` | Debounced query `150ms` | Pops back stack |
| **22** | 23 | `EventImportDestination` | `11`, OS `.ics` Intent, Share URL | Pops to `11` or `23` | `uri?` / `rawPayload?` (`<= 2 MiB`) | Pops back stack |
| **23** | 24 | `CalendarSourcesDestination` | `11`, `05` | `22`, `24` | `calendar_source`, `READ_CALENDAR` | Pops back stack |
| **24** | 25 | `ImportedEventsDestination` | `23`, `11` | `12` (Clone to personal) | `sourceId?` | Pops back stack |
| **25** | 26 | `QuotesDestination` | `01` Quote tap, `10` | `59` CardMaker, `CalligraphySheet` | 344 clean quotes (`0` `app-cu`) | Closes sheet -> Pop |
| **26** | 27 | `LoiChucDestination` | `10` | `59` CardMaker, `PlatformShareSheet` | `greetings_authored.json` | Pops back stack |
| **27** | 28 | `KienThucDestination` | `10` | Inline article reader | `knowledge_articles_authored.json` | Closes open article -> Pop |
| **28** | 29 | `VanKhanDestination` | `10`, `43`, Checklist `prayer_id` | `29` VanKhanEdit | `van_khan.json` + `prayer`, `KeepScreenAwake` | Releases wake lock -> Pop |
| **29** | 30 | `VanKhanEditDestination` | `28` | Pops to `28` | `prayerId?`, `templateId?` | Unsaved guard -> Pop |
| **30** | 31 | `VanTeDestination` | `10` | Inline TTS player | `van_te.json`, `PlatformSpeaker`, `KeepScreenAwake` | Stops TTS + wake lock -> Pop |
| **31** | 32 | `LoiPhatDayDestination` | `10` | `PlatformSpeaker`, Share | `phap_cu_authored.json` | Stops TTS -> Pop |
| **32** | 33 | `SettingsSection("profile")` | `05` Settings | Pops to `05` (updates `ProfileRepository`) | `PersonalProfile`, `BatTrachCungPhi` | Pops back stack |
| **33** | 34 | `XemTuoiDestination` | `10` | Inline Pair/Group views | `ProfileRepository`, `AcquaintanceRepository`, D3 | Pops back stack |
| **34** | 35 | `ChonNgayDestination` | `10`, `03`, `35` | `03` DayDetail, `12` EventEdit | `chon_ngay.json` (12 tasks), 60-day scan | Pops back stack |
| **35** | 36 | `LamNhaDestination` | `10` | `34` ChonNgay (Động thổ) | `ProfileRepository`, Tam Tai/Kim Lâu/Hoang Ốc | Pops back stack |
| **36** | 37 | `LoBanDestination` | `10` | Interactive 3-scale Canvas | `522 / 429 / 388 mm` state | Pops back stack |
| **37** | 38 | `CayDestination` | `10` | Plant detail sheet | `feng_shui_plants_authored.json`, `ProfileRepository` | Closes sheet -> Pop |
| **38** | 39 | `CompassDestination` | `10` | `39` Geomancy (passes locked degree) | `PlatformHeadingSensor` / manual fallback | Unregisters sensor -> Pop |
| **39** | 40 | `GeomancyDestination` | `38`, `10` | Zoomable 8-ring inspector | `initialDegree?`, `ProfileRepository` | Pops back stack |
| **40** | 41 | `FamilyDestination` | `10` | `41` FamilyRelations, Member Sheet | 5 SQLite family tables, `BulkReminders` | Closes sheet -> Pop |
| **41** | 42 | `FamilyRelationsDestination` | `40` | Pairwise 3-region inspector | `treeId`, `memberA?`, `memberB?` | Pops back stack |
| **42** | 43 | `ZodiacDestination` | `10` | 12 signs + pair harmony | `zodiac_profiles_authored.json` | Pops back stack |
| **43** | 44 | `HoroscopeDestination` | `10` | `28` VanKhan (Dâng sao) | `CuuDieuEngine`, `ProfileRepository` | Pops back stack |
| **44** | 45 | `LaSoDestination` | `10` | `4×4` `BanCo` + Palace Detail Card | `TuViChartEngine` (Nam Phái D4) | Closes palace card -> Pop |
| **45** | 46 | `TarotDestination` | `10` | `46` TarotCard, `47` TarotHistory | `tarot_draw` (`kieu_trai` 1, 3) | Pops back stack |
| **46** | 47 | `TarotCardDestination` | `45`, `47` | Prev/Next card stepper | `slug`, `reversed`, `tarot_meanings_authored.json` | Pops back stack |
| **47** | 48 | `TarotHistoryDestination` | `45` | `46` TarotCard | `tarot_draw WHERE kieu_trai IN (1, 3)` | Pops back stack |
| **48** | 49 | `BaiTayDestination` | `10` | `49` BaiTayHistory | `tarot_draw` (`kieu_trai` 101, 103) | Pops back stack |
| **49** | 50 | `BaiTayHistoryDestination` | `48` | Reading modal | `tarot_draw WHERE kieu_trai IN (101, 103)` | Pops back stack |
| **50** | 51 | `GieoQueDestination` | `10` | Toss / 64-Hexagram dictionary | `kinh_dich_64_authored.json`, 6-line toss | Pops back stack |
| **51** | 52 | `ThanSoHocDestination` | `10` | `3×3` Birth Chart + Pinnacles | `numerology_authored.json`, `ProfileRepository` | Pops back stack |
| **52** | 53 | `TuongTayDestination` | `10` | Interactive `BanTayVe` Canvas | `tuong_tay_authored.json` | Pops back stack |
| **53** | 54 | `GiaiMongDestination` | `10` | `20` MemoryEdit | `giai_mong_authored.json`, `VietnameseTextNormalizer` | Pops back stack |
| **54** | 55 | `ThemeGalleryDestination` | `05`, `01` Sheet, `.lunayatheme` | `55` ThemeCustomize, `56` DailyBackgrounds | 49 builtins + `InstalledThemeStore` | Pops back stack |
| **55** | 56 | `ThemeCustomizeDestination` | `54`, `05` | `57` ThemeEditor | `baseThemeId`, `OkLab` contrast guard | Unsaved guard -> Pop |
| **56** | 57 | `DailyBackgroundGalleryDestination` | `54`, `05` | `PlatformPhotoPicker` -> `01` Today | 12 heritage scenes + local photo scrim | Pops back stack |
| **57** | 58 | `ThemeEditorDestination` | `55`, `54` | Saves v2 theme -> `01` Today | `GridEditorEngine` (`12×24`, undo/redo) | Unsaved guard -> Pop |
| **58** | 59 | `CardHubDestination` | `10` | `59` CardMaker, `60` CountdownCard | 8 procedural heritage art styles | Pops back stack |
| **59** | 60 | `CardMakerDestination` | `58`, `25`, `26` | `PlatformImageSharer` (`1080×1350` PNG) | `templateId?`, `initialText?` | Unsaved guard -> Pop |
| **60** | 61 | `CountdownCardDestination` | `58`, `06`, `13` | `PlatformImageSharer` (`1:1 / 4:5 / 9:16`) | `eventId?`, `holidayId?` | Pops back stack |
| **61** | 62 | `OnboardingDestination` | `StartGate` (first run), `05` | `01` Today (`onboardingCompleted = true`) | Theme + Profile + `Mùng 1 & Rằm` | Disabled on first run (`Bỏ qua` exits); Pops from `05` |
| **62** | 63 | `SettingsSection("account")` | `05` | `63` RecoveryCode, `64` CodeEntry, `65` Backup | `DocSyncService` (`dayNotes` D1), D6 offline-first | Pops back stack |
| **63** | 64 | `RecoveryCodeDestination` | `62` | Pops to `62` after acknowledgement | `FLAG_SECURE`, BiometricPrompt, `CryptoSelfTest` | Clears clipboard timer & `FLAG_SECURE` -> Pop |
| **64** | 65 | `CodeEntryDestination` | `62` (New Device) | Pops to `62` & triggers `DocSyncService` | `FLAG_SECURE`, Crockford Base32 checksum | Zeroizes buffers & `FLAG_SECURE` -> Pop |
| **65** | 66 | `BackupDestination` | `05`, `62`, `.lunayabackup` | `PlatformBackupDocumentLauncher` | 29-byte header + `600k` PBKDF2 + AES-GCM | Zeroizes password -> Pop |
| **66** | 67 | `LicensesDestination` | `05` | Full SPDX license text modal | `licenses.json` (366+) + `OFL.txt` | Closes modal -> Pop |

---

## 5. Lifecycle & Security Guardrails During Navigation

1. **`FLAG_SECURE` Screens (`63 RecoveryCode`, `64 CodeEntry`):** Set Android `WindowManager.LayoutParams.FLAG_SECURE` on entry and restore on `DisposableEffect.onDispose` so screenshots and Recents switcher never capture E2EE recovery phrases.
2. **Wake-Lock & Hardware Cleanup (`28 VanKhan`, `30 VanTe`, `31 LoiPhatDay`, `38 Compass`):** Always release `FLAG_KEEP_SCREEN_ON`, stop `TextToSpeech`, and unregister `SensorManager` listeners inside `DisposableEffect.onDispose`.
3. **Predictable Back Stack:** Screens with inline readers or sheets (`01 TodayToolsSheet`, `25 CalligraphySheet`, `27 Knowledge`, `40 FamilyMemberEditor`, `44 PalaceDetailCard`, `66 LicenseModal`) always dismiss the active sheet/reader on the first Back press before popping the route.
