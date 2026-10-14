# WalletSkins — Design Reference

## Theme

**Theme Name:** Deep Space Studio  
**Aesthetic Core:** Deep Space (`#08090D`) + Soft Violet (`#8B5CF6`) + Electric Blue (`#4F8CFF`) + Warm White (`#F7F7FA`)  
**Atmosphere:** Premium, focused, calm, high-tech design studio for digital wallet cards and passes.

---

## Brand Personality

- **Premium:** Refined, deliberate surface hierarchy, avoiding corporate stiffness and unstyled defaults.
- **Modern & Technological:** Clean monospace card accents, realistic EMV chip circuitry, and specular light reflections.
- **Creative:** Interactive canvas inviting users to treat digital passes as self-expression.
- **Sophisticated:** Restrained use of gradients—reserved for cards, active states, and focal moments rather than every background.
- **Honest:** Explicitly framed as a visual design studio for digital cards and passes, avoiding deceptive promises about altering bank-issued payment credentials.

---

## Design Principles

1. **Card as Hero:** The digital card is the centerpiece of the application. All UI surfaces recede (`#08090D` to `#181B24`) so the skin glows.
2. **Tactile Realism:** Cards follow the ISO/IEC 7810 ID-1 standard ratio (1.586:1) with responsive 3D tilt physics, specular gloss, and realistic hardware elements (EMV chips, NFC radio arcs).
3. **Restraint Over Clutter:** Interfaces utilize ample breathing room (base 4dp/8dp grid) with generous 20–24dp screen padding.
4. **Immediate Feedback:** Edits in the Create studio (colors, effects, text, hardware toggles) render instantaneously with spring microinteractions.

---

## Tokens — Colors

### Core Surfaces & Text
| Token Name | Hex Code | Purpose |
|---|---|---|
| `BackgroundColor` | `#08090D` | Main scaffold background |
| `SurfaceColor` | `#11131A` | Bottom bar, secondary containers |
| `SurfaceElevatedColor` | `#181B24` | Card surfaces, modal sheets |
| `SurfaceStrongColor` | `#202430` | Active chips, text field inputs |
| `BorderColor` | `#2B3040` | Subtle dividing strokes (1dp) |
| `PrimaryTextColor` | `#F7F7FA` | Primary titles, headlines, cardholder names |
| `SecondaryTextColor` | `#A6A9B8` | Body descriptions, subtitles |
| `MutedTextColor` | `#6F7485` | Captions, card labels, footers |

### Brand Colors
| Token Name | Hex Code | Purpose |
|---|---|---|
| `PrimaryPurple` | `#8B5CF6` | Primary action button brush start, branding |
| `PrimaryPurpleBright` | `#A78BFA` | Active icon tints, selected highlights |
| `ElectricBlue` | `#4F8CFF` | Primary action button brush end, links |
| `CyanAccent` | `#35D5FF` | High-tech accents, secondary gradients |

### Accent Colors
| Token Name | Hex Code | Purpose |
|---|---|---|
| `PinkAccent` | `#F472B6` | Favorite heart tint, Sunset gradient start |
| `PeachAccent` | `#FFB07C` | Sunset gradient end, solar warmth |
| `MintAccent` | `#6EE7B7` | Arctic & nature preset highlights |

### Status Colors
| Token Name | Hex Code | Purpose |
|---|---|---|
| `SuccessColor` | `#4ADE80` | Saved confirmations, valid states |
| `WarningColor` | `#FBBF24` | Important pass alerts |
| `ErrorColor` | `#FB7185` | Delete actions, error banners |
| `PureWhite` | `#FFFFFF` | Card highlights, badge labels |

---

## Tokens — Typography

**Font Family:** `Manrope` (Installed locally at `app/src/main/res/font/manrope.ttf`)  
**Tracking:** Slightly negative on headings (`-0.5sp` to `-0.1sp`) for modern optical density.

### Type Scale

| Style Name | Font Size | Line Height | Font Weight | Letter Spacing | Color Token |
|---|---|---|---|---|---|
| `displayLarge` | 36sp | 44sp | Bold (700) | -0.5sp | `PrimaryTextColor` |
| `headlineLarge` | 30sp | 36sp | Bold (700) | -0.3sp | `PrimaryTextColor` |
| `headlineMedium` | 24sp | 32sp | SemiBold (600) | -0.2sp | `PrimaryTextColor` |
| `titleLarge` | 20sp | 26sp | SemiBold (600) | -0.1sp | `PrimaryTextColor` |
| `titleMedium` | 18sp | 24sp | SemiBold (600) | 0.0sp | `PrimaryTextColor` |
| `bodyLarge` | 16sp | 24sp | Normal (400) | 0.0sp | `SecondaryTextColor` |
| `bodyMedium` | 14sp | 20sp | Normal (400) | 0.1sp | `SecondaryTextColor` |
| `bodySmall` | 12sp | 16sp | Normal (400) | 0.2sp | `MutedTextColor` |
| `labelLarge` | 14sp | 20sp | SemiBold (600) | 0.1sp | `PrimaryTextColor` |
| `labelMedium` | 12sp | 16sp | Medium (500) | 0.2sp | `SecondaryTextColor` |
| `labelSmall` | 11sp | 14sp | Medium (500) | 0.2sp | `MutedTextColor` |

