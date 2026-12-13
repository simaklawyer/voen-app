# ВоенПраво — Product Context

## Platform

android

## Product purpose

A native Android legal-information and self-help application for military personnel and their families. It organizes legal explainers, document foundations, reference information and practical tools in one offline-friendly interface.

## Primary audience

- Active-duty service members.
- Former service members and veterans.
- Family members helping a service member navigate legal or administrative processes.

Users may be stressed, time-constrained and unfamiliar with legal terminology. The interface must reduce cognitive load and make the next useful action obvious.

## Core user tasks

1. Find a reliable topic-specific legal explainer.
2. Understand which documents and evidence may be relevant.
3. Start an appeal or report from a structured template rather than a blank page.
4. Find a relevant reference contact or source.
5. Track a matter, deadlines and personal notes locally.
6. Make a preliminary calculation while understanding its limits.

## Product constraints

- Legal content is informational and must not imply a guaranteed legal outcome.
- Source links and warnings must remain visible and understandable.
- Medical directory entries may be unverified; never imply that an unverified number or contact is current.
- User notes and draft documents are local data. Do not send them to remote services or analytics.
- Do not encourage storage of state secrets, service-sensitive information, passwords or unnecessary third-party personal data.
- Important actions and legal text must remain immediately accessible; decorative motion must never delay them.

## Design direction

- Native Android Material 3 and Jetpack Compose.
- Restrained, trustworthy, practical visual language.
- Dark forest-green base with warm gold/amber accent.
- Clear typography, strong contrast, generous touch targets and predictable navigation.
- Motion is subtle and functional, not decorative.
- Prioritize usability on narrow phones, large text settings and one-handed touch.

## Non-goals

- No web-style hover interactions.
- No React, React Native, Expo, CSS or browser animation dependencies.
- No decorative motion on legal article text.
- No cloud account, remote synchronization or AI upload of user documents without a separately approved privacy model.
