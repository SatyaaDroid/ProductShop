# Architectural Decisions & Assumptions

This document records the key architectural decisions, assumptions, and trade-offs made for ProductShop, along with how the codebase is structured to evolve beyond the MVP.

---

## 1. Android Module Strategy: Single-Module with Clean Package Boundaries

### Decision
Keep the Android application in a single Gradle module (`:app`) organized with strict Clean Architecture package boundaries (`data`, `domain`, `di`, `ui`) rather than splitting into a multi-module Gradle build for the MVP.

### Rationale
- **Proportional complexity:** At 5 screens and 1 repository, multi-module setup (convention plugins, per-module `build.gradle.kts`, cross-module Hilt and Navigation wiring) adds build configuration overhead without measurable build-speed or team-ownership gains.
- **Fast reviewer onboarding & iteration:** Reviewers can inspect, build, and run the project cleanly in under 10 minutes, and live follow-up changes remain fast and low-friction.
- **No rewrite required to scale:** Because dependencies already point strictly inward (`data` → `domain` ← `ui`) and feature screens under `ui/screen/` have zero cross-screen imports, extracting Gradle modules later is a mechanical move rather than a redesign.

### Evolution Path to Multi-Module
When the team or codebase grows (e.g., >15–20 screens, multiple feature squads, or compile-time boundary enforcement needs), split along the existing package seams:
- `:core:domain` — Pure Kotlin/JVM module (`domain/model`, `domain/repository`, `domain/usecase`)
- `:core:data` — Retrofit API, DTOs, mappers, and repository implementations (`data/*`, `di/*`)
- `:core:ui` — Theme and shared Compose components (`ui/theme`, `ui/components`)
- `:feature:catalog` — Home, Category, Search, and Product Detail screens (`ui/screen/*`)
- `:feature:enquiry` — Enquiry form and confirmation flow (`ui/screen/enquiry`)

---

## 2. Android Architecture: Clean Architecture + MVVM with Unidirectional Data Flow (MVI)

### Decision
Structure `:app` into three explicit layers plus DI:
- **`domain/`** — Pure Kotlin models (`Product`, `Enquiry`, `ApiException`), repository interface (`ProductRepository`), and selective use cases (`domain/usecase/`). No Retrofit, OkHttp, or Compose dependencies.
- **`data/`** — Remote Retrofit service (`data/remote/CatalogApi.kt`), serializable DTOs (`data/remote/dto/`), focused mappers (`ProductMappers.kt` for DTO ↔ Domain, `ErrorMapper.kt` for HTTP/IO error mapping), and `RemoteProductRepository`.
- **`ui/`** — Single presentation layer grouping shared UI infrastructure (`components/`, `navigation/`, `theme/`) separately from feature screens (`ui/screen/{home,category,search,detail,enquiry}/`). Each screen exposes an immutable `StateFlow<UiState>`, handles user events via a sealed `Intent` in `onIntent()`, and emits one-off navigation events via a `Channel<Effect>`.
- **`di/`** — Hilt modules (`NetworkModule`, `RepositoryModule`) binding interfaces to implementations in one place.

### Selective Use Cases (No Pass-Through Boilerplate)
Use cases are added **only when they hold real business or orchestration logic**:
- `SubmitEnquiryUseCase` — Encapsulates pure-Kotlin enquiry input validation rules, field trimming, and submission.
- `GetHomeCatalogUseCase` — Orchestrates parallel fetching of featured products and categories with graceful fallback to an empty category list if categories fail.
- Simple single-call queries (`getProduct`, `getCategoryProducts`, `searchProducts`) talk directly to `ProductRepository` to avoid pass-through boilerplate.
