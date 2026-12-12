# Android UI Framework Closure — 2026-12-02

## Snapshot

- Repository: `/Users/minliny/Developer/Reader/.worktrees/rebuild-android-m4-20261202`
- Branch: `rebuild/android-m4-20261202`
- Audited HEAD: `92c5d78fb17717b31aef14fe96217a587ba32f81`
- Scope: typography/theme closure, reading/manga insets, shared design primitives, low-conflict page migration.
- Change policy: preserve parallel WIP, no commit, no push, no Gradle, no adb, no generated-file edits.

## Required Polish Slots

| Marker | Location | Current contract | Status |
|---|---|---|---|
| `UI_POLISH_SLOT: button-press-decoration` | `app/src/main/kotlin/io/reader/rebuild/design/ReaderControlPrimitives.kt:77` | `ReaderButton` keeps the Material ripple as its pressed-state ownership boundary. No page owns a second press animation. | `DEFERRED` |
| `UI_POLISH_SLOT: local-semantic-metrics-promotion` | `app/src/main/kotlin/io/reader/rebuild/design/ReaderUILocalMetrics.kt:9` | Android-only reading radii are named locally until a matching role is added to generated `ReaderDesignMetrics`. | `DEFERRED` |
| `UI_POLISH_SLOT: shadow-radius-tokenization` | `app/src/main/kotlin/io/reader/rebuild/design/ReaderSurfacePrimitives.kt:35` | Floating-bar elevation is named locally; platform shadow color already comes from `ReaderColors.shadow`. Remaining custom shadow radii stay outside this closure. | `DEFERRED` |
| `UI_POLISH_SLOT: sheet-drag-handle-decoration` | `app/src/main/kotlin/io/reader/rebuild/design/ReaderSurfacePrimitives.kt:66` | `ReaderSheetShell` keeps one bounded content surface and omits the design-system drag-handle decoration until the final visual specification is approved. | `DEFERRED` |
| `UI_POLISH_SLOT: no-cover-spine-decoration` | `app/src/main/kotlin/io/reader/rebuild/design/ReaderContentPrimitives.kt:33` | `ReaderNoCover` keeps the semantic placeholder background and icon; the decorative spine line is deferred with the remaining cover art treatment. | `DEFERRED` |
| `UI_POLISH_SLOT: global-visual-refinement` | Workspace-wide | Pixel-level spacing, elevation, stroke, typography rhythm and final golden acceptance are intentionally outside this framework-closure pass. | `DEFERRED_TO_UI_POLISH` |

## iOS → Android Primitive Map

The implementation follows `rebuild-ios-baseline-20261201/Sources/ReaderDesign/UI/ReaderPrimitives.swift`.
The target list names 16 new Compose primitives plus the existing `ReaderTopBar` slot extension; the new set is complete with no missing primitive in this closure.

| iOS | Compose | Android file | Status |
|---|---|---|---|
| `ReaderOverlayState` | `ReaderOverlayState` | `design/ReaderOverlayPrimitives.kt:16` | `MIGRATED` |
| `ReaderMotion` | `ReaderMotion` | `design/ReaderOverlayPrimitives.kt:35` | `MIGRATED` |
| `ReaderButton` | `ReaderButton` / `ReaderButtonKind` | `design/ReaderControlPrimitives.kt:42` | `MIGRATED` |
| `ReaderCard` | `ReaderCard` | `design/ReaderControlPrimitives.kt:113` | `MIGRATED` |
| `ReaderSearchField` | `ReaderSearchField` | `design/ReaderFieldPrimitives.kt:36` | `MIGRATED` |
| `ReaderTextField` | `ReaderTextField` | `design/ReaderFieldPrimitives.kt:60` | `MIGRATED` |
| `ReaderToggleRow` | `ReaderToggleRow` | `design/ReaderControlPrimitives.kt:131` | `MIGRATED` |
| `ReaderSegmentedControl` | `ReaderSegmentedControl<T>` | `design/ReaderControlPrimitives.kt:159` | `MIGRATED` |
| `ReaderChoiceRow` | `ReaderChoiceRow` | `design/ReaderControlPrimitives.kt:206` | `MIGRATED` |
| `ReaderTopBar` | `ReaderTopBar(title, leading, trailing)` slot extension | `design/ReaderPageChrome.kt:23` | `MIGRATED` |
| `ReaderFloatingBottomBar` | `ReaderFloatingBottomBar` | `design/ReaderSurfacePrimitives.kt:22` | `MIGRATED` |
| `ReaderSheetShell` | `ReaderSheetShell` | `design/ReaderSurfacePrimitives.kt:60` | `MIGRATED` |
| `ReaderDialogShell` | `ReaderDialogShell` | `design/ReaderSurfacePrimitives.kt:75` | `MIGRATED` |
| `ReaderNoCover` | `ReaderNoCover` | `design/ReaderContentPrimitives.kt:28` | `MIGRATED` |
| `ReaderBookRow` | `ReaderBookRow` | `design/ReaderContentPrimitives.kt:44` | `MIGRATED` |
| `ReaderAdaptiveShell` | `ReaderAdaptiveShell` | `design/ReaderLayoutPrimitives.kt:23` | `MIGRATED` |
| `ReaderPageScaffold` | `ReaderPageScaffold` | `design/ReaderLayoutPrimitives.kt:42` | `MIGRATED` |

