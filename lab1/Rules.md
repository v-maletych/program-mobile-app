# Rules for Expense Tracker Android Development

1. Мова розробки: Kotlin. UI-фреймворк: ТІЛЬКИ Jetpack Compose. Жодного XML layout.
2. Дизайн-система: Material 3 (компоненти `androidx.compose.material3`), темна тема за замовчуванням.
3. Кольори беремо лише з `MaterialTheme.colorScheme` або з фінансової палітри категорій (`ui/theme/Color.kt`), без «магічних» HEX у екранах.
4. Стан екранів зберігаємо через `rememberSaveable` / `mutableStateOf` (переживає поворот екрана).
5. Грошові суми — тип `Double`, валідація: сума > 0; роздільник «,» або «.»; формат виводу `1 299,50 ₴`.
6. Тексти інтерфейсу — українською мовою.
7. Кожна `@Composable` функція — з `Modifier` та `@Preview`, де це доречно.
