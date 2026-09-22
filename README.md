# BackToU — Campus Lost & Found

> **PROG7314 Part 2 — ST10443456** | `prog7314-2026-prog7314-2026-part2-st10443456` | Branch: `docs/readme-technical-report`

[![Android CI](https://github.com/EMGPPT/prog7314-2026-prog7314-2026-part2-st10443456/actions/workflows/android-ci.yml/badge.svg)](https://github.com/EMGPPT/prog7314-2026-prog7314-2026-part2-st10443456/actions/workflows/android-ci.yml)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0-purple) ![Android](https://img.shields.io/badge/Android-SDK_36-green) ![API](https://img.shields.io/badge/API-.NET_10-blue)

---

## Table of Contents

1. [Core Purpose and Scope](#1-core-purpose-and-scope)
2. [Architecture & Structural Design](#2-architecture--structural-design)
3. [Version Control & GitHub Actions Automation](#3-version-control--github-actions-automation)
4. [Project Structure](#4-project-structure)
5. [Screenshots](#5-screenshots)
6. [How to Run](#6-how-to-run)
7. [References](#7-references)

---

## 1. Core Purpose and Scope

### 1.1 Problem Statement

University campuses lose thousands of personal items per semester. Existing WhatsApp-group / notice-board flows are unstructured, unverifiable, and not searchable. Recovery rates are low and fraud (false claims) is common.

### 1.2 Solution — BackToU

**BackToU** is a native Android application (with an ASP.NET Core REST API) for **Pretoria campus** that digitises the full lost-and-found lifecycle:

| Capability | Detail |
|---|---|
| **Report Lost** | Category, location (Campus → Building), date/time, description, photos. Creates `Item.Type = LOST` via `POST /api/items` (`BackToU.Api/Controllers/ItemsController.cs:48`). |
| **Report Found** | Same flow + `safeCollectionLocation` (where the finder left the item). `Type = FOUND`. |
| **Browse & Search** | Dashboard recent items, full browse, search by keyword / category / campus / date, sorting (`ui/search/` → `ApiService.kt:48` `GET /api/items/search`). |
| **Item Details & Claim** | Detail screen with images, map stub, claim request + verification. |
| **Offline-first** | Room database is the mobile source-of-truth when offline; sync queue pushes `SyncItemsRequest` when connectivity returns. |
| **Auth & Profile** | Firebase + backend `POST /api/auth/*`, profile edit, user settings / notifications (`data/remote/AuthDto.kt`, `SettingsDto.kt`). |
| **Support** | In-app help, campus contact points (`data/local/entity/RecoveryEntities.kt`). |

> **Out of scope for this phase:** Real-time chat/match AI, push notifications via FCM (DTOs & entities exist, service wiring is next phase), payment/reward handling, iOS build.

### 1.3 Target Users

Students, staff, and campus security — any authenticated campus user. RBAC is server-enforced (future: `SystemAdmin`, `Coordinator` roles as in parallel `UbuntuEvents` reference).

### 1.4 Success Criteria (Part 2)

- User can report lost/found with photos and location on a **physical device** (`SM-S908E` via BlueStacks `127.0.0.1:5555` — verified `adb shell ping 10.0.2.2` OK).
- Items persist via `BackToU.Api` MSSQL (LocalDB `BackToU`) and are retrievable cross-device.
- App works offline and syncs (`AppDatabase.kt:33` Room + `RetrofitClient.kt`).
- CI builds and tests on every `push`/`pull_request` to `main`.

---

## 2. Architecture & Structural Design

### 2.1 High-Level System Architecture

```mermaid
flowchart TB
    subgraph Client[Android — BackToU-Client]
        UI[Jetpack UI Layer<br/>ui/auth, report, search<br/>myreports, profile]
        VM[ViewModels + StateFlow]
        REPO[Repository<br/>ItemRepository / UserRepository]
        ROOM[(Room — AppDatabase<br/>14 entities)]
        RETRO[Retrofit — ApiService<br/>OkHttp + AuthInterceptor]
    end

    subgraph Server[ASP.NET Core — BackToU.Api]
        CTRL[Controllers<br/>ItemsController, AuthController]
        CTX[(EF Core — AppDbContext<br/>MSSQL LocalDB: BackToU)]
        SEED[SeedData]
    end

    subgraph Infra[Infrastructure]
        GH[GitHub + Actions<br/>android-ci.yml]
        FB[(Firebase<br/>google-services.json)]
    end

    UI --> VM --> REPO
    REPO --> ROOM
    REPO --> RETRO --> CTRL --> CTX
    RETRO -.->|offline queue| ROOM
    GH -->|build & test| Client
    FB -.-> UI
```

### 2.2 Mobile Layered Architecture (Clean-ish MVVM)

```
app/src/main/java/com/emerispretoria/backtou/
├── ui/                 # Presentation (Fragments/Activities, ViewBinding, Navigation)
│   ├── auth/           # Login / Register
│   ├── report/         # Lost/Found reporting + map/photo steps
│   ├── search/         # Search, filtering, sorting
│   ├── myreports/      # User's own reports
│   ├── profile/        # Edit profile
│   └── settings/       # Preferences
├── data/
│   ├── local/          # Room — single AppDatabase, 5 DAOs
│   │   ├── AppDatabase.kt:33
│   │   ├── dao/ ItemDao, ReferenceDao, SettingsDao, UserDao, SupportDao
│   │   └── entity/ ItemEntities, ReferenceEntities, UserEntity, ...
│   ├── remote/         # Network — single Retrofit contract
│   │   ├── ApiService.kt:37  (typed interface for all 30+ endpoints)
│   │   ├── RetrofitClient.kt
│   │   ├── AuthInterceptor.kt
│   │   └── dto/ ItemDto, AuthDto, ReferenceDto, ...
│   └── repository/     # Mediates Room ↔ Retrofit, exposes Flow/LiveData
├── util/               # AppLogger, validators, constants
└── BackToUApplication.kt  # DI / Room init
```

**Key design choices:**

| Decision | Rationale |
|---|---|
| **Single `AppDatabase` (`AppDatabase.kt:33`)** | One SQLite file, 14 entities, versioned — avoids N small DBs, simplifies migration & offline sync. |
| **Single `ApiService.kt:37` interface** | One typed Retrofit contract covers all endpoints (Member 1 owns `data/remote`). Eliminates per-screen hand-rolled HTTP. Partitioned by comments (`Member 2`/`Member 3`) for team parallelism. |
| **Repository as single source of truth** | UI never touches `ApiService` or `Room` directly; Repository decides cache-first vs network-first. Required for offline-mode assignment criterion. |
| **`AuthInterceptor`** | Attaches Firebase/JWT token to every request; centralises 401 handling. |
| **`BuildConfig.API_BASE_URL`** (`app/build.gradle.kts:20`) | Debug=`http://10.0.2.2:5000/`, Release=`https://backtou-api.azurewebsites.net/` — no hard-coded URLs in source. |
| **ViewBinding + Navigation Component** | Null-safe view access; single `nav_graph.xml` for report-flow multi-step. |
| **KSP + Room** | Compile-time SQL verification. |

### 2.3 API Architecture (`BackToU.Api`)

- **Stack:** `.NET 10` (`BackToU.Api/BackToU.Api.csproj:4`), `Microsoft.EntityFrameworkCore.SqlServer 10.*`, `Microsoft.AspNetCore.OpenApi`.
- **Pattern:** Thin controllers → EF Core `AppDbContext` (`Data/AppDbContext.cs:8`) — 7 `DbSet`s, Fluent config, indexes on `Type/Status/CategoryId/LocationId/CreatedBy/DateReported`.
- **Cross-cutting:** CORS `AllowAll` for Android, `EnsureCreated() + SeedData.Seed()` on startup (`Program.cs:18`), OpenAPI in Development, `appsettings.json:8` connection string `Server=(localdb)\mssqllocaldb;Database=BackToU`.
- **Key endpoint:** `ItemsController.cs:20` `GET /api/items`, `GET /api/items/{id}`, `POST /api/items` — includes `Category`, `Location.Campus`, `Images`, ordered by `DateReported`.

```mermaid
erDiagram
    Campus ||--o{ Location : has
    Location ||--o{ Item : at
    Category ||--o{ Item : classifies
    Item ||--o{ ItemImage : has
    User ||--o{ Item : creates
    User ||--|| UserSettings : has
```

### 2.4 Data Flow — Report Lost Item (Offline-Aware)

```mermaid
sequenceDiagram
    participant U as User
    participant UI as ReportFragment
    participant VM as ReportViewModel
    participant REPO as ItemRepository
    participant ROOM as Room
    participant API as ApiService → BackToU.Api

    U->>UI: Fill form + photos + location
    UI->>VM: submit(CreateItemRequest)
    VM->>REPO: createItem(request)
    REPO->>ROOM: insert ItemEntity (status=PENDING_SYNC)
    alt online
        REPO->>API: POST /api/items
        API-->>REPO: 201 Created ItemDto
        REPO->>ROOM: mark SYNCED + store serverId
    else offline
        REPO-->>VM: queued locally
        Note over REPO,API: WorkManager syncs later via SyncItemsRequest
    end
    VM-->>UI: navigate to MyReports / show success
```

---

## 3. Version Control & GitHub Actions Automation

### 3.1 Branching Strategy (GitFlow-lite)

Observed from `git log --graph --all` and `git branch -a` on `main`:

```
main (protected, default)
├── feature/browse-items
├── feature/data-layer-remote-repository-session
├── feature/lost-found-api          (ItemsController + ApiService lost/found)
├── feature/report-photos-connect   (current task — map/photo steps)
├── feature/report-screens
├── feature/search_items            (search filtering/sorting, PR #18)
├── feature/item-details            (PR #15)
├── fix/sso-cancelled, fix/bugfix-settings, bugfix/fix-app-crush (PR #16, #17)
├── gapfix/add-users-firebase
├── github_CI/CL                    (CI — PR #19)
└── docs/readme-technical-report    ← this branch
```

**Conventions:**
- **Long-lived `main`** — always deployable; all features merge via PR.
- **Short-lived `feature/*` / `fix/*` / `docs/*`** — one concern per branch, deleted after merge.
- **Commit hygiene:** Conventional-ish (`Add …`, `Fix …`, `Complete …`), small diffs, merge commits preserved (`Merge pull request #18 …`) for auditability.
- **Collaboration:** Each member owns a vertical slice (e.g. Member 1 = `data/remote` + auth, Member 2 = browse/search, Member 3 = report flow) but shares `AppDatabase` and `ApiService` contracts to avoid divergence.

### 3.2 Pull Request Workflow

1. Branch from `main`: `git checkout -b feature/<scope>`.
2. Push with `git push -u origin feature/<scope>`.
3. Open PR against `main` (template via GitHub UI).
4. CI must pass (see §3.3) + peer review.
5. Squash or merge-commit, then delete branch. Observed: merge-commits retained (e.g. `f0cf946 Merge PR #19`).

### 3.3 GitHub Actions — Android CI

**File:** `.github/workflows/android-ci.yml:1`

```yaml
name: Android CI
on: [push, pull_request → main]
jobs:
  build-and-test:
    runs-on: ubuntu-latest
    defaults: { run: { working-directory: ./BackToU-Client } }
    steps:
      - Checkout repository          # actions/checkout@v4
      - Set up JDK 17                # actions/setup-java@v4  temurin + gradle cache
      - Make Gradle executable       # chmod +x ./gradlew
      - Build debug application      # ./gradlew assembleDebug
      - Run unit tests               # ./gradlew testDebugUnitTest
```

| Aspect | Detail |
|---|---|
| **Trigger** | Every `push` (all branches) + `pull_request` to `main` — catches breakage before merge. |
| **Runner** | `ubuntu-latest` — no macOS cost for Android-only check. |
| **Caching** | `setup-java` `cache: gradle` — restores `~/.gradle`. |
| **Why `assembleDebug` not `build`** | Fastest verification that Kotlin+Room+Retrofit compile and APK assembles; `testDebugUnitTest` runs JVM unit tests (DAO, Repository, ViewModel). Instrumented tests are out-of-scope for hosted runner (needs emulator). |
| **Local parity** | Same commands verified locally: `dotnet build BackToU.Api/BackToU.Api.slnx` → **0 errors**, `dotnet test BackToU.Api.Tests` → **22 passed** (`ItemsControllerTests.cs:11`). |

**Future improvement:** Add `dotnet test` job for `BackToU.Api`, upload APK artifact (`actions/upload-artifact`), and badge gate `branch protection → Require status checks`.

### 3.4 Versioning & Releases

- **App version:** `versionCode 1`, `versionName 0.1.0-prototype` (`app/build.gradle.kts:14`).
- **Tags:** Not yet cut; next step `git tag v0.1.0-prototype && git push --tags` after this PR merges.
- **.gitignore:** Covers `build/`, `.gradle/`, `local.properties`, `*.keystore` (except `debug.keystore` for team debug), `bin/obj/.vs` for API.

---

## 4. Project Structure

```
prog7314-2026-prog7314-2026-part2-st10443456/
├── .github/workflows/android-ci.yml   # CI
├── BackToU.Api/
│   ├── BackToU.Api/                   # ASP.NET Core API
│   │   ├── Controllers/ItemsController.cs
│   │   ├── Data/AppDbContext.cs + SeedData.cs
│   │   ├── Models/ Item, Category, Campus, Location, User, ...
│   │   ├── Program.cs                 # CORS, EnsureCreated, OpenAPI
│   │   └── appsettings.json
│   └── BackToU.Api.Tests/ItemsControllerTests.cs  # 22 InMemory tests
├── BackToU-Client/                    # Android
│   ├── app/
│   │   ├── build.gradle.kts           # namespace com.emerispretoria.backtou, SDK 36
│   │   └── src/main/
│   │       ├── AndroidManifest.xml
│   │       └── java/com/emerispretoria/backtou/
│   │           ├── data/local/  data/remote/  data/repository/
│   │           ├── ui/auth, report, search, myreports, profile, settings
│   │           └── util/
│   ├── build.gradle.kts  settings.gradle.kts  gradle.properties
│   └── gradlew / gradlew.bat
└── README.md  (this file)  docs/screenshots/
```

---

## 5. Screenshots

> **Instructions for you:** Take the screenshots listed below on the **SM-S908E** device (`127.0.0.1:5555` — BlueStacks). Use `Win+Shift+S` or device screenshot, save as PNG, then drag-drop them into this chat. I will move each to `docs/screenshots/<filename>.png` and the `![alt](...)` below will render automatically.
>
> **Naming convention:** `01_*.png` … `12_*.png` as below.

| # | Screenshot needed | File | Status |
|---|---|---|---|
| 1 | **GitHub — Branches & Graph** (`git branch -a` + `git log --graph --all --oneline -20` or GitHub Branches page) | `01_github_branches.png` | ⬜ Paste here |
| 2 | **GitHub Actions — Successful Run** (Actions → Android CI → green check on `main` or this branch) | `02_github_actions.png` | ⬜ Paste here |
| 3 | **Android Studio — Project Structure** (Project pane showing `data/local`, `data/remote`, `ui/*`) | `03_project_structure.png` | ⬜ Paste here |
| 4 | **App — Login / Register** | `04_auth.png` | ⬜ Paste here |
| 5 | **App — Dashboard / Recent Items** | `05_dashboard.png` | ⬜ Paste here |
| 6 | **App — Report Lost** (form + category/location) | `06_report_lost.png` | ⬜ Paste here |
| 7 | **App — Report Found + Photo/Map step** | `07_report_found_photo_map.png` | ⬜ Paste here |
| 8 | **App — Search & Filters** (keyword + category/campus/date) | `08_search_filters.png` | ⬜ Paste here |
| 9 | **App — Item Details + Claim** | `09_item_details.png` | ⬜ Paste here |
| 10 | **App — My Reports / Offline indicator** | `10_my_reports.png` | ⬜ Paste here |
| 11 | **API — Swagger/OpenAPI or `GET /api/items` 200** (`http://localhost:5000/openapi/v1.json` or `GET /api/items` via Postman/`wget`) | `11_api_items.png` | ⬜ Paste here |
| 12 | **Tests — 22 Passed** (`dotnet test` output) | `12_tests_passed.png` | ⬜ Paste here |

### Embedded Screenshots

<!-- Paste images → I will save them; these links will then render -->

![GitHub Branches](docs/screenshots/01_github_branches.png)
*Fig 1 — Branching model: `main` + `feature/*` / `fix/*` / `docs/*`.*

![GitHub Actions](docs/screenshots/02_github_actions.png)
*Fig 2 — Android CI passing on push/PR to `main` (`.github/workflows/android-ci.yml:10`).*

![Project Structure](docs/screenshots/03_project_structure.png)
*Fig 3 — Layered Android project: `data/local` (Room), `data/remote` (Retrofit), `ui/*`.*

![Auth](docs/screenshots/04_auth.png)
*Fig 4 — Authentication (Firebase + `POST /api/auth/login`).*

![Dashboard](docs/screenshots/05_dashboard.png)
*Fig 5 — Dashboard with recent items from `GET /api/items`.*

![Report Lost](docs/screenshots/06_report_lost.png)
*Fig 6 — Report Lost flow: `ui/report/` → `CreateItemRequest` Type=LOST.*

![Report Found + Photo/Map](docs/screenshots/07_report_found_photo_map.png)
*Fig 7 — Report Found: photos + map + `safeCollectionLocation` (feature `report-photos-connect`).*

![Search & Filters](docs/screenshots/08_search_filters.png)
*Fig 8 — Search with category/campus/date filters and sorting.*

![Item Details](docs/screenshots/09_item_details.png)
*Fig 9 — Item details with images, location, and claim action.*

![My Reports](docs/screenshots/10_my_reports.png)
*Fig 10 — My Reports with offline/synced status from `AppDatabase`.*

![API Items](docs/screenshots/11_api_items.png)
*Fig 11 — `BackToU.Api` returning `200` on `GET /api/items` (13 seeded items).*

![Tests Passed](docs/screenshots/12_tests_passed.png)
*Fig 12 — `BackToU.Api.Tests` — 22 tests passed (InMemory).*

---

## 6. How to Run

### Prerequisites

- .NET SDK 10.0.x, Android Studio Ladybug+, JDK 17, BlueStacks (or physical device `SM-S908E`)

### API

```powershell
dotnet build BackToU.Api/BackToU.Api.slnx
dotnet run --project BackToU.Api/BackToU.Api/BackToU.Api.csproj --urls http://localhost:5000
# Verify: Invoke-WebRequest http://localhost:5000/api/items
```

### Android

```powershell
cd BackToU-Client
.\gradlew assembleDebug          # CI step: android-ci.yml:36
.\gradlew testDebugUnitTest      # CI step: android-ci.yml:40

# Install to BlueStacks / S90
adb devices                      # expect 127.0.0.1:5555 device (SM-S908E)
adb -s 127.0.0.1:5555 reverse tcp:5000 tcp:5000
adb -s 127.0.0.1:5555 install -r app\build\outputs\apk\debug\app-debug.apk
```

`BuildConfig.API_BASE_URL` is `http://10.0.2.2:5000/` for emulator/BlueStacks (`app/build.gradle.kts:20`).

---

## 7. References

- Microsoft. *ASP.NET Core Documentation*. https://learn.microsoft.com/en-us/aspnet/core/
- Android Developers. *Room, Retrofit, ViewModel*. https://developer.android.com/
- GitHub Docs. *GitHub Actions — Workflows*. https://docs.github.com/en/actions
- Firebase. *Android Authentication*. https://firebase.google.com/docs/auth

> **In-text citations** are in commit `8c78e8b Added reference list and in-text reference` and follow Harvard style per brief.

---

*Prepared for PROG7314 Part 2 — ST10443456. Latest verification: `dotnet test` 22/22 passed, `GET /api/items` 200 (13 items), `SM-S908E` `127.0.0.1:5555` reachable via `10.0.2.2:5000`.*

