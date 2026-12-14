# CryptoTracker

A cryptocurrency market tracker for Android, written in **100% Java** with **MVVM + Clean Architecture**.
It lists the top coins by market cap, shows per-coin market data, and keeps a watchlist that works offline.

Market data comes from the free [CoinGecko](https://www.coingecko.com/en/api) public API — no API key is required.

## Screenshots

<!-- Replace the placeholders below with real screenshots, e.g. docs/screenshots/markets.png -->

| Markets | Search | Coin detail | Watchlist |
|:---:|:---:|:---:|:---:|
| ![Markets](docs/screenshots/markets.png) | ![Search](docs/screenshots/search.png) | ![Coin detail](docs/screenshots/detail.png) | ![Watchlist](docs/screenshots/watchlist.png) |

| Error state | Dark theme |
|:---:|:---:|
| ![Error state](docs/screenshots/error.png) | ![Dark theme](docs/screenshots/dark.png) |

## Features

- **Markets** — top 100 coins by market cap with icon, name, symbol, price and 24h change.
- **Search** — debounced (300 ms), in-memory filtering by name or symbol; typing never hits the network.
- **Pull to refresh** — `SwipeRefreshLayout` reloads the list on deman~~~~d.
- **Coin detail** — current price, 24h high/low, market cap and rank in Material 3 cards.
- **Watchlist** — star a coin from its detail screen; the list is observed reactively from Room.
- **Offline support** — the last fetched market list is cached, and the watchlist is always available without a connection.
- **Explicit UI states** — Loading, Success, Empty and Error (with Retry), including a dedicated message when the API rate limit (HTTP 429) is hit.
- **Light and dark themes**, edge-to-edge layout.

## Architecture

The app is a single-activity application split into three layers. Dependencies point inwards: `presentation` and `data` both depend on `domain`, and `domain` depends on neither.

```
presentation  ──►  domain  ◄──  data
(Fragments,        (models,      (Retrofit, Room,
 ViewModels)        use cases,    repository impl,
                    repository    mappers)
                    interface)
```

```
com.example.cryptotracker
├── di/                 Hilt modules (network, database, repository binding, executor)
├── data/
│   ├── remote/         Retrofit service and DTOs
│   ├── local/          Room database, DAOs and entities
│   ├── mapper/         DTO ⇄ entity ⇄ domain conversions
│   └── repository/     CoinRepositoryImpl
├── domain/
│   ├── model/          Coin, Resource<T>, ErrorType
│   ├── repository/     CoinRepository (interface)
│   └── usecase/        One class per user action
└── presentation/
    ├── market/         MarketListFragment + ViewModel
    ├── detail/         CoinDetailFragment + ViewModel
    ├── watchlist/      WatchlistFragment + ViewModel
    ├── common/         Shared RecyclerView adapter
    └── util/           Formatters, error-message mapping
```

### Data flow

1. A Fragment observes `LiveData` exposed by its `@HiltViewModel`.
2. The ViewModel calls a use case, which delegates to the `CoinRepository` interface.
3. `CoinRepositoryImpl` runs on a background `Executor` and emits a `Resource<T>`:
   - `LOADING` with whatever is cached in Room, so content appears immediately;
   - `SUCCESS` with fresh data from the network, after writing it to the cache; or
   - `ERROR` with a typed `ErrorType` **and** the cached data, so the UI can keep showing content.
4. The Fragment renders the state. With cached data, an error is shown as a Snackbar with a Retry action; without it, as a full-screen message with a Retry button.

### Design decisions

- **`Resource<T>` carries an `ErrorType` enum, not a message.** The data layer stays free of Android string resources, and the presentation layer owns localization.
- **The watchlist stores a full snapshot of each coin**, not only its id. A starred coin therefore stays readable offline even if it drops out of the cached top 100. Snapshots are refreshed whenever new prices are downloaded.
- **Search filters in memory** inside the ViewModel using a `MediatorLiveData` that combines the loaded list with the query, which keeps the app well within CoinGecko's rate limits.
- **`LiveData` is used in the domain layer** as the observable type. This is a deliberate trade-off: it keeps the project free of extra reactive dependencies at the cost of a lifecycle dependency in `domain`.
- **Threading uses an injected `Executor`**, which lets unit tests run repository work deterministically on the test thread.

## Tech stack

| Area | Library |
|---|---|
| Language | Java 17 |
| UI | XML layouts, Material Components 3, ViewBinding, RecyclerView (`ListAdapter` + `DiffUtil`), SwipeRefreshLayout |
| Navigation | Navigation Component (single activity), Safe Args, `BottomNavigationView` |
| Architecture | MVVM, Clean Architecture, `ViewModel`, `LiveData` |
| Dependency injection | Hilt (`annotationProcessor`) |
| Networking | Retrofit 2, OkHttp, Gson |
| Persistence | Room (`annotationProcessor`) |
| Images | Glide |
| Concurrency | `ExecutorService` |
| Testing | JUnit 4, Mockito, AndroidX Arch Core Testing |

Library versions are managed in [`gradle/libs.versions.toml`](gradle/libs.versions.toml).

## Getting started

### Requirements

- A recent Android Studio release that supports Android Gradle Plugin 9.5
- Android SDK Platform 37
- Min SDK 24

### Build and run

```bash
git clone <repository-url>
cd CryptoTracker
./gradlew assembleDebug
```

Or open the project in Android Studio and run the `app` configuration. No API key or extra configuration is needed.

### Run the tests

```bash
./gradlew testDebugUnitTest
```

## Testing

Unit tests run on the JVM and cover the two classes that hold the most logic:

- **`CoinRepositoryImplTest`** — loading-then-success emission and cache replacement, network failure falling back to cached data, HTTP 429 mapped to a rate-limit error, watchlist snapshot refresh, adding/removing favorites, and handling of incomplete API items.
- **`MarketListViewModelTest`** — initial load, case-insensitive search by name and symbol, the empty state and its recovery, error pass-through with and without cached data, and refresh.

## API and rate limits

The app calls a single endpoint, `GET /api/v3/coins/markets`. CoinGecko's keyless public API is rate limited per IP address; when the limit is reached the app explains what happened and offers a Retry action while continuing to show cached data.

## Possible improvements

- Price history chart on the detail screen
- Paging beyond the top 100 coins
- Selectable quote currency
- Instrumented UI tests with Espresso and Hilt test components

## License

<!-- Add a license of your choice, e.g. MIT -->
