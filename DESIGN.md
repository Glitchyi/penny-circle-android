# Penny Circle — Design Language v2 ("Calm Rings")

Status: **proposal, awaiting owner approval** (2026-12-02). Where this file conflicts with the visual
direction in `AGENTS.md` or `design-audit/brand-contract.md`, this file wins only after the owner
approves it. Section 13 lists the decisions that still need a yes or no.

Companion files:

| File | What it is |
| --- | --- |
| `design/mockups/penny-circle-v2.html` | High-fidelity mockups of every main screen. One self-contained HTML file; open it in any browser |
| `design/exports/*.png` | PNG exports of the mockups (light and dark) |
| `design/tokens.json` | Design tokens in a form that maps directly onto `Theme.kt` |
| `design/AUDIT.md` | The audit of the current UI that led to this proposal |

---

## 1. North star

> A calm, tactile notebook that makes one honest day feel like a small win, and makes your circle feel near.

We study four apps for how they behave and what they choose. We do not copy their branding:

| Reference | What we take | How it shows up in Penny Circle |
| --- | --- | --- |
| **Apple Fitness** | Closing rings is the reward loop. One bold metric per ring. Big rounded numerals. A dark, quiet canvas so the colour means something. Awards and streaks | The Today hero becomes three concentric rings: **Today**, **Week** and **No impulse**. The week strip uses mini rings, and an award appears when a day is finished |
| **Family** (crypto wallet) | Trays instead of new screens: a card rises, keeps the context visible behind it, and grows for the next step. "Fly, don't teleport." Rows with no lines between them. One font, lots of space. Numbers that roll | Add purchase, Purchase detail, Finish today and Cheer all open as **floating trays** that grow between steps. Amounts roll. Rows use a round leading icon, bold title, grey detail and the amount on the right, with no dividers |
| **Luma** | One warm gradient used only for delight. Neutral surfaces everywhere else. A rich cover for the "event" (here, the circle). A calendar-like feed grouped by date | Each circle gets a soft **cover gradient** made from its theme accent. Activity is grouped by day like a calendar. Gradients appear only in onboarding, the circle cover and celebrations |
| **Airbnb** | Strict component discipline: one button family, one card, one list row, an 8pt grid, generous whitespace, photography or illustration in place of chrome, a floating search pill and a clear sticky CTA | One `Penny*` component per job, enforced by lint. Clear page rhythm with 24dp margins. A single sticky primary action per screen |
| (Uber, from the earlier brief) | Monochrome base, one strong action colour, high-contrast type, a bottom sheet as the main interaction | Neutral ink base, one accent per theme, and bottom-sheet-first flows |

### Principles

1. **One of everything.** One button family, one card, one row, one tray and one chip. If a screen needs a
   new look, the system gets a new variant first; screens never get one-off styling.
