package com.koasac.flowra.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.koasac.flowra.ui.components.AnimatedFab
import com.koasac.flowra.ui.components.EmptyState
import com.koasac.flowra.ui.components.FilterChipRow
import com.koasac.flowra.ui.components.GradientBackground
import com.koasac.flowra.ui.components.TaskCard
import com.koasac.flowra.ui.theme.FlowraTheme

@Composable
fun HomeScreen(
    onAddTask: () -> Unit,
    onTaskClick: (Long) -> Unit,
    onAbout: () -> Unit,
    onPrivacy: () -> Unit,
) {
    val context = LocalContext.current
    val app = context.applicationContext as android.app.Application
    val vm: HomeViewModel = viewModel(factory = HomeViewModel.factory(app))
    val state by vm.state.collectAsStateWithLifecycle()

    GradientBackground {
        Box(Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 0.dp, bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    HomeHeader(
                        total = state.totalCount,
                        completed = state.completedCount,
                        onAbout = onAbout,
                        onPrivacy = onPrivacy,
                    )
                }
                item {
                    FilterChipRow(
                        selected = state.filter,
                        onSelect = vm::setFilter,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                    Spacer(Modifier.height(4.dp))
                }
                if (state.tasks.isEmpty()) {
                    item {
                        EmptyState(
                            title = if (state.totalCount == 0)
                                "Ready when you are"
                            else "Nothing here yet",
                            body = if (state.totalCount == 0)
                                "Tap the + button to add your first task and start your flow."
                            else "Switch the filter above to see other tasks.",
                            modifier = Modifier.padding(top = 24.dp),
                        )
                    }
                } else {
                    itemsIndexed(
                        items = state.tasks,
                        key = { _, t -> t.id },
                    ) { index, task ->
                        TaskCard(
                            task = task,
                            onClick = { onTaskClick(task.id) },
                            onToggleCompleted = { vm.toggleCompleted(task) },
                            enterDelayMillis = (index.coerceAtMost(6) * 35),
                            modifier = Modifier.padding(horizontal = 20.dp),
                        )
                    }
                }
            }
            AnimatedFab(
                onClick = onAddTask,
                modifier = Modifier.align(Alignment.BottomEnd),
            )
        }
    }
}

@Composable
private fun HomeHeader(
    total: Int,
    completed: Int,
    onAbout: () -> Unit,
    onPrivacy: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 20.dp, end = 12.dp, top = 16.dp, bottom = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(brush = FlowraTheme.extras.brandBrush),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "F",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Flowra",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Flow through your day",
                    style = MaterialTheme.typography.bodySmall,
                    color = FlowraTheme.extras.onSurfaceMuted,
                )
            }
            OverflowMenu(onAbout = onAbout, onPrivacy = onPrivacy)
        }
        Spacer(Modifier.height(16.dp))
        StatsCard(total = total, completed = completed)
    }
}

@Composable
private fun OverflowMenu(onAbout: () -> Unit, onPrivacy: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .clickable { expanded = true },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = "More",
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            DropdownMenuItem(
                text = { Text("About") },
                leadingIcon = {
                    Icon(Icons.Outlined.Info, contentDescription = null)
                },
                onClick = { expanded = false; onAbout() },
            )
            DropdownMenuItem(
                text = { Text("Privacy Policy") },
                leadingIcon = {
                    Icon(Icons.Outlined.PrivacyTip, contentDescription = null)
                },
                onClick = { expanded = false; onPrivacy() },
            )
        }
    }
}

@Composable
private fun StatsCard(total: Int, completed: Int) {
    val pending = (total - completed).coerceAtLeast(0)
    val progress = if (total > 0) completed / total.toFloat() else 0f
    Box(
        Modifier
            .fillMaxWidth()
            .padding(end = 8.dp)
            .shadow(
                elevation = if (FlowraTheme.extras.isDark) 6.dp else 12.dp,
                shape = RoundedCornerShape(24.dp),
                spotColor = Color(0xFF6D5DF6).copy(alpha = 0.3f),
                ambientColor = Color(0xFF6D5DF6).copy(alpha = 0.15f),
            )
            .clip(RoundedCornerShape(24.dp))
            .background(brush = FlowraTheme.extras.brandBrush)
            .padding(20.dp),
    ) {
        Column {
            Text(
                text = greeting(),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f),
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (pending == 0) "All caught up"
                else if (pending == 1) "1 task to do today"
                else "$pending tasks to do today",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White,
            )
            Spacer(Modifier.height(16.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.25f),
                gapSize = 0.dp,
                drawStopIndicator = {},
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "$completed completed",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.85f),
                )
                Text(
                    text = "$total total",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.85f),
                )
            }
        }
    }
}

private fun greeting(): String {
    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..21 -> "Good evening"
        else -> "Hello"
    }
}
