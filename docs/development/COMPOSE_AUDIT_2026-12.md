# Compose UI source audit — 2026-12-13

## Scope and method

Source-level review of the Android app on `fix/release-readiness-2026-12`. Reviewed the app shell and navigation, onboarding, home screen, reusable Compose components, theme, article reader, document builder, reference screen, Android manifest, and release build configuration.

This is not a device certification. No emulator or physical-device session was available in this review, so TalkBack traversal, gesture behavior, actual 48 dp hit areas, font scaling, edge-to-edge rendering, and frame-time performance remain to be verified on device.

## Confirmed finding

### [P1] Bottom navigation did not account for the system navigation inset — fixed

- **Location:** `app/src/main/java/com/simak/voenapp/ui/VoenApp.kt`, bottom-bar modifier.
- **Category:** Platform conformance / layout.
- **Impact:** On gesture-navigation devices and devices with a non-zero navigation-bar inset, the bottom navigation could be laid out into the system navigation area, reducing the usable hit area and risking visual overlap.
- **Correction:** Added `navigationBarsPadding()` to the bottom bar modifier. The NavHost already applies navigation-bar padding, so the bottom bar now observes the same system inset boundary.
- **Status:** Fixed in this branch; device verification is still required.

## Positive findings

- Uses native Jetpack Compose and Material 3 navigation components rather than web-shaped controls.
- The root activity enables edge-to-edge rendering.
- The app shell applies status-bar insets and the NavHost applies navigation-bar insets.
- Main content lists use `LazyColumn`; article reading uses a virtualized list.
- Most app typography is expressed in `sp`, preserving Android font-scale behavior at the type-system level.
- Clickable cards use Material `Surface(onClick)`, and bottom navigation uses Material 3 `NavigationBar` / `NavigationBarItem`.
- Decorative icons are generally marked with a null content description; the brand emblem has a meaningful description.
- The reference screen explicitly warns that imported hospital phone numbers are unverified and advises checking official sources before calling.
- The legal-practice screen distinguishes summaries from full judgments and exposes source links.
- The document builder uses structured templates and editable fields rather than forcing users to start from a blank page.
- Motion was reduced to restrained press feedback; repeated entrance animations were removed from lazy-list cards.

## Maintainability observations

### [P2] Document builder is concentrated in one screen file

- **Location:** `ui/screens/DocumentsScreen.kt` (526 lines).
- **Impact:** Template definitions, editing state, preview, export, and screen composition are tightly colocated. This raises the cost of testing and changing document workflows.
- **Recommendation:** In a separate refactor, move template models/data, draft state, and export logic into dedicated files or a ViewModel/use-case layer. Preserve behavior and add tests before changing the workflow.
- **Status:** Improvement recommended; not a release blocker by itself.

### [P2] Reference screen combines multiple data domains

- **Location:** `ui/screens/ReferenceScreen.kt`.
- **Impact:** Hospital directory, court practice, legal acts, filtering, and external intents are all handled by one composable.
- **Recommendation:** Extract typed repositories/models and reusable list/detail components. Keep the existing warning for unverified medical contacts prominent.
- **Status:** Improvement recommended; not a release blocker by itself.

## Device verification required before release

1. Gesture navigation and three-button navigation: verify the bottom bar is fully above system controls and every destination remains tappable.
2. TalkBack: verify destination labels, selection state, article links, template fields, and dialog/action announcements.
3. Font scale 1.3x and 2.0x: inspect onboarding, bottom navigation, cards, document editing, and long legal titles for clipping or horizontal overflow.
4. Dark appearance and contrast: inspect secondary text, outlined fields, selected chips, warning notices, and disabled states.
5. Predictive Back / system Back: verify nested article navigation, document editing, and onboarding transitions.
6. Keyboard / IME: verify text fields remain visible and the document editor can scroll to its action buttons.
7. Narrow phone and landscape: verify horizontal category tabs remain discoverable and no content is clipped.
8. Motion accessibility: verify the app remains usable with system animations disabled.

## Release gate

- Source correction is committed to this feature branch only.
- The CI runs previously observed were still running and were initiated before the bottom-inset correction. Their result does not validate the latest commit.
- No merge to `main` is authorized by this audit.
