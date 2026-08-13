package com.koasac.flowra.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.koasac.flowra.data.local.TaskEntity
import com.koasac.flowra.domain.model.Category
import com.koasac.flowra.ui.theme.FlowraTheme
import com.koasac.flowra.ui.util.DateFormatter

@Composable
fun TaskCard(
    task: TaskEntity,
    onClick: () -> Unit,
    onToggleCompleted: () -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    enterDelayMillis: Int = 0,
) {
    val category = Category.fromName(task.category)
    val overdue = DateFormatter.isOverdue(task.dueDateMillis) && !task.isCompleted

    val cardBg by animateColorAsState(
        targetValue = if (task.isCompleted)
            FlowraTheme.extras.cardElevatedAlt
        else FlowraTheme.extras.cardElevated,
        animationSpec = tween(220),
        label = "cardBg",
    )
    val titleColor by animateColorAsState(
        targetValue = if (task.isCompleted)
            FlowraTheme.extras.onSurfaceMuted
        else MaterialTheme.colorScheme.onSurface,
        animationSpec = tween(220),
        label = "titleColor",
    )

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(durationMillis = 280, delayMillis = enterDelayMillis))
            + slideInVertically(
                animationSpec = tween(durationMillis = 320, delayMillis = enterDelayMillis),
                initialOffsetY = { it / 6 },
            ),
        exit = fadeOut(tween(180)) + slideOutVertically(targetOffsetY = { it / 6 }),
    ) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = 84.dp)
                .shadow(
                    elevation = if (FlowraTheme.extras.isDark) 6.dp else 10.dp,
                    shape = RoundedCornerShape(22.dp),
                    spotColor = Color(0xFF6D5DF6).copy(alpha = 0.18f),
                    ambientColor = Color(0xFF6D5DF6).copy(alpha = 0.10f),
                )
                .clip(RoundedCornerShape(22.dp))
                .background(cardBg)
                .clickable(onClick = onClick),
        ) {
            // Left accent stripe — matches parent height by virtue of Box+fillMaxHeight.
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                category.accent.copy(alpha = 0.85f),
                                category.accent.copy(alpha = 0.45f),
                            ),
                        ),
                    ),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AnimatedCheckbox(
                    checked = task.isCompleted,
                    onToggle = onToggleCompleted,
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = task.title.ifBlank { "Untitled task" },
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                        ),
                        color = titleColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CategoryBadge(category = category, compact = true)
                        if (task.dueDateMillis != null) {
                            Spacer(Modifier.width(8.dp))
                            DueDatePill(
                                millis = task.dueDateMillis,
                                overdue = overdue,
                                faded = task.isCompleted,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DueDatePill(millis: Long, overdue: Boolean, faded: Boolean) {
    val tint = when {
        faded -> FlowraTheme.extras.onSurfaceMuted
        overdue -> FlowraTheme.extras.accentCoral
        else -> FlowraTheme.extras.onSurfaceMuted
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = if (overdue) Icons.Rounded.WarningAmber else Icons.Rounded.CalendarMonth,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(14.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = DateFormatter.friendly(millis),
            style = MaterialTheme.typography.labelMedium,
            color = tint,
        )
    }
}
