package com.example.remixstudio.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.data.model.*
import com.example.remixstudio.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectTaskManagementModule(
    project: CreativeProject,
    isPersian: Boolean,
    onAddTask: (ProjectTask) -> Unit,
    onUpdateTaskStatus: (String, TaskStatus) -> Unit,
    onUpdateTaskHours: (String, Double) -> Unit,
    onUpdateTaskPriority: ((String, TaskPriority) -> Unit)? = null,
    onDeleteTask: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var selectedStatusFilter by remember { mutableStateOf<TaskStatus?>(null) }
    var selectedPriorityFilter by remember { mutableStateOf<TaskPriority?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showCreateTaskDialog by remember { mutableStateOf(false) }
    var taskToDeleteState by remember { mutableStateOf<ProjectTask?>(null) }

    val tasks = project.tasks

    val filteredTasks = remember(tasks, selectedStatusFilter, selectedPriorityFilter, searchQuery) {
        tasks.filter { task ->
            val matchesSearch = searchQuery.isBlank() ||
                    task.title.contains(searchQuery, ignoreCase = true) ||
                    task.description.contains(searchQuery, ignoreCase = true) ||
                    task.assigneeName.contains(searchQuery, ignoreCase = true)
            val matchesStatus = selectedStatusFilter == null || task.status == selectedStatusFilter
            val matchesPriority = selectedPriorityFilter == null || task.priority == selectedPriorityFilter
            matchesSearch && matchesStatus && matchesPriority
        }
    }

    // Sort task list by priority level (High -> Medium -> Low)
    val sortedTasks = remember(filteredTasks) {
        filteredTasks.sortedBy { task ->
            when (task.priority) {
                TaskPriority.HIGH -> 0
                TaskPriority.MEDIUM -> 1
                TaskPriority.LOW -> 2
            }
        }
    }

    val completedCount = tasks.count { it.status == TaskStatus.DONE }
    val totalEstimated = tasks.sumOf { it.estimatedHours }
    val totalLogged = tasks.sumOf { it.loggedHours }
    val progressPct = if (tasks.isNotEmpty()) ((completedCount.toFloat() / tasks.size) * 100).toInt() else 0

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, BorderDark, RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = TurquoiseContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.TaskAlt,
                                contentDescription = null,
                                tint = TurquoisePrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (isPersian) "مدیریت وظایف پروژه (Task Management)" else "Task Management Engine",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isPersian) "تخصیص، پیگیری وضعیت، اولویت‌بندی و ثبت کارکرد زمانی تیم" else "Assign, track status, set priority & log team hours",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                Button(
                    onClick = { showCreateTaskDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isPersian) "وظیفه جدید" else "New Task",
                        color = MidnightBlack,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            // Stats Summary Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MidnightBlack, RoundedCornerShape(14.dp))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${completedCount}/${tasks.size}",
                        color = TurquoisePrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (isPersian) "وظایف تکمیل شده ($progressPct%)" else "Done Tasks ($progressPct%)",
                        color = TextMuted,
                        fontSize = 10.sp
                    )
                }

                Divider(
                    modifier = Modifier
                        .height(28.dp)
                        .width(1.dp),
                    color = BorderDark
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "%.1fh / %.1fh".format(totalLogged, totalEstimated),
                        color = CopperSecondary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (isPersian) "ساعات ثبت‌شده / برآوردی" else "Logged / Est. Hours",
                        color = TextMuted,
                        fontSize = 10.sp
                    )
                }
            }

            // Search & Filter Row
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(if (isPersian) "جستجوی وظایف یا مسوول..." else "Search tasks or assignee...", color = TextMuted, fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TurquoisePrimary) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TurquoisePrimary,
                    unfocusedBorderColor = BorderDark
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Filter Chips (Status + Priority)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Status Filter Chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedStatusFilter == null,
                            onClick = { selectedStatusFilter = null },
                            label = { Text(if (isPersian) "همه وضعیت‌ها" else "All Status", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TurquoisePrimary,
                                selectedLabelColor = MidnightBlack,
                                containerColor = MidnightBlack,
                                labelColor = TextPrimary
                            )
                        )
                    }
                    items(TaskStatus.values()) { status ->
                        val isSel = selectedStatusFilter == status
                        FilterChip(
                            selected = isSel,
                            onClick = { selectedStatusFilter = if (isSel) null else status },
                            label = { Text(if (isPersian) status.labelFa else status.labelEn, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TurquoisePrimary,
                                selectedLabelColor = MidnightBlack,
                                containerColor = MidnightBlack,
                                labelColor = TextPrimary
                            )
                        )
                    }
                }

                // Priority Filter Chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedPriorityFilter == null,
                            onClick = { selectedPriorityFilter = null },
                            label = { Text(if (isPersian) "همه اولویت‌ها" else "All Priorities", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CopperSecondary,
                                selectedLabelColor = MidnightBlack,
                                containerColor = MidnightBlack,
                                labelColor = TextPrimary
                            )
                        )
                    }
                    items(TaskPriority.values()) { prio ->
                        val isSel = selectedPriorityFilter == prio
                        FilterChip(
                            selected = isSel,
                            onClick = { selectedPriorityFilter = if (isSel) null else prio },
                            label = { Text(if (isPersian) prio.labelFa else prio.labelEn, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(prio.colorHex),
                                selectedLabelColor = MidnightBlack,
                                containerColor = MidnightBlack,
                                labelColor = TextPrimary
                            )
                        )
                    }
                }
            }

            // Task Items List
            if (sortedTasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isPersian) "هیچ وظیفه‌ای با این مشخصات یافت نشد." else "No tasks found matching criteria.",
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    sortedTasks.forEach { task ->
                        TaskItemCard(
                            task = task,
                            isPersian = isPersian,
                            onUpdateStatus = { newStatus -> onUpdateTaskStatus(task.id, newStatus) },
                            onUpdatePriority = { newPrio -> onUpdateTaskPriority?.invoke(task.id, newPrio) },
                            onLogHours = { addedHours -> onUpdateTaskHours(task.id, task.loggedHours + addedHours) },
                            onDeleteClick = { taskToDeleteState = task }
                        )
                    }
                }
            }
        }
    }

    // Modal Dialog to Create Task
    if (showCreateTaskDialog) {
        CreateTaskDialog(
            project = project,
            isPersian = isPersian,
            onDismiss = { showCreateTaskDialog = false },
            onCreateTask = { newTask ->
                onAddTask(newTask)
                showCreateTaskDialog = false
            }
        )
    }

    // Confirmation Dialog for Task Deletion
    taskToDeleteState?.let { taskToDelete ->
        AlertDialog(
            onDismissRequest = { taskToDeleteState = null },
            containerColor = SurfaceDark,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = Color(0xFFFF5252),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPersian) "حذف وظیفه" else "Delete Task",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            },
            text = {
                Text(
                    text = if (isPersian)
                        "آیا از حذف وظیفه «${taskToDelete.title}» اطمینان دارید؟ این عمل قابل بازگشت نیست."
                    else
                        "Are you sure you want to delete task '${taskToDelete.title}'? This action cannot be undone.",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteTask?.invoke(taskToDelete.id)
                        taskToDeleteState = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5252))
                ) {
                    Text(
                        text = if (isPersian) "حذف وظیفه" else "Delete",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { taskToDeleteState = null }) {
                    Text(if (isPersian) "انصراف" else "Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun TaskItemCard(
    task: ProjectTask,
    isPersian: Boolean,
    onUpdateStatus: (TaskStatus) -> Unit,
    onUpdatePriority: ((TaskPriority) -> Unit)? = null,
    onLogHours: (Double) -> Unit,
    onDeleteClick: () -> Unit
) {
    var showStatusDropdown by remember { mutableStateOf(false) }
    var showPriorityDropdown by remember { mutableStateOf(false) }

    val isOverdue = remember(task) { task.isOverdue() }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MidnightBlack,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (isOverdue) 1.5.dp else 1.dp,
            color = if (isOverdue) Color(0xFFFF5252) else BorderDark
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Priority Selector Pill
                Box {
                    Surface(
                        modifier = Modifier.clickable { showPriorityDropdown = true },
                        color = Color(task.priority.colorHex).copy(alpha = 0.15f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Color(task.priority.colorHex).copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isPersian) task.priority.labelFa else task.priority.labelEn,
                                color = Color(task.priority.colorHex),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = null,
                                tint = Color(task.priority.colorHex),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = showPriorityDropdown,
                        onDismissRequest = { showPriorityDropdown = false },
                        modifier = Modifier.background(SurfaceDark)
                    ) {
                        TaskPriority.values().forEach { prio ->
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(Color(prio.colorHex))
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isPersian) prio.labelFa else prio.labelEn,
                                            color = TextPrimary,
                                            fontSize = 12.sp
                                        )
                                    }
                                },
                                onClick = {
                                    onUpdatePriority?.invoke(prio)
                                    showPriorityDropdown = false
                                }
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Status Dropdown Button
                    Box {
                        Surface(
                            modifier = Modifier.clickable { showStatusDropdown = true },
                            color = when (task.status) {
                                TaskStatus.DONE -> Color(0xFF00D166).copy(alpha = 0.15f)
                                TaskStatus.IN_PROGRESS -> TurquoisePrimary.copy(alpha = 0.15f)
                                TaskStatus.IN_REVIEW -> CopperSecondary.copy(alpha = 0.15f)
                                TaskStatus.TODO -> SurfaceDark
                            },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, BorderDark)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isPersian) task.status.labelFa else task.status.labelEn,
                                    color = when (task.status) {
                                        TaskStatus.DONE -> Color(0xFF00D166)
                                        TaskStatus.IN_PROGRESS -> TurquoisePrimary
                                        TaskStatus.IN_REVIEW -> CopperSecondary
                                        TaskStatus.TODO -> TextSecondary
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = TextMuted, modifier = Modifier.size(16.dp))
                            }
                        }

                        DropdownMenu(
                            expanded = showStatusDropdown,
                            onDismissRequest = { showStatusDropdown = false },
                            modifier = Modifier.background(SurfaceDark)
                        ) {
                            TaskStatus.values().forEach { st ->
                                DropdownMenuItem(
                                    text = { Text(if (isPersian) st.labelFa else st.labelEn, color = TextPrimary, fontSize = 12.sp) },
                                    onClick = {
                                        onUpdateStatus(st)
                                        showStatusDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete Task",
                            tint = TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Task Title
            Text(
                text = task.title,
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            if (task.description.isNotBlank()) {
                Text(
                    text = task.description,
                    color = TextSecondary,
                    fontSize = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Date-Based Deadline & Overdue Visual Warning Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Event,
                        contentDescription = null,
                        tint = if (isOverdue) Color(0xFFFF5252) else TextMuted,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${if (isPersian) "مهلت انجام: " else "Deadline: "}${task.dueDate}",
                        color = if (isOverdue) Color(0xFFFF5252) else TextMuted,
                        fontSize = 11.sp,
                        fontWeight = if (isOverdue) FontWeight.Bold else FontWeight.Normal
                    )
                }

                if (isOverdue) {
                    Surface(
                        color = Color(0xFFFF1744).copy(alpha = 0.15f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, Color(0xFFFF1744).copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = Color(0xFFFF5252),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = if (isPersian) "عقب‌افتاده از زمان!" else "OVERDUE!",
                                color = Color(0xFFFF5252),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            Divider(color = BorderDark, thickness = 0.5.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${task.assigneeName} (${task.assigneeRole})",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "%.1fh / %.1fh".format(task.loggedHours, task.estimatedHours),
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = { onLogHours(1.0) },
                        modifier = Modifier.size(22.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Log 1 hour", tint = TurquoisePrimary, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateTaskDialog(
    project: CreativeProject,
    isPersian: Boolean,
    onDismiss: () -> Unit,
    onCreateTask: (ProjectTask) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var assigneeName by remember { mutableStateOf("Creative Director") }
    var priority by remember { mutableStateOf(TaskPriority.MEDIUM) }
    var dueDateStr by remember { mutableStateOf("2026-08-30") }
    var estimatedHoursStr by remember { mutableStateOf("8.0") }

    val todayStr = remember {
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        sdf.format(java.util.Date())
    }

    val setRelativeDueDate: (Int) -> Unit = { daysToAdd ->
        val cal = java.util.Calendar.getInstance()
        cal.add(java.util.Calendar.DAY_OF_YEAR, daysToAdd)
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        dueDateStr = sdf.format(cal.time)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = {
            Text(
                text = if (isPersian) "تعریف وظیفه جدید" else "Create New Task",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(if (isPersian) "عنوان وظیفه" else "Task Title", fontSize = 12.sp) },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TurquoisePrimary, unfocusedBorderColor = BorderDark),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(if (isPersian) "توضیحات و جزئیات" else "Description & Details", fontSize = 12.sp) },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TurquoisePrimary, unfocusedBorderColor = BorderDark),
                    modifier = Modifier.fillMaxWidth()
                )

                // Priority Selection Buttons
                Text(
                    text = if (isPersian) "سطح اولویت:" else "Priority Level:",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TaskPriority.values().forEach { prio ->
                        val isSel = priority == prio
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { priority = prio },
                            color = if (isSel) Color(prio.colorHex).copy(alpha = 0.25f) else MidnightBlack,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(
                                width = if (isSel) 1.5.dp else 1.dp,
                                color = if (isSel) Color(prio.colorHex) else BorderDark
                            )
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isPersian) prio.labelFa else prio.labelEn,
                                    color = if (isSel) Color(prio.colorHex) else TextMuted,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Due Date input and Quick Pickers
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedTextField(
                        value = dueDateStr,
                        onValueChange = { dueDateStr = it },
                        label = { Text(if (isPersian) "تاریخ مهلت انجام (YYYY-MM-DD)" else "Due Date (YYYY-MM-DD)", fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Default.Event, contentDescription = null, tint = TurquoisePrimary) },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TurquoisePrimary, unfocusedBorderColor = BorderDark),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AssistChip(
                            onClick = { setRelativeDueDate(0) },
                            label = { Text(if (isPersian) "امروز" else "Today", fontSize = 10.sp) },
                            colors = AssistChipDefaults.assistChipColors(containerColor = MidnightBlack, labelColor = TurquoisePrimary)
                        )
                        AssistChip(
                            onClick = { setRelativeDueDate(3) },
                            label = { Text(if (isPersian) "۳ روز بعد" else "+3 Days", fontSize = 10.sp) },
                            colors = AssistChipDefaults.assistChipColors(containerColor = MidnightBlack, labelColor = TurquoisePrimary)
                        )
                        AssistChip(
                            onClick = { setRelativeDueDate(7) },
                            label = { Text(if (isPersian) "۱ هفته بعد" else "+1 Week", fontSize = 10.sp) },
                            colors = AssistChipDefaults.assistChipColors(containerColor = MidnightBlack, labelColor = TurquoisePrimary)
                        )
                    }
                }

                OutlinedTextField(
                    value = assigneeName,
                    onValueChange = { assigneeName = it },
                    label = { Text(if (isPersian) "مسوول انجام" else "Assignee Name", fontSize = 12.sp) },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TurquoisePrimary, unfocusedBorderColor = BorderDark),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = estimatedHoursStr,
                    onValueChange = { estimatedHoursStr = it },
                    label = { Text(if (isPersian) "ساعات برآوردی" else "Estimated Hours", fontSize = 12.sp) },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TurquoisePrimary, unfocusedBorderColor = BorderDark),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val hours = estimatedHoursStr.toDoubleOrNull() ?: 8.0
                        val task = ProjectTask(
                            title = title,
                            description = description,
                            assigneeName = assigneeName,
                            priority = priority,
                            dueDate = dueDateStr.ifBlank { todayStr },
                            estimatedHours = hours
                        )
                        onCreateTask(task)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary)
            ) {
                Text(if (isPersian) "ثبت وظیفه" else "Create Task", color = MidnightBlack, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isPersian) "انصراف" else "Cancel", color = TextSecondary)
            }
        }
    )
}
