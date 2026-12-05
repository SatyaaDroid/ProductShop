# AGENTS.md — Instructions for AI coding assistants

## Repository layout
- `/` — Android app (Kotlin, Jetpack Compose), Gradle project, module `:app`.
- `/backend` — Node.js + TypeScript + Express API.

## Hard rules
1. The Android app talks **only** to our backend. Never call Fake Store API (or any third-party product API) from Android.
2. Product data source and email provider must stay replaceable:
   - Backend: routes depend on `ProductProvider` / `EmailSender` interfaces, never on concrete implementations. Wiring happens in `src/server.ts` only.
   - Android: ViewModels depend on repository interfaces in `domain/`, never on Retrofit or DTOs.
3. Never commit secrets. New config goes in `backend/.env.example` with a safe default.
4. The reviewer must not need paid services/accounts. Local email = Mailpit.
5. Do not claim a build or test passed unless you actually ran it and saw it pass.

## Working style
- Read existing code before modifying it. Implement one feature at a time.
- Prefer small, readable code over abstractions. No pass-through use-case classes; add a use case only when it holds real logic.
- Avoid new dependencies unless they clearly pay for themselves; justify them in `DECISIONS.md`.
- Record assumptions and trade-offs in `DECISIONS.md` when you make them.

## Backend conventions
- Validate all input with `zod` at the route boundary. Errors are JSON: `{ "error": { "code", "message", "details?" } }`.
- Never leak stack traces or upstream error bodies to clients.
- Map upstream (Fake Store) data to our own `Product` type inside the provider.
- Tests: Vitest + Supertest using in-memory fakes; no network in tests.
- Commands (from `backend/`): `npm run dev`, `npm test`, `npm run build`, `npm run typecheck`.

## Android conventions
- Architecture: `data` (Retrofit, DTOs, mappers, repo impls) → `domain` (models, repo interfaces) → `ui` (Compose + ViewModel).
- MVI per screen: immutable `UiState` data class exposed as `StateFlow`, a sealed `Intent` handled by `onIntent()`, one-off effects via `Channel`/`SharedFlow`.
- Hilt for DI; all dependency versions in `gradle/libs.versions.toml`.
- Emulator base URL: `http://10.0.2.2:3000/` (configured via `BuildConfig`).
- Tests: JUnit4 + MockK + kotlinx-coroutines-test for ViewModels and mappers.
- Commands: `./gradlew assembleDebug`, `./gradlew testDebugUnitTest`.