---

## Tokens — Spacing

Base unit: `4dp`. Standard rhythm:

- `4dp`: Micro spacing between text lines
- `8dp`: Icon and label spacing
- `12dp`: Inner card padding, chip separation
- `14dp`: Grid cell gutters
- `16dp`: Standard toolbar & content margins
- `20dp`: Screen horizontal edge padding
- `24dp`: Section headers, card interior padding
- `32dp`: Inter-section gaps
- `40dp`: Top/bottom prominent spacers
- `48dp`: Minimum interactive touch target boundary
- `56dp`: Large CTA button clearances
- `64dp`+: Bottom navigation safe-area clearances

---

## Border Radius

- `SmallRadius`: `10dp` (Chips, switches, badges)
- `MediumRadius`: `14dp` (Inner controls, small cards, preset tiles)
- `LargeRadius`: `18dp` (Dialogs, secondary cards, modal containers)
- `CardRadius`: `22dp` (Standard cards, skin grid items)
- `HeroCardRadius`: `26dp` (Hero physical card preview)
- `PillRadius`: `999dp` (Pill buttons, floating navigation, category filters)

---

## Elevation & Surfaces

- **Surface Contrast Strategy:** In place of heavy drop-shadows, depth is achieved through luminance contrast (`#08090D` background -> `#11131A` surface -> `#181B24` elevated card -> `#202430` strong component) paired with 1dp border strokes (`#2B3040`).
- **Glow Elevation:** The hero card uses subtle semi-transparent color bleeding (`alpha = 0.35f`) matching its primary gradient hue.

---

## Gradients

1. **Aurora:** `#8B5CF6` (Primary Purple) -> `#4F8CFF` (Electric Blue)
2. **Sunset:** `#F472B6` (Pink) -> `#FFB07C` (Peach)
3. **Ocean:** `#35D5FF` (Cyan) -> `#4F8CFF` (Electric Blue)
4. **Mint:** `#6EE7B7` (Mint) -> `#35D5FF` (Cyan)
5. **Cosmic:** `#A78BFA` -> `#F472B6` -> `#FFB07C`
6. **Dark Aurora:** `#18152A` -> `#111827` -> `#08090D`
7. **Metallic Sheen:** Linear white-alpha highlight (`0x33FFFFFF` to `0x00FFFFFF`)

---

## Components

### Wallet Card (`WalletCardPreview`)
- **Role:** Primary visual hero object.
- **Aspect Ratio:** `1.586:1` (Standard ID-1 form factor).
- **Radius:** `26dp` for Hero, `22dp` for list cards.
- **Padding:** `22dp` horizontal, `18dp` vertical.
- **Hardware Simulation:**
  - Dynamic EMV Chip: Gold gradient with circuit lines drawn via Canvas.
  - Contactless Waves: 4 concentric arcs with `Stroke(2.dp)`.
  - Specular Sheen: Diagonal overlay gradient simulating reflections.
  - Notice Watermark: Pill badge with `"WALLET DESIGN PREVIEW"` or `"NON-FINANCIAL CARD"`.
- **Interaction:** 3D physics tilt responding to touch drag with spring return damping.

### Primary Button (`PrimaryButton`)
- **Role:** Dominant Call-to-Action.
- **Dimensions:** Minimum height `52dp` (touch target compliant).
- **Background:** Aurora Gradient (`#8B5CF6` -> `#4F8CFF`).
- **Shape:** Pill shape (`999dp`).
- **Typography:** `labelLarge` (15sp, SemiBold, `#FFFFFF`).
- **States:** Default (1.0 scale), Pressed (0.97 scale with smooth spring).

### Secondary Button (`SecondaryButton`)
- **Role:** Alternative action (e.g., "Customize", "See all").
- **Dimensions:** Minimum height `52dp`.
- **Container:** `SurfaceElevatedColor` (`#181B24`) with `1dp` border (`#2B3040`).
- **Typography:** `labelLarge` (14sp, SemiBold, `#F7F7FA`).

### Bottom Navigation (`WalletBottomBar`)
- **Role:** App-wide navigation bar with 4 destinations: Home, Explore, Create, Profile.
- **Dimensions:** Height `68dp` + `navigationBarsPadding()`.
- **Special Center Create Action:** Elevated circular button (`52dp`) with Aurora gradient and plus icon.
- **WindowInsets:** Built-in `WindowInsets.navigationBars` respect to prevent gesture bar clipping.

