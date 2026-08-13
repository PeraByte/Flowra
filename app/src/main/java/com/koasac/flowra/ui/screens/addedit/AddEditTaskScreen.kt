package com.koasac.flowra.ui.screens.addedit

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.koasac.flowra.ui.components.CategorySelector
import com.koasac.flowra.ui.components.GradientBackground
import com.koasac.flowra.ui.components.GradientButton
import com.koasac.flowra.ui.theme.FlowraTheme
import com.koasac.flowra.ui.util.DateFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTaskScreen(
    taskId: Long?,
    onDone: () -> Unit,
) {
    val context = LocalContext.current
    val app = context.applicationContext as android.app.Application
    val vm: AddEditTaskViewModel = viewModel(factory = AddEditTaskViewModel.factory(app))
    val state by vm.state.collectAsStateWithLifecycle()

    LaunchedEffect(taskId) { vm.load(taskId) }
    LaunchedEffect(state.saved) { if (state.saved) onDone() }

    var datePickerVisible by remember { mutableStateOf(false) }

    GradientBackground {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding(),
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
                    onClick = onDone,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (state.isEditing) "Edit task" else "New task",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                SectionLabel("Title")
                FlowField(
                    value = state.title,
                    onValueChange = vm::onTitleChange,
                    placeholder = "What needs to be done?",
                    singleLine = true,
                    imeAction = ImeAction.Next,
                )

                SectionLabel("Description")
                FlowField(
                    value = state.description,
                    onValueChange = vm::onDescriptionChange,
                    placeholder = "Add details, notes, or context…",
                    singleLine = false,
                    minLines = 4,
                    imeAction = ImeAction.Default,
                )

                SectionLabel("Category")
                CategorySelector(
                    selected = state.category,
                    onSelect = vm::onCategoryChange,
                )

                SectionLabel("Due date")
                DateRow(
                    dueDateMillis = state.dueDateMillis,
                    onPick = { datePickerVisible = true },
                    onClear = { vm.onDateChange(null) },
                )

                Spacer(Modifier.height(8.dp))
            }
            Column(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
            ) {
                GradientButton(
                    label = if (state.isEditing) "Save changes" else "Create task",
                    icon = Icons.Rounded.Save,
                    onClick = vm::save,
                    enabled = state.canSave,
                )
            }
        }
    }

    if (datePickerVisible) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.dueDateMillis,
        )
        DatePickerDialog(
            onDismissRequest = { datePickerVisible = false },
            confirmButton = {
                TextButton(onClick = {
                    val utc = pickerState.selectedDateMillis
                    vm.onDateChange(utc?.let(DateFormatter::normalizeUtcMillisToLocal))
                    datePickerVisible = false
                }) { Text("Set date") }
            },
            dismissButton = {
                TextButton(onClick = { datePickerVisible = false }) { Text("Cancel") }
            },
        ) {
            DatePicker(state = pickerState, showModeToggle = true)
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.2.sp,
        ),
        color = FlowraTheme.extras.onSurfaceMuted,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FlowField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    singleLine: Boolean,
    minLines: Int = 1,
    imeAction: ImeAction = ImeAction.Default,
) {
    Box(
        Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (FlowraTheme.extras.isDark) 0.dp else 4.dp,
                shape = RoundedCornerShape(18.dp),
                spotColor = Color(0xFF6D5DF6).copy(alpha = 0.10f),
                ambientColor = Color(0xFF6D5DF6).copy(alpha = 0.06f),
            )
            .clip(RoundedCornerShape(18.dp))
            .background(FlowraTheme.extras.cardElevated),
    ) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyLarge,
                    color = FlowraTheme.extras.onSurfaceMuted,
                )
            },
            singleLine = singleLine,
            minLines = minLines,
            keyboardOptions = KeyboardOptions(imeAction = imeAction),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                cursorColor = MaterialTheme.colorScheme.primary,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            ),
            textStyle = MaterialTheme.typography.bodyLarge,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp),
        )
    }
}

@Composable
private fun DateRow(
    dueDateMillis: Long?,
    onPick: () -> Unit,
    onClear: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (FlowraTheme.extras.isDark) 0.dp else 4.dp,
                shape = RoundedCornerShape(18.dp),
                spotColor = Color(0xFF6D5DF6).copy(alpha = 0.10f),
                ambientColor = Color(0xFF6D5DF6).copy(alpha = 0.06f),
            )
            .clip(RoundedCornerShape(18.dp))
            .background(FlowraTheme.extras.cardElevated)
            .clickable(onClick = onPick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.CalendarMonth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (dueDateMillis == null) "Set a due date" else DateFormatter.friendly(dueDateMillis),
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (dueDateMillis != null) {
                    Text(
                        text = DateFormatter.full(dueDateMillis),
                        style = MaterialTheme.typography.bodySmall,
                        color = FlowraTheme.extras.onSurfaceMuted,
                    )
                }
            }
            if (dueDateMillis != null) {
                CircleIconButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "Clear date",
                    onClick = onClear,
                    size = 36.dp,
                )
            }
        }
    }
}

@Composable
private fun CircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    size: Dp = 44.dp,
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
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(20.dp),
        )
    }
}
