# User Directory — Android App

A modern Android application built with Jetpack Compose that fetches and displays a list of users
from a REST API, with a detail screen for each user.


## 🎥 App Demo

[Watch Demo]([https://youtube.com/your-video-link](https://github.com/user-attachments/assets/6e063ed5-8458-4221-9e7f-1f28126ca764))





---

## Features

- **User List Screen** — Scrollable list of users fetched from the API
- **User Detail Screen** — Full profile view of a selected user
- **State Handling** — Loading, Success, and Error states managed via a sealed `UiState` class
- **Retry Support** — Users can retry failed requests from both list and detail screens
- **Modern UI** — Built entirely with Jetpack Compose and Material 3
- **Avatar Fallback** — Uses [pravatar.cc](https://i.pravatar.cc) when no photo URL is provided

---

## Tech Stack

| Area | Library / Tool |
|---|---|
| Language | Kotlin 2.1.0 |
| UI | Jetpack Compose (BOM 2024.09.03) + Material 3 |
| Architecture | MVVM + MVI + Clean Architecture |
| Dependency Injection | Hilt 2.52 |
| Networking | Retrofit 2.11.0 + OkHttp 4.12.0 |
| JSON Parsing | Gson 2.11.0 |
| Image Loading | Coil 2.7.0 |
| Async | Kotlin Coroutines 1.9.0 + Flow |
| Navigation | Jetpack Navigation Compose 2.8.2 |
| Build System | Gradle with Kotlin DSL + Version Catalog |

---

## Module Structure

```
UserDirectory/
├── app/          # Application entry point, Hilt setup, navigation graph
├── core/         # Data layer: models, DTOs, repository, network, DI
├── design/       # Shared UI components, theme, typography
└── presentation/ # Feature screens and ViewModels (userlist, userdetail)
```

### Dependency flow
```
app → presentation → core
app → design
presentation → design
```

---

## Architecture

The project follows **Clean Architecture** with **MVVM + MVI** patterns:

- **`core`** — `UserDto` (network model), `User` (domain model), `UserRepository` interface,
  `UserRepositoryImpl`, `safeApiCall` wrapper, `AppException` sealed class
- **`presentation`** — `UserListViewModel` / `UserDetailViewModel` expose a single
  `StateFlow<UiState<T>>`; screens collect and render state
- **`design`** — Stateless, reusable Compose components (`UserAvatar`, `ErrorView`,
  `LoadingView`, `UserDirectoryTopAppBar`)
- **`app`** — Wires Hilt, navigation, and the entry `Activity`

### UiState
```kotlin
sealed class UiState<out T> {
    data object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}
```

---

## API

**Base URL:** `https://fake-json-api.mock.beeceptor.com/`

| Endpoint | Description |
|---|---|
| `GET /users` | Returns a list of users |
| `GET /users/{id}` | Returns a single user by ID |

---

## Testing

| Library | Version | Purpose |
|---|---|---|
| JUnit 4 | 4.13.2 | Test runner |
| MockK | 1.13.12 | Mocking repository and API service |
| Kotlin Coroutines Test | 1.9.0 | `runTest`, `StandardTestDispatcher` |
| Turbine | 1.1.0 | Testing `StateFlow` / `Flow` emissions |
| Arch Core Testing | 2.2.0 | `InstantTaskExecutorRule` support |

### Test coverage

**`SafeApiCallTest`** (`core`)
- Returns data on success
- Throws `NetworkException` on `IOException`
- Throws `TimeoutException` on `SocketTimeoutException`
- Throws `HttpException` with correct code (e.g. 404)
- Throws `UnknownException` on generic exceptions

**`UserRepositoryImplTest`** (`core`)
- Emits mapped domain models from DTO list
- Maps missing optional fields to empty strings
- Uses pravatar fallback URL when `photo` is null
- Throws `NetworkException` on `IOException` for both `getUsers` and `getUserById`
- Verifies `getUserById` calls API exactly once

**`UserListViewModelTest`** (`presentation`)
- Emits `Loading` then `Success` with correct user count
- Emits `Loading` then `Error` on repository failure
- Emits `Loading → Error → Loading → Success` on retry via `refresh()`

**`UserDetailViewModelTest`** (`presentation`)
- Emits `Loading` then `Success` with correct user name
- Emits `Error` on `IOException` (network failure)
- Emits `Error` on `RuntimeException` (HTTP error)
- Emits `Loading → Error → Loading → Success` on retry via `retry()`

Run all unit tests:
```bash
./gradlew test
```

---

## Assumptions

1. **Network availability** — App requires internet for initial data fetch; no offline caching
2. **API stability** — Uses a mock Beeceptor endpoint which may have rate limits or downtime
3. **Flat JSON structure** — Assumes the API always returns the documented flat user object
4. **No authentication** — The mock API is public and requires no tokens

---

## Potential Improvements

### Short-term
- [ ] Add Room database for offline support
- [ ] Pull-to-refresh on the list screen
- [ ] Search and filter by name or company
- [ ] Shimmer loading effect instead of a spinner
- [ ] User-friendly error messages per `AppException` type

### Long-term
- [ ] Pagination with Paging 3 for large datasets
- [ ] Migrate image loading to a Compose-native solution
- [ ] Add UI / integration tests with Hilt test rules
- [ ] CI/CD pipeline (GitHub Actions)
- [ ] Remove unused catalog entries (Moshi, serialization leftovers)
