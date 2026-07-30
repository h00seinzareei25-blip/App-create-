package com.yadavar.reminder.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yadavar.reminder.TaskViewModel
import com.yadavar.reminder.data.Task
import com.yadavar.reminder.notifications.SoundHelper
import com.yadavar.reminder.util.JalaliCalendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskScreen(viewModel: TaskViewModel = viewModel()) {
    val tasks by viewModel.tasks.collectAsState()
    var editingTask by remember { mutableStateOf<Task?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("یادآور من") },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editingTask = null
                    showDialog = true
                },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("کار جدید") }
            )
        }
    ) { padding ->
        if (tasks.isEmpty()) {
            EmptyState(Modifier.padding(padding))
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(tasks, key = { it.id }) { task ->
                    TaskCard(
                        task = task,
                        onToggle = { viewModel.toggleEnabled(task, it) },
                        onDelete = { viewModel.delete(task) },
                        onClick = {
                            editingTask = task
                            showDialog = true
                        }
                    )
                }
            }
        }
    }

    if (showDialog) {
        TaskEditDialog(
            task = editingTask,
            onDismiss = { showDialog = false },
            onSave = { task ->
                viewModel.save(task)
                showDialog = false
            }
        )
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.NotificationsActive,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        Spacer(Modifier.height(16.dp))
        Text("هنوز کاری ثبت نکرده‌ای", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Text(
            "با دکمه «کار جدید» اولین یادآور را بساز\nهفتگی، هر ماه، یا یک تاریخ شمسی خاص",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun TaskCard(
    task: Task,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (task.enabled) MaterialTheme.colorScheme.surface
            else MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(task.title, style = MaterialTheme.typography.titleMedium)
                    if (task.note.isNotBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            task.note,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(checked = task.enabled, onCheckedChange = onToggle)
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Alarm,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    "%02d:%02d".format(task.hour, task.minute),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(12.dp))
                Icon(
                    if (task.resolvedMode() != Task.REPEAT_WEEKLY) Icons.Default.CalendarMonth
                    else Icons.Default.Alarm,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    scheduleSummary(task),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "حذف",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.MusicNote,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    SoundHelper.resolveTitle(context, task.soundUri),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun scheduleSummary(task: Task): String = when (task.resolvedMode()) {
    Task.REPEAT_ONCE -> task.jalaliDateOrNull()?.formatLong() ?: "تاریخ نامشخص"
    Task.REPEAT_MONTHLY -> "روز ${task.dayOfMonth} هر ماه"
    else -> when (task.daysOfWeek) {
        Task.ALL_DAYS -> "هر روز"
        else -> Task.DAY_LABELS
            .filterIndexed { index, _ -> task.isDayEnabled(index) }
            .joinToString("، ")
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun TaskEditDialog(
    task: Task?,
    onDismiss: () -> Unit,
    onSave: (Task) -> Unit
) {
    val today = remember { JalaliCalendar.today() }
    var title by remember { mutableStateOf(task?.title ?: "") }
    var note by remember { mutableStateOf(task?.note ?: "") }
    var mode by remember { mutableIntStateOf(task?.resolvedMode() ?: Task.REPEAT_WEEKLY) }
    var days by remember { mutableIntStateOf(task?.daysOfWeek ?: Task.ALL_DAYS) }
    var dayOfMonth by remember {
        mutableIntStateOf(
            when {
                task?.resolvedMode() == Task.REPEAT_MONTHLY -> task.dayOfMonth.coerceIn(1, 31)
                else -> today.day.coerceIn(1, 31)
            }
        )
    }
    var jalaliDate by remember {
        mutableStateOf(task?.jalaliDateOrNull() ?: today)
    }
    var soundId by remember { mutableStateOf(task?.soundUri) }
    val timeState = rememberTimePickerState(
        initialHour = task?.hour ?: 8,
        initialMinute = task?.minute ?: 0,
        is24Hour = true
    )

    val canSave = title.isNotBlank() && when (mode) {
        Task.REPEAT_ONCE -> jalaliDate.day > 0
        Task.REPEAT_MONTHLY -> dayOfMonth in 1..31
        else -> days != 0
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (task == null) "کار جدید" else "ویرایش کار") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان کار") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("توضیح (اختیاری)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text("نوع یادآوری", style = MaterialTheme.typography.labelLarge)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = mode == Task.REPEAT_WEEKLY,
                        onClick = { mode = Task.REPEAT_WEEKLY },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3)
                    ) { Text("هفتگی") }
                    SegmentedButton(
                        selected = mode == Task.REPEAT_MONTHLY,
                        onClick = { mode = Task.REPEAT_MONTHLY },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3)
                    ) { Text("هر ماه") }
                    SegmentedButton(
                        selected = mode == Task.REPEAT_ONCE,
                        onClick = { mode = Task.REPEAT_ONCE },
                        shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3)
                    ) { Text("یک‌بار") }
                }

                when (mode) {
                    Task.REPEAT_ONCE -> {
                        Text("انتخاب روز در تقویم شمسی", style = MaterialTheme.typography.labelLarge)
                        JalaliDatePicker(
                            selected = jalaliDate,
                            onSelected = { jalaliDate = it }
                        )
                        Text(
                            "تاریخ انتخاب‌شده: ${jalaliDate.formatLong()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Task.REPEAT_MONTHLY -> {
                        Text(
                            "روز ماه (تقویم شمسی)",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            "مثلاً ۲۰ = روز بیستم هر ماه شمسی",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            (1..31).forEach { day ->
                                FilterChip(
                                    selected = dayOfMonth == day,
                                    onClick = { dayOfMonth = day },
                                    label = { Text("$day") }
                                )
                            }
                        }
                        Text(
                            "یادآوری: روز $dayOfMonth هر ماه",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    else -> {
                        Text("روزهای هفته", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Task.DAY_LABELS.forEachIndexed { index, label ->
                                val selected = days and (1 shl index) != 0
                                FilterChip(
                                    selected = selected,
                                    onClick = { days = days xor (1 shl index) },
                                    label = { Text(label) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                Text("ساعت یادآوری", style = MaterialTheme.typography.labelLarge)
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TimePicker(state = timeState)
                }

                Text("صدای یادآوری", style = MaterialTheme.typography.labelLarge)
                SoundPickerButton(
                    soundId = soundId,
                    onSoundSelected = { soundId = it }
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = canSave,
                onClick = {
                    onSave(
                        Task(
                            id = task?.id ?: 0L,
                            title = title.trim(),
                            note = note.trim(),
                            hour = timeState.hour,
                            minute = timeState.minute,
                            daysOfWeek = if (mode == Task.REPEAT_WEEKLY) days else 0,
                            isOneShot = mode == Task.REPEAT_ONCE,
                            jalaliYear = if (mode == Task.REPEAT_ONCE) jalaliDate.year else 0,
                            jalaliMonth = if (mode == Task.REPEAT_ONCE) jalaliDate.month else 0,
                            jalaliDay = if (mode == Task.REPEAT_ONCE) jalaliDate.day else 0,
                            repeatMode = mode,
                            dayOfMonth = if (mode == Task.REPEAT_MONTHLY) dayOfMonth else 1,
                            soundUri = soundId,
                            enabled = task?.enabled ?: true,
                            createdAt = task?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                }
            ) { Text("ذخیره") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف") }
        }
    )
}
