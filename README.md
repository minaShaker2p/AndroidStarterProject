# StarterProject

A template for new Android apps that follows Modern Android Development (MAD) guidance: a single-activity
Jetpack Compose UI, unidirectional data flow, and a layered architecture with Room as the single source of truth.

It ships with one complete example feature, **Posts** (a list and a detail screen), so every layer can be seen
working end to end. Copy the pattern, then delete the sample.

## Stack

| Concern | Library |
|---|---|
| UI | Jetpack Compose, Material 3 |
| Navigation | Navigation Compose (type-safe routes with kotlinx.serialization) |
| Dependency injection | Hilt (KSP) |
| Networking | Retrofit, OkHttp, Gson |
| Local storage | Room (KSP) |
| Async | Kotlin Coroutines and Flow |
| Testing | JUnit, MockK, Turbine, coroutines-test, Compose UI test |

All versions live in [`gradle/libs.versions.toml`](gradle/libs.versions.toml).

## Architecture

Three layers, with dependencies pointing inwards. `domain` knows nothing about Android, Retrofit or Room.

```
presentation  ──►  domain  ◄──  data
(Compose, VM)     (models,      (Retrofit, Room,
                   interfaces)   repository impl)
```

**Data flow.** The UI never reads the network directly. Room is the single source of truth:

```
Screen ◄── StateFlow<UiState> ◄── ViewModel ◄── Flow ◄── Repository ◄── Room DAO
  │                                  │                        ▲
  └── user events ───────────────────┘                        │
                                          refresh(): Retrofit ┘ writes into Room
```

### Package layout

```
app/src/main/java/com/android/starterproject/
├── StarterApplication.kt        @HiltAndroidApp entry point
├── di/                          Hilt modules
│   ├── NetworkModule.kt         OkHttp, Retrofit, ApiService
│   ├── DatabaseModule.kt        AppDatabase, DAOs
│   └── RepositoryModule.kt      binds repository interfaces to implementations
├── domain/                      pure Kotlin, no Android or library types
│   ├── model/                   Post
│   ├── repository/              PostRepository (interface)
│   └── result/                  AppResult, AppError
├── data/
│   ├── remote/                  ApiService, DTOs (PostDto)
│   ├── local/                   AppDatabase, DAOs, entities (PostEntity)
│   ├── mapper/                  DTO -> entity -> domain mappers
│   └── repository/              PostRepositoryImpl
└── presentation/
    ├── MainActivity.kt          single activity, hosts AppTheme + AppNavHost
    ├── navigation/              Routes, AppNavHost
    ├── theme/                   Color, Type, AppTheme
    ├── util/                    shared UI helpers (error messages)
    ├── posts/                   list screen: Screen, ViewModel, UiState
    └── postdetail/              detail screen: Screen, ViewModel
```

### What each layer owns

**Domain.** The app's vocabulary.
- `Post` is the model the rest of the app uses.
- `PostRepository` is the contract the UI depends on.
- `AppResult` and `AppError` describe failures as values. Repositories return them instead of throwing.

**Data.** Where data comes from.
- Each source has its own model: `PostDto` (network), `PostEntity` (database), and `Post` (domain).
  Mappers in `data/mapper` convert between them, so an API or schema change never reaches the UI.
- `PostRepositoryImpl` exposes database flows and offers `refreshPosts()`, which fetches from the API and upserts into
  Room. It turns `HttpException` into `AppError.Http`, `IOException` into `AppError.Network`, and everything else
  into `AppError.Unknown`. It never swallows coroutine cancellation.

**Presentation.** Everything the user sees.
- Each screen has a **stateful** composable (`PostsScreen`) that gets its ViewModel from Hilt and collects
  `uiState` with `collectAsStateWithLifecycle`, and a **stateless** composable (`PostsContent`) that only depends on
  its parameters. Put previews and UI tests on the stateless one.
- ViewModels expose a single `StateFlow<UiState>`. The screen is a pure function of that state.
- `UiState` is a **sealed interface**, one case per screen mode, so a screen can't be in two modes at once and the
  compiler forces every `when` to handle each case. `PostsUiState` has `Loading`, `Content(posts, isRefreshing)`,
  `Empty` and `Error(error)`.
