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

The interactive installer normally detects the local agent and configures a project or global installation. For this native Compose repository, install the skill without its automatic web-oriented edit hook:

```bash
npx impeccable install --providers=claude --scope=project --no-hooks -y
```

Requirements: Node.js 22.18 or newer. The Impeccable skill can help structure a critique and document the product's visual language. Its deterministic detector is aimed at HTML, CSS, JSX and live web pages; it does not statically analyze Kotlin or Jetpack Compose. A clean detector run must not be interpreted as an Android UI audit.

If you also work on a web landing page in this repository, the normal `npx impeccable install` and detector can be useful for those web files.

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
