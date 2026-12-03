# Rules for Expense Tracker Android Development

1. Мова розробки: Kotlin. UI-фреймворк: ТІЛЬКИ Jetpack Compose. Жодного XML layout.
2. Дизайн-система: Material 3 (компоненти `androidx.compose.material3`), темна тема за замовчуванням.
3. Кольори беремо лише з `MaterialTheme.colorScheme` або з фінансової палітри категорій (`ui/theme/Color.kt`), без «магічних» HEX у екранах.
4. Стан екранів зберігаємо через `rememberSaveable` / `mutableStateOf` (переживає поворот екрана).
5. Грошові суми — тип `Double`, валідація: сума > 0; роздільник «,» або «.»; формат виводу `1 299,50 ₴`.
6. Тексти інтерфейсу — українською мовою.
7. Кожна `@Composable` функція — з `Modifier` та `@Preview`, де це доречно.

## Оновлення (Лаб 6)
8. Використовуй архітектурний патерн MVVM: UI (Compose) -> ViewModel (StateFlow) -> Repository -> Room / Retrofit.
9. Завжди пиши Unit-тести для кожної ViewModel, використовуючи MockK та `StandardTestDispatcher` (`runTest`, `advanceUntilIdle`).
10. Обробляй помилки мережі через `sealed interface UiState` (Loading / Success / Error); UI ніколи не читає мережу напряму (Offline-First, Single Source of Truth — Room).
11. Навігація: тільки Type-Safe Navigation Compose 2.8+ з `@Serializable` маршрутами.
12. Чутливі дані (PIN, бюджет) — тільки в `EncryptedSharedPreferences`; PIN зберігається як солений SHA-256 хеш.
13. Спостереження стану в Compose — тільки `collectAsStateWithLifecycle()`.
14. Перевіряй edge cases: від'ємні суми, нульовий курс, відсутність інтернету, порожній кеш.
