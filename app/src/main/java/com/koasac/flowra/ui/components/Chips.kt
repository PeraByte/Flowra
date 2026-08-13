package com.koasac.flowra.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.koasac.flowra.domain.model.Category
import com.koasac.flowra.domain.model.TaskFilter
import com.koasac.flowra.ui.theme.FlowraTheme

/** Small badge shown on task cards. */
@Composable
fun CategoryBadge(
    category: Category,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val tinted = category.accent.copy(alpha = if (FlowraTheme.extras.isDark) 0.22f else 0.14f)
    Row(
        modifier = modifier
            .background(tinted, RoundedCornerShape(50))
            .padding(horizontal = if (compact) 8.dp else 10.dp, vertical = if (compact) 4.dp else 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = category.icon,
            contentDescription = null,
            tint = category.accent,
            modifier = Modifier.size(if (compact) 12.dp else 14.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = category.label,
            style = MaterialTheme.typography.labelMedium,
            color = category.accent,
        )
    }
}

/** Selectable category chip used on the add/edit screen. */
@Composable
fun CategorySelector(
    selected: Category,
    onSelect: (Category) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(Category.entries) { cat ->
            val isSelected = cat == selected
            val bg by animateColorAsState(
                targetValue = if (isSelected) cat.accent
                else cat.accent.copy(alpha = if (FlowraTheme.extras.isDark) 0.18f else 0.10f),
                label = "chipBg",
            )
            val content by animateColorAsState(
                targetValue = if (isSelected) Color.White else cat.accent,
                label = "chipFg",
            )
            Row(
                modifier = Modifier
                    .background(bg, RoundedCornerShape(50))
                    .clickable { onSelect(cat) }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = cat.icon,
                    contentDescription = null,
                    tint = content,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = cat.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = content,
                )
            }
        }
    }
}

/** Top-level All / Pending / Completed filter row. */
@Composable
fun FilterChipRow(
    selected: TaskFilter,
    onSelect: (TaskFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TaskFilter.entries.forEach { filter ->
            val isSelected = filter == selected
            val bg by animateColorAsState(
                targetValue = if (isSelected)
                    MaterialTheme.colorScheme.primary
                else
                    FlowraTheme.extras.cardElevated,
                label = "filterBg",
            )
            val content by animateColorAsState(
                targetValue = if (isSelected) Color.White
                else MaterialTheme.colorScheme.onSurface,
                label = "filterFg",
            )
            Row(
                modifier = Modifier
                    .background(bg, RoundedCornerShape(50))
                    .border(
                        width = 1.dp,
                        color = if (isSelected) Color.Transparent else FlowraTheme.extras.outlineSoft,
                        shape = RoundedCornerShape(50),
                    )
                    .clickable { onSelect(filter) }
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = filter.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = content,
                )
            }
        }
    }
}
