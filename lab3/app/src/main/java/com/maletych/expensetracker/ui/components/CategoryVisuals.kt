package com.maletych.expensetracker.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Theaters
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.maletych.expensetracker.model.ExpenseCategory
import com.maletych.expensetracker.ui.theme.*

/** Колір категорії з фінансової палітри. */
val ExpenseCategory.color: Color
    get() = when (this) {
        ExpenseCategory.FOOD -> CategoryFood
        ExpenseCategory.TRANSPORT -> CategoryTransport
        ExpenseCategory.HOUSING -> CategoryHousing
        ExpenseCategory.ENTERTAINMENT -> CategoryEntertainment
        ExpenseCategory.HEALTH -> CategoryHealth
        ExpenseCategory.SHOPPING -> CategoryShopping
        ExpenseCategory.OTHER -> CategoryOther
    }

/** Іконка категорії. */
val ExpenseCategory.icon: ImageVector
    get() = when (this) {
        ExpenseCategory.FOOD -> Icons.Filled.Restaurant
        ExpenseCategory.TRANSPORT -> Icons.Filled.DirectionsBus
        ExpenseCategory.HOUSING -> Icons.Filled.Home
        ExpenseCategory.ENTERTAINMENT -> Icons.Filled.Theaters
        ExpenseCategory.HEALTH -> Icons.Filled.LocalHospital
        ExpenseCategory.SHOPPING -> Icons.Filled.ShoppingBag
        ExpenseCategory.OTHER -> Icons.Filled.MoreHoriz
    }
