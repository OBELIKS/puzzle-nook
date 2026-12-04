# Puzzle Nook

## Purpose
Offline Android app (Kotlin, Jetpack Compose) with 31 logic puzzles for phones with a stylus and colour
e-ink tablets. Every puzzle is generated on the device and solvable by step-by-step logic. See [README.md](README.md).

## Run / test
Needs JDK 17+ (set `JAVA_HOME` if the default `java` is older) and the Android SDK with platform 36
(`ANDROID_HOME` or `sdk.dir` in `local.properties`). The wrapper fetches Gradle 8.14.7. No CI. Windows: `.\gradlew.bat`.
- Compile check: `./gradlew :app:compileDebugKotlin`
- Debug APKs (arm64, x86_64): `./gradlew :app:assembleDebug` → `app/build/outputs/apk/debug/PuzzleNook-<version>-<abi>-debug.apk`
- All unit tests (about 1 min): `./gradlew :app:testDebugUnitTest`
- One class: `./gradlew :app:testDebugUnitTest --tests "com.puzzlenook.settings.HelpRulesTest"` (`--rerun` if up to date)
- Lint (about 1 min): `./gradlew :app:lintDebug` (report in `app/build/reports/`); no formatter, `kotlin.code.style=official`.
- Release: `./gradlew :app:assembleRelease` gives unsigned APKs (`-unsigned.apk`); sign with `apksigner` (not verified).

## Code map
Under `app/src/main/java/com/puzzlenook/`. A KDoc block at the top of each logic/generator file holds that
game's rules, encodings and difficulty levels.
- `MainActivity.kt`: screens (home, menu, game, settings, stats), one view model per game
- `sudoku/`: digit games and Fillomino; `SudokuGenerator.kt` (`Variant` enum of all games), `GameState`,
  `SudokuViewModel`, `DigitLogic`, `Latin*.kt`, `KillerSolver`, `GameStore.kt` (saves, stats)
- `shade/`: shading games (Star Battle to LITS), logic + generator per game, `ShadeState`, `ShadeViewModel`
- `slither/`: Slitherlink, Masyu, Yajilin, Galaxies; `Loop.kt` holds the shared loop reasoning
- `nonogram/` (its `Mark` enum is shared), `region/` (Shikaku), `bridges/`, `hidato/`, `ink/` (digit recognisers: ML Kit, templates)
- `settings/`: `AppSettings`, `HelpRules.kt` (hint and reveal limits)
- `ui/`: screens, `GameCommon`, `GameLayout`, `HowToPlay`, `PauseUi`, `NookAlertDialog`; boards in `ui/<package>`;
  `ui/ink/` stylus input (incl. Onyx pen, the settings practice pad)
- `ui/theme/`: `Theme.kt` palettes, `BoardColors.kt` (`LocalBoardColors`, `boardLines()`), `UiZoom`
- `app/src/main/res/values/` and `values-sl/`: all UI text (English, Slovene)
- `app/src/test/java/com/puzzlenook/`: unit tests in the same packages; fixtures in `app/src/test/resources/`

## Conventions
- No UI text in code: strings go in `values/strings.xml` and `values-sl/strings.xml` (Slovene, informal
  "ti" form), counts via `<plurals>`; non-Compose code passes `UiText` or `@StringRes`.
- Every puzzle must be solvable by logic: generate against the game's logic solver, test every difficulty
  with it, and check uniqueness by brute force on small grids. Hints point at the cell the solver settles first.
- Never rename a `Variant` store name: saved games and stats are keyed by it.
- Boards take colours only from `LocalBoardColors` and line widths from `boardLines()`; colour literals live
  only in `ui/theme`. Black and white pieces (pearls, Kropki dots, Takuzu circles) stay black and white.
- E-ink has no red: wrong lines are dashed (`ui/slither/WrongDash.kt`), wrong cells get a white mark.
  With error marks off, boards use `shownWrong(i)`, never `isWrong(i)`.
- Game screens use `GameLayout`, show `PausedPane` and call `PauseOnStop`; every view model has
  `pause()`/`resume()`. Dialogs use `NookAlertDialog`. Portrait only.
- A new game needs: `Variant`, generator + logic + tests, view model, board, screen, `MainActivity` wiring,
  `HowToPlay`, strings in both languages.
- Pull requests go against `main`; list user-facing changes under `## Unreleased` in `CHANGELOG.md`. `main` gets
  one squashed commit per release: accepted PRs are applied in the development repo, closed, and ship with the next release.

## Gotchas
- Generators have wall-clock budgets, so results depend on CPU speed. Tests use half the CPU threads
  (`maxParallelForks` in `app/build.gradle.kts`) to keep generators from starving; don't raise it.
- Test fixtures are recorded, not regenerated: never rewrite `shade_saves.txt`; `slither_fixture.txt` only
  with env `SLITHER_FIXTURE_WRITE=1`; `logic_regression_5b.txt` holds old-code results, keep it.
- Keep `targetSdk = 35` (with 36, Android 16 ignores portrait-only on large screens). Compose BOM newer than
  2026.06.01, core-ktx 1.19+ and lifecycle 2.11+ need AGP 9.1 and compileSdk 37: don't bump them alone.
- The Onyx pen SDK comes from `repo.boox.com` (`settings.gradle.kts`) and needs Jetifier; the first build needs network.
- APK names are set through internal AGP API (`VariantOutputImpl`); an AGP upgrade may break it.
- "Could not close incremental caches": rerun with `--rerun-tasks`. R8 "parsing kotlin metadata" warnings are harmless.
- The emulator has no stylus: handwriting input needs a real device.
