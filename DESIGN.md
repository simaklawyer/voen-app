# ВоенПраво — Current Design System

This document records the current implementation. Extend it deliberately; do not introduce a parallel palette or motion system.

## Platform

Native Android / Kotlin / Jetpack Compose / Material 3.

## Color

Source of truth: `app/src/main/java/com/simak/voenapp/ui/theme/Theme.kt`.

| Token | Current value | Usage |
|---|---|---|
| primary / Forest | `#3D8B6E` | Main action and primary state |
| primaryContainer | `#214D3B` | Selected surfaces |
| onPrimaryContainer / ForestLight | `#73C49F` | Foreground on primary container |
| background / Ink | `#07110C` | Main app background |
| surface / Panel | `#141A16` | Card and sheet surfaces |
| surfaceVariant / Elevated | `#1C261F` | Secondary interactive surfaces |
| outline / Border | `#2A3A30` | Subtle separators |
| onBackground / TextPrimary | `#EEF2E8` | Main text |
| onSurfaceVariant / TextSecondary | `#A9B7AA` | Secondary text |
| secondary / Amber | `#D8A85C` | Warm emphasis and secondary actions |

Do not use color as the only state indicator. Preserve readable contrast for small and secondary text.

## Typography

Source of truth: `Theme.kt`.

- Headline large: 30 sp, bold.
- Headline medium: 23 sp, bold.
- Title large: 19 sp, semibold.
- Title medium: 16 sp, semibold.
- Body large: 16 sp / 24 sp line height.
- Body medium: 14 sp / 20 sp line height.
- Labels: 14 sp semibold; eyebrow 11 sp semibold.

Keep legal article text comfortable to read. Do not reduce body text to fit more content on screen.

## Layout and shapes

- Main screen horizontal inset: typically 20 dp.
- Welcome screen horizontal inset: 28 dp.
- Standard vertical list spacing: 14 dp.
- Primary tool cards: 20 dp rounded corners.
- Premium content cards: 22 dp rounded corners.
- Onboarding selection cards: 18 dp rounded corners.
- Primary welcome/onboarding buttons: 58 dp height.
- Keep primary touch targets at least 48 dp.

## Components

- `PremiumCard`: reusable information container.
- `ToolCard`: tappable home-screen destination with subtle press feedback.
- `VoenBottomBar`: Material 3 NavigationBar with native selected indicator.
- `SectionEyebrow`: compact uppercase section label.

Avoid nesting cards inside cards unless the hierarchy requires a separate interactive surface. Prefer spacing and typography to repeated borders.

## Motion

Source of truth: `app/src/main/java/com/simak/voenapp/ui/motion/Motion.kt`.

- Entry: 220 ms ease-out.
- Standard state transition: 220 ms.
- Press feedback: 140 ms ease-out, scale 0.985 where useful.
- Use small translations and opacity for infrequent entry transitions.
- Do not add a stagger to every item in frequently visited lists.
- Keep Material 3's native navigation selected indicator; do not add redundant icon scaling.
- Use `animateContentSize()` only for actual expanding/collapsing content.
- Keep article reading content static.
- Prefer immediate state changes for high-frequency navigation and actions.

## Accessibility and responsive behavior

- Support Android font scaling and narrow phone widths.
- Preserve status/navigation bar insets.
- Provide meaningful content descriptions for informative graphics.
- Mark decorative icons as decorative.
- Ensure selected, disabled, warning and error states are understandable without relying on color alone.
- Verify TalkBack and system animation settings on an emulator or physical device before release.
