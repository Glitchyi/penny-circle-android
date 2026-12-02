# UI/UX audit — Penny Circle 0.3.1 (2026-12-02)

Method: built the 0.3.1 debug APK, ran it on a Pixel 7 emulator (API 36), went through onboarding → Today →
Add purchase → Activity → Circle → Settings in Light Horizon and Violet Night, and counted component use in `app/src/main/java`.
The current screens are in `design/exports/before-current-0.3.1*.png`. The proposed fix is `DESIGN.md`.

## Verdict
The app works and is accessible, but it lacks a **system**. Each screen was polished on its own, so the parts do not
read as one product. Fixing this means consolidating components rather than restyling them one by one.

## Findings (by severity)

| # | Severity | Finding | Evidence | Fix in DESIGN.md |
| --- | --- | --- | --- | --- |
| A1 | **Bug** | Completing onboarding crashed once with `IllegalArgumentException: Key today was used multiple times`. A relaunch recovered | Emulator run | Investigate duplicate `key` in a lazy list or saveable state on first Today load; add a regression test |
| A2 | High | Three primary-button implementations look and feel different (`AccentButton` blurred elevation, `HardShadowButton` hard offset, ~160 raw Material `Button`/`TextButton`/`OutlinedButton` calls) | grep census | §4 PennyButton |
| A3 | High | Five container styles: `NotebookSurface` ×30, `.glass()` ×12, `Card` ×25, `Surface` ×39, tinted `StatTile` | grep census | §4 PennyCard |
| A4 | High | 14 corner radii in use (2–28dp); the brand contract names only 8/10/12 | grep census | §3.2 five radii |
| A5 | High | Spacing has no scale: page margins of 12/14/16/18/20/24dp and stack gaps from 2 to 22dp | grep census | §3.1 |
| A6 | High | Screens read colours from both `MaterialTheme.colorScheme` (137 uses) and `LocalPennyTokens` (62), so theme changes drift | grep census | §11 tokens only |
| A7 | Medium | The Today hero spends its space on a large empty area plus two tiles that repeat the hero's data; the "Purchases" list starts under the fold and the sticky Add button covers it | `today_*_seeded.png` | §7.1 rings hero + status line |
| A8 | Medium | Seven different bottom-sheet styles and seven `AlertDialog`s; sheets jump to full height between steps rather than growing | Add purchase, Finish | §4 PennyTray |
| A9 | Medium | Decorative noise: radial glow + dot grid on every screen, 22 gradient brushes, and a gradient icon blob on the no-circle state | `AuroraBackground.kt`, Circle | §3.6 delight-only gradients |
| A10 | Medium | Mono uppercase labels appear several times per card ("SPENT TODAY", "0% OF LIMIT", "THIS WEEK", "NO STREAK YET"), which competes with the figures | Today | §3.4 one overline per section |
| A11 | Medium | Haptics are ad hoc (13 direct calls, 5 constants) and celebrations exist only for finishing the day | grep census | §6 reward vocabulary |
| A12 | Low | 18 letter-spacing values (0.8–1.8sp) | grep census | §3.4 |
| A13 | Low | Chips wrap into ragged rows ("Other" and "Impulse" alone on a line) and selected chips rely on a thin border | Add details | §4 PennyChip (fill + check) |
| A14 | Low | The settings theme picker is a 2×2 grid of large cards that pushes the other settings far down | Settings | §7.5 thumbnails row |

## What is already good (keep)
- Four well-tested themes with contrast tests (`ThemeContrastTest`, `CategoryContrastTest`).
- Reduced-motion plumbing (`LocalReducedMotion`, `PennyMotion`) and the sliding nav indicator.
- Impulse is marked with text as well as colour. TalkBack merges the hero semantics.
- The keypad stays the default, with the dial as an option. Copy is honest and non-shaming.
- Data safety: a versioned `StateCodec` (schema 3), atomic writes, and corrupt-file quarantine.

## Not verified here
TalkBack on a physical device, OEM haptics strength, frame timing on the Xiaomi 17 and OnePlus Nord 6e, and the Mint Night
and Signal Blue themes on the live app.
