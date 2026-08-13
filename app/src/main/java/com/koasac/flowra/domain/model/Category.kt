package com.koasac.flowra.domain.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Task categories. Each carries its own accent color and icon so the UI can
 * stay visually consistent everywhere a category is shown.
 */
enum class Category(
    val label: String,
    val accent: Color,
    val icon: ImageVector,
) {
    WORK("Work", Color(0xFF5B8DEF), Icons.Rounded.WorkOutline),
    PERSONAL("Personal", Color(0xFF22C3A6), Icons.Rounded.Person),
    URGENT("Urgent", Color(0xFFFF6B6B), Icons.Rounded.PriorityHigh),
    SHOPPING("Shopping", Color(0xFFF6A623), Icons.Rounded.ShoppingCart),
    HEALTH("Health", Color(0xFFEC6FB0), Icons.Rounded.FavoriteBorder),
    STUDY("Study", Color(0xFF9B6BFF), Icons.Rounded.School);

    companion object {
        fun fromName(name: String?): Category =
            entries.firstOrNull { it.name == name } ?: PERSONAL
    }
}
