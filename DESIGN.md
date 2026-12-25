# Hello Baby — Design System (`Warm Ivory & Rose-Jade Atelier`)

## 1. Visual World & Aesthetic Direction
**Hello Baby** is an intimate maternal wellness & infant journal companion designed for expecting and postpartum mothers. Instead of sterile hospital cyan-gray, the interface wraps dense daily tracking in a warm silk-ivory editorial surface inspired by wellness-atelier craft (grounded in `oura` warm-paper calm + Samsung One UI gallery fluidity).

- **Modes:** `Operate` (daily tracking, settings, safety-guarded medical records), `Read` (weeks, newborn guides, nutrition), and `Experience` (Samsung-style Gallery & in-app Video Theater).
- **Light Canvas ("Silk Ivory"):** `#FBF8F3` ground, `#FFFFFF` luminous pearl cards, `#F6EFE6` warm linen panels, `#DCD0C2` 1dp hairline dividers.
- **Pregnancy Accent ("Botanical Jade & Apricot"):** `#0D6B63` primary, `#E3F1EC` container, `#C25976` blossom rose secondary highlight, `#B6722E` honey-gold warm glow.
- **Postpartum Accent ("Velvet Rose-Coral"):** `#B8385E` primary, `#FCEBF0` rose container, `#0D6B63` soothing jade contrast, `#B6722E` warm amber glow.
- **Dark Mode ("Velvet Obsidian"):** `#100E10` OLED-friendly dark ground with `#181517` / `#201C1E` warm dark surfaces for 2 AM night feeds.

## 2. Typography & Scale
- **Editorial Serif (`FontFamily.Serif`):** Brand masthead (`Hello Baby`), hero milestone titles, empty-state headlines, and daily maternal reflections.
- **Crisp UI Sans (`FontFamily.SansSerif` + `tnum`):** All controls, segmented tabs, cards, labels, timestamps, feeding/sleep counters, and WHO measurements use tabular numerals (`fontFeatureSettings = "tnum"`) so counters never jitter.
- **Vietnamese Line-Height Guard:** All display headings keep generous line height (`>= 1.25x`) so stacked Vietnamese diacritics never clip.

## 3. Shape & Surface Rules
- **Radius Ladder:** `22.dp` luminous hero cards -> `16.dp` content cards & action tiles -> `12.dp` buttons, inputs, thumbnails -> `50%` pills & avatars.
- **No Cluttered Nested Boxes:** Cards rely on subtle `1.dp` hairline borders (`outlineVariant`) and gentle gradient sheen (`Brush.linearGradient`) rather than heavy drop shadows or stacked inner cards.
- **Clean Gallery Thumbnails:** Photo tiles render edge-to-edge without text pills blocking the picture; full captions, dates, album categories, and edit/share/delete actions live clearly in the distraction-free Samsung-style Viewer.
