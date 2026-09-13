package com.example.remixstudio.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.ui.theme.*
import kotlin.math.roundToInt

data class WhiteboardPathState(
    val path: Path,
    val color: Color,
    val strokeWidth: Float,
    val isEraser: Boolean = false
)

data class WhiteboardStickyNote(
    val id: String = java.util.UUID.randomUUID().toString(),
    var offsetX: Float = 100f,
    var offsetY: Float = 100f,
    var text: String = "",
    var color: Color = Color(0xFFFFD54F),
    var author: String = "Director"
)

/**
 * Shared Digital Whiteboard component using Compose Canvas API.
 * Allows sketch brainstorming, team sticky note pinning, and concept drawing directly on project boards.
 */
@Composable
fun SharedDigitalWhiteboard(
    isPersian: Boolean = true,
    onAttachToProject: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current

    // Canvas drawing path state
    val paths = remember { mutableStateListOf<WhiteboardPathState>() }
    val undonePaths = remember { mutableStateListOf<WhiteboardPathState>() }

    var currentPath by remember { mutableStateOf<Path?>(null) }
    var selectedColor by remember { mutableStateOf(TurquoisePrimary) }
    var strokeWidth by remember { mutableStateOf(6f) }
    var isEraserMode by remember { mutableStateOf(false) }

    // Sticky notes state
    val stickyNotes = remember { mutableStateListOf<WhiteboardStickyNote>() }
    var showAddNoteDialog by remember { mutableStateOf(false) }
    var noteTextToInput by remember { mutableStateOf("") }
    var noteColorToInput by remember { mutableStateOf(Color(0xFFFFD54F)) }

    val colorPalette = remember {
        listOf(
            TurquoisePrimary,
            CopperSecondary,
            Color.White,
            Color(0xFFFFD54F), // Yellow Sticky
            Color(0xFF81C784), // Mint
            Color(0xFFBA68C8), // Purple
            Color(0xFFFF8A65)  // Coral
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightBlack)
            .padding(12.dp)
    ) {
        // Whiteboard Control Header Toolbar
        Surface(
            color = SurfaceDark,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, BorderDark),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Gesture, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPersian) "بوم دیجیتال ایده پردازی X Studio" else "Shared Digital Whiteboard Canvas",
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(
                            onClick = {
                                if (paths.isNotEmpty()) {
                                    undonePaths.add(paths.removeLast())
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            },
                            enabled = paths.isNotEmpty(),
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(Icons.Default.Undo, contentDescription = "Undo", tint = if (paths.isNotEmpty()) TurquoisePrimary else TextMuted, modifier = Modifier.size(18.dp))
                        }

                        IconButton(
                            onClick = {
                                if (undonePaths.isNotEmpty()) {
                                    paths.add(undonePaths.removeLast())
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            },
                            enabled = undonePaths.isNotEmpty(),
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(Icons.Default.Redo, contentDescription = "Redo", tint = if (undonePaths.isNotEmpty()) TurquoisePrimary else TextMuted, modifier = Modifier.size(18.dp))
                        }

                        IconButton(
                            onClick = {
                                paths.clear()
                                undonePaths.clear()
                                stickyNotes.clear()
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Clear All", tint = Color(0xFFFF5252), modifier = Modifier.size(18.dp))
                        }

                        Button(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onAttachToProject()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(if (isPersian) "ضمیمه به پروژه" else "Attach", color = MidnightBlack, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Brush Tools Bar: Colors, Eraser, Add Sticky Note
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Color Pickers
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(colorPalette) { color ->
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(color, CircleShape)
                                    .border(
                                        width = if (selectedColor == color && !isEraserMode) 2.dp else 1.dp,
                                        color = if (selectedColor == color && !isEraserMode) TurquoisePrimary else BorderDark,
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        selectedColor = color
                                        isEraserMode = false
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Eraser Toggle Button
                        IconButton(
                            onClick = {
                                isEraserMode = !isEraserMode
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            },
                            modifier = Modifier
                                .size(32.dp)
                                .background(
                                    if (isEraserMode) CopperSecondary.copy(alpha = 0.3f) else SurfaceDark,
                                    CircleShape
                                )
                                .border(1.dp, if (isEraserMode) CopperSecondary else BorderDark, CircleShape)
                        ) {
                            Icon(
                                Icons.Default.AutoFixHigh,
                                contentDescription = "Eraser Mode",
                                tint = if (isEraserMode) CopperSecondary else TextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        // Add Sticky Note Button
                        Button(
                            onClick = { showAddNoteDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = SurfaceDark),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, BorderDark),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Icon(Icons.Default.StickyNote2, contentDescription = null, tint = Color(0xFFFFD54F), modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isPersian) "استیکی نوت" else "Sticky Note", color = TextPrimary, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Whiteboard Canvas & Draggable Sticky Notes Container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color(0xFF0F1218), RoundedCornerShape(16.dp))
                .border(1.5.dp, BorderDark, RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
        ) {
            // Interactive Freehand Touch Drawing Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(selectedColor, strokeWidth, isEraserMode) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                currentPath = Path().apply {
                                    moveTo(offset.x, offset.y)
                                }
                            },
                            onDrag = { change, _ ->
                                currentPath?.let { p ->
                                    p.lineTo(change.position.x, change.position.y)
                                    // Trigger canvas redraw
                                    val temp = currentPath
                                    currentPath = null
                                    currentPath = temp
                                }
                            },
                            onDragEnd = {
                                currentPath?.let { p ->
                                    paths.add(
                                        WhiteboardPathState(
                                            path = p,
                                            color = if (isEraserMode) Color(0xFF0F1218) else selectedColor,
                                            strokeWidth = if (isEraserMode) 30f else strokeWidth * 2f,
                                            isEraser = isEraserMode
                                        )
                                    )
                                }
                                currentPath = null
                            }
                        )
                    }
            ) {
                // Draw all finalized paths
                paths.forEach { pathState ->
                    drawPath(
                        path = pathState.path,
                        color = pathState.color,
                        style = Stroke(
                            width = pathState.strokeWidth,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }

                // Draw currently active dragging path
                currentPath?.let { activePath ->
                    drawPath(
                        path = activePath,
                        color = if (isEraserMode) Color(0xFF0F1218) else selectedColor,
                        style = Stroke(
                            width = if (isEraserMode) 30f else strokeWidth * 2f,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }
            }

            // Draggable Sticky Notes Overlay Elements
            stickyNotes.forEach { note ->
                var offsetX by remember { mutableStateOf(note.offsetX) }
                var offsetY by remember { mutableStateOf(note.offsetY) }

                Surface(
                    color = note.color,
                    shape = RoundedCornerShape(12.dp),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                        .widthIn(min = 120.dp, max = 160.dp)
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                offsetX += dragAmount.x
                                offsetY += dragAmount.y
                                note.offsetX = offsetX
                                note.offsetY = offsetY
                            }
                        }
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = note.author,
                                color = MidnightBlack.copy(alpha = 0.7f),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Remove Note",
                                tint = MidnightBlack.copy(alpha = 0.7f),
                                modifier = Modifier
                                    .size(14.dp)
                                    .clickable { stickyNotes.remove(note) }
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = note.text,
                            color = MidnightBlack,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }
    }

    // Modal Dialog to Add Sticky Note
    if (showAddNoteDialog) {
        AlertDialog(
            onDismissRequest = { showAddNoteDialog = false },
            containerColor = MidnightBlack,
            title = {
                Text(
                    text = if (isPersian) "سنجاق یادداشت تیم (Sticky Note)" else "Pin Team Sticky Note",
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = noteTextToInput,
                        onValueChange = { noteTextToInput = it },
                        placeholder = { Text(if (isPersian) "ایده یا بازخورد را بنویسید..." else "Write concept note...", color = TextMuted) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TurquoisePrimary,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (isPersian) "رنگ یادداشت:" else "Note Color:",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            Color(0xFFFFD54F), // Yellow
                            Color(0xFF81C784), // Mint
                            Color(0xFFBA68C8), // Purple
                            Color(0xFFFF8A65)  // Coral
                        ).forEach { col ->
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(col, CircleShape)
                                    .border(
                                        width = if (noteColorToInput == col) 2.dp else 1.dp,
                                        color = if (noteColorToInput == col) TurquoisePrimary else BorderDark,
                                        shape = CircleShape
                                    )
                                    .clickable { noteColorToInput = col }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (noteTextToInput.isNotBlank()) {
                            stickyNotes.add(
                                WhiteboardStickyNote(
                                    text = noteTextToInput,
                                    color = noteColorToInput,
                                    offsetX = (50..200).random().toFloat(),
                                    offsetY = (50..200).random().toFloat()
                                )
                            )
                            noteTextToInput = ""
                            showAddNoteDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(if (isPersian) "سنجاق کن" else "Pin Note", color = MidnightBlack, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddNoteDialog = false }) {
                    Text(if (isPersian) "انصراف" else "Cancel", color = TextMuted)
                }
            }
        )
    }
}
