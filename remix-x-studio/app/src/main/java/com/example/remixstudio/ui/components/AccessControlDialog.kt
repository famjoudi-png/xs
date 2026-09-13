package com.example.remixstudio.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.remixstudio.data.model.AccessRole
import com.example.remixstudio.data.model.CreativeProject
import com.example.remixstudio.data.model.ProjectMemberAccess
import com.example.remixstudio.ui.theme.*

/**
 * Access Control Dialog (RBAC) allowing project owners to assign 'Read', 'Write', or 'Admin' roles.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccessControlDialog(
    project: CreativeProject,
    isPersian: Boolean,
    onDismiss: () -> Unit,
    onAddMember: (email: String, name: String, role: AccessRole) -> Unit,
    onRemoveMember: (email: String) -> Unit
) {
    var newEmail by remember { mutableStateOf("") }
    var newName by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(AccessRole.WRITE) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            color = SurfaceDark,
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // HEADER
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(TurquoiseContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isPersian) "مدیریت سطوح دسترسی (RBAC)" else "Access Control (RBAC)",
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isPersian) "تعیین نقش‌های Read, Write, Admin برای اعضای تیم" else "Assign Read, Write, or Admin roles to team members",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                    }
                }

                HorizontalDivider(color = BorderDark)

                // ADD NEW MEMBER FORM
                Text(
                    text = if (isPersian) "➕ افزودن عضو جدید به پروژه:" else "➕ Add New Team Member:",
                    color = CopperSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = newEmail,
                    onValueChange = { newEmail = it },
                    label = { Text(if (isPersian) "ایمیل کاربر (User Email)" else "User Email", color = TextSecondary) },
                    placeholder = { Text("member@xstudio.ai", color = TextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TurquoisePrimary,
                        unfocusedBorderColor = BorderDark,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text(if (isPersian) "نام / سمت شغلی (Display Name)" else "Display Name / Title", color = TextSecondary) },
                    placeholder = { Text("Lead Motion Designer", color = TextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TurquoisePrimary,
                        unfocusedBorderColor = BorderDark,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                // ROLE SELECTOR CHIPS
                Text(
                    text = if (isPersian) "انتخاب سطح دسترسی:" else "Select Access Role:",
                    color = TextPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AccessRole.values().filter { it != AccessRole.OWNER }.forEach { role ->
                        val isSelected = selectedRole == role
                        val roleColor = Color(role.colorHex)

                        Surface(
                            onClick = { selectedRole = role },
                            color = if (isSelected) roleColor.copy(alpha = 0.25f) else MidnightBlack,
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) roleColor else BorderDark
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (isPersian) role.labelFa else role.labelEn,
                                    color = if (isSelected) roleColor else TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        if (newEmail.isNotBlank()) {
                            onAddMember(newEmail, newName, selectedRole)
                            newEmail = ""
                            newName = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = newEmail.isNotBlank()
                ) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        if (isPersian) "ثبت و اعطای نقش دسترسی" else "Assign Access Role",
                        color = MidnightBlack,
                        fontWeight = FontWeight.Bold
                    )
                }

                HorizontalDivider(color = BorderDark)

                // EXISTING MEMBERS LIST
                Text(
                    text = if (isPersian) "👥 اعضا و دسترسی‌های فعال پروژه (${project.accessControlList.size}):"
                    else "👥 Active Project Access List (${project.accessControlList.size}):",
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 200.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(project.accessControlList) { member ->
                        MemberAccessCard(
                            member = member,
                            isPersian = isPersian,
                            onRemove = { onRemoveMember(member.userEmail) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MemberAccessCard(
    member: ProjectMemberAccess,
    isPersian: Boolean,
    onRemove: () -> Unit
) {
    val roleColor = Color(member.role.colorHex)

    Surface(
        color = MidnightBlack,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(roleColor.copy(alpha = 0.2f), CircleShape)
                        .border(1.dp, roleColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = member.displayName.take(1).uppercase(),
                        color = roleColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = member.displayName,
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (member.userEmail.isNotBlank()) {
                        Text(
                            text = member.userEmail,
                            color = TextMuted,
                            fontSize = 10.sp
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = roleColor.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, roleColor)
                ) {
                    Text(
                        text = if (isPersian) member.role.labelFa else member.role.labelEn,
                        color = roleColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                if (member.role != AccessRole.OWNER) {
                    IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Remove", tint = Color(0xFFFF5252), modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
