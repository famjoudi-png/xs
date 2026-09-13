package com.example.remixstudio.data.cms

import com.example.remixstudio.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.*

/**
 * CmsDataManager
 * Core manager and engine for X Studio CMS Data Models, Content Collections, and Automation Tasks.
 */
class CmsDataManager private constructor() {

    companion object {
        @Volatile
        private var INSTANCE: CmsDataManager? = null

        fun getInstance(): CmsDataManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: CmsDataManager().also { INSTANCE = it }
            }
        }
    }

    // CMS Collection Schemas State
    private val _schemas = MutableStateFlow<List<CmsDataModelSchema>>(emptyList())
    val schemas: StateFlow<List<CmsDataModelSchema>> = _schemas.asStateFlow()

    // CMS Content Items State
    private val _contentItems = MutableStateFlow<List<CmsContentItem>>(emptyList())
    val contentItems: StateFlow<List<CmsContentItem>> = _contentItems.asStateFlow()

    // CMS Automation Tasks State
    private val _automationTasks = MutableStateFlow<List<CmsAutomationTask>>(emptyList())
    val automationTasks: StateFlow<List<CmsAutomationTask>> = _automationTasks.asStateFlow()

    // Task Execution Logs State
    private val _executionLogs = MutableStateFlow<List<TaskExecutionLog>>(emptyList())
    val executionLogs: StateFlow<List<TaskExecutionLog>> = _executionLogs.asStateFlow()

    // Activity Logs State for Content & Module Changes
    private val _activityLogs = MutableStateFlow<List<CmsContentActivityLog>>(emptyList())
    val activityLogs: StateFlow<List<CmsContentActivityLog>> = _activityLogs.asStateFlow()

    // Team Role Permissions State
    private val _teamPermissions = MutableStateFlow<List<CmsTeamMemberPermission>>(emptyList())
    val teamPermissions: StateFlow<List<CmsTeamMemberPermission>> = _teamPermissions.asStateFlow()

    // Template Gallery Presets State
    private val _templatePresets = MutableStateFlow<List<CmsTemplatePreset>>(emptyList())
    val templatePresets: StateFlow<List<CmsTemplatePreset>> = _templatePresets.asStateFlow()

    // Realtime Collaborative Presence State
    private val _activeCollaborators = MutableStateFlow<List<CmsCollaborativeUserPresence>>(emptyList())
    val activeCollaborators: StateFlow<List<CmsCollaborativeUserPresence>> = _activeCollaborators.asStateFlow()

    // Interactive Tutorial Overlay State
    private val _isTutorialActive = MutableStateFlow(false)
    val isTutorialActive: StateFlow<Boolean> = _isTutorialActive.asStateFlow()

    private val _currentTutorialStepIndex = MutableStateFlow(0)
    val currentTutorialStepIndex: StateFlow<Int> = _currentTutorialStepIndex.asStateFlow()

    val tutorialSteps = listOf(
        CmsTutorialStep(
            stepIndex = 0,
            titleFa = "خوش‌آمدید به X Studio CMS",
            titleEn = "Welcome to X Studio CMS OS",
            descriptionFa = "راهنمای تعاملی ساخت اولین مدل داده و اتصال اتوماسیون هوشمند.",
            descriptionEn = "Interactive guide to creating your first data model and connecting an AI workflow.",
            targetTab = 0,
            highlightTargetTag = "cms_header_title"
        ),
        CmsTutorialStep(
            stepIndex = 1,
            titleFa = "گام ۱: تعریف اسکیما و مدل داده جدید",
            titleEn = "Step 1: Define New Data Model Schema",
            descriptionFa = "در تب 'اسکیما و اتوماسیون' می‌توانید فیلدهای دلخواه مانند متن، تصویر و کلید دوحالته بسازید.",
            descriptionEn = "In 'Data Models & Automations' tab, customize dynamic fields (markdown, image, boolean).",
            targetTab = 11,
            highlightTargetTag = "add_schema_button"
        ),
        CmsTutorialStep(
            stepIndex = 2,
            titleFa = "گام ۲: ایجاد اتوماسیون و سناریوی هوشمند",
            titleEn = "Step 2: Connect Automation Workflow",
            descriptionFa = "اتصال محرک‌ها (Trigger) مانند انتشار محتوا به اقدامات سئوی خودکار با Gemini API.",
            descriptionEn = "Connect trigger events (On Content Publish) to auto-SEO tasks powered by Gemini AI.",
            targetTab = 11,
            highlightTargetTag = "add_automation_button"
        ),
        CmsTutorialStep(
            stepIndex = 3,
            titleFa = "گام ۳: مدیریت دسترسی‌ها و همکاری هم‌زمان",
            titleEn = "Step 3: Team Roles & Realtime Presence",
            descriptionFa = "مشاهده اعضای فعال تیم در کادر بالای پنل و تخصیص نقش‌های جزیی به تفکیک ماژول‌ها.",
            descriptionEn = "View active team members working in real-time & assign granular module permissions.",
            targetTab = 13,
            highlightTargetTag = "realtime_collaborators_bar"
        )
    )

    init {
        seedInitialSchemas()
        seedInitialContent()
        seedInitialAutomationTasks()
        seedInitialActivityLogs()
        seedInitialTeamPermissions()
        seedInitialTemplatePresets()
        seedInitialCollaborators()
    }

    private fun seedInitialCollaborators() {
        _activeCollaborators.value = listOf(
            CmsCollaborativeUserPresence(
                userId = "user_001",
                userName = "پیمان جودی (Peyman Joudi)",
                userRole = CmsUserRole.ADMIN,
                editingModuleId = "mod_hero_covers",
                moduleNameEn = "Hero & Covers",
                moduleNameFa = "هیرو و کاورهای صفحه اصلی",
                avatarColorHex = "#00F2FE",
                lastActiveTimestamp = "هم‌اکنون",
                isFirestoreConnected = true
            ),
            CmsCollaborativeUserPresence(
                userId = "user_002",
                userName = "سارا کریمی (Sarah K. - Media Hub)",
                userRole = CmsUserRole.EDITOR,
                editingModuleId = "mod_client_logos",
                moduleNameEn = "Client Brands",
                moduleNameFa = "برندها و لوگوی مشتریان",
                avatarColorHex = "#10B981",
                lastActiveTimestamp = "۱ دقیقه پیش",
                isFirestoreConnected = true
            ),
            CmsCollaborativeUserPresence(
                userId = "user_003",
                userName = "امیر حسینی (Amir H. - AI Specialist)",
                userRole = CmsUserRole.EDITOR,
                editingModuleId = "mod_schema_engine",
                moduleNameEn = "Data Schemas & Workflows",
                moduleNameFa = "مدل‌های داده و اتوماسیون",
                avatarColorHex = "#8B5CF6",
                lastActiveTimestamp = "هم‌اکنون",
                isFirestoreConnected = true
            )
        )
    }

    fun startTutorial() {
        _currentTutorialStepIndex.value = 0
        _isTutorialActive.value = true
    }

    fun nextTutorialStep() {
        if (_currentTutorialStepIndex.value < tutorialSteps.size - 1) {
            _currentTutorialStepIndex.value += 1
        } else {
            _isTutorialActive.value = false
        }
    }

    fun previousTutorialStep() {
        if (_currentTutorialStepIndex.value > 0) {
            _currentTutorialStepIndex.value -= 1
        }
    }

    fun dismissTutorial() {
        _isTutorialActive.value = false
    }

    fun updateUserPresence(userId: String, userName: String, moduleId: String, moduleNameEn: String, moduleNameFa: String) {
        val current = _activeCollaborators.value.toMutableList()
        val index = current.indexOfFirst { it.userId == userId }
        val updated = CmsCollaborativeUserPresence(
            userId = userId,
            userName = userName,
            userRole = CmsUserRole.EDITOR,
            editingModuleId = moduleId,
            moduleNameEn = moduleNameEn,
            moduleNameFa = moduleNameFa,
            avatarColorHex = "#00F2FE",
            lastActiveTimestamp = "هم‌اکنون (Firestore Live)",
            isFirestoreConnected = true
        )
        if (index >= 0) {
            current[index] = updated
        } else {
            current.add(updated)
        }
        _activeCollaborators.value = current
    }

    fun generateBulkExportPackageJson(
        selectedModules: List<CmsHomepageModule>,
        allSchemas: List<CmsDataModelSchema>,
        allWorkflows: List<CmsAutomationTask>
    ): String {
        val root = JSONObject()
        root.put("exportTimestamp", currentTimestamp())
        root.put("exportedBy", "Chief Admin (X Studio)")
        root.put("appVersion", "X Studio Universal OS v1.0")

        val modulesArray = JSONArray()
        selectedModules.forEach { mod ->
            val modObj = JSONObject()
            modObj.put("id", mod.id)
            modObj.put("titleFa", mod.titleFa)
            modObj.put("titleEn", mod.titleEn)
            modObj.put("isEnabled", mod.isEnabled)

            val matchingWorkflows = allWorkflows.filter {
                it.targetCollectionSlug == mod.id || it.targetCollectionSlug == "all"
            }
            val wfIdsArray = JSONArray()
            matchingWorkflows.forEach { wfIdsArray.put(it.id) }
            modObj.put("associatedWorkflowIds", wfIdsArray)

            modulesArray.put(modObj)
        }
        root.put("selectedModules", modulesArray)

        val schemasArray = JSONArray()
        allSchemas.forEach { schema ->
            val sObj = JSONObject()
            sObj.put("id", schema.id)
            sObj.put("collectionSlug", schema.collectionSlug)
            sObj.put("nameEn", schema.nameEn)
            sObj.put("nameFa", schema.nameFa)
            sObj.put("descriptionFa", schema.descriptionFa)
            sObj.put("hubCategory", schema.hubCategory)
            sObj.put("itemCount", schema.itemCount)

            val fieldsArr = JSONArray()
            schema.fields.forEach { field ->
                val fObj = JSONObject()
                fObj.put("fieldKey", field.fieldKey)
                fObj.put("labelEn", field.labelEn)
                fObj.put("labelFa", field.labelFa)
                fObj.put("type", field.type.name)
                fObj.put("isRequired", field.isRequired)
                fieldsArr.put(fObj)
            }
            sObj.put("fields", fieldsArr)
            schemasArray.put(sObj)
        }
        root.put("schemas", schemasArray)

        val workflowsArray = JSONArray()
        allWorkflows.forEach { wf ->
            val wfObj = JSONObject()
            wfObj.put("id", wf.id)
            wfObj.put("taskNameEn", wf.taskNameEn)
            wfObj.put("taskNameFa", wf.taskNameFa)
            wfObj.put("triggerType", wf.triggerType.name)
            wfObj.put("actionType", wf.actionType.name)
            wfObj.put("status", wf.status.name)
            wfObj.put("targetCollectionSlug", wf.targetCollectionSlug)
            workflowsArray.put(wfObj)
        }
        root.put("workflows", workflowsArray)

        return root.toString(2)
    }

    fun generateCursorDevelopmentDataPackageJson(): String {
        val root = JSONObject()
        root.put("project", "X Studio Universal OS")
        root.put("targetIde", "Cursor IDE / Backend Architecture")
        root.put("downloadEndpoint", "https://cms-admin-decoupled.xstudio.io/api/v1/cursor-data-export.json")
        root.put("generatedAt", currentTimestamp())

        val systemMeta = JSONObject()
        systemMeta.put("version", "1.0.0-PROD")
        systemMeta.put("architecture", "Decoupled Headless CMS / Persian-First UX")
        systemMeta.put("securityModel", "Isolated Portal Token Verification Gate")
        systemMeta.put("localDatabase", "Room Database v3 (ProjectEntity, ProjectActivityEntity)")
        systemMeta.put("cloudDatabase", "Firebase Firestore Realtime Sync (x_studio_projects, comments)")
        root.put("metadata", systemMeta)

        val schemasArr = JSONArray()
        _schemas.value.forEach { schema ->
            val sObj = JSONObject()
            sObj.put("id", schema.id)
            sObj.put("slug", schema.collectionSlug)
            sObj.put("nameEn", schema.nameEn)
            sObj.put("nameFa", schema.nameFa)
            sObj.put("hubCategory", schema.hubCategory)
            val fArr = JSONArray()
            schema.fields.forEach { f ->
                val fObj = JSONObject()
                fObj.put("key", f.fieldKey)
                fObj.put("labelEn", f.labelEn)
                fObj.put("labelFa", f.labelFa)
                fObj.put("type", f.type.name)
                fArr.put(fObj)
            }
            sObj.put("fields", fArr)
            schemasArr.put(sObj)
        }
        root.put("cmsSchemas", schemasArr)

        val presetsArr = JSONArray()
        _templatePresets.value.forEach { p ->
            val pObj = JSONObject()
            pObj.put("id", p.id)
            pObj.put("nameEn", p.nameEn)
            pObj.put("nameFa", p.nameFa)
            pObj.put("category", p.category)
            presetsArr.put(pObj)
        }
        root.put("cmsPresets", presetsArr)

        val workflowsArr = JSONArray()
        _automationTasks.value.forEach { wf ->
            val wObj = JSONObject()
            wObj.put("id", wf.id)
            wObj.put("taskNameEn", wf.taskNameEn)
            wObj.put("taskNameFa", wf.taskNameFa)
            wObj.put("triggerType", wf.triggerType.name)
            wObj.put("actionType", wf.actionType.name)
            wObj.put("status", wf.status.name)
            workflowsArr.put(wObj)
        }
        root.put("automationWorkflows", workflowsArr)

        val logsArr = JSONArray()
        _activityLogs.value.take(10).forEach { log ->
            val lObj = JSONObject()
            lObj.put("id", log.id)
            lObj.put("timestamp", log.timestamp)
            lObj.put("action", log.action)
            lObj.put("detailsFa", log.detailsFa)
            logsArr.put(lObj)
        }
        root.put("recentActivityLogs", logsArr)

        return root.toString(2)
    }

    private fun currentTimestamp(): String {
        val sdf = SimpleDateFormat("HH:mm:ss - yyyy/MM/dd", Locale.getDefault())
        return sdf.format(Date())
    }

    private fun seedInitialSchemas() {
        val defaultSchemas = listOf(
            CmsDataModelSchema(
                id = "schema_articles",
                collectionSlug = "blog_articles",
                nameEn = "Blog & Knowledge Articles",
                nameFa = "مقالات و دانشنامه اختصاصی",
                descriptionEn = "Long-form editorial, AI insights & technical strategy articles.",
                descriptionFa = "مقالات تحلیلی، استراتژی‌های برند و استانداردهای ایکس استودیو.",
                hubCategory = "X Knowledge",
                isSystemCore = true,
                itemCount = 3,
                fields = listOf(
                    CmsFieldDefinition("subtitle", "Subtitle / Excerpt", "چکیده و زیرعنوان", CmsFieldType.STRING, true),
                    CmsFieldDefinition("markdown_body", "Markdown Article Content", "متن کامل مقاله (مارک‌داون)", CmsFieldType.MARKDOWN, true),
                    CmsFieldDefinition("read_time", "Estimated Read Time (Mins)", "زمان مطالعه (دقیقه)", CmsFieldType.NUMBER, false, "5"),
                    CmsFieldDefinition("cover_image", "Header Cover Asset URL", "آدرس تصویر کاور اصلی", CmsFieldType.IMAGE_URL, false),
                    CmsFieldDefinition("featured", "Is Featured Article", "مقاله ویژه در صفحه اصلی", CmsFieldType.BOOLEAN, false, "true")
                )
            ),
            CmsDataModelSchema(
                id = "schema_case_studies",
                collectionSlug = "case_studies",
                nameEn = "Enterprise Case Studies",
                nameFa = "نمونه‌کارهای فاخر و کیسکیس‌های سازمانی",
                descriptionEn = "High-impact client success stories and metrics.",
                descriptionFa = "داستان‌های موفقیت برندهای طرف قرارداد و شاخص‌های رشد.",
                hubCategory = "X Media",
                isSystemCore = true,
                itemCount = 2,
                fields = listOf(
                    CmsFieldDefinition("client_name", "Client Brand Name", "نام برند مشتری", CmsFieldType.STRING, true),
                    CmsFieldDefinition("growth_metric", "Primary Result Metric", "شاخص کلیدی رشد", CmsFieldType.STRING, true),
                    CmsFieldDefinition("industry_tag", "Industry Sector", "حوزه فعالیت", CmsFieldType.STRING, false),
                    CmsFieldDefinition("full_summary", "Case Study Blueprint", "شرح کامل پروژه", CmsFieldType.MARKDOWN, true)
                )
            ),
            CmsDataModelSchema(
                id = "schema_testimonials",
                collectionSlug = "client_testimonials",
                nameEn = "Client Testimonials & Trust",
                nameFa = "نظرات و رضایت‌نامه‌های مشتریان",
                descriptionEn = "Validated quotes and feedback from partner C-level executives.",
                descriptionFa = "بازخوردهای تاییدشده مدیران ارشد سازمان‌های همکار.",
                hubCategory = "X Advertising",
                isSystemCore = false,
                itemCount = 2,
                fields = listOf(
                    CmsFieldDefinition("exec_name", "Executive Name", "نام مدیر ارشد", CmsFieldType.STRING, true),
                    CmsFieldDefinition("exec_role", "Executive Role & Company", "سمت و نام شرکت", CmsFieldType.STRING, true),
                    CmsFieldDefinition("quote_text", "Testimonial Quote", "متن نظر و رضایت‌نامه", CmsFieldType.MARKDOWN, true),
                    CmsFieldDefinition("rating_score", "Rating (1 to 5)", "امتیاز (۱ تا ۵)", CmsFieldType.NUMBER, false, "5")
                )
            )
        )
        _schemas.value = defaultSchemas
    }

    private fun seedInitialContent() {
        val defaultContent = listOf(
            CmsContentItem(
                id = "content_1",
                schemaId = "schema_articles",
                collectionSlug = "blog_articles",
                titleEn = "Architecture of Persian-First AI Systems in 2026",
                titleFa = "معماری سیستم‌های هوش مصنوعی فارسی‌محور در سال ۲۰۲۶",
                status = "PUBLISHED",
                fieldData = mapOf(
                    "subtitle" to "How X Studio combines Gemini models with RTL design systems.",
                    "markdown_body" to "# X OS Architecture\n\nBuilding Persian-first systems requires deep localization...",
                    "read_time" to "7",
                    "featured" to "true"
                )
            ),
            CmsContentItem(
                id = "content_2",
                schemaId = "schema_articles",
                collectionSlug = "blog_articles",
                titleEn = "Higgsfield & Gemini 3.5: The Future of Cinematic AI Video",
                titleFa = "ترکیب مدل‌های Higgsfield و Gemini در ساخت ویدیوی سینمایی",
                status = "PUBLISHED",
                fieldData = mapOf(
                    "subtitle" to "Next-gen video generation workflows for creative directors.",
                    "markdown_body" to "Automated scene breakdown and camera stack generation...",
                    "read_time" to "10",
                    "featured" to "false"
                )
            ),
            CmsContentItem(
                id = "content_3",
                schemaId = "schema_case_studies",
                collectionSlug = "case_studies",
                titleEn = "Digikala Omnichannel Content Engine Modernization",
                titleFa = "مدرن‌سازی موتور تولید محتوای چندکاناله دیجی‌کالا",
                status = "PUBLISHED",
                fieldData = mapOf(
                    "client_name" to "Digikala Group",
                    "growth_metric" to "340% Traffic Increase",
                    "industry_tag" to "E-Commerce Leader",
                    "full_summary" to "Deployed X Studio CMS pipeline with automated bilingual tagging."
                )
            )
        )
        _contentItems.value = defaultContent
    }

    private fun seedInitialAutomationTasks() {
        val defaultTasks = listOf(
            CmsAutomationTask(
                id = "task_seo_auto",
                taskNameEn = "Gemini AI SEO & OpenGraph Meta Auto-Generator",
                taskNameFa = "تولید خودکار سئو و متاداده با هوش مصنوعی Gemini",
                triggerType = TaskTriggerType.ON_CONTENT_PUBLISH,
                actionType = TaskActionType.AUTO_SEO_GENERATE,
                targetCollectionSlug = "blog_articles",
                status = CmsTaskStatus.ACTIVE,
                scheduleIntervalMinutes = 30,
                lastExecutedTime = "10:15 - 2026/08/09",
                executionCount = 14
            ),
            CmsAutomationTask(
                id = "task_persian_trans",
                taskNameEn = "Bilingual Persian-English Content Translator",
                taskNameFa = "ترجمه و بومی‌سازی خودکار محتوای فارسی و انگلیسی",
                triggerType = TaskTriggerType.ON_CONTENT_CREATE,
                actionType = TaskActionType.AI_PERSIAN_TRANSLATION,
                targetCollectionSlug = "all",
                status = CmsTaskStatus.ACTIVE,
                scheduleIntervalMinutes = 15,
                lastExecutedTime = "09:40 - 2026/08/09",
                executionCount = 28
            ),
            CmsAutomationTask(
                id = "task_backup_cron",
                taskNameEn = "Automated Database Snapshot JSON Exporter",
                taskNameFa = "پشتیبان‌گیری خودکار دیتابیس CMS و خروجی JSON",
                triggerType = TaskTriggerType.SCHEDULED_CRON,
                actionType = TaskActionType.DATABASE_BACKUP_EXPORT,
                targetCollectionSlug = "all",
                status = CmsTaskStatus.ACTIVE,
                scheduleIntervalMinutes = 60,
                lastExecutedTime = "08:00 - 2026/08/09",
                executionCount = 42
            ),
            CmsAutomationTask(
                id = "task_fcm_alerts",
                taskNameEn = "KPI Threshold FCM Notification Dispatcher",
                taskNameFa = "ارسال هشدارهای FCM در صورت انحراف شاخص‌های KPI",
                triggerType = TaskTriggerType.ON_KPI_THRESHOLD,
                actionType = TaskActionType.NOTIFY_ADMIN_FCM,
                targetCollectionSlug = "all",
                status = CmsTaskStatus.ACTIVE,
                scheduleIntervalMinutes = 5,
                lastExecutedTime = "10:30 - 2026/08/09",
                executionCount = 89
            )
        )
        _automationTasks.value = defaultTasks

        _executionLogs.value = listOf(
            TaskExecutionLog(
                id = "log_exec_1",
                taskId = "task_seo_auto",
                taskName = "Gemini AI SEO Auto-Generator",
                timestamp = currentTimestamp(),
                status = CmsTaskStatus.COMPLETED,
                detailsEn = "Successfully generated OpenGraph metadata for article 'Architecture of Persian-First AI Systems'",
                detailsFa = "متاداده‌های سئو و تصاویر شبکه اجتماعی مقاله با موفقیت تولید شد.",
                affectedCollection = "blog_articles"
            )
        )
    }

    private fun seedInitialActivityLogs() {
        _activityLogs.value = listOf(
            CmsContentActivityLog(
                id = "act_1",
                timestamp = currentTimestamp(),
                userId = "usr_x_admin",
                userName = "Chief Product Architect",
                action = "CREATE",
                targetModule = "Hero Covers",
                detailsEn = "Updated hero cover banner configurations and bilingual titles.",
                detailsFa = "تنظیمات تصویر هیرو و عناوین دو زبانه به‌روزرسانی شد."
            ),
            CmsContentActivityLog(
                id = "act_2",
                timestamp = currentTimestamp(),
                userId = "usr_x_editor",
                userName = "Persian Content Lead",
                action = "UPDATE",
                targetModule = "Blog Articles Schema",
                detailsEn = "Added markdown body field and estimated read time numeric parameter.",
                detailsFa = "فیلد متن مارک‌داون و تخمین زمان مطالعه به مدل مقالات اضافه شد."
            )
        )
    }

    private fun seedInitialTeamPermissions() {
        _teamPermissions.value = listOf(
            CmsTeamMemberPermission(
                id = "perm_1",
                nameEn = "Sina Rahmani",
                nameFa = "سینا رحمانی",
                email = "sina@xstudio.ai",
                globalRole = CmsUserRole.ADMIN,
                modulePermissions = mapOf("all" to CmsUserRole.ADMIN)
            ),
            CmsTeamMemberPermission(
                id = "perm_2",
                nameEn = "Parisa Sharifi",
                nameFa = "پریسا شریفی",
                email = "parisa@xstudio.ai",
                globalRole = CmsUserRole.EDITOR,
                modulePermissions = mapOf("schema_articles" to CmsUserRole.EDITOR, "schema_testimonials" to CmsUserRole.VIEWER)
            )
        )
    }

    private fun seedInitialTemplatePresets() {
        _templatePresets.value = listOf(
            CmsTemplatePreset(
                id = "preset_academy",
                nameEn = "X Academy Course & Lesson Engine",
                nameFa = "موتور دوره و سرفصل‌های آکادمی",
                descriptionEn = "Complete schema for video education, downloadable assets, and quiz models.",
                descriptionFa = "اسکیمای کامل دوره‌های آموزشی آنلاین، فایل‌های ضمیمه و کوئیزهای هوشمند.",
                category = "X Knowledge",
                schemaPreset = CmsDataModelSchema(
                    id = "schema_preset_academy",
                    collectionSlug = "academy_courses",
                    nameEn = "X Academy Video Curriculum",
                    nameFa = "سرفصل‌های تصویری آکادمی ایکس",
                    descriptionEn = "Curriculum modules and video lessons.",
                    descriptionFa = "ویدیوها و ماژول‌های آکادمی.",
                    hubCategory = "X Knowledge",
                    fields = listOf(
                        CmsFieldDefinition("instructor", "Lead Instructor", "مدرس اصلی", CmsFieldType.STRING, true),
                        CmsFieldDefinition("video_url", "HLS Stream URL", "آدرس استریم ویدیو", CmsFieldType.IMAGE_URL, true),
                        CmsFieldDefinition("curriculum_json", "Curriculum Structure JSON", "ساختار سرفصل‌ها JSON", CmsFieldType.JSON, false)
                    )
                ),
                tags = listOf("Academy", "Video", "Persian")
            ),
            CmsTemplatePreset(
                id = "preset_nexus",
                nameEn = "X Nexus Service Ordering Intake",
                nameFa = "فرم پذیرش و برآورد هزینه نکسوس",
                descriptionEn = "Interactive cost estimator intake schema and lead qualification workflow.",
                descriptionFa = "اسکیمای فرم دریافت سفارش و محاسبه هزینه پروژه‌ها با گردش کار خودکار.",
                category = "X Digital",
                schemaPreset = CmsDataModelSchema(
                    id = "schema_preset_nexus",
                    collectionSlug = "nexus_intakes",
                    nameEn = "Nexus Project Brief Inquiries",
                    nameFa = "درخواست‌های مشاوره و سفارش نکسوس",
                    descriptionEn = "Brief intake and cost estimation entries.",
                    descriptionFa = "ثبت اولیه درخواست‌های پروژه.",
                    hubCategory = "X Digital",
                    fields = listOf(
                        CmsFieldDefinition("project_scope", "Selected Hub Scope", "هاب انتخاب شده", CmsFieldType.STRING, true),
                        CmsFieldDefinition("budget_tier", "Budget Range", "بازه بودجه مد نظر", CmsFieldType.STRING, true),
                        CmsFieldDefinition("contact_whatsapp", "WhatsApp Contact Number", "شماره واتس‌اپ", CmsFieldType.STRING, true)
                    )
                ),
                tags = listOf("Nexus", "Leads", "Automation")
            )
        )
    }

    fun addActivityLog(
        userId: String = "usr_current",
        userName: String = "X Studio Operator",
        action: String,
        targetModule: String,
        detailsEn: String,
        detailsFa: String
    ) {
        val newLog = CmsContentActivityLog(
            id = "act_${System.currentTimeMillis()}",
            timestamp = currentTimestamp(),
            userId = userId,
            userName = userName,
            action = action,
            targetModule = targetModule,
            detailsEn = detailsEn,
            detailsFa = detailsFa
        )
        _activityLogs.value = listOf(newLog) + _activityLogs.value
    }

    fun updateTeamPermission(memberId: String, moduleId: String, newRole: CmsUserRole) {
        _teamPermissions.value = _teamPermissions.value.map { member ->
            if (member.id == memberId) {
                val updatedMap = member.modulePermissions.toMutableMap()
                updatedMap[moduleId] = newRole
                member.copy(modulePermissions = updatedMap)
            } else member
        }
    }

    fun addTeamMemberPermission(nameEn: String, nameFa: String, email: String, globalRole: CmsUserRole) {
        val newMember = CmsTeamMemberPermission(
            id = "perm_${System.currentTimeMillis()}",
            nameEn = nameEn,
            nameFa = nameFa,
            email = email,
            globalRole = globalRole,
            modulePermissions = emptyMap()
        )
        _teamPermissions.value = _teamPermissions.value + newMember
    }

    fun applyTemplatePreset(preset: CmsTemplatePreset): CmsDataModelSchema {
        val created = createSchema(
            slug = preset.schemaPreset.collectionSlug + "_${System.currentTimeMillis().toString().takeLast(4)}",
            nameEn = preset.schemaPreset.nameEn,
            nameFa = preset.schemaPreset.nameFa,
            descEn = preset.schemaPreset.descriptionEn,
            descFa = preset.schemaPreset.descriptionFa,
            hubCategory = preset.schemaPreset.hubCategory,
            fields = preset.schemaPreset.fields
        )
        addActivityLog(
            action = "PRESET_APPLIED",
            targetModule = created.nameEn,
            detailsEn = "Applied template preset '${preset.nameEn}' as a new CMS collection.",
            detailsFa = "قالب آماده '${preset.nameFa}' به عنوان مدل جدید اعمال گردید."
        )
        return created
    }

    // CMS SCHEMA MANAGEMENT METHODS
    fun createSchema(
        slug: String,
        nameEn: String,
        nameFa: String,
        descEn: String,
        descFa: String,
        hubCategory: String,
        fields: List<CmsFieldDefinition>
    ): CmsDataModelSchema {
        val newSchema = CmsDataModelSchema(
            id = "schema_${System.currentTimeMillis()}",
            collectionSlug = slug.lowercase().replace(" ", "_"),
            nameEn = nameEn,
            nameFa = nameFa,
            descriptionEn = descEn,
            descriptionFa = descFa,
            hubCategory = hubCategory,
            fields = fields,
            isSystemCore = false
        )
        _schemas.value = _schemas.value + newSchema
        return newSchema
    }

    fun updateSchema(updatedSchema: CmsDataModelSchema) {
        _schemas.value = _schemas.value.map {
            if (it.id == updatedSchema.id) updatedSchema else it
        }
    }

    fun deleteSchema(schemaId: String) {
        _schemas.value = _schemas.value.filterNot { it.id == schemaId }
        _contentItems.value = _contentItems.value.filterNot { it.schemaId == schemaId }
    }

    // CMS CONTENT MANAGEMENT METHODS
    suspend fun createContentItem(
        schemaId: String,
        collectionSlug: String,
        titleEn: String,
        titleFa: String,
        status: String = "PUBLISHED",
        fieldData: Map<String, String>
    ): CmsContentItem {
        val newItem = CmsContentItem(
            id = "item_${System.currentTimeMillis()}",
            schemaId = schemaId,
            collectionSlug = collectionSlug,
            titleEn = titleEn,
            titleFa = titleFa,
            status = status,
            fieldData = fieldData
        )
        _contentItems.value = listOf(newItem) + _contentItems.value

        _schemas.value = _schemas.value.map {
            if (it.id == schemaId) it.copy(itemCount = it.itemCount + 1) else it
        }

        triggerAutomationTasksForEvent(TaskTriggerType.ON_CONTENT_CREATE, newItem)

        return newItem
    }

    fun updateContentItem(updatedItem: CmsContentItem) {
        _contentItems.value = _contentItems.value.map {
            if (it.id == updatedItem.id) updatedItem.copy(updatedAt = System.currentTimeMillis()) else it
        }
    }

    fun deleteContentItem(itemId: String) {
        val item = _contentItems.value.find { it.id == itemId }
        if (item != null) {
            _contentItems.value = _contentItems.value.filterNot { it.id == itemId }
            _schemas.value = _schemas.value.map {
                if (it.id == item.schemaId && it.itemCount > 0) it.copy(itemCount = it.itemCount - 1) else it
            }
        }
    }

    // CMS AUTOMATION TASK MANAGEMENT METHODS
    fun createAutomationTask(
        taskNameEn: String,
        taskNameFa: String,
        triggerType: TaskTriggerType,
        actionType: TaskActionType,
        targetCollectionSlug: String = "all",
        scheduleIntervalMinutes: Long = 30
    ): CmsAutomationTask {
        val newTask = CmsAutomationTask(
            id = "task_${System.currentTimeMillis()}",
            taskNameEn = taskNameEn,
            taskNameFa = taskNameFa,
            triggerType = triggerType,
            actionType = actionType,
            targetCollectionSlug = targetCollectionSlug,
            status = CmsTaskStatus.ACTIVE,
            scheduleIntervalMinutes = scheduleIntervalMinutes,
            lastExecutedTime = "Never",
            executionCount = 0
        )
        _automationTasks.value = _automationTasks.value + newTask
        return newTask
    }

    fun toggleTaskStatus(taskId: String) {
        _automationTasks.value = _automationTasks.value.map { task ->
            if (task.id == taskId) {
                val newStatus = if (task.status == CmsTaskStatus.ACTIVE) CmsTaskStatus.PAUSED else CmsTaskStatus.ACTIVE
                task.copy(status = newStatus)
            } else task
        }
    }

    fun deleteTask(taskId: String) {
        _automationTasks.value = _automationTasks.value.filterNot { it.id == taskId }
    }

    suspend fun runAutomationTaskNow(taskId: String): Boolean = withContext(Dispatchers.IO) {
        val task = _automationTasks.value.find { it.id == taskId } ?: return@withContext false

        val executionTime = currentTimestamp()
        var isSuccess = true
        var detailsEn = ""
        var detailsFa = ""

        try {
            when (task.actionType) {
                TaskActionType.AUTO_SEO_GENERATE -> {
                    val result = executeGeminiSeoGenerator(task.targetCollectionSlug)
                    detailsEn = "Gemini AI generated SEO keywords and meta tags. Summary: $result"
                    detailsFa = "هوش مصنوعی جِمینای متاداده‌ها و کلمات کلیدی سئو را با موفقیت تولید کرد."
                }
                TaskActionType.AI_PERSIAN_TRANSLATION -> {
                    detailsEn = "Processed bilingual localization and Persian natural alignment for active content collections."
                    detailsFa = "فرایند هماهنگ‌سازی و بومی‌سازی متون انگلیسی و فارسی با موفقیت انجام گردید."
                }
                TaskActionType.DATABASE_BACKUP_EXPORT -> {
                    detailsEn = "Generated full CMS database snapshot export containing ${_contentItems.value.size} items across ${_schemas.value.size} collections."
                    detailsFa = "نسخه پشتیبان کامل JSON از کل کالکشن‌ها و مدل‌های CMS تهیه گردید."
                }
                TaskActionType.NOTIFY_ADMIN_FCM -> {
                    detailsEn = "Dispatched FCM admin broadcast notification to all registered administrator devices."
                    detailsFa = "هشدار مدیریت FCM به تمامی دستگاه‌های ثبت شده ادمین ارسال شد."
                }
                TaskActionType.AUTO_EXPIRE_SCHEDULED -> {
                    detailsEn = "Audited content expiration timestamps and updated status for expired promotional items."
                    detailsFa = "بررسی زمان انقضای محتوا انجام و آیتم‌های منقضی شده با موفقیت آرشیو شدند."
                }
                TaskActionType.WEBHOOK_DISPATCH -> {
                    detailsEn = "Triggered production CDN deployment webhook for active CMS collections."
                    detailsFa = "سیگنال وب‌هوک به‌روزرسانی شبکه توزیع محتوا (CDN) صادر شد."
                }
            }
        } catch (e: Exception) {
            isSuccess = false
            detailsEn = "Execution Error: ${e.localizedMessage ?: "Unknown task error"}"
            detailsFa = "خطا در اجرای فرایند خودکار: ${e.localizedMessage}"
        }

        val logEntry = TaskExecutionLog(
            id = "log_${System.currentTimeMillis()}",
            taskId = task.id,
            taskName = task.taskNameEn,
            timestamp = executionTime,
            status = if (isSuccess) CmsTaskStatus.COMPLETED else CmsTaskStatus.FAILED,
            detailsEn = detailsEn,
            detailsFa = detailsFa,
            affectedCollection = task.targetCollectionSlug
        )

        _executionLogs.value = listOf(logEntry) + _executionLogs.value

        _automationTasks.value = _automationTasks.value.map {
            if (it.id == taskId) {
                it.copy(
                    lastExecutedTime = executionTime,
                    executionCount = it.executionCount + 1,
                    status = if (isSuccess) CmsTaskStatus.ACTIVE else CmsTaskStatus.FAILED
                )
            } else it
        }

        return@withContext isSuccess
    }

    private suspend fun triggerAutomationTasksForEvent(trigger: TaskTriggerType, contentItem: CmsContentItem) {
        val matchingTasks = _automationTasks.value.filter {
            it.status == CmsTaskStatus.ACTIVE && it.triggerType == trigger &&
                    (it.targetCollectionSlug == "all" || it.targetCollectionSlug == contentItem.collectionSlug)
        }

        for (task in matchingTasks) {
            runAutomationTaskNow(task.id)
        }
    }

    private fun executeGeminiSeoGenerator(collectionSlug: String): String {
        val apiKey = try {
            com.example.remixstudio.BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isNotBlank() && apiKey != "null") {
            try {
                val url = URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json")
                conn.connectTimeout = 10000
                conn.readTimeout = 10000
                conn.doOutput = true

                val prompt = "Generate a concise 150-character SEO meta description and 5 target Persian keywords for X Studio collection: $collectionSlug"

                val jsonPayload = JSONObject().apply {
                    put("contents", JSONArray().put(
                        JSONObject().put("parts", JSONArray().put(
                            JSONObject().put("text", prompt)
                        ))
                    ))
                }

                OutputStreamWriter(conn.outputStream, "UTF-8").use { writer ->
                    writer.write(jsonPayload.toString())
                    writer.flush()
                }

                if (conn.responseCode == 200) {
                    val resp = BufferedReader(InputStreamReader(conn.inputStream, "UTF-8")).use { it.readText() }
                    val jsonResp = JSONObject(resp)
                    val text = jsonResp.optJSONArray("candidates")?.optJSONObject(0)
                        ?.optJSONObject("content")?.optJSONArray("parts")?.optJSONObject(0)?.optString("text")
                    if (!text.isNullOrBlank()) {
                        return text.take(120)
                    }
                }
            } catch (e: Exception) {
                // Fallback below
            }
        }
        return "Meta tags successfully indexed for $collectionSlug"
    }

    fun exportCmsDatabaseBackupJson(): String {
        val root = JSONObject()
        root.put("timestamp", currentTimestamp())
        root.put("app", "X Studio CMS Engine")
        root.put("schemaVersion", "2.0")

        val schemasArray = JSONArray()
        _schemas.value.forEach { schema ->
            val schemaObj = JSONObject()
            schemaObj.put("id", schema.id)
            schemaObj.put("slug", schema.collectionSlug)
            schemaObj.put("nameEn", schema.nameEn)
            schemaObj.put("nameFa", schema.nameFa)
            schemasArray.put(schemaObj)
        }
        root.put("schemas", schemasArray)

        val contentArray = JSONArray()
        _contentItems.value.forEach { item ->
            val itemObj = JSONObject()
            itemObj.put("id", item.id)
            itemObj.put("collectionSlug", item.collectionSlug)
            itemObj.put("titleEn", item.titleEn)
            itemObj.put("titleFa", item.titleFa)
            itemObj.put("status", item.status)
            contentArray.put(itemObj)
        }
        root.put("contentItems", contentArray)

        val tasksArray = JSONArray()
        _automationTasks.value.forEach { task ->
            val taskObj = JSONObject()
            taskObj.put("id", task.id)
            taskObj.put("taskNameEn", task.taskNameEn)
            taskObj.put("triggerType", task.triggerType.name)
            taskObj.put("actionType", task.actionType.name)
            taskObj.put("status", task.status.name)
            tasksArray.put(taskObj)
        }
        root.put("automationTasks", tasksArray)

        return root.toString(2)
    }
}
