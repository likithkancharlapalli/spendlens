# spendlens

A personal expense-tracking Android app in **Kotlin + Jetpack Compose**, built the way
a fintech team would build it: **MVVM** with unidirectional data flow, **StateFlow +
coroutines** end to end, and **money as integer cents** — never floats.

```
Kotlin · Jetpack Compose · Material 3 · MVVM · StateFlow/Flows · Coroutines · JUnit · Gradle (Kotlin DSL) · GitHub Actions
```

## What it does

- Log expenses (merchant, amount, category) and delete them
- Live monthly summary: total, per-category chips, newest-first history
- Monthly budget with a utilization bar and an over-budget warning
- Strict money input: `12`, `12.5`, `$1,204.99` parse; `12.345` is rejected, not rounded

## Architecture

```
Compose UI (ExpenseScreen)        pure function of UiState; events flow up
        ▲ StateFlow<UiState>
ExpensesViewModel                 combines repository + budget + input error
        ▲ Flow<List<Expense>>
ExpenseRepository (interface)     swap point for Room / network
        └ InMemoryExpenseRepository (MutableStateFlow)
```

- **One immutable `UiState`** drives the whole screen; the Composable holds no
  business state. `combine` merges the repository stream, budget, and validation
  errors, exposed via `stateIn(viewModelScope)`.
- **Repository is an interface** — the ViewModel and domain logic don't know or
  care that today's implementation is in-memory.
- **`Cents` is a `@JvmInline value class`** wrapping `Long`. All arithmetic is
  integer math; parsing rejects ambiguous input (sub-cent precision, negatives,
  malformed decimals) instead of guessing. `0.1 + 0.2` bugs are structurally
  impossible.
- **Validation lives in the ViewModel** and surfaces through `UiState.inputError`,
  so the UI never throws and every rejection is testable.

## Tests

18 JUnit tests run on the JVM (no emulator needed):

```bash
./gradlew testDebugUnitTest
```

- `CentsTest` — parsing (symbols, separators, single-digit cents), rejection cases, format, integer-safe addition
- `SpendingSummaryTest` — month filtering, category grouping, budget utilization/over-budget edges
- `ExpensesViewModelTest` — full ViewModel behavior on a test `Main` dispatcher:
  add/delete round-trips, validation errors, budget flag transitions, sort order

CI builds the APK, runs tests and lint, and uploads the debug APK as an artifact.

## Build

```bash
./gradlew assembleDebug     # requires Android SDK 35; set sdk.dir in local.properties
```

## Next steps

Room persistence behind the existing repository interface, Hilt for injection,
receipt photo capture, and instrumented Compose UI tests.
