package com.maletych.expensetracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.maletych.expensetracker.model.Expense
import com.maletych.expensetracker.model.ExpenseCategory

@Composable
fun CategoryBadge(category: ExpenseCategory, size: Int = 40) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(category.color.copy(alpha = 0.2f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(category.icon, contentDescription = category.title, tint = category.color)
    }
}

/** Рядок однієї витрати у списку. */
@Composable
fun ExpenseRow(
    expense: Expense,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CategoryBadge(expense.category)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(expense.category.title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = if (expense.note.isNotBlank()) expense.note else formatDateTime(expense.timestamp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                "−" + formatMoney(expense.amount),
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.error
            )
            if (expense.currency != "UAH" && expense.originalAmount != null) {
                Text(
                    formatMoney(expense.originalAmount, expense.currency),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
