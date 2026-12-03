# 💰 Трекер витрат (Expense Tracker)

Android-застосунок для обліку особистих витрат: додавання транзакцій за категоріями, місячний бюджет,
аналітика з діаграмою, офіційні курси валют НБУ з офлайн-кешем та щоденні нагадування.

Навчальний проєкт з дисципліни «Програмування мобільних додатків» (лабораторні роботи 1–6, трек Kotlin).

## Можливості

- 🔐 **PIN-код** для входу (зберігається як солений SHA-256 хеш у `EncryptedSharedPreferences`)
- ➕ **Додавання витрати**: сума (UAH / USD / EUR), категорія (`FilterChip`), нотатка, валідація суми > 0
- 📊 **Огляд**: залишок місячного бюджету (також у $ і €), прогрес-бар, останні 5 витрат
- 🥧 **Аналітика**: кільцева діаграма (Canvas) та розподіл за категоріями через SQL `SUM ... GROUP BY`
- 💱 **Курси НБУ**: Retrofit + кеш у Room, повна робота без інтернету, Shimmer-плейсхолдери, прапори через Coil
- 📜 **Історія** з фільтром за категорією та пагінацією (Infinite Scroll)
- 🔔 **Нагадування** щодня о 20:00 (WorkManager), клік відкриває екран нової витрати; розклад відновлюється після перезавантаження

## Технології

| Шар | Бібліотеки |
|---|---|
| UI | Jetpack Compose, Material 3, Material Icons Extended |
| Навігація | Navigation Compose 2.8 (Type-Safe, `@Serializable`, Custom `NavType`) |
| Стан | ViewModel, `StateFlow`, `collectAsStateWithLifecycle()` |
| База даних | Room 2.6 (KSP), міграції 1→2→3 |
| Безпека | AndroidX Security Crypto (`EncryptedSharedPreferences`, AES-256) |
| Мережа | Retrofit 2, OkHttp Logging, Gson |
| Зображення | Coil |
| Фонова робота | WorkManager (`CoroutineWorker`, `PeriodicWorkRequest`) |
| Тести | JUnit 4, MockK, kotlinx-coroutines-test |

## Архітектура (MVVM + Offline-First)

```mermaid
flowchart TD
    subgraph UI["UI — Jetpack Compose"]
        Pin[PinScreen]
        Home[HomeScreen]
        Add[AddExpenseScreen]
        Hist[ExpenseHistoryScreen]
        Ana[AnalyticsScreen]
        Rates[RatesScreen]
    end

    subgraph VM["ViewModel — StateFlow"]
        HVM[HomeViewModel<br/>HomeUiState]
        EVM[ExpenseViewModel]
        HiVM[HistoryViewModel<br/>пагінація]
    end

    subgraph Data["Data"]
        ER[ExpenseRepository]
        CR[CurrencyRepository]
        SS[(SecureStorage<br/>EncryptedSharedPreferences)]
        DB[(Room<br/>expenses, rates)]
        API[[NBU REST API<br/>Retrofit]]
    end

    W[ExpenseReminderWorker<br/>WorkManager] --> DB
    W -->|Notification + PendingIntent| Add

    Home & Rates --> HVM
    Add & Ana --> EVM
    Hist --> HiVM
    Pin --> SS

    HVM --> ER & CR & SS
    EVM --> ER
    HiVM --> ER

    ER --> DB
    CR -->|Flow: єдине джерело правди| DB
    CR -->|syncRates| API
    API -->|кешування| DB
```

UI ніколи не читає мережу напряму: `CurrencyRepository.syncRates()` завантажує курси та записує їх у Room,
а екрани підписані на `Flow` з бази даних. Без інтернету застосунок показує кешовані курси та банер «Офлайн-режим».

## Структура проєкту

```
lab6/app/src/main/java/com/maletych/expensetracker/
├── MainActivity.kt, ExpenseTrackerApp.kt, AppContainer.kt
├── data/
│   ├── local/        Room: ExpenseEntity, ExpenseDao, RateEntity/RateDao, AppDatabase
│   ├── remote/       Retrofit: NbuApiService, RateMapper
│   ├── repository/   ExpenseRepository, CurrencyRepository
│   └── security/     SecureStorage, BudgetStore
├── model/            Expense, ExpenseCategory, валідатор, конвертер валют, бюджет
├── navigation/       NavigationRoutes, AppNavigation, ExpenseArgNavType
├── ui/               screens/, components/, viewmodel/, theme/
└── workers/          ExpenseReminderWorker, ReminderScheduler, NotificationHelper, BootReceiver
```

## Запуск

Потрібні JDK 17+ та Android SDK (platform 35).

```bash
git clone https://github.com/v-maletych/program-mobile-app.git
cd program-mobile-app/lab6
./gradlew assembleDebug          # збірка APK
./gradlew installDebug           # встановлення на емулятор / пристрій
./gradlew testDebugUnitTest      # unit-тести
```

Або відкрийте папку `lab6` в Android Studio та натисніть **Run**. При першому запуску задайте 4-значний PIN.

## Лабораторні роботи

Кожна лабораторна — окремий самодостатній Android-проєкт у своїй папці репозиторію:

| Папка | Зміст |
|---|---|
| [`lab1`](../lab1) | Material 3 UI екрану додавання витрати, `Rules.md` |
| [`lab2`](../lab2) | Type-Safe навігація, Bottom Navigation з анімаціями, Custom NavType |
| [`lab3`](../lab3) | Room, агрегація за категоріями, міграція, `EncryptedSharedPreferences` |
| [`lab4`](../lab4) | Retrofit + НБУ, Offline-First кеш, `HomeUiState`, PieChart, Shimmer |
| [`lab5`](../lab5) | WorkManager, сповіщення, PendingIntent, `RECEIVE_BOOT_COMPLETED` |
| [`lab6`](../lab6) | Unit-тести (MockK), пагінація, README |
