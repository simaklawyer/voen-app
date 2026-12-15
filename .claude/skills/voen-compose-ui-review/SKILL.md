---
name: voen-compose-ui-review
description: Review and refine the native ВоенПраво Android interface built with Kotlin and Jetpack Compose. Use for UI polish, interaction design, motion, accessibility, visual consistency, and Compose component reviews.
---

# ВоенПраво — Native Compose UI Review

## Scope

This is a native Android application built with Kotlin, Jetpack Compose and Material 3. Do not apply web-only implementation advice literally: CSS transitions, DOM transforms, hover media queries, Motion for React, React Native or Expo APIs are not part of this app.

Use Android and Compose primitives already in the project. Read these files before changing UI:
- `app/src/main/java/com/simak/voenapp/ui/theme/Theme.kt`
- `app/src/main/java/com/simak/voenapp/ui/motion/Motion.kt`
- `app/src/main/java/com/simak/voenapp/ui/components/VoenComponents.kt`

Extend the existing theme and motion tokens. Do not create a second design system or add a motion dependency for a small interaction.

## Product design constraints

- Audience: service members and their families, often under stress and using a phone quickly.
- Product character: restrained, trustworthy, legible, practical; dark forest-green and warm neutral accents.
- Prioritize legibility, predictable navigation, low cognitive load, and fast access to documents and legal information.
- Never let decorative motion delay access to legal text, calculations, urgent reference information, or primary navigation.
- Do not use playful celebration effects, excessive gradients, gratuitous blur, or animation for its own sake.

## Interaction review

For every interaction, check:
1. Is it actionable and discoverable?
2. Does it have a visible pressed/selected/disabled state?
3. Is the touch target comfortably usable (normally at least 48 dp)?
4. Is the state communicated by more than color alone?
5. Does it preserve Compose semantics and accessibility labels?
6. Does it work with TalkBack, font scaling, keyboard navigation where applicable, and system animation settings?

Prefer Material 3 controls when they already provide correct semantics, ripple, focus and state handling. Avoid wrapping a clickable Material component in another clickable parent.

## Motion rules

Before adding motion, name its purpose: feedback, state indication, spatial continuity, or preventing a jarring content change. If it has no functional purpose, do not animate it.

- High-frequency navigation and repeated actions should feel immediate. Prefer Material 3's built-in selected indicator over additional icon scaling.
- Press feedback: subtle scale only where it improves tactile feedback; target 100–160 ms and avoid exaggerated movement.
- Small state changes: generally 140–220 ms.
- Keep routine UI motion below 300 ms. Reserve longer transitions for infrequent sheets/dialogs where spatial continuity benefits the user.
- Entering content uses an ease-out curve. On-screen movement uses ease-in-out. Do not use a slow-starting ease-in curve for routine UI.
- Prefer opacity and small translations. Do not animate layout dimensions unless the content genuinely expands or collapses.
- Use `animateContentSize()` only for real content-size changes (for example, expanding a section), not a fixed-height single-line search field.
- Do not stagger every card in a frequently visited list. If staggering is justified, keep the total delay short and ensure content remains immediately accessible.
- Do not animate legal article text while the user is reading it.
- Ensure animations do not block or consume clicks and can be interrupted naturally.
- Respect Android's system animation settings. If reduced motion cannot be detected reliably in the current Compose layer, prefer a static state over a new decorative animation.

## Visual quality

- Use the existing Material 3 typography and color scheme.
- Maintain clear hierarchy: one primary heading, concise supporting copy, then actions.
- Avoid nested cards and repeated borders where spacing and hierarchy are sufficient.
- Keep contrast strong for secondary text, disabled states and text over colored surfaces.
- Support narrow devices, landscape, large font scale and system insets.
- Provide useful empty, loading, error and success states; never use a generic placeholder for a working feature.
- Use descriptive content descriptions for meaningful images and icons; mark purely decorative icons as decorative.

## Engineering workflow

1. Inspect the screen, route, shared component and existing tests before editing.
2. Identify the user problem and write the smallest viable change.
3. Add or update a test for behavior before implementation when practical (red → green → refactor).
4. Reuse shared components and existing tokens.
5. Review the diff for regressions, duplicate state, unnecessary recomposition and accessibility.
6. Run unit tests and Android build variants in CI. Do not claim device-level visual verification without testing on a physical/emulated device.
7. Keep changes on a feature branch; do not merge to `main` without explicit approval.

## Related methods

- Emil Kowalski's design-engineering and animation principles: https://github.com/emilkowalski/skills
- Impeccable design vocabulary and critique workflow: https://github.com/pbakaus/impeccable
- Superpowers TDD, systematic debugging and review workflow: https://github.com/obra/superpowers

Impeccable supports native design critique and audit for Android Compose when the project context declares `## Platform` as `android` in `PRODUCT.md`. Its deterministic CLI detector, browser live mode and automatic edit hook remain web-oriented and do not scan Kotlin files. Use `/impeccable critique` and `/impeccable audit` for Compose source; do not treat a clean web detector result as validation of this Android UI.
