# 3.9.2 — public-facing redesign

- New **Sage** design: warm paper background, deep forest green, soft sage surfaces and a restrained terracotta accent. It is now the default for new users and existing users without a saved choice.
- Extracted the design system into `ui/theme/Theme.kt` (colour roles, typography, shapes) so every screen and both light/dark modes come from one token set instead of theme logic living inside `HomeScreen.kt`.
- Fixed the design not reaching the authentication and onboarding screens: they now receive the selected design and use the same theme.
- Onboarding's "Así queda tu plan" card now uses theme colours instead of hardcoded dark colours, so it follows the selected look and light/dark mode.
- Design picker: five options with colour swatches, wrapped in rows so they cannot overflow on narrow screens. The appearance description no longer claims dark mode is the default.
- Home header now carries a persistent `GYMTRACKER` mark and date above a larger display headline.
- Sage selected chips use a sage tint instead of the old peach secondary container, and field outlines are darker for clearer boundaries.
- Repo links, legal pages, Play listing and beta kit updated to the new `luisnzx/GymTracker` repository and Pages path.

Presentation-only change: routines, data, sync and behaviour are unchanged. The previous look remains available under Profile → Diseño → Clásico.