- The ViewModel never sends events to the UI; everything it has to say is in the `StateFlow`. If a refresh fails
  while cached posts are showing, `Content.userMessage` carries the error, the screen shows it as a snackbar, and then
  calls `onUserMessageShown()` to clear it. If nothing is cached, the failure becomes the `Error` state with a Retry
  button. This follows the official
  [UI events guidance](https://developer.android.com/topic/architecture/ui-layer/events).

## Adding a new feature

Example: a **Comments** feature. Work from the inside out, so each step compiles against the one before it.

### 1. Domain
- `domain/model/Comment.kt`: a plain data class.
- `domain/repository/CommentRepository.kt`: an interface returning `Flow` for reads and `AppResult` for operations that
  can fail.

### 2. Data
- **Network.** Add a `CommentDto` (with `@SerializedName`) in `data/remote/` and endpoints on `ApiService` (or a new
  `Retrofit` interface, provided in `NetworkModule`).
- **Database.**
  1. Add `CommentEntity` and `CommentDao` in `data/local/`.
  2. Register the entity in `@Database(entities = [...])` in `AppDatabase`.
  3. Add `abstract fun commentDao(): CommentDao` to `AppDatabase`.
  4. **Bump `version` and add a `Migration`**, or the app crashes on devices that already have the old database.
  5. Provide the DAO in `DatabaseModule`.
  6. Build once: Room writes the new schema to `app/schemas/`. Commit it.
- **Mappers.** Add `toEntity()` and `toDomain()` in `data/mapper/`.
- **Repository.** Implement `CommentRepositoryImpl` in `data/repository/` (copy `PostRepositoryImpl`) and add a
  `@Binds` function in `RepositoryModule`.

### 3. Presentation
- Create `presentation/comments/` with `CommentsUiState`, `CommentsViewModel` (`@HiltViewModel`) and
  `CommentsScreen` / `CommentsContent`.
- Add user-facing text to `res/values/strings.xml`. Do not hard-code strings in composables.
- Add a route in `presentation/navigation/Routes.kt`:
  ```kotlin
  @Serializable
  data class CommentsRoute(val postId: Int)
  ```
- Register it in `AppNavHost`:
  ```kotlin
  composable<CommentsRoute> { CommentsScreen(onBack = { navController.popBackStack() }) }
  ```
- Read route arguments in the ViewModel with `savedStateHandle.toRoute<CommentsRoute>()`.

### 4. Tests
- Mappers: a plain unit test.
- Repository: MockK for `ApiService` and the DAO. Cover success and each `AppError` mapping.
- ViewModel: `MainDispatcherRule` and Turbine (see `PostsViewModelTest`).
- DAO: an instrumented test on in-memory Room (see `PostDaoTest`).
- Screen: an instrumented Compose test on the stateless `...Content` composable (see `PostsContentTest`).

### Checklist
- [ ] Domain model and repository interface
- [ ] DTO, entity, DAO, and mappers
- [ ] Database `version` bumped, migration added, `app/schemas/` committed
- [ ] Repository implementation bound in `RepositoryModule`
- [ ] `UiState`, `ViewModel`, and stateless and stateful screen
- [ ] Route registered in `AppNavHost`
- [ ] Strings in `strings.xml`
- [ ] Tests at each layer

## Using this as a template for a new project

1. Rename the package and application id: update `namespace` and `applicationId` in `app/build.gradle.kts`, move the
   source folders, and fix the `package` lines (Android Studio: Refactor > Rename on the package).
2. Update `rootProject.name` in `settings.gradle.kts` and `app_name` in `strings.xml`.
3. Set your API in `app/build.gradle.kts`:
   ```kotlin
   buildConfigField("String", "BASE_URL", "\"https://api.example.com/\"")
   ```
   The URL must end with `/`.
4. Replace the Posts sample: delete `domain/model/Post.kt`, the `posts` and `postdetail` packages, `PostDto`,
   `PostEntity`, `PostDao`, `PostRepositoryImpl`, the mappers, their tests, and the matching entries in
   `AppDatabase`, `DatabaseModule`, `RepositoryModule`, `ApiService` and `AppNavHost`.
5. Update the R8 keep rule in `app/src/main/keepRules/rules.keep` if your DTOs live in a different package. Gson
   reflects over DTO fields, so release builds need them kept.
6. Brand the theme in `presentation/theme/Color.kt` and `Type.kt`.

## Build and test

```bash
./gradlew :app:assembleDebug          # build
./gradlew :app:testDebugUnitTest      # unit tests (JVM)
./gradlew :app:connectedDebugAndroidTest   # instrumented tests (needs a device or emulator)
./gradlew :app:assembleRelease        # release build with R8
```

## Known notes

- **Sample API.** `BASE_URL` points at `https://jsonplaceholder.typicode.com/`. It is a placeholder, and some
  networks reset connections to it. If the posts screen shows "No connection" on a working network, point `BASE_URL`
  at another API.
- **Compose BOM is pinned** to `2026.09.00` in the version catalog because newer Compose releases need
  `compileSdk` 37.1, which requires the Android 37.1 SDK platform. After installing it, you can raise the BOM and set
  `compileSdk` to match.
- **Hilt and Kotlin 2.5.** Hilt 2.61 bundles a `kotlin-metadata-jvm` that cannot read Kotlin 2.5 metadata.
  `app/build.gradle.kts` forces the matching version. Remove that block once Hilt ships a fix.
- **Theme.** The XML theme only supplies the window background and the status bar. Compose's `AppTheme` supplies
  colors and typography.
