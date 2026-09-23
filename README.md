# DK Android Push Starter

Reusable Android starter project for building FCM-based push notification apps.

This repository is intentionally at the planning/bootstrap stage. The first architecture Work should read [INITIAL_PLANNING.md](INITIAL_PLANNING.md), inspect the current repository state, and then create the canonical project documents and development task structure.

## Confirmed direction

- Android app starter centered on FCM push notifications
- Reusable as the root of multiple apps by forking/customizing this repository
- Server implementation must not be tied to a specific backend language or framework
- User/member, app installation/device, and FCM token handling must be separable and adaptable
- Branding, colors, visual identity, and app-specific UI should be easy to replace
- Message formats and message handling should be replaceable/extensible
- New app-specific features should be attachable without rewriting the push core
- Repository documents are the persistent source of truth for future Chat/Work sessions
- Public repository under the MIT License

## Current status

No Android architecture, library set, API contract, package name, minimum SDK, UI framework, or concrete server protocol has been finalized yet.

Do not treat temporary implementation choices as requirements unless they are recorded in the canonical repository documents after architectural review.
