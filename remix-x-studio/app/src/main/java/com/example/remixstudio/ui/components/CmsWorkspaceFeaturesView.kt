package com.example.remixstudio.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.remixstudio.data.model.CmsCollaborativeUserPresence
import com.example.remixstudio.data.model.CmsTutorialStep
import com.example.remixstudio.ui.theme.*
import com.example.remixstudio.ui.viewmodel.CmsViewModel

/**
 * 1. REALTIME COLLABORATIVE WORKSPACE INDICATOR BAR
 * Displays active team members currently editing modules in the CMS with Firestore Realtime sync status.
 */
@Composable
fun CmsRealtimeCollaboratorsHeader(
    collaborators: List<CmsCollaborativeUserPresence>,
    isPersian: Boolean,
    onSimulatePresenceJoin: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.3f)),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(SuccessGreen)
                    )
                    Text(
                        text = if (isPersian) "همکاری هم‌زمان فایرستور (Realtime Workspace)" else "Firestore Realtime Collaboration",
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        color = TurquoiseContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = if (isPersian) "${collaborators.size} ویرایشگر آنلاین" else "${collaborators.size} Active Editors",
                            color = TurquoisePrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                TextButton(
                    onClick = {
                        onSimulatePresenceJoin("mod_automation", "اتوماسیون هوشمند")
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = TurquoisePrimary)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isPersian) "ثبت ویرایش هم‌زمان من" else "Broadcast Presence",
                        fontSize = 11.sp
                    )
                }
            }

            // Collaborators Avatars & Active Module Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                items(collaborators) { user ->
                    CollaboratorPresenceChip(user = user, isPersian = isPersian)
                }
            }
        }
    }
}

@Composable
fun CollaboratorPresenceChip(
    user: CmsCollaborativeUserPresence,
    isPersian: Boolean
) {
    val parsedColor = try {
        Color(android.graphics.Color.parseColor(user.avatarColorHex))
    } catch (e: Exception) {
        TurquoisePrimary
    }

    Surface(
        color = DeepSpaceNavy,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, parsedColor.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                Surface(
                    color = parsedColor.copy(alpha = 0.2f),
                    shape = CircleShape,
                    border = BorderStroke(1.5.dp, parsedColor),
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = user.userName.take(1).uppercase(),
                            color = parsedColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(SuccessGreen)
                )
            }

            Column {
                Text(
                    text = user.userName,
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.BorderColor,
                        contentDescription = null,
                        tint = CopperSecondary,
                        modifier = Modifier.size(10.dp)
                    )
                    Text(
                        text = if (isPersian) "در حال ویرایش: ${user.moduleNameFa}" else "Editing: ${user.moduleNameEn}",
                        color = TextSecondary,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * 2. INTERACTIVE OVERLAY TUTORIAL
 * Guides new users through creating their first data model and connecting an automation workflow.
 */
@Composable
fun CmsInteractiveTutorialOverlay(
    step: CmsTutorialStep,
    currentStepIndex: Int,
    totalSteps: Int,
    isPersian: Boolean,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onDismiss: () -> Unit,
    onJumpToSchemaTab: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MidnightBlack),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(2.dp, TurquoisePrimary),
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .shadow(16.dp, RoundedCornerShape(20.dp), spotColor = TurquoisePrimary)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header: Step Badge & Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = TurquoiseContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isPersian) "راهنمای تعاملی ${currentStepIndex + 1} از $totalSteps" else "Tutorial Step ${currentStepIndex + 1} of $totalSteps",
                            color = TurquoisePrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = null,
                        tint = CopperSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Dismiss Tutorial",
                        tint = TextMuted
                    )
                }
            }

            // Step Content
            Text(
                text = if (isPersian) step.titleFa else step.titleEn,
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = if (isPersian) step.descriptionFa else step.descriptionEn,
                color = TextSecondary,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            // Step Action Prompt Button
            if (currentStepIndex == 1 || currentStepIndex == 2) {
                Button(
                    onClick = onJumpToSchemaTab,
                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.AddCircleOutline,
                        contentDescription = null,
                        tint = MidnightBlack,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isPersian) "انتقال مستقیم به ساخت مدل داده و اتوماسیون" else "Jump to Data Models & Workflows",
                        color = MidnightBlack,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            // Navigation Controls: Back, Next, Skip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentStepIndex > 0) {
                    OutlinedButton(
                        onClick = onPrevious,
                        border = BorderStroke(1.dp, BorderDark),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isPersian) "قبلی" else "Back",
                            color = TextPrimary,
                            fontSize = 12.sp
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onDismiss) {
                        Text(
                            text = if (isPersian) "پایان راهنما" else "Skip",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }

                    Button(
                        onClick = onNext,
                        colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (currentStepIndex == totalSteps - 1) {
                                if (isPersian) "تکمیل راهنما 🎉" else "Finish 🎉"
                            } else {
                                if (isPersian) "گام بعدی ➔" else "Next ➔"
                            },
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

/**
 * 3. BULK EXPORT MODAL DIALOG
 * Allows selecting multiple CMS modules and exporting them as a unified JSON package including workflow metadata.
 */
@Composable
fun CmsBulkExportModal(
    jsonExportData: String,
    selectedCount: Int,
    isPersian: Boolean,
    onDismiss: () -> Unit,
    onCopiedToClipboard: () -> Unit
) {
    val clipboardManager = LocalClipboardManager.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MidnightBlack),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, TurquoisePrimary),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.85f)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FileDownload,
                            contentDescription = null,
                            tint = TurquoisePrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = if (isPersian) "خروجی یکپارچه JSON ماژول‌ها و اتوماسیون" else "Unified CMS Bulk JSON Package",
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isPersian) "شامل $selectedCount ماژول منتخب + اسکیما و متاداده اتوماسیون" else "Exporting $selectedCount modules + workflow metadata",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = TextMuted
                        )
                    }
                }

                HorizontalDivider(color = BorderDark)

                // JSON Code Viewer Container
                Card(
                    colors = CardDefaults.cardColors(containerColor = DeepSpaceNavy),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderDark),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
                    ) {
                        item {
                            Text(
                                text = jsonExportData,
                                color = Color(0xFF00E5FF),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                // Action Buttons: Copy JSON & Close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, BorderDark),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = if (isPersian) "بستن" else "Close",
                            color = TextSecondary
                        )
                    }

                    Button(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(jsonExportData))
                            onCopiedToClipboard()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = null,
                            tint = MidnightBlack,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isPersian) "کپی کامل بسته JSON" else "Copy JSON Package",
                            color = MidnightBlack,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/**
 * 4. KEYBOARD SHORTCUTS BAR
 * Visual indicator bar providing instant access and keyboard shortcut triggers (Ctrl+S, Ctrl+Z, Ctrl+F).
 */
