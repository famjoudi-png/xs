package com.example.remixstudio.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.data.model.CreativeProject
import com.example.remixstudio.data.model.ProjectProposal
import com.example.remixstudio.data.service.ProposalGeneratorService
import com.example.remixstudio.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeminiProposalGeneratorView(
    projects: List<CreativeProject>,
    selectedProject: CreativeProject?,
    isPersian: Boolean,
    onSaveProposalToProject: (String, ProjectProposal) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    val proposalService = remember { ProposalGeneratorService() }

    var currentProject by remember(selectedProject, projects) {
        mutableStateOf(selectedProject ?: projects.firstOrNull())
    }
    var showProjectDropdown by remember { mutableStateOf(false) }

    var clientName by remember { mutableStateOf("Enterprise Client") }
    var additionalNotes by remember { mutableStateOf("") }
    var isGenerating by remember { mutableStateOf(false) }
    var generatedProposal by remember { mutableStateOf<ProjectProposal?>(null) }
    var statusMessage by remember { mutableStateOf("") }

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
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = TurquoiseContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            tint = TurquoisePrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = if (isPersian) "مولد پروپوزال هوشمند Gemini (Proposal Generator)" else "Gemini Proposal Generator",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isPersian) "خواندن نیازمندی‌های پروژه‌های Firestore و تولید پروپوزال سازمانی" else "Read Firestore requirements & construct AI enterprise proposals",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            // Select Project Dropdown
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = currentProject?.title ?: (if (isPersian) "هیچ پروژه‌ای انتخاب نشده" else "No Project Selected"),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(if (isPersian) "پروژه مبنا (Firestore Project)" else "Base Firestore Project", fontSize = 11.sp) },
                    trailingIcon = {
                        IconButton(onClick = { showProjectDropdown = true }) {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Project", tint = TurquoisePrimary)
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TurquoisePrimary, unfocusedBorderColor = BorderDark),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showProjectDropdown = true },
                    shape = RoundedCornerShape(12.dp)
                )

                DropdownMenu(
                    expanded = showProjectDropdown,
                    onDismissRequest = { showProjectDropdown = false },
                    modifier = Modifier.background(SurfaceDark)
                ) {
                    projects.forEach { proj ->
                        DropdownMenuItem(
                            text = { Text(proj.title, color = TextPrimary, fontSize = 13.sp) },
                            onClick = {
                                currentProject = proj
                                showProjectDropdown = false
                            }
                        )
                    }
                }
            }

            // Client Name & Additional Notes Input
            OutlinedTextField(
                value = clientName,
                onValueChange = { clientName = it },
                label = { Text(if (isPersian) "نام کارفرما / برند مشتری" else "Client / Partner Name", fontSize = 11.sp) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TurquoisePrimary, unfocusedBorderColor = BorderDark),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = additionalNotes,
                onValueChange = { additionalNotes = it },
                label = { Text(if (isPersian) "نکات خاص بریف و نیازمندی‌ها" else "Special Brief Notes & Terms", fontSize = 11.sp) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TurquoisePrimary, unfocusedBorderColor = BorderDark),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                maxLines = 3
            )

            // Generate Button
            Button(
                onClick = {
                    val proj = currentProject
                    if (proj != null) {
                        scope.launch {
                            isGenerating = true
                            statusMessage = if (isPersian) "در حال استخراج نیازمندی‌های Firestore و فراخوانی مدل Gemini..." else "Reading Firestore specs & invoking Gemini model..."
                            val result = proposalService.generateProposalForProject(
                                project = proj,
                                clientName = clientName,
                                additionalNotes = additionalNotes,
                                isPersian = isPersian
                            )
                            isGenerating = false
                            result.onSuccess { proposal ->
                                generatedProposal = proposal
                                statusMessage = if (isPersian) "پروپوزال سازمانی با موفقیت توسط Gemini تولید شد!" else "Enterprise proposal successfully generated by Gemini!"
                            }.onFailure { err ->
                                statusMessage = "Error: ${err.message}"
                            }
                        }
                    }
                },
                enabled = !isGenerating && currentProject != null,
                colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = MidnightBlack, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isPersian) "در حال تولید با Gemini..." else "Generating with Gemini...", color = MidnightBlack, fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isPersian) "تولید پروپوزال هوشمند Gemini" else "Generate Proposal with Gemini", color = MidnightBlack, fontWeight = FontWeight.Bold)
                }
            }

            if (statusMessage.isNotBlank()) {
                Text(
                    text = statusMessage,
                    color = TurquoisePrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Generated Proposal Display Card
            generatedProposal?.let { proposal ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MidnightBlack,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isPersian) "پیش‌نویس پروپوزال تولیدشده" else "Generated Proposal Preview",
                                color = TurquoisePrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                IconButton(
                                    onClick = {
                                        val fullText = "${proposal.executiveSummary}\n\n${proposal.proposedScope}"
                                        clipboardManager.setText(AnnotatedString(fullText))
                                    },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy Proposal", tint = TurquoisePrimary, modifier = Modifier.size(16.dp))
                                }

                                currentProject?.let { proj ->
                                    Button(
                                        onClick = {
                                            onSaveProposalToProject(proj.id, proposal)
                                            statusMessage = if (isPersian) "پروپوزال در سابقه پروژه Firestore ذخیره شد!" else "Proposal saved to Firestore project records!"
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(if (isPersian) "ذخیره در پروژه" else "Save to Project", fontSize = 10.sp, color = MidnightBlack, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        Divider(color = BorderDark)

                        Text(
                            text = if (isPersian) "خلاصه مدیریتی (Executive Summary):" else "Executive Summary:",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Text(
                            text = proposal.executiveSummary,
                            color = TextSecondary,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )

                        Text(
                            text = if (isPersian) "محدوده اجرایی و خدمات:" else "Proposed Scope:",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Text(
                            text = proposal.proposedScope,
                            color = TextSecondary,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(if (isPersian) "زمان‌بندی پیشنهادی" else "Proposed Timeline", color = TextMuted, fontSize = 10.sp)
                                Text("${proposal.timelineWeeks} ${if (isPersian) "هفته" else "Weeks"}", color = TurquoisePrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            Column {
                                Text(if (isPersian) "بودجه برآوردی" else "Estimated Investment", color = TextMuted, fontSize = 10.sp)
                                Text("$${proposal.estimatedCostUsd}", color = CopperSecondary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
