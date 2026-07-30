package com.example.moneyleakai.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalMall
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.core.graphics.toColorInt
import com.example.moneyleakai.ui.theme.extendedColors

/**
 * Single source of truth for "how does a category look" (color + icon). Previously each screen
 * (Dashboard, ExpenseList, Budget, Category list) hardcoded its own slightly-diverging color map
 * and none of them rendered [com.example.moneyleakai.domain.model.Category.icon] as an actual
 * icon - it was shown as raw text (e.g. "restaurant"). Centralizing avoids drift and fixes that.
 */
@Composable
fun categoryColor(category: String): Color {
    val extended = MaterialTheme.extendedColors
    return when (category) {
        "Food" -> extended.categoryFood
        "Groceries", "Grocery" -> extended.categoryGroceries
        "Travel" -> extended.categoryTravel
        "Shopping" -> extended.categoryShopping
        "Subscription" -> extended.categorySubscription
        "Bills" -> extended.categoryBills
        "Uncategorized" -> extended.categoryUncategorized
        else -> extended.categoryDefault
    }
}

/** Parses a category's stored `#RRGGBB` hex string, falling back to a neutral gray on bad input. */
fun String.toComposeColorOrDefault(): Color = try {
    Color(toColorInt())
} catch (_: IllegalArgumentException) {
    Color(0xFF64748B)
}

/** Maps the [com.example.moneyleakai.domain.model.Category.icon] key (or a category name fallback) to a Material icon. */
fun categoryIconFor(iconKeyOrName: String): ImageVector {
    return when (iconKeyOrName.lowercase()) {
        "restaurant", "food" -> Icons.Filled.Restaurant
        "shopping_bag", "groceries", "grocery" -> Icons.Filled.ShoppingBag
        "directions_car", "travel" -> Icons.Filled.DirectionsCar
        "local_mall", "shopping" -> Icons.Filled.LocalMall
        "subscriptions", "subscription" -> Icons.Filled.Subscriptions
        "receipt", "bills" -> Icons.Filled.Receipt
        "uncategorized" -> Icons.AutoMirrored.Outlined.HelpOutline
        else -> Icons.Outlined.Category
    }
}
