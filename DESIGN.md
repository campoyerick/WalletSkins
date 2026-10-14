# WalletSkins — Design Reference (Phosphor)

> Phosphor terminal in a darkened server room — the vivid green is the only light source.

**Theme:** dark

Near-black canvas, phosphor-pale green type, and a single vivid lime accent that behaves like an LED status indicator. Color is rationed: most screens are achromatic, and the lime appears only on the primary action (the Create button in the bottom bar), the logo mark, active toggles, and brand visuals. Components are flat, relying on hairline green-tinted borders and surface value shifts rather than shadows for depth.

The wallet card itself stays the hero: card skins are user content and keep their own colors (see "Skin paints" below).

---

## Tokens — Colors

| Name | Value | Compose token | Role |
|------|-------|---------------|------|
| Void Black | `#000000` | `VoidBlack` | Page canvas, deepest background layer |
| Ground Iron | `#181818` | `GroundIron` | Primary button fill, card surfaces, base UI surface |
| Carbon Veil | `#212525` | `CarbonVeil` | Elevated surfaces, bottom bar, inputs, selected states |
| Circuit Border | `#485346` | `CircuitBorder` | Primary interactive hairline, card borders |
| Phosphor Blue-Black | `#1f2a33` | `PhosphorBlueBlack` | Separator strokes, bottom bar top border |
| Lime Pulse | `#7fee64` | `LimePulse` | Rationed accent — Create FAB, logo mark, switch tracks, favorites |
| Phosphor White | `#ddffdc` | `PhosphorWhite` | Headings, icons, button text, selected outlines |
| Mint Frost | `#def0dd` | `MintFrost` | Soft highlight wash |
| Moss 80 | `#aed2a4` | `Moss80` | Lead paragraph text, snackbar action |
| Moss 70 | `#9cbf93` | `Moss70` | Eyebrow labels, category tags, decorative icon tints |
| Sage 60 | `#8cab87` | `Sage60` | Body copy default |
| Fern Link | `#859984` | `FernLink` | Inline links ("See all") |
| Deep Fern | `#697368` | `DeepFern` | Micro-copy, footer text |
| Sage 40 | `#677d64` | `Sage40` | Muted helper text, inactive nav items |
| Pine 15 | `#3e4a3c` | `Pine15` | Low-emphasis hairline |
| Emerald / Emerald Deep | `#18b759` / `#09af58` | `Emerald`, `EmeraldDeep` | Marketing gradient stops (`#80ee64 → #18b759 → #09af58`) — brand visuals only |

`PureWhite` exists only for text printed on card skins, never for UI chrome.

### Skin paints
Colors users apply to their cards (presets in `MockData`) are deliberately outside the UI palette. The default skin uses the Phosphor gradient.

## Tokens — Typography

- **Display (H1–H4, card titles):** Goga → substituted by **Inter Tight** (`DisplayFontFamily`, `res/font/inter_tight.ttf`). Weights 400/500. Negative tracking tightens from -0.008em at 42sp to -0.017em at 20sp.
- **UI / body:** **Inter** (`InterFontFamily`, `res/font/inter.ttf`) with `cv11` enabled. Medium (500) for interactive elements, Regular (400) for paragraphs. Tracking -0.026em at 14sp, -0.022em at 16sp; uppercase eyebrows +0.05em.
- Both fonts are variable; the weight axis applies on API 26+.

| Material role | Family | Size | Weight | Line height | Tracking |
|---|---|---|---|---|---|
| displayLarge | Inter Tight | 42 | 500 | 1.05 | -0.008em |
| headlineLarge | Inter Tight | 30 | 400 | 1.2 | -0.012em |
| headlineMedium | Inter Tight | 24 | 400 | 1.3 | -0.013em |
| titleLarge | Inter Tight | 20 | 500 | 1.25 | -0.017em |
| titleMedium | Inter Tight | 18 | 500 | 1.3 | -0.017em |
| bodyLarge | Inter | 16 | 400 | 1.5 | -0.022em |
| bodyMedium | Inter | 14 | 400 | 1.43 | -0.026em |
| bodySmall | Inter | 12 | 400 | 1.33 | 0 |
| labelLarge | Inter | 14 | 500 | 1.43 | -0.026em |
| labelMedium | Inter | 12 | 500 | 1.33 | 0 |
| labelSmall (eyebrow) | Inter | 11 | 500 | 1.33 | +0.05em |

## Spacing & Shapes

- **Base unit:** 4dp. Comfortable density; 32dp padding on primary content blocks, 20dp element gap.
- **Radii:** cards and inputs 8dp, buttons 12dp, pills (9999) only for CTAs, tags and chips. No other radius values.
- **Shadows:** none on cards, buttons or content. Depth = `VoidBlack → GroundIron → CarbonVeil` + 1dp `CircuitBorder` hairlines.

## Components

- **Primary button:** `GroundIron` fill, 1dp `PhosphorWhite` border, 12dp radius, Inter 16sp/500 `PhosphorWhite` text.
- **Secondary (ghost) button:** transparent, 1dp `PhosphorWhite` border, 12dp radius.
- **Accent (lime) fill:** only the bottom bar Create button — one per viewport. Content on lime is `GroundIron`.
- **Chips / selectors:** unselected `GroundIron` + `CircuitBorder`; selected `CarbonVeil` + `PhosphorWhite` border and text.
- **Bottom bar:** `CarbonVeil` @95%, 1dp `PhosphorBlueBlack` top border; selected item `PhosphorWhite`, inactive `Sage40`.
- **Inputs:** `CarbonVeil` fill, `CircuitBorder` → `PhosphorWhite` on focus, label `Moss70` on focus.
- **Switches:** checked track `LimePulse`, thumb `GroundIron`.
- **Eyebrow label:** labelSmall, uppercase, `Moss70`, 8–12dp above its heading.

## Do's and Don'ts

### Do
- Use `LimePulse` as a fill on at most one element per viewport.
- Default body text to `Sage60` on `VoidBlack`.
- Use Inter Tight for headings, Inter for UI chrome and body.
- Communicate depth through surface shifts and hairlines.

### Don't
- Don't use `LimePulse` as text color for body copy or labels.
- Don't use `PhosphorWhite` for paragraphs — headings, icons and button text only.
- Don't introduce blue, purple or other non-green accents in UI chrome (card skins are exempt).
- Don't use pill radius on cards or panels.
- Don't use raw `#FFFFFF` or `#00FF00` in UI chrome.
- No neon glows, scanlines or "hacker movie" effects. Ask: would this look right on a high-end oscilloscope display?

## Motion

300ms ease-out for UI state changes (color, background, border transition together). Springs are reserved for brand visuals (card tilt), not buttons. Respect reduced motion.

## Android / Jetpack Compose Implementation Notes

- **Tokens:** `ui/theme/Color.kt`, `Type.kt`, `Shape.kt`; Material 3 scheme wired in `Theme.kt`.
- **Architecture:** MVVM (`WalletSkinsViewModel` + `SkinRepository` + `WalletPassService`), `StateFlow` state.
- **Honesty:** framed as a visual design studio for digital cards/passes; it never alters bank-issued payment credentials.
