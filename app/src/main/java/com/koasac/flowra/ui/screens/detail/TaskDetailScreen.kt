package com.koasac.flowra.ui.screens.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.koasac.flowra.domain.model.Category
import com.koasac.flowra.ui.components.AnimatedCheckbox
import com.koasac.flowra.ui.components.CategoryBadge
import com.koasac.flowra.ui.components.GradientBackground
import com.koasac.flowra.ui.components.GradientButton
import com.koasac.flowra.ui.theme.FlowraTheme
import com.koasac.flowra.ui.util.DateFormatter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TaskDetailScreen(
    taskId: Long,
    onBack: () -> Unit,
    onEdit: () -> Unit,
) {
    val context = LocalContext.current
    val app = context.applicationContext as android.app.Application
    val vm: TaskDetailViewModel = viewModel(factory = TaskDetailViewModel.factory(app))
    val task by vm.task.collectAsStateWithLifecycle()
    val deleted by vm.deleted.collectAsStateWithLifecycle()

    LaunchedEffect(taskId) { vm.load(taskId) }
    LaunchedEffect(deleted) { if (deleted) onBack() }

    var confirmDelete by remember { mutableStateOf(false) }

    GradientBackground {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircleIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    onClick = onBack,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Task",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                CircleIconButton(
                    icon = Icons.Outlined.Edit,
                    contentDescription = "Edit",
                    onClick = onEdit,
                )
                Spacer(Modifier.width(8.dp))
                CircleIconButton(
                    icon = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete",
                    onClick = { confirmDelete = true },
                    tint = FlowraTheme.extras.accentCoral,
                )
            }

            val t = task
            if (t == null) {
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Loading…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = FlowraTheme.extras.onSurfaceMuted,
                    )
                }
            } else {
                val category = Category.fromName(t.category)
                val overdue = DateFormatter.isOverdue(t.dueDateMillis) && !t.isCompleted
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                ) {
                    // Status hero card
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = if (FlowraTheme.extras.isDark) 6.dp else 12.dp,
                                shape = RoundedCornerShape(24.dp),
                                spotColor = category.accent.copy(alpha = 0.30f),
                                ambientColor = category.accent.copy(alpha = 0.15f),
                            )
                            .clip(RoundedCornerShape(24.dp))
                            .background(FlowraTheme.extras.cardElevated)
                            .padding(20.dp),
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CategoryBadge(category = category)
                                Spacer(Modifier.weight(1f))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    AnimatedCheckbox(
                                        checked = t.isCompleted,
                                        onToggle = vm::toggleCompleted,
                                        size = 26.dp,
                                    )
                                    Text(
                                        text = if (t.isCompleted) "Done" else "Pending",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (t.isCompleted)
                                            FlowraTheme.extras.onSurfaceMuted
                                        else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = t.title.ifBlank { "Untitled task" },
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    textDecoration = if (t.isCompleted) TextDecoration.LineThrough else null,
                                ),
                                color = if (t.isCompleted)
                                    FlowraTheme.extras.onSurfaceMuted
                                else MaterialTheme.colorScheme.onSurface,
                            )
                            if (t.dueDateMillis != null) {
                                Spacer(Modifier.height(14.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.CalendarMonth,
                                        contentDescription = null,
                                        tint = if (overdue) FlowraTheme.extras.accentCoral
                                        else FlowraTheme.extras.onSurfaceMuted,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "${DateFormatter.friendly(t.dueDateMillis)} · ${DateFormatter.full(t.dueDateMillis)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (overdue) FlowraTheme.extras.accentCoral
                                        else FlowraTheme.extras.onSurfaceMuted,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    if (t.description.isNotBlank()) {
                        SectionTitle("Description")
                        Spacer(Modifier.height(8.dp))
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .shadow(
                                    elevation = if (FlowraTheme.extras.isDark) 0.dp else 4.dp,
                                    shape = RoundedCornerShape(20.dp),
                                    spotColor = Color(0xFF6D5DF6).copy(alpha = 0.08f),
                                    ambientColor = Color(0xFF6D5DF6).copy(alpha = 0.05f),
                                )
                                .clip(RoundedCornerShape(20.dp))
                                .background(FlowraTheme.extras.cardElevated)
                                .padding(18.dp),
                        ) {
                            Text(
                                text = t.description,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Spacer(Modifier.height(20.dp))
                    }

                    SectionTitle("Activity")
                    Spacer(Modifier.height(8.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(FlowraTheme.extras.cardElevatedAlt)
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ActivityRow(label = "Created", value = formatTimestamp(t.createdAt))
                        ActivityRow(label = "Updated", value = formatTimestamp(t.updatedAt))
                    }
                    Spacer(Modifier.height(24.dp))
                }
                Column(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                ) {
                    GradientButton(
                        label = "Edit task",
                        icon = Icons.Outlined.Edit,
                        onClick = onEdit,
                    )
                }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    vm.delete()
                }) {
                    Text("Delete", color = FlowraTheme.extras.accentCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancel") }
            },
            title = { Text("Delete this task?") },
            text = { Text("This action can't be undone. The task will be removed from your device.") },
            shape = RoundedCornerShape(24.dp),
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        color = FlowraTheme.extras.onSurfaceMuted,
    )
}

@Composable
private fun ActivityRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Outlined.Schedule,
            contentDescription = null,
            tint = FlowraTheme.extras.onSurfaceMuted,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = FlowraTheme.extras.onSurfaceMuted,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

private fun formatTimestamp(millis: Long): String {
    if (millis <= 0L) return "—"
    val fmt = SimpleDateFormat("MMM d, yyyy · h:mm a", Locale.getDefault())
    return fmt.format(Date(millis))
}

@Composable
private fun CircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    size: Dp = 44.dp,
    tint: Color = MaterialTheme.colorScheme.onSurface,
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(FlowraTheme.extras.cardElevated)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(20.dp),
        )
    }
}
