# AI-assisted development setup

This repository is a native Android app (Kotlin + Jetpack Compose). The tools below can improve the development process, but they are installed into the developer's local coding-agent environment, not into the Android APK.

## Recommended Claude Code setup

Run these commands from a local checkout of this repository, in Claude Code.

### 1. Superpowers — engineering workflow

Install from Anthropic's official Claude Code marketplace:

```text
/plugin install superpowers@claude-plugins-official
```

Use it for requirement clarification, implementation plans, red/green/refactor TDD, systematic debugging and code review. It does not replace Android tests or device testing.

### 2. Emil Kowalski — design engineering

Install the official plugin:

```text
/plugin marketplace add emilkowalski/skills
/plugin install emil@emilkowalski
```

Alternatively, install the skill pack through the skills CLI:

```bash
npx skills@latest add emilkowalski/skills
```

Most relevant skills for this app:
- `emil-design-eng` — interaction and component polish;
- `animate` — designing an individual animation;
- `review-animations` — reviewing motion changes;
- `improve-animations` — auditing the app's motion system.

The `animate-expo` skill is for React Native/Expo and is not applicable to this Kotlin app.

### 3. Impeccable — design vocabulary

The recommended installer is:

```bash
npx impeccable install
```

Choose a project-level install for Claude Code, accept the design hook, then reload the agent. If you prefer to install the skill without hooks, use `npx impeccable install --providers=claude --scope=project --no-hooks -y`. Node.js 18.19+ is required for the CLI; Node 22.18+ is recommended by the current development setup.

**Important distinction for this Android app:** Impeccable's native `critique` and `audit` commands can review Kotlin/Jetpack Compose when `PRODUCT.md` declares `## Platform` as `android`. The deterministic CLI detector, browser live mode and automatic edit hook are web-oriented and do not scan Kotlin files. Therefore, use the native agent commands for this app rather than expecting `npx impeccable detect` to lint Compose code.

Project context has been added in `PRODUCT.md` and the existing design system is documented in `DESIGN.md`. After installation, run `/impeccable init` if you want Impeccable to refresh its product context, then `/impeccable document` if you want it to re-check the design-system description. Follow with `/impeccable audit the Android UI` and `/impeccable critique the home and onboarding screens`.

## Repository-specific skill

Claude Code can load the project skill at:

`.claude/skills/voen-compose-ui-review/SKILL.md`

It adapts the design and motion principles to Material 3 and Jetpack Compose, with the app's audience, accessibility, interaction and release constraints.

## Suggested working sequence

1. Ask Superpowers to clarify the issue and propose a small implementation plan.
2. Use `voen-compose-ui-review` and Emil's skills for the interaction/motion review.
3. Add or update tests before implementation where practical.
4. Implement only the approved scope.
5. Review the diff and run CI: unit tests, Debug APK, Release APK and AAB.
6. Perform a separate physical-device check for touch behavior, TalkBack, font scaling, lifecycle, insets and motion.

Do not put secrets, keystores, signing passwords or production ad identifiers into prompts, committed files or skill configuration.
