# Puzzle Nook

An Android app with 31 logic puzzles that runs offline. It is made for phones with a stylus and for colour
e-ink tablets. Every puzzle is generated on the device and can be solved by step-by-step logic,
with no guessing needed.

## Download

Get the signed APK (arm64, Android 8.0 or newer) from the
[Releases](https://github.com/OBELIKS/puzzle-nook/releases) page. What changed in each version:
[CHANGELOG.md](CHANGELOG.md).

## Puzzles

| Group | Games |
|---|---|
| Digits | Sudoku, Killer Sudoku, Jigsaw Sudoku, Kakuro, Futoshiki, Calcudoku, Skyscrapers, Kropki, Suguru, Hidato |
| Shading | Nonogram, Star Battle, Hitori, Nurikabe, Takuzu, Mosaic, Light Up, Tents, Kurodoko, Norinori, Battleships, Aquarium, Heyawake, LITS |
| Lines | Slitherlink, Masyu, Yajilin, Bridges (Hashi) |
| Regions | Shikaku, Fillomino, Galaxies |

## Features

- Four difficulties (Easy, Medium, Hard, Expert). Each puzzle is generated and checked against
  that game's logic solver, and harder levels need harder techniques.
- Hints that point to the next cell the logic can settle. Optional error marks, plus help limits
  and time penalties for scoring.
- Handwritten digit input with a stylus (S Pen; low-latency pen on Onyx Boox devices).
- Colour themes (Nook, Material, Paper, Slate, High contrast) in light or dark, with the same board
  colours in every puzzle.
- E-ink theme: flat greys, no animation, and wrong cells marked without relying on red.
- Statistics and win history for each game and difficulty, and saved games for every puzzle.
- English and Slovene.

## Building

Requirements: JDK 17 or newer and the Android SDK (compileSdk 36). The app runs on Android 8.0
(API 26) or newer.

```powershell
.\gradlew.bat :app:assembleDebug        # debug APKs (arm64, x86_64)
.\gradlew.bat :app:testDebugUnitTest    # unit tests
.\gradlew.bat :app:assembleRelease      # unsigned release APKs
```

On Linux or macOS use `./gradlew`. APKs land in `app/build/outputs/apk/`, and there is one per CPU
type. Sign a release APK with `apksigner` before you install it.

## Project layout

The whole app lives in one module, `app`, with the package `com.puzzlenook`. Each family of games has its own
package (`sudoku`, `shade`, `slither`, `region`, `bridges`, `nonogram`, `hidato`) with its
generator, logic solver and state. The Compose screens and boards are in `ui`. Unit tests mirror
those packages under `app/src/test`.

## Contributing

[CLAUDE.md](CLAUDE.md) holds the working notes for contributors: build and test commands, a code map,
the project's conventions and known traps. Coding assistants such as Claude Code read it automatically,
but it is plain Markdown and worth a look before your first change.

Open pull requests against `main` and list user-facing changes under `## Unreleased` in
[CHANGELOG.md](CHANGELOG.md). `main` receives one commit per release, so accepted pull requests are
applied by the maintainer and ship with the next release; the pull request is then closed, not merged.

## License

Copyright (C) 2026 OBELIKS

This program is free software: you can redistribute it and/or modify it under the terms of the
GNU General Public License as published by the Free Software Foundation, either version 3 of the
License, or (at your option) any later version. See [LICENSE](LICENSE).

The app uses third-party libraries under their own licenses. Two of them are closed source:
Google ML Kit Digital Ink Recognition and the Onyx Boox SDK.