2. **Show the next useful thing.** Each screen has one obvious primary action and reveals more as it
   becomes relevant (Family's simplicity).
3. **Fly, don't teleport.** Every change shows where it came from and where it went. Trays grow, numbers
   roll and rings fill. Nothing pops in without motion unless reduced motion is on.
4. **Reward honesty, never shame.** Closing a ring, finishing the day and logging an impulse truthfully
   all earn a positive moment. Going over the limit is stated calmly.
5. **Colour carries meaning.** Neutral surfaces, with colour reserved for the rings, the primary action
   and status. Colour is never the only signal: every status also has text and an icon or shape.
6. **Feels native to Android.** We use Material 3 behaviour (predictive back, system navigation, TalkBack,
   font scaling) under our own visual skin.

---

## 2. Compatibility and data safety (non-negotiable)

This redesign changes the **presentation layer only**.

- `applicationId` stays `com.spendingbuddy.app`. The signing key under `../private-signing/` is unchanged.
- The persisted state file `filesDir/buddy-state.json` (`StateCodec`, `STATE_SCHEMA_VERSION = 3`) is
  **not** changed. No field is renamed or removed. Any future field must be optional with a default
  and must go through a codec migration with a `StateCodecTest` case.
- The theme preference (`penny_ui` / `theme`) keeps the ids `light_horizon`, `violet_night`, `mint_night`
  and `signal_blue`. If a new theme is ever added, it must get a new id. An unknown id falls back to
  `light_horizon`, which is the current behaviour.
- Peer sync payloads (`p2p/`) are untouched, so a v2 phone and a 0.3.1 phone in the same circle still sync.
- `minSdk` is unchanged. Every v2 effect (blur, haptic primitives, predictive-back animation) must have a
  fallback for the lowest supported API level. See §8.
- Release gate: install the v2 APK **over** a 0.3.1 install that has seeded data (purchases, a circle,
  presets, a theme), then check that everything is still there. Add an instrumented upgrade test for this.

---

## 3. Foundations

### 3.1 Spacing — 4dp base, 8dp rhythm

| Token | dp | Use |
| --- | --- | --- |
| `space.1` | 4 | Icon-to-label gap, ring stroke gap |
| `space.2` | 8 | Gap between chips, tight stacks |
| `space.3` | 12 | Row internal padding (vertical) |
| `space.4` | 16 | Card padding, gap between list rows |
| `space.5` | 20 | Tray padding |
| `space.6` | 24 | **Page margin**, gap between sections |
| `space.8` | 32 | Gap between hero and content |
| `space.10` | 40 | Top of screen to large title |
| `space.14` | 56 | Bottom inset above the floating nav |

Rule: values outside this scale are lint errors (§12).

### 3.2 Radius

| Token | dp | Use |
| --- | --- | --- |
| `radius.sm` | 10 | Chips, small badges, keypad keys |
| `radius.md` | 16 | Inputs, list-row press highlight, stat tiles |
| `radius.lg` | 24 | Cards |
| `radius.xl` | 32 | Trays and sheets (all four corners; a tray floats 8dp from the screen edges) |
| `radius.full` | 999 | Buttons, the nav pill, avatars, segmented control |

Five values replace the 14 found in the audit. **Buttons are pills** (Family/Airbnb), not 12dp rectangles.

### 3.3 Elevation

There are three levels. Hard offset shadows are retired (decision D3).

| Level | Light themes | Dark themes | Use |
| --- | --- | --- | --- |
| `elev.0` flat | surface + no border | surface2 on bg, no border | Cards in a list, stat tiles |
| `elev.1` raised | `0 1 2 rgba(16,12,32,.06), 0 4 16 rgba(16,12,32,.06)` | 1dp `border` hairline | Hero card, standalone cards |
| `elev.2` floating | `0 8 32 rgba(16,12,32,.14)` | 1dp hairline + 40% black scrim behind | Trays, nav pill, toasts, sticky CTA |

Hairlines remain the depth cue in dark themes, which keeps the current brand. In light themes the soft
shadow replaces the border, so cards stop looking boxed in.

### 3.4 Typography — Geist and Geist Mono (unchanged families, new scale)

| Role | Font | Size/Line | Weight | Tracking | Use |
| --- | --- | --- | --- | --- | --- |
| `figure.xl` | Geist | 64/68 | Bold | -0.04em | The amount spent today (tabular figures) |
| `figure.lg` | Geist | 40/44 | Bold | -0.03em | Amount on the keypad, ring legend values |
| `figure.md` | Geist | 24/28 | SemiBold | -0.02em | Stat tile values, row amounts in the hero list |
| `title.xl` | Geist | 32/38 | Bold | -0.02em | Large screen title ("Today") |
| `title.lg` | Geist | 22/28 | SemiBold | -0.01em | Tray and section titles |
| `title.md` | Geist | 17/22 | SemiBold | 0 | Row titles, card titles |
| `body` | Geist | 16/22 | Regular | 0 | Paragraphs |
| `body.sm` | Geist | 14/20 | Regular | 0 | Row detail, captions |
| `label` | Geist | 15/20 | SemiBold | 0 | Button labels |
| `overline` | Geist Mono | 11/14 | Medium | +0.08em, UPPERCASE | Section eyebrows. **At most one per section** (decision D5) |
| `mono.sm` | Geist Mono | 13/16 | Regular | 0 | Codes, timestamps |

Rules: every currency figure uses `fontFeatureSettings = "tnum"` so digits do not jump while rolling. The ₹
symbol is set at 50% of the figure size, top-aligned, in `muted`. Text scales with the system font size
up to 200%. Figures scale too but are capped at 1.3× and then wrap layout (`figure.xl` drops to `figure.lg`).

### 3.5 Colour roles

Neutral first. Each theme supplies the same roles; screens never use raw hex values or `MaterialTheme.colorScheme` directly.

| Role | Light Horizon | Violet Night | Mint Night | Signal Blue |
| --- | --- | --- | --- | --- |
| `bg` | #F6F5F9 | #0B0A10 | #070808 | #080A0F |
| `surface` | #FFFFFF | #15131D | #111313 | #10131A |
| `surface2` | #EFEDF4 | #1D1A28 | #181B1B | #171B24 |
| `border` | #E4E1EC | #2A2638 | #232727 | #232A36 |
| `text` | #14121A | #F4F2FA | #F1F5F3 | #F2F5FA |
| `muted` | #6B6878 | #9C97AE | #8E9995 | #8E99AD |
| `accent` (primary action, Today ring) | #6A3DF5 | #9D6BFF | #00E599 | #4D9BFF |
| `ring.week` | #0094E8 | #4CC2FF | #59D8FF | #8AE0FF |
| `ring.calm` (no-impulse ring) | #16A262 | #3BE08F | #C7F25A | #57E3A6 |
| `danger` (impulse, over limit) | #C93F44 | #FF6369 | #FF6B6B | #FF6B70 |
| `onAccent` | #FFFFFF | #0B0A10 | #04130D | #050A14 |

Ring colours are new: decision D2. Every text pair must keep passing `ThemeContrastTest` and
`CategoryContrastTest`. Rings must keep a 3:1 contrast against `bg` (WCAG 2.2 for non-text).
Light Horizon's three updated values are minimally deepened to meet the required 3:1 ring and 4.5:1 danger contrast checks.

### 3.6 Gradients (delight only)

There are only three gradient uses:

1. `gradient.cover` is the circle cover and the onboarding welcome. It is a mesh of accent → ring.week → ring.calm
   at 35% opacity over `surface`.
2. `gradient.ring`: each ring stroke runs from 85% to 100% of its colour along the sweep (Fitness), so the
   lead end reads brighter.
3. `gradient.celebrate` is the background of the finish-day award.

The radial glow and dot grid of `AuroraBackground` are removed from everyday screens (decision D4).

### 3.7 Iconography

Material Symbols **Rounded**, weight 500, optical size 24, filled when selected (decision D6). Category
icons sit in 40dp circles tinted with `surface2`; only the impulse category uses `danger`.

---

## 4. Components (one per job)

Every component lives in `ui/system/` with a `Penny` prefix. Screens use only these.

### PennyButton
- Variants: `Primary` (accent fill), `Secondary` (surface2 fill, text colour), `Tertiary` (text only, accent),
  `Destructive` (danger text on surface2; never a filled red button).
- Sizes: `Large` 56dp (sticky CTAs), `Medium` 48dp, `Small` 36dp (visual size; the touch target stays at 48dp minimum).
- Shape: `radius.full`. Label: `label`. Optional leading icon at 20dp.
- States: pressed = scale 0.97 + 8% darker (spring `snappy`) + haptic `tick`; disabled = 40% opacity with
  a text reason nearby; loading = label fades to a 3-dot pulse while the width stays fixed; focus = 2dp accent ring offset by 2dp.
- **Replaces** `AccentButton`, `SecondaryButton`, `HardShadowButton` and the ~150 raw Material
  `Button`/`TextButton`/`OutlinedButton` calls.

### PennyCard
- `surface`, `radius.lg`, padding `space.4`/`space.5`, `elev.0` or `elev.1`. No gradient fill.
- Optional header slot (overline + trailing action) and footer slot.
- **Replaces** `NotebookSurface`, `.glass()` and `Card`/`Surface` used as containers.

### PennyRow (the workhorse — Family style)
- Height 64dp (single detail line) / 72dp (two lines). No dividers; rows are separated by `space.1` (4dp) gaps.
- Slots: leading (40dp icon circle or avatar), title (`title.md`), detail (`body.sm`, muted), trailing
  (amount in `figure`-weight 17sp, chevron, switch or badge).
- Press: highlight to `surface2` within `radius.md`, inset 8dp, with haptic `tick` on long-press only.
- Swipe actions (purchases): swipe left reveals Delete (danger) and Edit; this mirrors the overflow menu, which stays.

### PennyTray (Family trays)
- Floats 8dp from the left, right and bottom edges, `radius.xl` all corners, `elev.2`, 40% scrim. The parent screen
  shrinks to 96% and dims (iOS-style depth), which is disabled under reduced motion.
- Height **morphs** between steps (`animateContentSize` with spring `smooth`); content cross-fades with a 12dp slide.
- A 36×4dp grab handle; drag down to dismiss; predictive back shrinks the tray.
- Header: `title.lg` + round 36dp close button (Secondary, icon only). Footer: sticky `PennyButton.Large`.
- **Replaces** the seven `ModalBottomSheet` styles and most `AlertDialog` uses. Confirmations become a compact tray.

### PennyRings (Fitness)
- Three concentric rings: Today (outer, `accent`), Week (middle, `ring.week`) and No impulse (inner, `ring.calm`).
- Stroke 14dp (hero), 4dp (mini). A track ring at 18% of the ring colour. Round caps. Over 100%, the ring keeps
  going for a second lap with a darker overlap and a shadow at the tip, as in Fitness.
- Over the limit: the Today ring turns into a calm `danger` dashed second lap, and the text says “₹120 over today’s limit”.
- Semantics: one merged node, “Today ₹380 of ₹500, Week ₹2,140 of ₹3,500, 4 days without impulse buys”.

### PennyStat (tile)
- `surface`, `radius.md`, padding 16. Overline, `figure.md` value, `body.sm` caption, optional 4dp progress bar.

### PennyChip / PennySegmented
- Chip: 36dp tall, `radius.sm`, surface2 fill. Selected = accent at 14% fill + accent text + check icon (not colour alone).
- Segmented: `radius.full` track in surface2 with a sliding thumb (spring `snappy`) and haptic `tick` on change.

### PennyField
- Filled style (surface2, `radius.md`, 56dp), floating label, no outline until focus (2dp accent). Error = danger
  text below + icon. **Replaces** the 21 `OutlinedTextField` and 21 `TextField` variants.

### PennyNavBar
- Floating pill, 64dp, inset 16dp from the edges, `elev.2`, `radius.full`. Three destinations: Today, Activity, Circle.
  The selected item gets an accent-tinted capsule that slides between items (already present; keep), with a filled icon and a label.
- Keeps Material `NavigationBar` semantics (selected state, labels always visible). Large text = 80dp and icons above labels.

### PennyTopBar
- Large title (`title.xl`) that collapses to a 56dp centred `title.md` on scroll, with a hairline appearing only once collapsed.
  Trailing: avatar button (opens Settings), like the Airbnb/Fitness profile entry.

### PennyToast
- A floating `elev.2` pill above the nav, with an icon, a message and an optional action ("Undo"). It slides up and auto-dismisses after 4s,
  or 10 min for auto-added undo where it stays as a row badge. It replaces snackbars.

### PennyEmptyState
- A 120dp illustration (single accent + neutrals), `title.lg`, one line of `body`, and one `PennyButton`. No more than one per screen.

### PennyAward
- A badge medallion (Fitness awards) for finished days, streaks of 3/7/30 and the first no-impulse week. It is shown in the finish
  tray and in Activity → Awards.

---

## 5. Motion

| Token | Spec | Use |
| --- | --- | --- |
| `spring.snappy` | dampingRatio 0.8, stiffness 800 | Press, chips, segmented thumb |
| `spring.smooth` | dampingRatio 0.9, stiffness 380 | Tray resize, nav indicator, card expand |
| `spring.bouncy` | dampingRatio 0.6, stiffness 300 | Ring close, award pop, check mark |
| `tween.fade` | 180ms, FastOutSlowIn | Content cross-fade |
| `tween.ring` | 900ms, EaseOutCubic, 60ms stagger outer→inner | Ring fill on first appear |
| `tween.roll` | 350ms per digit, 25ms stagger right→left | Rolling numbers |

Rules:
- **Fly, don't teleport.** Shared-element transitions: a purchase row expands into its detail tray, the hero
  amount flies into the Add tray when it opens, and tab switches slide toward the tab tapped (20dp + fade).
- Total time for any transition is 400ms or less. Nothing blocks input; animations are interruptible.
- **Reduced motion** (`LocalReducedMotion`, already in the code): springs become 120ms fades, rings are drawn
  already filled, rolling becomes an instant swap, confetti becomes a still award, and parallax and scale-behind are off.
- Performance budget: no recomposition of whole screens during animation (use `graphicsLayer` and
  `drawWithCache`). Target 0 janky frames on the Macrobenchmark for Today scroll and tray open (§12).

## 6. Haptics — the reward loop

Haptics confirm, they do not decorate. One vocabulary is used app-wide through a `PennyHaptics` wrapper. Each entry is
gated by the existing Settings → Haptics switch and by the system touch-feedback setting.

| Token | API 30+ (`HapticFeedbackConstants`) | Fallback (older API) | Moment |
| --- | --- | --- | --- |
| `tick` | `SEGMENT_TICK` / `CLOCK_TICK` | `CLOCK_TICK` | Keypad key, chip, segmented change, dial detent |
| `confirm` | `CONFIRM` | `VIRTUAL_KEY` | Purchase saved, setting toggled |
| `reject` | `REJECT` | `LONG_PRESS` | Invalid amount, failed join |
| `threshold` | `GESTURE_THRESHOLD_ACTIVATE` (API 34) | `CONTEXT_CLICK` | Finish swipe passes its point of no return, tray snaps to a new height |
| `ringClose` | `VibrationEffect.Composition`: `PRIMITIVE_QUICK_RISE` + `PRIMITIVE_CLICK` | `CONFIRM` | A ring reaches 100% |
| `celebrate` | Composition: `PRIMITIVE_THUD`, `PRIMITIVE_SPIN`, 3× `PRIMITIVE_TICK` (40ms apart) | `CONFIRM` ×2 | Day finished, award earned |
| `cheer` | Composition: 2× `PRIMITIVE_LOW_TICK` | `CLOCK_TICK` | Receiving a cheer from a friend |

Rewarding moments (motion + haptic + copy, designed together):

| Moment | Motion | Haptic | Copy example |
| --- | --- | --- | --- |
| Log a purchase | Tray collapses into the new row; the row slides in at the top; the hero figure rolls up; the Today ring animates the new share | `confirm` | “Saved · ₹48 at Chai Stop” (toast with Undo) |
| Log a no-spend day | The rings stay full while a soft accent pulse runs outward once | `ringClose` | “A no-spend day. Nice.” |
| Close the No impulse ring (day ends with no impulse) | The inner ring closes with a bouncy overshoot and a tip sparkle | `ringClose` | “Impulse-free today” |
| Finish today | Swipe thumb runs → `threshold` → rocket/award tray rises; confetti 1.2s | `threshold` then `celebrate` | “Day finished. 5 in a row.” |
| Streak milestone 3/7/30 | Award medallion spins in on Y (bouncy) | `celebrate` | “7-day streak award” |
| Friend cheers you | Avatar bubble floats up from the Circle tab icon | `cheer` | “Maya cheered your finished day” |
| Over the limit | No celebration; the ring shows a calm dashed overlap; no red flash | none | “₹120 over today. Tomorrow is a fresh ring.” |

## 7. Screens

Mockups for all of these are in `design/mockups/penny-circle-v2.html`.

### 7.1 Today
1. `PennyTopBar`: date overline (“WED 2 DEC”), title “Today”, avatar → Settings.
2. **Rings hero** (`PennyCard elev.1`): `PennyRings` 180dp on the left; legend on the right showing three rows (colour dot +
   label + `figure.md` “₹380 / ₹500”). Below it, `figure.xl` shows today's spent amount with the ₹ in muted.
3. **Week strip**: seven mini rings (Mon–Sun) with the letter under each and today in bold. Tapping one opens that day's tray.
4. **Status line**: a single sentence (“₹120 left today · 4 days without impulse buys”). It replaces the two stat tiles.
5. **Purchases**: section title + count; `PennyRow`s (category icon, merchant, “Food · Social · 1:20 pm”, amount).
   Impulse rows carry a danger “Impulse” text badge. Auto rows carry an “Auto” badge, with “Undo 9:12” while the undo window is open.
6. **Finish today**: a full-width slide-to-finish control at the bottom of the content (thumb 48dp, track `surface2`); a
   tap opens the review tray for accessibility. When the day is finished it collapses into an award row.
7. **Primary action**: a floating `PennyButton.Large` “Add purchase” sits above the nav (sticky; it hides on scroll down and
   shows on scroll up). When automatic tracking is on it becomes Secondary, labelled “Add manually”.

### 7.2 Add purchase (tray, 2 steps that grow)
- Step 1, Amount: `figure.lg` amount that rolls per key; Keypad/Dial `PennySegmented`; a 3×4 keypad with 64dp `radius.sm`
  keys on `surface2`; a primary button “Next”. The tray height fits the content.
- Step 2, Details: the tray **grows** and the amount shrinks into a header chip (“₹48.50 · Change”). It shows category chips
  (icon + label) and reason chips, with Impulse in danger + text, then a merchant `PennyField` with a recent-preset row
  below it, an optional “Save as preset” switch row, a When segmented control (Today / Yesterday / Pick date), and a collapsible Note.
- Save → `confirm`, the tray collapses into the Today list (§6).

### 7.3 Activity
- Segmented control: Week / Month.
- A Fitness-style **trend card**: a bar per day (height = spend, accent; impulse portion stacked in danger with a hatch
  pattern so it does not rely on colour alone) and a dashed limit line.
- “Highlights” row of `PennyStat`s: average per day, impulse-free days and best streak.
- **Awards** strip (horizontal medallions).
- History grouped by day, calendar style (Luma): a date header “Tue / 1 Dec” with the day total on the right, then `PennyRow`s.

### 7.4 Circle
- **No circle**: a `gradient.cover` hero card with an illustration of 3–5 overlapping avatars, then “Better with friends”,
  one line of copy, Primary “Create a circle” and Secondary “Join with a code”, followed by a privacy line with a lock icon.
- **Has circle**: a cover card (gradient + circle name `title.xl` + member count + sync status pill “Synced 2 min ago”, or
  an honest “Last seen 3 h ago”). Then **member rows**: avatar with a mini three-ring around it (Fitness sharing), name,
  “Finished · ₹320 · 0 impulse”, and a trailing **Cheer** button (Small Secondary, heart icon) that becomes “Cheered” after use.
- An invite row with the code in `mono.sm` and a Share action.

### 7.5 Settings
- Airbnb-style profile header: avatar, name, “Light Horizon theme”.
- Grouped `PennyCard`s of `PennyRow`s with one overline per group: Limits, Logging, Circle, Appearance (theme thumbnails in a
  horizontal row of 4 mini phone previews), Reminders, Haptics & motion, and Privacy.
- Destructive actions sit in a final group as `Destructive` rows and always confirm in a compact tray.

### 7.6 Onboarding (5 steps, 1 per screen)
- Step 1 Welcome: a `gradient.cover` full bleed with a floating collage of sample cards (a rings card, a member row and an award),
  Luma-style. Title “One honest day at a time.” Primary “Get started”.
- Steps 2–5 (Name + theme → Limits → Tracking → Ready): a top progress bar of 4 segments, `title.xl` question, content, and a sticky
  Primary. Back is a 48dp round icon button on the top left. Theme choice previews live: the whole screen re-themes with a
  300ms cross-fade.
- Ready: the rings draw in for the first time with `tween.ring` and `ringClose` haptic: “Your rings are ready.”

### 7.7 Trays
Purchase detail, Finish today review, Cheer, Join circle, Confirm delete and Screenshot review all use `PennyTray`.

## 8. Platform and API fallbacks
- Blur behind the tray (`Modifier.blur`, API 31+): fall back to a 40% scrim only.
- Haptic compositions (API 30+, plus `areAllPrimitivesSupported` checked at runtime): fall back as listed in §6.
- Predictive back animation (API 34+): fall back to standard back.
- Dynamic colour is **not** used; the four themes are the brand.

## 9. Accessibility
- Touch targets are at least 48×48dp. Text contrast is at least 4.5:1, and 3:1 for large figures and rings.
- Every ring, bar and badge has text. The impulse badge always reads “Impulse”, and the over-limit message is text.
- At 200% font size, the hero stacks the rings above the legend and the keypad keys stay 64dp tall with labels inside.
- TalkBack: the rings hero is one node; each row is one node with actions (Edit, Delete); trays announce their title and step (“Step 2 of 2”).
- The slide-to-finish control always has a tap alternative and a custom accessibility action, “Finish today”.

## 10. Content and voice
Use short, warm, factual sentences. Use numbers rather than adjectives. Never write “failed”, “bad” or “overspent”; write “₹120 over today’s limit”.
Use sentence case everywhere. Use overlines for structure, not for emphasis.

## 11. Mapping to code
| v2 | Current | Action |
| --- | --- | --- |
| `PennyTheme` roles | `PennyTokens` + `MaterialTheme.colorScheme` | Add `ringWeek`, `ringCalm`; map all Material roles from tokens; screens read tokens only |
| `PennyShapes` sm/md/lg/xl/full | Small8/Medium10/Large12 + 11 raw values | Replace |
| `PennySpacing` | none | New object; detekt/lint rule for raw dp in `ui/` |
| `PennyButton` | AccentButton, SecondaryButton, HardShadowButton, raw Buttons | Replace and delete the old ones |
| `PennyCard` | NotebookSurface, `.glass`, Card, Surface | Replace |
| `PennyTray` | ModalBottomSheet ×7, AlertDialog ×7 | Replace |
| `PennyRings` | TodayHero progress ring + week rings | Extend |
| `PennyHaptics` | 13 direct `performHapticFeedback` calls | Wrap |
| `AuroraBackground` | glow + dot grid | Plain `bg` (keep only on onboarding as `gradient.cover`) |

## 12. Quality gates
- Unit: `ThemeContrastTest` and `CategoryContrastTest` extended to the ring colours.
- Screenshot tests (Roborazzi or Paparazzi) for every `Penny*` component × 4 themes × font scale 1.0/2.0.
- Upgrade test: install over 0.3.1 with seeded data; assert that state, theme and circle survive.
- Macrobenchmark: cold start, Today scroll and Add tray open, with no regression against 0.3.1 and no frames over 16ms in the steady state.
- Lint: forbid `androidx.compose.material3.Button|TextButton|OutlinedButton|Card|ModalBottomSheet` and raw
  `RoundedCornerShape(` imports outside `ui/system/`.

## 13. Decisions needed from the owner
| # | Decision | Proposal |
| --- | --- | --- |
| D1 | Approve “Calm Rings” as the direction that replaces the Swiss/notebook styling | Yes |
| D2 | Add two ring colours per theme (Week, No impulse) | Yes; values in §3.5 |
| D3 | Retire hard offset shadows; buttons become pills | Yes |
| D4 | Remove the glow + dot grid from everyday screens | Yes; keep the gradient for delight only |
| D5 | Keep Geist and Geist Mono, but use mono only for overlines, codes and times; drop numbered labels | Yes |
| D6 | Icon family: Material Symbols Rounded | Yes |
| D7 | Bottom nav: floating pill (still Material semantics) instead of a full-width bar | Yes |
| D8 | Logo: keep the current “P” mark for now; a new logo is a separate task | Defer |