## Theme and Chrome Closure

- Segment rail ARGB values are removed from `design/ReaderTheme.kt:55-66`; all rail, border, thumb and shade colors resolve through `ReaderThemeTokens`/`ReaderAppRole`.
- `readerTextStyle` remains color-free and keeps `PlatformTextStyle(includeFontPadding = false)` plus `LineHeightStyle` in `design/ReaderTypography.kt:43-44`. Page-level text still selects semantic `LocalReaderColors` foregrounds.
- The five reading-control radii no longer use literals at call sites. They resolve through `ReaderUILocalMetrics` in `features/reading/ReadingControls.kt:74,124,156,215,249`.
- Reading appearance exposes all eight paper themes in two rows of four (`features/reading/ReadingControls.kt:210`).
- Reading system-bar icon appearance now follows the selected paper foreground for status and navigation bars (`features/reading/ReadingScreen.kt:348-353`).
- Manga controls reserve status/navigation safe areas (`features/manga/MangaReaderChrome.kt:29,48`); image content and the collapsed control button reserve the corresponding chrome height/inset (`features/manga/MangaReadingScreen.kt:86-102,131`).
- Online/text reading already applies bottom and horizontal `safeDrawing` before the control island (`features/reading/ReadingScreen.kt:263-264`); no second parent inset was added.

## Page Migration

| Surface | Migrated primitives | Status |
|---|---|---|
| Settings | `ReaderCard`, `ReaderSegmentedControl`, `ReaderToggleRow`, `ReaderChoiceRow`, `ReaderButton`, all eight paper choices | `MIGRATED` |
| Global search | `ReaderSearchField`, `ReaderButton`, `ReaderCard` | `MIGRATED` |
| Book detail | `ReaderCard`, `ReaderFloatingBottomBar`, `ReaderButton` | `MIGRATED` |
| Downloads | `ReaderCard`, `ReaderButton`; coordinator/message ownership unchanged | `MIGRATED` |
| Bookshelf | `ReaderCard`, `ReaderBookRow`, `ReaderButton`; bespoke view-mode switch retained | `MIGRATED` |

## Pin / Baseline Snapshot

- `pins.json` now carries the requested revisions: Core `44f45c83…`, Reader-UI `00797043d3f992946fe196b23e62ef1e1fc5bb3c`, HarmonyOS `756a705881bb05725ff157491c3741c5d00417ec`.
- `python3 scripts/sync-pinned.py --check` projects from those Git objects and verifies 39 inputs and 49 outputs, with no output drift. The script also confirms the UI runtime’s Harmony binding and the Harmony pair’s Core commit are ancestors of the selected pins.
- The exact UI checkout is `/Users/minliny/Developer/Reader/.worktrees/reader-ui-baseline-0079704`, whose HEAD is the pinned `00797043d3f992946fe196b23e62ef1e1fc5bb3c`; UI contract verification explicitly sets `READER_UI_DIR` to that worktree.
- The generated pin ledger records four non-fatal UI manifest declaration drifts (`theme/registry.json`, `source-switch.visual.json`, and generated Android/iOS theme token files). They are recorded explicitly in `pinned-inputs.sha256.json`; no generated file was rewritten by this UI pass.

## Deferred / Unchanged

- `ReaderApp` shell and route tree: this UI pass did not modify them, avoiding conflict with the M4 agent.
- Source management, source login, source report, source switch and editor routes: `DEFERRED`.
- Reading message-host consolidation and source/page-specific message adapters: `DEFERRED`.
- Manga deep actions, including currently no-op menu/search/save semantics: `DEFERRED`.
- Promotion of local reading metrics into the generated `ReaderDesignMetrics` contract: `DEFERRED`.
- Golden image review and visual acceptance: `DEFERRED_TO_UI_POLISH` because rendering changes require a separate approved pass.

## Verification

- `python3 scripts/sync-pinned.py --check`: `PASS` — 39 input hashes and 49 pinned output hashes, 0 drift.
- `git diff --check`: `PASS` for the touched UI paths.
- `python3 scripts/check-layout.py`: `PASS` — 208 non-generated files, longest 800 lines; feature imports remain acyclic and `ReaderAppRole` references outside `design` remain zero.
- Non-generated line limit: `PASS`; every new/modified UI file is far below 800 lines.
- `scripts/gradle.sh --offline --max-workers=1 --console=plain :app:compileDebugKotlin :app:compileDebugUnitTestKotlin :app:compileDebugAndroidTestKotlin`: `PASS`.
- `scripts/gradle.sh --offline --max-workers=1 --console=plain :app:testDebugUnitTest`: `PASS` — 54 tests, 0 failures, 34 goldens.
- `READER_UI_DIR=/Users/minliny/Developer/Reader/.worktrees/reader-ui-baseline-0079704 node scripts/check-ui-contract.mjs`: `PASS`.
- `NOT_RUN`: final APK build, adb install, device journey, pixel diff, user acceptance.
