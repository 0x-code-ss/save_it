# PhiNance — Architecture & Development Reference

## Overview
PhiNance is a minimal, fast Android expense tracker built with Kotlin + Jetpack Compose.
Primary UX goal: frictionless expense capture — type `120 pizza #food` and it's logged.

---

## Tech Stack
| Layer | Technology |
|---|---|
| UI | Jetpack Compose + Material3 |
| State | ViewModel + StateFlow + `collectAsStateWithLifecycle` |
| Navigation | Compose Navigation 2.8 (typed routes with `@Serializable`) |
| DI | Koin 4.x (`koinViewModel()` in composables) |
| DB | Room (KSP-generated) |
| Prefs | DataStore Preferences |
| Architecture | MVVM + Clean Architecture (UI / Domain / Data) |

---

## Folder Structure
```
app/src/main/java/com/phi/nance/
├── PhiNanceApp.kt             # Application class — Koin init
├── MainActivity.kt            # Single activity — NavGraph host
├── domain/
│   ├── model/
│   │   ├── Transaction.kt     # Core domain model + TransactionType enum
│   │   └── Category.kt        # Category enum (FOOD, TRANSPORT, etc.)
│   ├── repository/
│   │   └── TransactionRepository.kt   # Interface
│   └── usecase/
│       ├── ParseQuickEntryUseCase.kt  # Regex parser for "120 pizza #food"
│       ├── AddTransactionUseCase.kt
│       ├── DeleteTransactionUseCase.kt
│       └── GetTransactionsUseCase.kt
├── data/
│   ├── local/
│   │   ├── entity/TransactionEntity.kt  # Room entity + toDomain/fromDomain
│   │   ├── dao/TransactionDao.kt
│   │   └── AppDatabase.kt
│   ├── datastore/
│   │   ├── UserPreferences.kt           # Data class + ThemeMode + AccentColor enums
│   │   └── PreferencesDataStore.kt      # DataStore wrapper (Flow-based)
│   └── repository/
│       └── TransactionRepositoryImpl.kt
├── di/
│   ├── AppModule.kt        # Use cases, ViewModels, DataStore, Repository
│   └── DatabaseModule.kt   # Room + DAO
└── ui/
    ├── theme/
    │   ├── Color.kt         # Brand palette: PrimaryBlue=#1977D2, LightBlue90=#BBDEFB
    │   ├── Theme.kt         # Light/Dark color schemes (no dynamic color)
    │   └── Type.kt
    ├── navigation/
    │   ├── Screen.kt        # Sealed @Serializable routes + BottomNavItem
    │   └── NavGraph.kt      # Scaffold with NavHost + BottomNavBar
    ├── components/
    │   ├── BottomNavBar.kt
    │   ├── TransactionItem.kt   # Row with emoji, title, amount
    │   ├── QuickEntryBar.kt     # Single-line TextField with Send action
    │   ├── CategoryChip.kt      # LazyRow of FilterChips
    │   └── SummaryCard.kt       # Gradient card (primary→lightBlue)
    └── screens/
        ├── home/            # HomeScreen + HomeViewModel
        ├── transactions/    # TransactionsScreen + TransactionsViewModel (List + Calendar tabs)
        ├── analytics/       # AnalyticsScreen + AnalyticsViewModel (period picker + category bars)
        ├── settings/        # SettingsScreen + SettingsViewModel (currency, theme, accent)
        └── add/             # AddTransactionScreen + AddTransactionViewModel
```

---

## Key Design Decisions

### Quick Entry Parser (`ParseQuickEntryUseCase`)
Regex: `^(-?\d+(?:\.\d+)?)\s+(.+?)(?:\s+#(\w+))?$`
- Token 1: amount (negative = income)
- Token 2: title
- Token 3 (optional, prefixed `#`): category slug matched to `Category` enum
- If no `#category`, defaults to `Category.OTHER`
- If category is `INCOME` or amount is negative → `TransactionType.INCOME`

### Navigation
Uses Navigation 2.8 typed routes. All screens are `@Serializable` data objects/classes.
`AddTransaction` screen accepts optional `transactionId: Long` for future edit support.

### Calendar View
- Month grid rendered with pure Compose (no external calendar lib)
- Days with transactions show a small blue dot below the day number
- Tap a day to expand the transaction list + hourly breakdown for that day

### Analytics Chart
Category breakdown uses simple horizontal bar charts drawn with `Box` composables (no Canvas/chart library dependency). Each bar's width is proportional to `total / maxTotal`.

### Theme
- No dynamic color (Material You) — consistent brand palette
- `PhiNanceTheme` accepts `darkTheme: Boolean` driven by DataStore preference
- `ThemeMode.SYSTEM` → `isSystemInDarkTheme()`

### State Pattern
All screens collect `StateFlow<UiState>` with `collectAsStateWithLifecycle()`.
`combine()` is used in ViewModels to merge multiple flows into a single UI state.

---

## Database
- Single `transactions` table, Room v2.7, KSP annotation processor
- No migrations defined (v1 only) — add `fallbackToDestructiveMigration()` if schema changes during dev

## Preferences (DataStore)
Keys: `currency` (String), `theme_mode` (String), `accent_color` (String)
All reads are `Flow`-based; writes are `suspend` functions.

---

## Adding a New Feature Checklist
1. Add domain model changes to `domain/model/`
2. Update `TransactionRepository` interface if new queries needed
3. Add DAO method + update `TransactionRepositoryImpl`
4. Write use case in `domain/usecase/`
5. Add use case to `AppModule.kt`
6. Update/create ViewModel with new state
7. Update `AppModule.kt` ViewModel definition
8. Build UI composable, wire to ViewModel via `koinViewModel()`
