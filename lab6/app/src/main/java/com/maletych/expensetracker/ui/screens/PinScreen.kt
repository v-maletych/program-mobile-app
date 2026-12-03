package com.maletych.expensetracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

const val PIN_LENGTH = 4

/**
 * Екран фінансового PIN-коду. При першому запуску — створення PIN,
 * далі — перевірка. PIN зберігається лише як хеш у EncryptedSharedPreferences.
 */
@Composable
fun PinScreen(
    isCreateMode: Boolean,
    onSubmit: (String) -> Boolean
) {
    var pin by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .imePadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(32.dp))
        Icon(
            Icons.Filled.Lock,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(56.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text("💰 Трекер витрат", style = MaterialTheme.typography.headlineSmall)
        Text(
            if (isCreateMode) "Створіть 4-значний PIN для захисту фінансів"
            else "Введіть PIN-код",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(
            value = pin,
            onValueChange = { input ->
                pin = input.filter(Char::isDigit).take(PIN_LENGTH)
                error = null
            },
            label = { Text("PIN") },
            isError = error != null,
            supportingText = { error?.let { Text(it) } },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = {
                when {
                    pin.length != PIN_LENGTH -> error = "PIN має містити $PIN_LENGTH цифри"
                    !onSubmit(pin) -> { error = "Невірний PIN"; pin = "" }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(if (isCreateMode) "Зберегти PIN" else "Розблокувати")
        }
    }
}