@Composable
fun CmsKeyboardShortcutsBar(
    isPersian: Boolean,
    onSaveShortcut: () -> Unit,
    onUndoShortcut: () -> Unit,
    onSearchShortcut: () -> Unit,
    onStartTutorial: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = DeepSpaceNavy,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BorderDark),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Keyboard,
                    contentDescription = null,
                    tint = TurquoisePrimary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (isPersian) "کلیدهای میانبر سریع:" else "Keyboard Shortcuts:",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )

                // Ctrl+S Button
                ShortcutKeyChip(
                    keyCombination = "Ctrl + S",
                    labelFa = "ذخیره",
                    labelEn = "Save",
                    isPersian = isPersian,
                    onClick = onSaveShortcut
                )

                // Ctrl+Z Button
                ShortcutKeyChip(
                    keyCombination = "Ctrl + Z",
                    labelFa = "بازگردانی",
                    labelEn = "Undo",
                    isPersian = isPersian,
                    onClick = onUndoShortcut
                )

                // Ctrl+F Button
                ShortcutKeyChip(
                    keyCombination = "Ctrl + F",
                    labelFa = "جستجو",
                    labelEn = "Search",
                    isPersian = isPersian,
                    onClick = onSearchShortcut
                )
            }

            // Interactive Tutorial Re-trigger Button
            TextButton(
                onClick = onStartTutorial,
                colors = ButtonDefaults.textButtonColors(contentColor = CopperSecondary)
            ) {
                Icon(
                    imageVector = Icons.Default.HelpOutline,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (isPersian) "راهنمای تعاملی" else "Interactive Guide",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun ShortcutKeyChip(
    keyCombination: String,
    labelFa: String,
    labelEn: String,
    isPersian: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = SurfaceDark,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, BorderDark),
        modifier = Modifier.clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = keyCombination,
                color = TurquoisePrimary,
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "• ${if (isPersian) labelFa else labelEn}",
                color = TextPrimary,
                fontSize = 10.sp
            )
        }
    }
}
