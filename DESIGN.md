# Hello Baby — Design System (`Marshmallow & Candy Pastel`)

## 1. Visual World & Mood
**Hello Baby** adopts a playful, gentle, baby-friendly pastel world (**Marshmallow & Candy Pastel**) paired with **Đêm Sao Ru Bé** (cozy midnight-plum dark mode for night feeds). Instead of stiff adult clinic framing, cards use large pillowy radii (`22–28dp`), soft pastel gradients, subtle Canvas clouds & twinkling stars, and responsive spring-bounce taps.

- **Light Canvases:** `#FFF9FB` (Postpartum Candy Cloud) · `#F7FCFB` (Pregnancy Mint Sky) · `#FFFFFF` elevated cards.
- **Mode Accents (WCAG AA compliant on action buttons):**
  - *Postpartum:* `#D93B6E` (Strawberry Pink), `#FFE2EC -> #FFF3DA` marshmallow gradient hero.
  - *Pregnancy:* `#0E8C7D` (Fresh Mint Teal), `#D9F7F0 -> #FFF3D8` mint-buttercream hero.
  - *Dark ("Đêm Sao Ru Bé"):* `#14111D` background, `#1B1728` / `#211C31` tonal layers, glowing `#FF8EB2` / `#6CE5D4` / `#FFD166` highlights.

## 2. Unified Rounded Typography
- **Single Font Family:** Bundled offline Google Fonts **`Nunito`** (`nunito_regular`, `nunito_medium`, `nunito_semibold`, `nunito_bold`, `nunito_extrabold`) across **100%** of titles, buttons, body prose, and metrics (`fontFeatureSettings = "tnum"`).

## 3. Adaptive Multi-Device & Concise Copy Rules
- **No Duplicate Avatar or Cluttered External Mode Pill:** TopBar stays ultra clean (`[Menu 3 gạch] Hello Baby  [Sync]`); mode switching lives in the 3-stripe Drawer and Settings; Home highlights **1 large centerpiece Avatar (`78dp`)** with rainbow pastel halo.
- **Compact Circular `+ Thêm` Button:** `58dp` `CircleShape` button with spring press bounce.
- **Adaptive Breakpoints (`ScreenWidthTier`):**
  - `< 360dp` (Compact phone): `2x2` action grid so labels never wrap.
  - `360–599dp` (Standard phone): `1x4` quick actions, `3-col` Samsung photo grid.
  - `600–839dp` (Foldable / Tablet): `2-column` dashboard layout, `5-col` photo grid, `2-col` video cards, centered forms (`widthIn(max = 720dp)`).
  - `>= 840dp` (Large tablet / landscape): Permanent side navigation drawer + multi-column grids.
