# Initial Planning Handoff

This file is the bootstrap handoff from the planning chat. It contains only the project direction and workflow rules that were confirmed before implementation started.

The first high-capability Work session must use this file as input, inspect the repository, create the canonical project documents, and then consolidate the durable information here into those documents. After that, the canonical documents become the source of truth; do not maintain duplicated history here unnecessarily.

## 1. Project purpose

Build a reusable Android starter repository whose primary built-in capability is receiving push notifications through Firebase Cloud Messaging (FCM).

The repository is not intended to become one specific business app. It is intended to be forked when a new app is needed, then customized with that app's branding, server integration, message rules, and additional features.

Target reuse flow:

1. Fork this repository.
2. Apply app-specific branding and identity.
3. Connect the appropriate Firebase project.
4. Configure or implement the target server communication/member-identification contract.
5. Configure or implement the target push-message format and actions.
6. Add the app-specific features.
7. Build/test the resulting Android app.

## 2. Confirmed functional direction

### FCM push

The starter must provide the reusable foundation for:

- FCM integration on Android.
- Obtaining an FCM registration token after the installed app initializes FCM.
- Handling token refresh/change.
- Sending the token to an application server through the app's server integration layer.
- Receiving FCM messages while respecting Android/FCM platform behavior.
- Displaying Android notifications.
- Supporting message actions/handling in a way that can be extended by forked apps.

FCM tokens are installation/app-instance delivery identifiers, not user IDs.

### Server communication and member/identity handling

The Android starter must not be coupled to PHP or any other specific server language/framework.

The design must allow the app to send its FCM token and the identifiers required by a target service to that service's server. The server is responsible for associating users/members, app/installations/devices as appropriate, and FCM tokens.

The starter must support both cases where an app has a member/user identity and where it does not.

The exact server API contract, authentication scheme, identifier fields, and persistence model are not yet finalized. They must be designed so a forked app can replace/adapt them without rewriting the FCM core.

### Message format

The incoming server/FCM message format must not be hard-coded throughout the application.

The architecture must provide a replaceable/adaptable boundary between raw FCM payloads and the app's internal push-message representation/handling.

Forked apps must be able to change message fields, message types, actions, and app-specific handling without rewriting the FCM transport core.

The exact canonical message schema is not yet finalized.

### Branding and UI customization

The starter must make app-specific presentation easy to replace, including at minimum:

- app name/identity;
- colors/theme;
- icons/logo and notification-related branding where applicable;
- app-specific screens/design.

Brand-specific values should not be scattered through unrelated core code.

The exact visual design and UI framework have not yet been finalized.

### Extensibility

The project must be structured so additional app-specific functionality can be added after forking without requiring the push core to be rewritten.

The architecture should keep reusable push/server/identity/configuration concerns separate from app-specific features, while avoiding unnecessary abstraction or overengineering.

## 3. Important boundaries and non-decisions

Confirmed constraints:

- Android is the target platform for this starter.
- FCM is the push transport to support.
- Repository: `danhk0612/DK-Android-Push-Starter`.
- Repository is public.
- License is MIT.
- The repository is intended to be forked/customized for multiple future apps.
- A specific server implementation technology must not be required.

Not yet finalized and must not be invented as requirements:

- Kotlin vs other Android implementation details beyond what the architecture review selects.
- Jetpack Compose vs XML UI.
- networking library;
- JSON library;
- local database/storage library;
- dependency-injection framework;
- minimum/target Android SDK;
- package/application ID;
- concrete server endpoint paths;
- concrete server authentication method;
- concrete member/device/installation identifier schema;
- concrete message payload schema;
- exact notification channel model;
- exact visual design;
- release/signing/distribution policy beyond the general goal that APK builds should be possible.

Do not add optional product features merely because they might be useful.

## 4. Project operating model

- Planning/requirements discussions happen in Chat.
- Initial repository analysis, architecture decisions, and task decomposition belong in high-capability Work.
- Clearly scoped repository implementation/build/test/Git work should preferentially be handed to lower-cost Work.
- Narrow tasks requiring focused judgment or interaction can use high-capability Chat.
- Cross-cutting or architectural issues belong in high-capability Work.
- After architecture is decided, repetitive implementation should be separated so it can be delegated to lower-cost Work or high-capability Chat.
- GitHub repository documents are the persistent project memory.
- A new Chat/Work must be able to understand current state and continue from repository documents without access to old conversations.

## 5. Durable working rules

Before any task:

1. Inspect the current repository state and relevant canonical documents.
2. Treat the user's latest explicit instruction and the actual repository state as higher priority than remembered conversation context.
3. Work only within the assigned scope.
4. Do not add unrelated features or refactor unrelated code.
5. Do not make cross-cutting structural changes or decisions affecting multiple features unless the assigned task explicitly authorizes them; route such issues back to architecture/high-capability Work.
6. Preserve confirmed decisions and existing work outside the task scope.
7. When work is completed, update only the canonical current-state/task/architecture documents that are actually affected, and make them reflect the real repository state.
8. Do not duplicate historical Git information in long-running documents unless it is needed to understand the current state.

## 6. First high-capability Work responsibilities

The first high-capability Work session must:

1. Reconstruct the complete requirements from this handoff without inventing unconfirmed features.
2. Inspect the repository's actual current state.
3. Prepare the initial development structure appropriate for a new repository.
4. Create the canonical repository documents:
   - `PROJECT.md`
   - `REQUIREMENTS.md`
   - `ARCHITECTURE.md`
   - `CURRENT_STATE.md`
   - `TASKS.md`
   - `AI_WORKFLOW.md`
5. Create `tasks/`, `decisions/`, or similar extra structure only when it is actually useful.
6. Decide and document the minimum necessary architecture and technical choices needed to begin implementation.
7. Split implementation into ordered tasks with prerequisites.
8. For every task, record at least:
   - purpose;
   - scope;
   - completion criteria;
   - areas that must not be changed.
9. In `AI_WORKFLOW.md`, define how to choose among:
   - high-capability Work;
   - lower-cost Work;
   - high-capability Chat.
10. Separate repetitive implementation/test/fix work from architectural work when possible.
11. Ensure a new Chat/Work can start or continue development by reading the repository only.
12. At the end of initialization, identify the next task, recommend the appropriate work environment, and provide a ready-to-paste starting instruction for that task.

## 7. Documentation policy

Keep the documentation set small and operational.

The canonical documents should emphasize:

- current project purpose;
- confirmed requirements and constraints;
- current architecture/decisions;
- current implementation state;
- remaining tasks and dependencies;
- how AI work should be handed off.

Do not create elaborate process documentation without a concrete need. Do not continuously copy commit history into documentation; Git already provides historical records.
