# GymTracker — design direction (developer-crafted, Hevy-inspired utility)

This file is the contract for the app's visual language. It is deliberately short and
concrete: every rule below maps to something a reviewer can check in `app/src/main_minimal`.

## Direction

A training tool used mid-session, fast and glanceable. One strong typographic hierarchy,
flat matte surfaces, a single restrained accent. It borrows the structural rhythm of Hevy
(big numbers, slim data rows, a compact primary action) without importing its visual noise.

## Palette

- True dark canvas: `#000000` / `#0A0A0C`.
- Flat matte tiles: `#161618` to `#1C1C1E`.
- Zero gradients, zero glowing borders, zero large bright off-white hero slabs.
- One accent, used sparingly: active tab, active chip, primary icon, primary action.
- Body and subtitle text keep >= 4.5:1 contrast against `#161618` / `#1C1C1E`.

## Imagery

- No photos and no exercise thumbnails on `Home` or `Routines` by default.
  Typography plus thin outline icons only.
- Exercise form media lives only in the dedicated exercise detail/guide screen, when the
  user explicitly opens an exercise to see how to perform it.
- Optional thumbnails stay available behind `RoutineCardStyle.THUMBNAILS`, off by default.

## Typography

- Native Android system sans-serif (`FontFamily.SansSerif` / Roboto). No bundled display
  faces, no fictional or missing font assets.
- `Bold` / `SemiBold` for titles and large numbers; `Normal` / `Medium` for body and
  subtitles. No `Thin`, `ExtraLight` or `Light`.
- `fontFeatureSettings = "tnum"` on weights, reps, totals and timers (applied in the type
  scale so every numeric style inherits it).
- Sentence case for headings and labels; no tracked uppercase eyebrows.

## Shapes and rhythm

- 8–10.dp radii by default (`CornerStyle.SOFT` = 10.dp, buttons 10.dp, chips 8.dp).
  `Sharp` is 6.dp, `Rounded` is 20.dp for users who ask for it.
- 8.dp spacing grid. No pill-shaped full-width buttons, no 20–24.dp bento cards.
- `COMPACTO` renders flat `HorizontalDivider` rows with 6.dp radii; `ENFOQUE` hides the
  plan and featured-exercise modules.
- Aligned shared edges: labels, values and icons share one leading line; trailing counts
  and actions share one trailing edge.

## Copy

- Direct nouns and verbs only. No eyebrows (`GYMTRACKER`, `TODAY'S SESSION`,
  `STANDARD TOOLS`, `LAST SESSION`), no helper sentences that restate the control, no
  marketing filler.
- Keep real numbers, destructive/safety notices, and empty states that say what to do next.
- English and Spanish strings live in `EnglishStrings.kt` / the Spanish literals; every
  user-visible string must exist in both or fall back deliberately.

## LayoutConfig defaults

`LayoutConfig.DEFAULT` is: `EQUILIBRADO`, `SURFACE`, `SOFT` (10.dp), `NORMAL` density,
`RoutineCardStyle.LIST`, all five home sections enabled. `COMPACTO` switches to
`DIVIDER_LIST`, 6.dp corners, compact density and list routines. `ENFOQUE` keeps only
the session, stats and last-session modules.
