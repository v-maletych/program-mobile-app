package com.maletych.expensetracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.maletych.expensetracker.model.CurrencyRate
import java.util.Locale

/** URL прапора країни валюти (USD -> us, EUR -> eu). */
fun flagUrl(code: String): String =
    "https://flagcdn.com/w80/${code.take(2).lowercase(Locale.ROOT)}.png"

@Composable
fun CurrencyFlag(code: String, size: Int = 40) {
    SubcomposeAsyncImage(
        model = flagUrl(code),
        contentDescription = "Прапор $code",
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape),
        loading = { Box(Modifier.fillMaxSize().shimmer()) },
        error = {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) { Text(code.take(1), style = MaterialTheme.typography.titleMedium) }
        }
    )
}

@Composable
fun RateRow(rate: CurrencyRate, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CurrencyFlag(rate.code)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(rate.code, style = MaterialTheme.typography.titleMedium)
            Text(
                rate.name,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            String.format(Locale.forLanguageTag("uk-UA"), "%.4f ₴", rate.rate),
            style = MaterialTheme.typography.titleMedium
        )
    }
}
