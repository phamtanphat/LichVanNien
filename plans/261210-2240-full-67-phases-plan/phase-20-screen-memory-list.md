# Phase 20 — Screen 19: Quick Notes & Memory Journal (`MemoryListDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 19 Design Spec (created in this phase): `design-system/lich-van-nien/pages/19-memory-list.md`
- [Cluster Technical Spec](../../openspec/specs/ghi-chu-memory-ai/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-19-memory-list.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P2
- **Status:** Completed
- **Complexity:** M
- **Blocked By:** Phase 18
- **Blocks:** Phase 21
- **Scope:** **1 Screen Only (`MemoryListScreen`)** displaying stream-of-consciousness Quick Notes / Memories / Dream reflections (`day_note` with `memory:<id>` namespace), mood/topic tags, and folding in the pluggable `AiClient` abstraction (offline-first per **Decision D6**).

## Key Insights
- **Decision D6 Must Be Locked First:** Original vendor endpoint (`lunaya-ai-proxy.unfreezehq.workers.dev`) must NEVER be called. Design `AiClient` (`domain.ai`) as an interface with `OfflineHeuristicStoryAnalyzer` enabled by default (extracting Vietnamese date/mood/topic keywords locally with zero network calls) and an optional user-configured/self-hosted HTTPS endpoint gated by explicit opt-in consent & quota.
- **Storage Reuse Without Schema Change:** Memories store in `day_note` using `date_key = "memory:<yyyy-MM-dd>:<uuid>"` so SQLite v36 schema stays 100% intact.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\19-memory-list.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-19-memory-list.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Tag filter chips (`Tất cả`, `Ký ức`, `Giấc mơ`, `Ý tưởng`), chronological memory cards with Solar/Lunar timestamp + offline keyword/mood summary pills, `Ghi nhanh` FAB, and AI opt-in/offline status notice.
- **Design Sign-Off Checklist:**
  - [ ] Offline mode works seamlessly as a first-class feature with zero broken 'AI Error' banners when no server is configured.

## Requirements
### Functional
1. **Domain Slice (`MemoryRepository` & `domain.ai.AiClient`):** `MemoryRepository` over `day_note` (`memory:*` keys), `AiClient` interface + `AiPrefs` (consent + daily quota) + `OfflineHeuristicStoryAnalyzer` (deterministic local tag/reflection extractor).
2. **Screen 19 UI (`ui.memory.MemoryListScreen`):** `MemoryListViewModel` + `MemoryListScreen` with tag filters, search, delete, and `+` / tap navigation to `MemoryEditDestination` (route declared here; full editor wired in Phase 21).

### Non-Functional
- Zero network calls on startup or when `AiPrefs.remoteEndpoint` is unconfigured.

## Architecture & Data Flow
``mermaid
flowchart LR
    DB["day_note (date_key LIKE 'memory:%')"] --> MR["MemoryRepository"]
    AI["AiClient (OfflineHeuristicStoryAnalyzer / Optional Self-Hosted D6)"] --> VM["MemoryListViewModel"]
    MR --> VM --> UI["MemoryListScreen -> MemoryEditDestination"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\openspec\specs\ghi-chu-memory-ai\spec.md (record locked Decision D6 offline-first AI policy)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tools\ToolRegistry.kt (enable `memory`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\19-memory-list.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-19-memory-list.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\data\notes\MemoryRepository.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\domain\ai\{AiClient,AiPrefs,StoryAnalysis,OfflineHeuristicStoryAnalyzer}.kt`
- **Create (Screen 19 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\memory\{MemoryListUiState,MemoryListViewModel,MemoryListScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\domain\ai\OfflineStoryAnalyzerTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\memory\MemoryListViewModelTest.kt`

## Implementation Steps
1. **Lock Decision D6 & Design First:** Record D6 in `openspec/specs/ghi-chu-memory-ai/spec.md`, author `pages/19-memory-list.md` and `preview/screen-19-memory-list.html`.
2. **Implement `MemoryRepository` & `AiClient`:** Build partitioned `day_note` storage and `OfflineHeuristicStoryAnalyzer`.
3. **Build `MemoryListViewModel` & `MemoryListScreen`:** Wire into `MemoryListDestination` and `ToolRegistry`.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Record locked Decision D6 in `openspec/specs/ghi-chu-memory-ai/spec.md`
- [x] Approved HTML mockup ready (`preview/screen-19-memory-list.html`); refine `pages/19-memory-list.md` only if edge cases arise during coding
- [x] Implement `MemoryRepository` (`memory:*` namespace) and `AiClient` (`OfflineHeuristicStoryAnalyzer`)
- [x] Implement `MemoryListViewModel` and `MemoryListScreen`
- [x] Pass `OfflineStoryAnalyzerTest`, `MemoryListViewModelTest`, and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `OfflineStoryAnalyzerTest` and `MemoryListViewModelTest` (confirming daily notes and memories never mix).
- `:androidApp:assembleDebug` succeeds with working `MemoryListScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Accidental hardcoding of third-party vendor URL | Low × Critical | Enforce zero vendor URLs in source via unit test assertion; default `AiClient` is 100% offline. |

## Security Considerations
- Require explicit user consent flag before any external AI HTTP call can ever be enabled.

## Next Steps
- Proceed to **Phase 21** (`phase-21-screen-memory-edit.md`) for Screen 20 (`MemoryEditScreen`) + **5-Phase Scope Review Gate #4 (Phases 17–21)**.
