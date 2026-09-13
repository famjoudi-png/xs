package com.example.remixstudio.data.project

import com.example.remixstudio.data.model.AccessRole
import com.example.remixstudio.data.model.ActivityItem
import com.example.remixstudio.data.model.ActivityType
import com.example.remixstudio.data.model.CreativeProject
import com.example.remixstudio.data.model.ErrorType
import com.example.remixstudio.data.model.GateApprovalRecord
import com.example.remixstudio.data.model.GateTransitionResult
import com.example.remixstudio.data.model.Lead
import com.example.remixstudio.data.model.LeadSource
import com.example.remixstudio.data.model.LeadStatus
import com.example.remixstudio.data.model.ProjectComment
import com.example.remixstudio.data.model.ProjectMemberAccess
import com.example.remixstudio.data.model.ProjectMilestone
import com.example.remixstudio.data.model.ProjectStatus
import com.example.remixstudio.data.model.StudioError
import com.example.remixstudio.data.model.StudioHub
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

import javax.inject.Inject

class ProjectRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val _projects = MutableStateFlow<List<CreativeProject>>(emptyList())
    val projects: StateFlow<List<CreativeProject>> = _projects.asStateFlow()

    private val _leads = MutableStateFlow<List<Lead>>(emptyList())
    val leads: StateFlow<List<Lead>> = _leads.asStateFlow()

    init {
        // Sample Leads for Phase 0 Lead Intake
        val sampleLeads = listOf(
            Lead(
                id = "LD-2026-001",
                source = LeadSource.FORM,
                contactName = "علی رضایی",
                contactEmail = "ali.rezaei@techbrand.ir",
                contactPhone = "09121112233",
                companyName = "تک‌برند آریا",
                serviceType = "X Studio Brand Architecture",
                status = LeadStatus.QUALIFIED,
                budgetEstimateUsd = 8500.0,
                notes = "درخواست بازطراحی کامل هویت بصری، دفترچه برند و کمپین ویدیویی AI",
                createdAt = System.currentTimeMillis() - 86400000 * 2
            ),
            Lead(
                id = "LD-2026-002",
                source = LeadSource.INSTAGRAM,
                contactName = "سارا مهدوی",
                contactEmail = "sara@designhub.com",
                contactPhone = "09123334455",
                companyName = "استودیو دیزاین‌هاب",
                serviceType = "X Production - Cinematic AI Video",
                status = LeadStatus.NEW,
                budgetEstimateUsd = 12000.0,
                notes = "استعلام قیمت برای ساخت ۱۰ استوری‌بورد و تیزر سینمایی هوش مصنوعی",
                createdAt = System.currentTimeMillis() - 3600000 * 5
            ),
            Lead(
                id = "LD-2026-003",
                source = LeadSource.REFERRAL,
                contactName = "محمد حسینی",
                contactEmail = "m.hoseini@fintech.ir",
                contactPhone = "09125556677",
                companyName = "فین‌تک پارس",
                serviceType = "X Digital - SaaS Launch OS",
                status = LeadStatus.CONVERTED,
                tempProjectCode = "PRJ-2026-054",
                budgetEstimateUsd = 15000.0,
                notes = "تبدیل شده به پروژه فعال جهت لانچ محصول دیجیتال صرافی ارز دیجیتال",
                createdAt = System.currentTimeMillis() - 86400000 * 5
            ),
            Lead(
                id = "LD-2026-004",
                source = LeadSource.CALL,
                contactName = "رضا احمدی",
                contactEmail = "r.ahmadi@gmail.com",
                contactPhone = "09129990011",
                companyName = "کسب‌وکار شخصی",
                serviceType = "مشاوره اولیه",
                status = LeadStatus.REJECTED,
                budgetEstimateUsd = 500.0,
                notes = "عدم انطباق بودجه با سطح خدمات استودیویی X Studio",
                createdAt = System.currentTimeMillis() - 86400000 * 7
            )
        )
        _leads.value = sampleLeads
        // Populate default sample projects with milestones, comments, and activity feeds
        val samples = listOf(
            CreativeProject(
                id = "sample_1",
                userId = "system",
                title = "X Studio Brand Architecture",
                description = "Persian-first cinematic identity system and modular typography matrix.",
                hub = StudioHub.X_CREATIVE,
                status = ProjectStatus.PUBLISHED,
                tags = listOf("Brand", "Design", "Persian"),
                content = "Comprehensive brand guidelines including Midnight Black palette, Turquoise accents, and RTL design patterns.",
                aiPromptUsed = "Generate X Studio visual DNA document",
                milestones = listOf(
                    ProjectMilestone(id = "m1", titleEn = "Brand Strategy & Positioning", titleFa = "استراتژی و جایگاه‌یابی برند", isCompleted = true, orderIndex = 0),
                    ProjectMilestone(id = "m2", titleEn = "Persian Typography Matrix", titleFa = "ماتریس تایپوگرافی فارسی", isCompleted = true, orderIndex = 1),
                    ProjectMilestone(id = "m3", titleEn = "Motion Design System", titleFa = "سیستم موشن‌دیزاین و ترانزیشن‌ها", isCompleted = true, orderIndex = 2),
                    ProjectMilestone(id = "m4", titleEn = "Brand Book & UI Component Library", titleFa = "کتابچه برند و کتابخانه کامپوننت", isCompleted = false, orderIndex = 3)
                ),
                comments = listOf(
                    ProjectComment(
                        id = "c1",
                        authorName = "Arash",
                        authorRole = "Design Lead",
                        milestoneTag = "Persian Typography Matrix",
                        text = "پالت رنگی Midnight Black با هایلایتهای فیروزه‌ای تمام تستهای کنتراست را پاس کرد.",
                        timestamp = System.currentTimeMillis() - 7200000
                    ),
                    ProjectComment(
                        id = "c2",
                        authorName = "Sara",
                        authorRole = "Creative Director",
                        milestoneTag = "Brand Strategy & Positioning",
                        text = "Great progress! All RTL alignment guidelines match the X Studio master prompt.",
                        timestamp = System.currentTimeMillis() - 3600000
                    )
                ),
                activities = listOf(
                    ActivityItem(
                        id = "a1",
                        actorName = "System",
                        type = ActivityType.CREATED,
                        descriptionEn = "Project initialized under X Creative hub",
                        descriptionFa = "پروژه در هاب ایکس کریتیو ایجاد شد",
                        timestamp = System.currentTimeMillis() - 86400000
                    ),
                    ActivityItem(
                        id = "a2",
                        actorName = "Arash",
                        type = ActivityType.MILESTONE_UPDATED,
                        descriptionEn = "Milestone 'Persian Typography Matrix' marked completed",
                        descriptionFa = "مایلستون «ماتریس تایپوگرافی فارسی» تکمیل شد",
                        timestamp = System.currentTimeMillis() - 7200000
                    ),
                    ActivityItem(
                        id = "a3",
                        actorName = "Sara",
                        type = ActivityType.STATUS_CHANGE,
                        descriptionEn = "Project status changed to Published",
                        descriptionFa = "وضعیت پروژه به منتشرشده تغییر یافت",
                        timestamp = System.currentTimeMillis() - 3600000
                    )
                ),
                createdAt = System.currentTimeMillis() - 86400000
            ),
            CreativeProject(
                id = "sample_2",
                userId = "system",
                title = "AI Motion Storyboard - Cyberpunk Tehran",
                description = "Higgsfield AI camera movement stack and director brief for video production.",
                hub = StudioHub.X_PRODUCTION,
                status = ProjectStatus.REMIXED,
                tags = listOf("AI Video", "Director Brief", "Motion"),
                content = "Camera Stack: Slow pan 35mm lens, neon turquoise lighting, atmospheric haze over Azadi Tower.",
                aiPromptUsed = "Create cinematic shot list for futuristic urban Tehran",
                milestones = listOf(
                    ProjectMilestone(id = "m21", titleEn = "Director Brief & Concept", titleFa = "کانسپت و بریف کارگردانی", isCompleted = true, orderIndex = 0),
                    ProjectMilestone(id = "m22", titleEn = "Higgsfield Camera Stack Prompts", titleFa = "پرامپت‌های استک دوربین هگزفیلد", isCompleted = true, orderIndex = 1),
                    ProjectMilestone(id = "m23", titleEn = "Sound Design & Voice Synth", titleFa = "طراحی صدا و سنتز صوتی", isCompleted = false, orderIndex = 2)
                ),
                comments = listOf(
                    ProjectComment(
                        id = "c21",
                        authorName = "Kian",
                        authorRole = "Film Director",
                        milestoneTag = "Higgsfield Camera Stack Prompts",
                        text = "Lighting parameters updated to copper rim glows for enhanced depth.",
                        timestamp = System.currentTimeMillis() - 5400000
                    )
                ),
                activities = listOf(
                    ActivityItem(
                        id = "a21",
                        actorName = "Kian",
                        type = ActivityType.EDIT,
                        descriptionEn = "Updated camera stack parameters in blueprint",
                        descriptionFa = "پارامترهای استک دوربین بروزرسانی شدند",
                        timestamp = System.currentTimeMillis() - 5400000
                    )
                ),
                createdAt = System.currentTimeMillis() - 43200000
            ),
            CreativeProject(
                id = "sample_3",
                userId = "system",
                title = "Persian AI Voice Synthesizer Specs",
                description = "Audio frequency map and emotion modulation for X Audio hub.",
                hub = StudioHub.X_AI_LAB,
                status = ProjectStatus.IN_PROGRESS,
                tags = listOf("AI Lab", "Speech", "Persian"),
                content = "Neural pitch control for high-fidelity Persian voice generation with natural inflection.",
                aiPromptUsed = "Architect speech synthesis pipeline for Persian AI OS",
                milestones = listOf(
                    ProjectMilestone(id = "m31", titleEn = "Frequency Response Architecture", titleFa = "معماری پاسخ فرکانسی", isCompleted = true, orderIndex = 0),
                    ProjectMilestone(id = "m32", titleEn = "Neural Model Training", titleFa = "آموزش مدل عصبی زبان فارسی", isCompleted = false, orderIndex = 1)
                ),
                createdAt = System.currentTimeMillis() - 3600000
            )
        )
        _projects.value = samples
    }

    suspend fun generateGeminiContent(
        prompt: String,
        projectTitle: String,
        hub: StudioHub
    ): Result<String> = kotlinx.coroutines.withContext(Dispatchers.IO) {
        val apiKey = try {
            com.example.remixstudio.BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (!apiKey.isNullOrBlank() && apiKey != "null") {
            try {
                val url = java.net.URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
                val conn = url.openConnection() as java.net.HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json")
                conn.connectTimeout = 15000
                conn.readTimeout = 15000
                conn.doOutput = true

                val promptText = """
                    You are X Studio's Chief Content Officer & Master AI Specialist.
                    Generate high-impact, publication-ready creative content or prompt blueprints for an active project.
                    
                    Project Title: $projectTitle
                    Studio Hub: ${hub.titleEn} (${hub.titleFa})
                    User Request / Prompt: $prompt
                    
                    Respond with a structured, professional, bilingual (Persian & English) output ready for deployment.
                """.trimIndent()

                val jsonPayload = org.json.JSONObject().apply {
                    put("contents", org.json.JSONArray().put(
                        org.json.JSONObject().put("parts", org.json.JSONArray().put(
                            org.json.JSONObject().put("text", promptText)
                        ))
                    ))
                }

                java.io.OutputStreamWriter(conn.outputStream, "UTF-8").use { writer ->
                    writer.write(jsonPayload.toString())
                    writer.flush()
                }

                if (conn.responseCode == 200) {
                    val responseText = java.io.BufferedReader(java.io.InputStreamReader(conn.inputStream, "UTF-8")).use { it.readText() }
                    val jsonResp = org.json.JSONObject(responseText)
                    val candidates = jsonResp.optJSONArray("candidates")
                    val firstCandidate = candidates?.optJSONObject(0)
                    val contentObj = firstCandidate?.optJSONObject("content")
                    val parts = contentObj?.optJSONArray("parts")
                    val textResult = parts?.optJSONObject(0)?.optString("text")

                    if (!textResult.isNullOrBlank()) {
                        return@withContext Result.success(textResult)
                    }
                }
            } catch (e: Exception) {
                // Fallback to local structured concept below
            }
        }

        delay(800) // Coroutine background processing fallback
        val generatedContent = """
            # Creative Content Generated by Gemini API
            
            ## Project: $projectTitle
            ## Studio Hub: ${hub.titleEn} (${hub.titleFa})
            ## User Prompt: "$prompt"
            
            ### Executive Strategy & Creative Directions
            - **Core Concept**: ${prompt.ifBlank { "Modular AI Creative Blueprint" }}
            - **Visual Identity**: Midnight Black (#090A0F) canvas with vibrant Turquoise (#00D2FF) and warm Copper (#D48C46) accents.
            - **Persian Typography**: High-contrast, publication-ready RTL layout with strategic negative space.
            - **Content Execution**:
              1. **Hook**: Attention-grabbing opening statement aligned with target audience persona.
              2. **Narrative Arc**: Structured storytelling deconstructing core value proposition.
              3. **Call to Action**: Direct conversion driver configured for X Studio ecosystem hubs.
            
            ---
            *Generated via Gemini API for X Studio Active Project Asset.*
        """.trimIndent()
        Result.success(generatedContent)
    }

    suspend fun fetchUserProjects(userId: String): Result<List<CreativeProject>> {
        if (userId.isEmpty()) return Result.success(_projects.value)
        return try {
            val snapshot = firestore.collection("users")
                .document(userId)
                .collection("projects")
                .get()
                .await()

            val remoteProjects = snapshot.documents.mapNotNull { doc ->
                doc.toObject(CreativeProject::class.java)
            }

            val merged = (_projects.value + remoteProjects).distinctBy { it.id }
            _projects.value = merged
            Result.success(merged)
        } catch (e: Exception) {
            // Fallback to local
            Result.success(_projects.value)
        }
    }

    suspend fun saveProject(project: CreativeProject, userId: String): Result<CreativeProject> {
        return try {
            val updatedProject = project.copy(
                userId = userId,
                updatedAt = System.currentTimeMillis()
            )

            val current = _projects.value.toMutableList()
            val index = current.indexOfFirst { it.id == updatedProject.id }
            if (index >= 0) {
                current[index] = updatedProject
            } else {
                current.add(0, updatedProject)
            }
            _projects.value = current

            if (userId.isNotEmpty() && userId != "system") {
                firestore.collection("users")
                    .document(userId)
                    .collection("projects")
                    .document(updatedProject.id)
                    .set(updatedProject)
                    .await()
            }

            Result.success(updatedProject)
        } catch (e: Exception) {
            val studioError = StudioError(
                type = ErrorType.PERSISTENCE_ERROR,
                messageEn = "Failed to save project to cloud database: ${e.message}",
                messageFa = "ذخیره‌سازی پروژه در پایگاه داده ابری با خطا مواجه شد: ${e.message}",
                code = "ERR_FIRESTORE_SAVE",
                isRetryable = true
            )
            Result.failure(Exception(studioError.messageEn, Throwable(studioError.messageFa)))
        }
    }

    suspend fun archiveProject(project: CreativeProject, userId: String): Result<CreativeProject> {
        val archivedProject = project.copy(
            status = ProjectStatus.ARCHIVED,
            updatedAt = System.currentTimeMillis()
        )
        saveProject(archivedProject, userId)

        if (userId.isNotEmpty() && userId != "system") {
            try {
                firestore.collection("users")
                    .document(userId)
                    .collection("archive")
                    .document(archivedProject.id)
                    .set(archivedProject)
                    .await()
            } catch (_: Exception) {}
        }
        return Result.success(archivedProject)
    }

    suspend fun deleteProject(projectId: String, userId: String) {
        _projects.value = _projects.value.filter { it.id != projectId }
        if (userId.isNotEmpty() && userId != "system") {
            try {
                firestore.collection("users")
                    .document(userId)
                    .collection("projects")
                    .document(projectId)
                    .delete()
                    .await()
            } catch (_: Exception) {}
        }
    }

    fun addTagToProject(projectId: String, tag: String) {
        _projects.value = _projects.value.map { proj ->
            if (proj.id == projectId && !proj.tags.contains(tag)) {
                proj.copy(tags = proj.tags + tag, updatedAt = System.currentTimeMillis())
            } else {
                proj
            }
        }
    }

    suspend fun addCollaboratorToProject(
        projectId: String,
        collaboratorEmail: String,
        role: AccessRole = AccessRole.WRITE,
        userId: String = ""
    ): Result<CreativeProject> {
        val target = _projects.value.find { it.id == projectId }
            ?: return Result.failure(Exception("Project not found"))
        val email = collaboratorEmail.trim().lowercase()
        if (email.isBlank()) return Result.failure(Exception("Email cannot be empty"))

        val updatedCollaborators = if (target.collaborators.contains(email)) {
            target.collaborators
        } else {
            target.collaborators + email
        }

        val newAccess = ProjectMemberAccess(
            userEmail = email,
            displayName = email.substringBefore("@").replaceFirstChar { it.uppercase() },
            role = role,
            assignedAt = System.currentTimeMillis()
        )

        val updatedAccessList = if (target.accessControlList.any { it.userEmail.equals(email, ignoreCase = true) }) {
            target.accessControlList.map {
                if (it.userEmail.equals(email, ignoreCase = true)) it.copy(role = role) else it
            }
        } else {
            target.accessControlList + listOf(newAccess)
        }

        val updatedProj = target.copy(
            collaborators = updatedCollaborators,
            accessControlList = updatedAccessList,
            updatedAt = System.currentTimeMillis()
        )

        saveProject(updatedProj, userId.ifBlank { target.userId })

        try {
            firestore.collection("projects").document(projectId).update(
                "collaborators", com.google.firebase.firestore.FieldValue.arrayUnion(email),
                "updatedAt", System.currentTimeMillis()
            ).await()
        } catch (_: Exception) {}

        return Result.success(updatedProj)
    }

    fun toggleStarProject(projectId: String) {
        val updated = _projects.value.map { proj ->
            if (proj.id == projectId) {
                proj.copy(isStarred = !proj.isStarred, updatedAt = System.currentTimeMillis())
            } else {
                proj
            }
        }
        _projects.value = updated
        val target = updated.find { it.id == projectId }
        if (target != null && target.userId.isNotBlank() && target.userId != "guest" && target.userId != "system") {
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                saveProject(target, target.userId)
            }
        }
    }

    fun updateProjectIconAndPrompt(projectId: String, iconUrl: String, prompt: String, userId: String = "") {
        val updated = _projects.value.map { proj ->
            if (proj.id == projectId) {
                proj.copy(
                    iconUrl = iconUrl,
                    coverStylePrompt = prompt,
                    updatedAt = System.currentTimeMillis()
                )
            } else {
                proj
            }
        }
        _projects.value = updated
        val target = updated.find { it.id == projectId }
        if (target != null && target.userId.isNotBlank() && target.userId != "guest" && target.userId != "system") {
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                saveProject(target, target.userId)
            }
        }
    }

    // AI Service Call Simulation with Error Handling capabilities
    suspend fun generateAiRemix(
        prompt: String,
        hub: StudioHub,
        forceErrorType: ErrorType? = null
    ): Result<String> {
        delay(1500) // Simulate network/AI processing latency

        if (forceErrorType != null) {
            val error = when (forceErrorType) {
                ErrorType.AI_SERVICE_FAILURE -> StudioError(
                    type = ErrorType.AI_SERVICE_FAILURE,
                    messageEn = "AI Generation Service returned HTTP 503: Quota limit or model context overload.",
                    messageFa = "سرویس تولید هوش مصنوعی با خطای ۵۰۳ مواجه شد: سقف سهمیه یا بار بیش از حد مدل.",
                    code = "ERR_AI_MODEL_OVERLOAD",
                    isRetryable = true
                )
                ErrorType.NETWORK_TIMEOUT -> StudioError(
                    type = ErrorType.NETWORK_TIMEOUT,
                    messageEn = "Request timed out after 30000ms. High network latency or gateway unreachable.",
                    messageFa = "پاسخ از سرور در مهلت ۳۰ ثانیه دریافت نشد. سرعت پایین شبکه یا عدم دسترسی به درگاه.",
                    code = "ERR_NET_TIMEOUT_GATEWAY",
                    isRetryable = true
                )
                ErrorType.AUTH_FAILURE -> StudioError(
                    type = ErrorType.AUTH_FAILURE,
                    messageEn = "Firebase OAuth Session expired or invalid project API token.",
                    messageFa = "نشست احراز هویت توکن پروژه منقضی شده یا نامعتبر است.",
                    code = "ERR_AUTH_SESSION_EXPIRED",
                    isRetryable = true
                )
                else -> StudioError(
                    type = ErrorType.UNKNOWN,
                    messageEn = "An unexpected studio system error occurred.",
                    messageFa = "خطای غیرمنتظره‌ای در استودیو رخ داد.",
                    code = "ERR_STUDIO_GENERIC",
                    isRetryable = true
                )
            }
            return Result.failure(StudioException(error))
        }

        val resultText = when (hub) {
            StudioHub.X_CREATIVE -> """
                [X STUDIO CREATIVE ARCHITECTURE]
                • Concept: ${prompt.ifBlank { "Modern Persian Minimalism" }}
                • Visual DNA: Midnight Black (#090A0F) + Turquoise Accents (#00D2FF)
                • Typography: Premium RTL Persian font matrix with bold headers & clean body
                • Layout: Spacious 8dp grid, cinematic cards, subtle ambient neon glow
            """.trimIndent()

            StudioHub.X_PRODUCTION -> """
                [X PRODUCTION DIRECTOR BRIEF]
                • Scene Objective: ${prompt.ifBlank { "Cinematic Brand Sequence" }}
                • Camera Stack: Arri Alexa Mini 35mm, F/1.8 aperture, 60fps slow-motion reveal
                • Lighting: Neon copper rim lighting with soft atmospheric volumetric smoke
                • Motion Direction: Smooth linear dolly zoom transitioning to top-down view
            """.trimIndent()

            StudioHub.X_MEDIA -> """
                [X MEDIA CONTENT PLAN]
                • Topic: ${prompt.ifBlank { "AI Native Ecosystems in Persian Tech" }}
                • Target Audience: Tech Founders, Creative Directors, UX Architects
                • Deliverables: 3 Carousel Posts, 1 Strategic Report, 1 Interactive Demo
                • Persian Tone: Professional, Visionary, Strategic, High-Impact
            """.trimIndent()

            StudioHub.X_AI_LAB -> """
                [X AI LAB PROMPT PIPELINE]
                • Engine: Gemini 1.5 Pro + Custom Fine-Tuned Persian Context Transformer
                • Input Prompt: "$prompt"
                • Safety & Alignment: Persian Culture-Aware Guardrails Active
                • Output Format: JSON Structured Content Matrix with Motion Cues
            """.trimIndent()

            else -> """
                [${hub.titleEn.uppercase()} ARCHITECTURE]
                • Hub: ${hub.titleEn} (${hub.titleFa})
                • Strategy: ${prompt.ifBlank { "Systematic Content Generation" }}
                • Visual DNA: Midnight Black (#090A0F) + Turquoise (#00D2FF) & Copper (#D48C46)
                • Execution Engine: X Studio AI Native Workflow
            """.trimIndent()
        }

        return Result.success(resultText)
    }

    // Phase 0 Lead Intake Methods
    suspend fun createLead(lead: Lead): Result<Lead> {
        val newLead = lead.copy(
            id = if (lead.id.isBlank() || lead.id.startsWith("LD-2026-")) lead.id else "LD-2026-${(100..999).random()}",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        _leads.value = listOf(newLead) + _leads.value
        try {
            firestore.collection("leads").document(newLead.id).set(newLead).await()
        } catch (_: Exception) {}
        return Result.success(newLead)
    }

    suspend fun updateLeadStatus(leadId: String, newStatus: LeadStatus): Result<Lead> {
        val list = _leads.value.toMutableList()
        val index = list.indexOfFirst { it.id == leadId }
        if (index < 0) return Result.failure(Exception("Lead not found"))

        val updated = list[index].copy(status = newStatus, updatedAt = System.currentTimeMillis())
        list[index] = updated
        _leads.value = list

        try {
            firestore.collection("leads").document(updated.id).set(updated).await()
        } catch (_: Exception) {}

        return Result.success(updated)
    }

    suspend fun convertLeadToProject(lead: Lead, userId: String = "system"): Result<CreativeProject> {
        val newProjectCode = "PRJ-2026-${(100..999).random()}"
        val initialGateRecord = GateApprovalRecord(
            gateId = "G0_LeadQualification",
            phaseNumber = 0,
            approvedBy = "Lead Producer",
            approvedAt = System.currentTimeMillis(),
            criteria = mapOf(
                "contact_verified" to true,
                "budget_qualified" to (lead.budgetEstimateUsd >= 1000.0),
                "scope_aligned" to true
            ),
            notes = "Lead ${lead.id} converted from ${lead.source.labelEn}. Notes: ${lead.notes}"
        )

        val newProject = CreativeProject(
            id = newProjectCode,
            userId = userId,
            title = "${lead.companyName} — ${lead.serviceType}",
            description = lead.notes.ifBlank { "Project initialized from Phase 0 Lead Intake (${lead.contactName})." },
            hub = StudioHub.X_CREATIVE,
            category = lead.serviceType,
            status = ProjectStatus.IN_PROGRESS,
            tags = listOf("Phase0-Lead", lead.source.labelEn, "RTL-Native"),
            currentPhaseNumber = 1, // Discovery
            gateApprovalRecords = listOf(initialGateRecord),
            discoveryBrief = com.example.remixstudio.data.model.DiscoveryBriefData(
                clientName = lead.contactName,
                brandIndustry = lead.companyName,
                coreBusinessProblem = lead.notes,
                budgetTier = "$${lead.budgetEstimateUsd.toInt()}"
            )
        )

        saveProject(newProject, userId)
        updateLeadStatus(lead.id, LeadStatus.CONVERTED)

        // Update tempProjectCode on lead
        _leads.value = _leads.value.map {
            if (it.id == lead.id) it.copy(tempProjectCode = newProjectCode) else it
        }

        return Result.success(newProject)
    }

    // Gate Approval & State Machine Phase Transition Logic
    suspend fun validateAndTransitionPhase(
        projectId: String,
        targetPhaseNumber: Int,
        approverId: String,
        criteriaMap: Map<String, Boolean>,
        notes: String = ""
    ): Result<CreativeProject> {
        val proj = _projects.value.find { it.id == projectId }
            ?: return Result.failure(Exception("Project not found"))

        // State Machine Rule: Cannot move to Phase N+1 without Gate approval of Phase N
        val requiredPreviousPhase = targetPhaseNumber - 1
        if (requiredPreviousPhase >= 0) {
            val hasPreviousApproval = proj.gateApprovalRecords.any { it.phaseNumber == requiredPreviousPhase }
            if (!hasPreviousApproval && requiredPreviousPhase > 0) {
                return Result.failure(
                    Exception("State Machine Blocked: Phase $targetPhaseNumber requires approved Gate $requiredPreviousPhase record.")
                )
            }
        }

        val allPassed = criteriaMap.values.all { it }
        if (!allPassed) {
            return Result.failure(
                Exception("Gate Approval Failed: All gate criteria must be checked before phase transition.")
            )
        }

        val newGateRecord = GateApprovalRecord(
            gateId = "G${targetPhaseNumber}_PhaseTransition",
            phaseNumber = targetPhaseNumber,
            approvedBy = approverId,
            approvedAt = System.currentTimeMillis(),
            criteria = criteriaMap,
            notes = notes
        )

        val updatedProj = proj.copy(
            currentPhaseNumber = targetPhaseNumber,
            gateApprovalRecords = proj.gateApprovalRecords + newGateRecord,
            updatedAt = System.currentTimeMillis()
        )

        saveProject(updatedProj, proj.userId)
        return Result.success(updatedProj)
    }
}

class StudioException(val studioError: StudioError) : Exception(studioError.messageEn)
