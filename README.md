# Square Repos

Single-screen Android app that lists the public repositories of the GitHub
[`square` organisation](https://api.github.com/orgs/square/repos), paginated
**20 items per page** via Jetpack Paging 3.

## What you'll see

The screen shows, for each repo, the name, description, star count, fork count
and primary language. It handles:

- **Initial loading** — centered spinner.
- **Initial failure** — full-screen error state with a **Retry** button.
- **Pull-to-refresh** — Material 3 `PullToRefreshBox` at the top.
- **Scroll-to-load-more** — when the user nears the bottom, Paging 3 fetches
  the next page and shows a footer spinner; on failure the footer shows a
  retry row instead of collapsing the whole list.
- **Empty state** — message if the API ever returns zero repos.

## Build & run

Requires JDK 17+ and Android Studio Ladybug (or newer).

```bash
./gradlew :app:assembleDebug           # debug APK
./gradlew :app:installDebug            # install on connected device / emulator
./gradlew :app:assembleRelease         # local release APK for performance checks
./gradlew :app:installRelease          # install local release build
./gradlew test                         # run unit tests
./gradlew connectedDebugAndroidTest    # run Compose UI tests on device
```

Or open in Android Studio, sync Gradle, press **Run**.

- `compileSdk = 36`, `minSdk = 24`, `targetSdk = 36`
- Kotlin **2.0.21**, AGP **8.13.2**, Gradle **8.13**

The current `release` build type is temporarily signed with the debug key so a
release-mode build can be installed locally without a private keystore. Use it
for performance testing only; do not distribute that APK.

No API key required — the GitHub public org-repos endpoint is unauthenticated
(rate-limited to 60 req/h per IP).

## Architecture

Clean-ish architecture with three layers, wired by Hilt:

```
in.yoursoft.square
├── data/
│   ├── paging/SquareReposPagingSource.kt   ← page-based PagingSource
│   ├── remote/
│   │   ├── api/GithubApi.kt                ← Retrofit interface (page + per_page)
│   │   └── dto/                            ← JSON DTOs + mapper to domain
│   └── repository/RepoRepositoryImpl.kt    ← wraps Pager(config, source)
├── domain/                                 ← pure Kotlin, no Android deps
│   ├── model/Repo.kt
│   └── repository/RepoRepository.kt        ← returns Flow<PagingData<Repo>>
├── presentation/
│   └── repos/
│       ├── RepoError.kt                    ← UI error classification
│       ├── ReposViewModel.kt               ← exposes cachedIn paging flow
│       ├── ReposScreen.kt                  ← Route + stateless Content
│       └── RepoListItem.kt
├── di/
│   ├── NetworkModule.kt                    ← Retrofit + OkHttp + Moshi
│   ├── ImageModule.kt                      ← Coil ImageLoader (memory + disk cache)
│   └── RepositoryModule.kt
├── ui/theme/                               ← Compose Material 3 theme
├── RepoApplication.kt                      ← @HiltAndroidApp + ImageLoaderFactory
└── MainActivity.kt                         ← @AndroidEntryPoint
```

### Data flow

```
┌─────────────────┐   Flow<PagingData<Repo>>   ┌──────────────────────────┐
│ Compose Screen  │ ◀─────────────────────────│ ReposViewModel.repos     │
│ (LazyPagingItems)│       cachedIn(vmScope)   │  ← repo.getOrgReposPaged │
└─────────────────┘                            └──────────────────────────┘
                                                            │
                                                 Pager(PagingConfig(20))
                                                            │
                                                 SquareReposPagingSource
                                                            │
                                                            ▼
                                                 GET /orgs/square/repos
                                                     ?page=N&per_page=20
```

- `ReposViewModel` exposes `Flow<PagingData<Repo>>` via `.cachedIn(viewModelScope)`
  so rotating the device does not re-fetch everything the user scrolled past.
- The Composable uses `collectAsLazyPagingItems()` and renders three states
  driven by `LazyPagingItems.loadState`: **refresh** (first load / pull-to-refresh),
  **append** (load-more footer), and the item list itself.
- The repository is a *thin* wrapper around `Pager` — its only job is to
  inject the shared `GithubApi` into a fresh `PagingSource` per collection.

### Why split `ReposRoute` from `ReposContent`

`ReposRoute` wires Hilt + `hiltViewModel()`. `ReposContent(repos: LazyPagingItems<Repo>)`
is stateless — it takes a `LazyPagingItems` (which can be built from any
`Flow<PagingData>`) and nothing else. That lets the UI test feed
`flowOf(PagingData.from(list)).collectAsLazyPagingItems()` and render without
Hilt or a real network.

## Smooth scrolling

Several deliberate choices keep the list quiet under scroll:

1. **Paging 3 with `pageSize = 20`, `initialLoadSize = 20`, `enablePlaceholders = false`**
   in `RepoRepositoryImpl`. Keeps the first render fast and caps peak memory
   to what's actually visible-plus-prefetch.
2. **Coil `ImageLoader` with memory + disk cache** (see
   `di/ImageModule.kt`): 25% memory budget, 50 MB disk cache, and crossfade
   disabled to avoid per-avatar transition work during fast scrolls.
   Registered as Coil's global default via
   `RepoApplication : ImageLoaderFactory`, so `AsyncImage` uses it
   everywhere without plumbing.
3. **Theme-colored placeholder painter** on every avatar `AsyncImage` so the
   row height is stable from first paint — no reflow when the bitmap arrives.
4. **`remember`-cached formatted strings** (`starsText`, `forksText`) per
   `Repo` so `NumberFormat.format` doesn't run on every recomposition.
5. **`contentType` on `LazyColumn.items(...)`** — lets LazyColumn reuse slot
   tables across repo rows and skip reuse between rows and footers.
6. **Stable keys** (`itemKey { it.id }`) — items keep their composition
   identity across reorders.
7. **Debug HTTP logging stays at `BASIC`** so debug builds keep request-level
   visibility without logging response bodies for API pages or avatar images.

## Stack

| Concern            | Choice                                                         |
|--------------------|----------------------------------------------------------------|
| UI                 | Jetpack Compose + Material 3                                   |
| Paging             | Jetpack Paging 3 (`paging-runtime` + `paging-compose`)         |
| DI                 | Hilt (KSP)                                                     |
| Networking         | Retrofit 2 + OkHttp + Moshi (codegen via KSP)                  |
| Async              | Kotlin Coroutines + `Flow` / `PagingData`                      |
| Image loading      | Coil 2 (`AsyncImage`) with cached `ImageLoader`                |
| Testing (unit)     | JUnit 4, MockK, kotlinx-coroutines-test, MockWebServer         |
| Testing (UI)       | Compose UI Test (`createComposeRule`)                          |

## Testing

### Unit tests — `app/src/test`

- **`RepoMapperTest`** — DTO → domain mapping, including null handling.
- **`SquareReposPagingSourceTest`** — runs the real Retrofit stack against
  MockWebServer. Verifies:
  - first page returns `LoadResult.Page` with `prevKey = null` and
    `nextKey = 2`, and that the request goes to the correct URL with
    `page=1&per_page=20`;
  - a short response (`< loadSize`) sets `nextKey = null` so Paging stops
    fetching;
  - HTTP 500 surfaces as `LoadResult.Error`;
  - IO failure surfaces as `LoadResult.Error` (not thrown).

The ViewModel is intentionally thin — its only responsibility is calling
`cachedIn(viewModelScope)` on the repository's flow. There's no branching
logic worth unit-testing; the interesting behaviour lives in the PagingSource
and is covered there.

### UI test — `app/src/androidTest`

- **`ReposScreenTest`** — Compose smoke test. Feeds a fake `PagingData` to
  the stateless `ReposContent` (no Hilt, no VM, no network) and asserts the
  repo name + description render.

## Design decisions / trade-offs

- **No use case layer.** One screen, one endpoint — a
  `GetSquareReposUseCase(repository)` wrapper would just re-export
  `repository.getOrganizationReposPaged("square")`. The
  `domain.repository.RepoRepository` interface is where the seam actually
  matters, and that exists.
- **`RepoError` lives in `presentation/`, not `domain/`.** It's only used
  to pick user-visible copy; moving it into domain would just duplicate
  the Retrofit/IO classification the VM has to do anyway. The repository's
  contract (`Flow<PagingData<Repo>>`) is the domain boundary and it stays
  about data, not UI strings.
- **`ReposScreen` imports `retrofit2.HttpException` / `java.io.IOException`**
  for the `Throwable → RepoError` mapping. Strictly that's a data-type leak
  into presentation; pragmatically it's two lines and keeps the rest of the
  screen trivial. If a second consumer of the repository ever appears, push
  the classification into the repository boundary.
- **No offline cache.** Paging 3's `RemoteMediator` + Room would give us
  cached pages across cold starts. Natural next step, but out of scope for
  a single-screen exercise.

## Package structure rationale

Grouping by layer (`data/` / `domain/` / `presentation/` / `di/`) scales
better than grouping by type (`activities/` / `viewmodels/` / `models/` / ...)
as projects grow — a feature's files live near each other and dependencies
flow in one direction (`presentation → domain ← data`).
