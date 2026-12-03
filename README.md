# Програмування мобільних додатків — лабораторні роботи

**Студент:** Малетич Віталій, група КН-41
**Варіант 8:** Трекер витрат (Expense Tracker) — Kotlin + Jetpack Compose

Кожна лабораторна робота — окремий самодостатній Android-проєкт у власній папці.
Проєкт розвивається наскрізно: кожна наступна лабораторна містить код попередньої плюс нові можливості.

| Лабораторна | Тема | Код |
|---|---|---|
| №1 | Знайомство з Android Studio та базовий UI (Material 3, `Rules.md`) | [`lab1`](lab1) |
| №2 | Type-Safe навігація, Bottom Navigation, анімації переходів | [`lab2`](lab2) |
| №3 | Room, агрегація витрат, міграція БД, `EncryptedSharedPreferences` | [`lab3`](lab3) |
| №4 | Retrofit + API НБУ, Offline-First кеш, UiState, PieChart, Shimmer | [`lab4`](lab4) |
| №5 | WorkManager, сповіщення, PendingIntent, відновлення після перезавантаження | [`lab5`](lab5) |
| №6 | Unit-тести (JUnit4 + MockK), пагінація, README | [`lab6`](lab6) |

Детальний опис архітектури та інструкція із запуску — у [`lab6/README.md`](lab6/README.md).

## Запуск будь-якої лабораторної

```bash
cd lab4                 # потрібна папка
./gradlew assembleDebug # або відкрийте папку в Android Studio
```