### Category Chip (`CategoryChip`)
- **Role:** Filters Explore tab into curated collections.
- **Height:** Min `40dp`.
- **States:**
  - Selected: Horizontal gradient (`#8B5CF6` -> `#4F8CFF`), `#FFFFFF` text.
  - Inactive: `#181B24` background, `#2B3040` border, `#A6A9B8` text.

### Skin Card (`SkinCard`)
- **Role:** Card item inside carousels and 2-column grids.
- **Features:** Compact card preview, skin title, creator name, category badge, and quick heart favorite toggle.

### Editor Toolbar (`EditorToolbar`)
- **Role:** Tabbed control switching editor modules: Background, Colors, Effects, Text, Layout.
- **Interaction:** Smooth scrollable pills with instant active indicator.

### Color Picker (`ColorPalettePicker`)
- **Role:** Swatch selector with 16 curated high-contrast hues.
- **Size:** 46dp circular touch targets with active white checkmark and ring.

### Bottom Sheet (`SaveSkinBottomSheet`)
- **Role:** Finalizing and naming user creations before saving.
- **Container:** `#181B24` elevated surface with dark scrim (`#000000` at 70% alpha).

### Empty State (`EmptyState`)
- **Role:** Welcomes the user when creations list is empty.
- **Visuals:** Glowing halo ring icon, encouraging copy ("Your canvas is empty."), and direct "Create your first skin" CTA.

---

## Layout

- **Phone Layout:** Single-column scroll with 2-column grid for Explore and Creations.
- **Tablet / Expanded Screen Adaptation:** Responsive columns scaling up to 3 columns, centering cards with `widthIn(max = 600.dp)`.
- **Safe Area Insets:** Full edge-to-edge support with `statusBarsPadding()` and `navigationBarsPadding()`.

---

## Motion & Transition Philosophy

- **200–300ms:** Button scale presses (0.97x), chip selections, icon tint transitions.
- **300–450ms:** Bottom sheet sliding, card expansion, tab transitions.
- **Spring Physics:** `Spring.StiffnessMedium` and `Spring.DampingRatioMediumBouncy` used for realistic card tilt elasticity.

---

## Accessibility

- **Touch Targets:** Strictly >= 48dp on all interactive elements.
- **Content Descriptions:** Configured on all icon buttons (`"Open Profile"`, `"Back"`, `"Add to favorites"`, `"Create Skin"`).
- **Contrast Ratio:** Text on dark surfaces exceeds WCAG AAA (contrast ratio > 7:1 for `#F7F7FA` on `#08090D`).
- **Font Scaling:** All font measurements use `sp` units to scale with user system preferences.

---

## Do's and Don'ts

### Do:
- Keep the background ultra-dark (`#08090D`) so cards illuminate the screen.
- Emphasize that skins are visual passes ready for digital wallets.
- Use spring animations for button presses and tilt physics.
- Provide clear feedback through snackbars and bottom sheets.

### Don't:
- Don't promise to modify real banking or debit card security chips.
- Don't overwhelm surfaces with heavy multi-colored neon.
- Don't use generic system gray cards or default typography.
- Don't allow gesture navigation pills to overlap action buttons.

---

## Quick Color Reference

```kotlin
val BackgroundColor = Color(0xFF08090D)
val SurfaceColor = Color(0xFF11131A)
val SurfaceElevatedColor = Color(0xFF181B24)
val SurfaceStrongColor = Color(0xFF202430)
val BorderColor = Color(0xFF2B3040)
val PrimaryTextColor = Color(0xFFF7F7FA)
val SecondaryTextColor = Color(0xFFA6A9B8)
val MutedTextColor = Color(0xFF6F7485)

val PrimaryPurple = Color(0xFF8B5CF6)
val PrimaryPurpleBright = Color(0xFFA78BFA)
val ElectricBlue = Color(0xFF4F8CFF)
val CyanAccent = Color(0xFF35D5FF)

val PinkAccent = Color(0xFFF472B6)
val PeachAccent = Color(0xFFFFB07C)
val MintAccent = Color(0xFF6EE7B7)

val SuccessColor = Color(0xFF4ADE80)
val WarningColor = Color(0xFFFBBF24)
val ErrorColor = Color(0xFFFB7185)
val PureWhite = Color(0xFFFFFFFF)
```

---

## Android / Jetpack Compose Implementation Notes

- **Architecture:** Clean MVVM (`WalletSkinsViewModel` + `SkinRepository` + `WalletPassService`).
- **State Management:** Reactive `StateFlow` / `collectAsState()` flows.
- **Google Wallet Readiness:** Defined through `WalletPassService` with draft generation and wallet-pass data structures, decoupled from any bank APIs.
- **Font:** Google Font `Manrope` downloaded and bundled locally into `res/font/manrope.ttf`.
