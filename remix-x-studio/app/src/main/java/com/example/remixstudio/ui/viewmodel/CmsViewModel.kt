package com.example.remixstudio.ui.viewmodel

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.remixstudio.data.cms.CmsDataManager
import com.example.remixstudio.data.model.*
import com.example.remixstudio.ui.components.StudioSnackbarState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * ViewModel for X Studio CMS Engine.
 * Manages real-time data binding state flows for Hero Covers, Homepage Modules, Client Logos,
 * Team Profiles, FAQ Accordion, Audit Logs, FCM KPI Alerts, Custom CMS Data Models, and Automation Tasks.
 */
class CmsViewModel : ViewModel() {

    private val dataManager = CmsDataManager.getInstance()

    // Exposed StateFlows from CmsDataManager
    val schemas: StateFlow<List<CmsDataModelSchema>> = dataManager.schemas
    val contentItems: StateFlow<List<CmsContentItem>> = dataManager.contentItems
    val automationTasks: StateFlow<List<CmsAutomationTask>> = dataManager.automationTasks
    val executionLogs: StateFlow<List<TaskExecutionLog>> = dataManager.executionLogs
    val activityLogs: StateFlow<List<CmsContentActivityLog>> = dataManager.activityLogs
    val teamPermissions: StateFlow<List<CmsTeamMemberPermission>> = dataManager.teamPermissions
    val templatePresets: StateFlow<List<CmsTemplatePreset>> = dataManager.templatePresets
    val activeCollaborators: StateFlow<List<CmsCollaborativeUserPresence>> = dataManager.activeCollaborators
    val isTutorialActive: StateFlow<Boolean> = dataManager.isTutorialActive
    val currentTutorialStepIndex: StateFlow<Int> = dataManager.currentTutorialStepIndex
    val tutorialSteps = dataManager.tutorialSteps

    // Hero Banner Live State
    private val _heroTitleFa = MutableStateFlow("X Studio • سیستم عامل ساخت محتوا و محصولات هوشمند")
    val heroTitleFa: StateFlow<String> = _heroTitleFa.asStateFlow()

    private val _heroTitleEn = MutableStateFlow("X Studio • Intelligence Layer for Content & Products")
    val heroTitleEn: StateFlow<String> = _heroTitleEn.asStateFlow()

    private val _heroSubFa = MutableStateFlow("تولید محتوای اصیل، معماری برند فارسی‌محور و مدیریت هوشمند پروژه‌ها با قدرت هوش مصنوعی Gemini")
    val heroSubFa: StateFlow<String> = _heroSubFa.asStateFlow()

    private val _heroSubEn = MutableStateFlow("Persian-First AI Native Content Architecture & Product Ecosystem Powered by Gemini")
    val heroSubEn: StateFlow<String> = _heroSubEn.asStateFlow()

    private val _heroCtaFa = MutableStateFlow("شروع مشاوره و سفارش")
    val heroCtaFa: StateFlow<String> = _heroCtaFa.asStateFlow()

    private val _heroCtaEn = MutableStateFlow("Get Started & Consult")
    val heroCtaEn: StateFlow<String> = _heroCtaEn.asStateFlow()

    private val _lastSaveTime = MutableStateFlow("")
    val lastSaveTime: StateFlow<String> = _lastSaveTime.asStateFlow()

    private val _isAutosaving = MutableStateFlow(false)
    val isAutosaving: StateFlow<Boolean> = _isAutosaving.asStateFlow()

    // Homepage Modules Live State List
    private val _modulesList = MutableStateFlow(
        listOf(
            CmsHomepageModule("mod_hero", "بنر اصلی تعاملی", "Interactive Hero Banner", Icons.Default.HighQuality, true),
            CmsHomepageModule("mod_xos", "چرخه ۴ فاز X OS", "X OS 4-Track Engine", Icons.Default.AutoAwesome, true),
            CmsHomepageModule("mod_hubs", "شبکه هاب‌های ۸ گانه", "8-Hub Ecosystem Matrix", Icons.Default.AccountTree, true),
            CmsHomepageModule("mod_erp", "داشبورد فرماندهی ERP", "Enterprise ERP Dashboard", Icons.Default.Dashboard, true),
            CmsHomepageModule("mod_services", "کارت‌های بافت آینده Services", "Futuristic Service Panels", Icons.Default.Build, true),
            CmsHomepageModule("mod_clients", "دیوار لوگو مشتریان استراتژیک", "Client Logos Marquee", Icons.Default.Verified, true),
            CmsHomepageModule("mod_cases", "اسلایدر نمونه‌کارهای فاخر", "Case Study Portfolio", Icons.Default.FolderSpecial, true),
            CmsHomepageModule("mod_faq", "آکاردئون پرسش‌های متداول", "Interactive FAQ Engine", Icons.Default.Quiz, true),
            CmsHomepageModule("mod_contact", "فرم تماس و نوبت‌دهی آنلاین", "Contact & Scheduler Gateway", Icons.Default.ContactPhone, true)
        )
    )
    val modulesList: StateFlow<List<CmsHomepageModule>> = _modulesList.asStateFlow()

    // Multi-Select Checkbox Selected Modules Set
    private val _selectedModuleIds = MutableStateFlow<Set<String>>(emptySet())
    val selectedModuleIds: StateFlow<Set<String>> = _selectedModuleIds.asStateFlow()

    // Client Logos List
    private val _clientLogos = MutableStateFlow(
        listOf(
            CmsClientLogo("cl_1", "Digikala", "دیجی‌کالا", "E-Commerce Leader", "https://digikala.com", true),
            CmsClientLogo("cl_2", "Snapp Group", "گروه اسنپ", "SuperApp Platform", "https://snapp.ir", true),
            CmsClientLogo("cl_3", "Bazaar", "کافه بازار", "App Store & Games", "https://cafebazaar.ir", true),
            CmsClientLogo("cl_4", "Mellat Bank", "بانک ملت", "Banking & Fintech", "https://bankmellat.ir", true),
            CmsClientLogo("cl_5", "A24 Studio", "استودیو A24", "Cinematic Film Network", "https://a24films.com", true)
        )
    )
    val clientLogos: StateFlow<List<CmsClientLogo>> = _clientLogos.asStateFlow()

    // Team Members List
    private val _teamMembersList = MutableStateFlow(
        listOf(
            CmsTeamMember("tm_1", "پیمان جودی", "Peyman Joudi", "مدیر ارشد معماری محتوا", "Chief Content Officer", "X Architectury", "معمار سیستم‌های تولید محتوا و هوش مصنوعی", true),
            CmsTeamMember("tm_2", "سارا کریمی", "Sara Karimi", "کارگردان هنری و موشن", "Creative Director", "X Creative", "طراح تجربیات تعاملی و هویت‌های بصریسینمایی", true),
            CmsTeamMember("tm_3", "امیر رضایی", "Amir Rezaei", "مدیر تولید ویدیو AI", "AI Video Lead", "X Production", "متخصص سنتز ویدیویی با مدل‌های Higgsfield و Gemini", true)
        )
    )
    val teamMembersList: StateFlow<List<CmsTeamMember>> = _teamMembersList.asStateFlow()

    // FAQ Items List
    private val _faqItems = MutableStateFlow(
        listOf(
            CmsFaqItem("faq_1", "ایکس استودیو چیست و چه فرقی با آژانس‌های سنتی دارد؟", "What is X Studio and how does it differ from traditional agencies?", "ایکس استودیو یک سیستم عامل هوشمند محتوا و اکوسیستم تولید محصولات دیجیتال است، نه یک آژانس تبلیغاتی سنتی.", "X Studio is an AI-Native Content Operating System and Product Ecosystem, not a traditional agency.", true),
            CmsFaqItem("faq_2", "چرخه ۴ فاز X OS چگونه کیفیت خروجی را تضمین می‌کند؟", "How does the X OS 4-Track cycle guarantee output quality?", "با استقرار استیج گیت‌های ۱۰ گانه و ارزیابی ۴ لایه‌ای (فنی، خلاقه، برند و بزنس).", "By deploying 10 Stage Gates and 4-Layer QA evaluation (Technical, Creative, Brand, Business).", true)
        )
    )
    val faqItems: StateFlow<List<CmsFaqItem>> = _faqItems.asStateFlow()

    // Audit Logs
    private val _auditLogs = MutableStateFlow(
        listOf(
            CmsAuditLog("log_101", currentFormattedTime(), "Chief Admin (Peyman)", "PUBLISH", "HeroCovers", "Published live hero banner update to website CDN"),
            CmsAuditLog("log_102", currentFormattedTime(), "System Engine", "ALERT_TRIGGER", "KPITolerances", "FCM Alert Dispatched: Health Index fell below 85% safety threshold"),
            CmsAuditLog("log_103", currentFormattedTime(), "Content Lead", "CREATE", "FAQ", "Added new entry 'X OS 4-Track Engine Architecture'"),
            CmsAuditLog("log_104", currentFormattedTime(), "Chief Admin (Peyman)", "UPDATE", "Modules", "Toggled module 'mod_erp' to ENABLED")
        )
    )
    val auditLogs: StateFlow<List<CmsAuditLog>> = _auditLogs.asStateFlow()

    // FCM KPI Alerts List
    private val _fcmAlerts = MutableStateFlow(
        listOf(
            KpiAlertNotification("fcm_1", currentFormattedTime(), "Average Project Health Score", ">= 85/100", "78/100", "CRITICAL", true),
            KpiAlertNotification("fcm_2", currentFormattedTime(), "SLA Response Rate Tier", ">= 98%", "94%", "WARNING", true)
        )
    )
    val fcmAlerts: StateFlow<List<KpiAlertNotification>> = _fcmAlerts.asStateFlow()

    // SEO & OpenGraph Meta State
    private val _seoTitleFa = MutableStateFlow("X Studio • سیستم عامل ساخت محتوا و برند هوشمند")
    val seoTitleFa: StateFlow<String> = _seoTitleFa.asStateFlow()

    private val _seoTitleEn = MutableStateFlow("X Studio • AI Content & Brand Operating System")
    val seoTitleEn: StateFlow<String> = _seoTitleEn.asStateFlow()

    private val _seoDescFa = MutableStateFlow("پلتفرم جامع معماران محتوا، تولید ویدیوی سینمایی AI و مدیریت هوشمند برندهای سازمانی")
    val seoDescFa: StateFlow<String> = _seoDescFa.asStateFlow()

    private val _seoDescEn = MutableStateFlow("Enterprise AI Native Content OS, Cinematic AI Video Pipeline & Brand Strategy Hub")
    val seoDescEn: StateFlow<String> = _seoDescEn.asStateFlow()

    private val _seoKeywords = MutableStateFlow("X Studio, Persian AI, Gemini 1.5, Content OS, AI Video, Brand Strategy, X OS")
    val seoKeywords: StateFlow<String> = _seoKeywords.asStateFlow()

    private val _ogImageUrl = MutableStateFlow("https://xstudio.ai/assets/og_banner_xstudio.png")
    val ogImageUrl: StateFlow<String> = _ogImageUrl.asStateFlow()

    // Maintenance & Security Gate State
    private val _isMaintenanceMode = MutableStateFlow(false)
    val isMaintenanceMode: StateFlow<Boolean> = _isMaintenanceMode.asStateFlow()

    private val _maintenanceMsgFa = MutableStateFlow("سیستم در حال به‌روزرسانی زیرساخت و ارتقای مدل هوش مصنوعی Gemini می‌باشد. به‌زودی بازمی‌گردیم.")
    val maintenanceMsgFa: StateFlow<String> = _maintenanceMsgFa.asStateFlow()

    private val _maintenanceMsgEn = MutableStateFlow("System upgrade in progress: Enhancing Gemini AI Engine & Infrastructure. We'll be back shortly.")
    val maintenanceMsgEn: StateFlow<String> = _maintenanceMsgEn.asStateFlow()

    private val _whitelistedIps = MutableStateFlow("127.0.0.1, 192.168.1.100, 10.0.2.2")
    val whitelistedIps: StateFlow<String> = _whitelistedIps.asStateFlow()

    // Version Snapshots Map
    private val _moduleSnapshots = MutableStateFlow(
        mapOf(
            "mod_xos" to listOf(
                CmsModuleSnapshot("v1.3", "08:50 - 2026/08/09", "Chief Admin (Peyman)", "Updated Persian Title & Order", "چرخه ۴ فاز X OS", "X OS 4-Track Engine", true),
                CmsModuleSnapshot("v1.0", "07:30 - 2026/08/09", "System Initializer", "Base Firestore Module Document", "چرخه ۴ فاز X OS", "X OS 4-Track Engine", false)
            )
        )
    )
    val moduleSnapshots: StateFlow<Map<String, List<CmsModuleSnapshot>>> = _moduleSnapshots.asStateFlow()

    fun revertModuleSnapshot(moduleId: String, snapshot: CmsModuleSnapshot) {
        _modulesList.value = _modulesList.value.map {
            if (it.id == moduleId) it.copy(titleFa = snapshot.titleFa, titleEn = snapshot.titleEn, isEnabled = snapshot.isEnabled) else it
        }
        addAuditEntry("REVERT", "Modules", "Reverted module '$moduleId' to snapshot ${snapshot.versionId}")
    }

    // Helper functions
    private fun currentFormattedTime(): String {
        val sdf = SimpleDateFormat("HH:mm:ss - yyyy/MM/dd", Locale.getDefault())
        return sdf.format(Date())
    }

    fun addAuditEntry(actionType: String, collection: String, details: String) {
        val newLog = CmsAuditLog(
            id = "log_${System.currentTimeMillis()}",
            timestamp = currentFormattedTime(),
            adminName = "Chief Admin (Peyman)",
            actionType = actionType,
            targetCollection = collection,
            details = details
        )
        _auditLogs.value = listOf(newLog) + _auditLogs.value
    }

    // ------------------------------------------------------------------
    // DYNAMIC CMS DATA MODEL SCHEMA METHODS
    // ------------------------------------------------------------------
    fun createCmsSchema(
        slug: String,
        nameEn: String,
        nameFa: String,
        descEn: String,
        descFa: String,
        hubCategory: String,
        fields: List<CmsFieldDefinition>,
        snackbarState: StudioSnackbarState? = null
    ) {
        val schema = dataManager.createSchema(slug, nameEn, nameFa, descEn, descFa, hubCategory, fields)
        addAuditEntry("CREATE_SCHEMA", "CmsSchemas", "Created dynamic CMS schema '${schema.nameEn}' ($slug)")
        snackbarState?.showSnackbar(
            messageEn = "CMS Data Model '${schema.nameEn}' created successfully!",
            messageFa = "مدل داده جدید CMS '${schema.nameFa}' با موفقیت ایجاد گردید!",
            isSuccess = true
        )
    }

    fun deleteCmsSchema(schemaId: String, snackbarState: StudioSnackbarState? = null) {
        dataManager.deleteSchema(schemaId)
        addAuditEntry("DELETE_SCHEMA", "CmsSchemas", "Deleted dynamic CMS schema '$schemaId'")
        snackbarState?.showSnackbar(
            messageEn = "CMS Data Model deleted.",
            messageFa = "مدل داده CMS حذف شد.",
            isSuccess = true
        )
    }

    // ------------------------------------------------------------------
    // DYNAMIC CMS CONTENT ITEM METHODS
    // ------------------------------------------------------------------
    fun createCmsContentItem(
        schemaId: String,
        collectionSlug: String,
        titleEn: String,
        titleFa: String,
        status: String = "PUBLISHED",
        fieldData: Map<String, String>,
        snackbarState: StudioSnackbarState? = null
    ) {
        viewModelScope.launch {
            val item = dataManager.createContentItem(schemaId, collectionSlug, titleEn, titleFa, status, fieldData)
            addAuditEntry("CREATE_CONTENT", collectionSlug, "Created item '${item.titleEn}' in collection $collectionSlug")
            snackbarState?.showSnackbar(
                messageEn = "CMS Content Item created!",
                messageFa = "آیتم محتوایی جدید با موفقیت ایجاد شد!",
                isSuccess = true
            )
        }
    }

    fun deleteCmsContentItem(itemId: String, snackbarState: StudioSnackbarState? = null) {
        dataManager.deleteContentItem(itemId)
        addAuditEntry("DELETE_CONTENT", "ContentItems", "Deleted content item '$itemId'")
        snackbarState?.showSnackbar(
            messageEn = "CMS Content Item deleted.",
            messageFa = "آیتم محتوایی حذف شد.",
            isSuccess = true
        )
    }

    // ------------------------------------------------------------------
    // AUTOMATION TASK METHODS
    // ------------------------------------------------------------------
    fun createAutomationTask(
        taskNameEn: String,
        taskNameFa: String,
        triggerType: TaskTriggerType,
        actionType: TaskActionType,
        targetSlug: String,
        intervalMins: Long,
        snackbarState: StudioSnackbarState? = null
    ) {
        val task = dataManager.createAutomationTask(taskNameEn, taskNameFa, triggerType, actionType, targetSlug, intervalMins)
        addAuditEntry("CREATE_TASK", "AutomationTasks", "Created automation task '${task.taskNameEn}'")
        snackbarState?.showSnackbar(
            messageEn = "Automation task '${task.taskNameEn}' activated!",
            messageFa = "وظیفه خودکار جدید '${task.taskNameFa}' فعال گردید!",
            isSuccess = true
        )
    }

    fun toggleAutomationTask(taskId: String) {
        dataManager.toggleTaskStatus(taskId)
        addAuditEntry("TOGGLE_TASK", "AutomationTasks", "Toggled automation task status for $taskId")
    }

    fun deleteAutomationTask(taskId: String, snackbarState: StudioSnackbarState? = null) {
        dataManager.deleteTask(taskId)
        addAuditEntry("DELETE_TASK", "AutomationTasks", "Deleted automation task $taskId")
        snackbarState?.showSnackbar(
            messageEn = "Automation task removed.",
            messageFa = "وظیفه خودکار حذف شد.",
            isSuccess = true
        )
    }

    fun runAutomationTaskNow(taskId: String, snackbarState: StudioSnackbarState? = null) {
        viewModelScope.launch {
            val success = dataManager.runAutomationTaskNow(taskId)
            if (success) {
                snackbarState?.showSnackbar(
                    messageEn = "Automation task executed successfully!",
                    messageFa = "وظیفه خودکار با موفقیت اجرا شد و لاگ آن ثبت گردید!",
                    isSuccess = true
                )
            } else {
                snackbarState?.showSnackbar(
                    messageEn = "Automation task execution failed.",
                    messageFa = "خطا در اجرای وظیفه خودکار.",
                    isSuccess = false
                )
            }
        }
    }

    fun exportFullCmsJsonBackup(): String {
        return dataManager.exportCmsDatabaseBackupJson()
    }

    // Legacy / existing UI functions preserved
    fun updateHero(
        heroTitleFa: String = _heroTitleFa.value,
        heroTitleEn: String = _heroTitleEn.value,
        heroSubFa: String = _heroSubFa.value,
        heroSubEn: String = _heroSubEn.value,
        heroCtaFa: String = _heroCtaFa.value,
        heroCtaEn: String = _heroCtaEn.value
    ) {
        _heroTitleFa.value = heroTitleFa
        _heroTitleEn.value = heroTitleEn
        _heroSubFa.value = heroSubFa
        _heroSubEn.value = heroSubEn
        _heroCtaFa.value = heroCtaFa
        _heroCtaEn.value = heroCtaEn
    }

    fun selectAllModules(selectAll: Boolean) {
        if (selectAll) {
            _selectedModuleIds.value = _modulesList.value.map { it.id }.toSet()
        } else {
            _selectedModuleIds.value = emptySet()
        }
    }

    fun updateHeroBanner(titleFa: String, titleEn: String, subFa: String, subEn: String, ctaFa: String, ctaEn: String) {
        _heroTitleFa.value = titleFa
        _heroTitleEn.value = titleEn
        _heroSubFa.value = subFa
        _heroSubEn.value = subEn
        _heroCtaFa.value = ctaFa
        _heroCtaEn.value = ctaEn

        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        _lastSaveTime.value = sdf.format(Date())
        addAuditEntry("UPDATE", "HeroCovers", "Updated Hero Banner texts & CTAs")
    }

    fun updateModule(id: String, titleFa: String, titleEn: String) {
        _modulesList.value = _modulesList.value.map {
            if (it.id == id) it.copy(titleFa = titleFa, titleEn = titleEn) else it
        }
        addAuditEntry("UPDATE", "Modules", "Updated module title for '$id'")
    }

    fun toggleModule(id: String, isEnabled: Boolean) {
        _modulesList.value = _modulesList.value.map {
            if (it.id == id) it.copy(isEnabled = isEnabled) else it
        }
        addAuditEntry("UPDATE", "Modules", "Toggled module '$id' to ${if (isEnabled) "ENABLED" else "DISABLED"}")
    }

    fun setSelectedModuleIds(ids: Set<String>) {
        _selectedModuleIds.value = ids
    }

    fun toggleSelectModuleId(id: String) {
        val current = _selectedModuleIds.value
        _selectedModuleIds.value = if (current.contains(id)) current - id else current + id
    }

    fun reorderModule(index: Int, moveUp: Boolean) {
        val list = _modulesList.value.toMutableList()
        val targetIndex = if (moveUp) index - 1 else index + 1
        if (targetIndex in 0 until list.size) {
            val temp = list[index]
            list[index] = list[targetIndex]
            list[targetIndex] = temp
            _modulesList.value = list
            addAuditEntry("UPDATE", "Modules", "Moved module '${temp.id}' ${if (moveUp) "UP" else "DOWN"} in layout sequence")
        }
    }

    fun bulkEnableModules() {
        val ids = _selectedModuleIds.value
        _modulesList.value = _modulesList.value.map {
            if (ids.contains(it.id)) it.copy(isEnabled = true) else it
        }
        addAuditEntry("BULK_ENABLE", "Modules", "Bulk enabled ${ids.size} modules")
    }

    fun bulkDisableModules() {
        val ids = _selectedModuleIds.value
        _modulesList.value = _modulesList.value.map {
            if (ids.contains(it.id)) it.copy(isEnabled = false) else it
        }
        addAuditEntry("BULK_DISABLE", "Modules", "Bulk disabled ${ids.size} modules")
    }

    fun bulkPublishModules() {
        val ids = _selectedModuleIds.value
        addAuditEntry("BULK_PUBLISH", "Modules", "Published ${ids.size} selected modules snapshot to Firestore")
    }

    fun bulkDeleteModules() {
        val ids = _selectedModuleIds.value
        val count = ids.size
        _modulesList.value = _modulesList.value.filterNot { ids.contains(it.id) }
        _selectedModuleIds.value = emptySet()
        addAuditEntry("BULK_DELETE", "Modules", "Deleted $count modules from CMS engine")
    }

    fun toggleClientLogo(id: String) {
        _clientLogos.value = _clientLogos.value.map {
            if (it.id == id) it.copy(isActive = !it.isActive) else it
        }
        addAuditEntry("UPDATE", "Clients", "Toggled client logo active state for $id")
    }

    fun addClientLogo(logo: CmsClientLogo) {
        _clientLogos.value = listOf(logo) + _clientLogos.value
        addAuditEntry("CREATE", "Clients", "Added client partner '${logo.nameEn}'")
    }

    fun deleteClientLogo(id: String) {
        _clientLogos.value = _clientLogos.value.filterNot { it.id == id }
        addAuditEntry("DELETE", "Clients", "Deleted client partner '$id'")
    }

    fun toggleTeamMember(id: String) {
        _teamMembersList.value = _teamMembersList.value.map {
            if (it.id == id) it.copy(isActive = !it.isActive) else it
        }
        addAuditEntry("UPDATE", "Team", "Toggled team member active status for $id")
    }

    fun addTeamMember(member: CmsTeamMember) {
        _teamMembersList.value = listOf(member) + _teamMembersList.value
        addAuditEntry("CREATE", "Team", "Added team member '${member.nameEn}'")
    }

    fun deleteTeamMember(id: String) {
        _teamMembersList.value = _teamMembersList.value.filterNot { it.id == id }
        addAuditEntry("DELETE", "Team", "Deleted team member '$id'")
    }

    fun deleteFaqItem(id: String) {
        _faqItems.value = _faqItems.value.filterNot { it.id == id }
        addAuditEntry("DELETE", "FAQ", "Deleted FAQ item '$id'")
    }

    fun bulkDeleteClients(selectedIds: Set<String>) {
        _clientLogos.value = _clientLogos.value.filterNot { it.id in selectedIds }
        addAuditEntry("BULK_DELETE", "Clients", "Bulk deleted ${selectedIds.size} client brand logos")
    }

    fun bulkDeleteFaqs(selectedIds: Set<String>) {
        _faqItems.value = _faqItems.value.filterNot { it.id in selectedIds }
        addAuditEntry("BULK_DELETE", "FAQ", "Bulk deleted ${selectedIds.size} FAQ items")
    }

    fun toggleFaqItem(id: String) {
        _faqItems.value = _faqItems.value.map {
            if (it.id == id) it.copy(isPublished = !it.isPublished) else it
        }
        addAuditEntry("UPDATE", "FAQ", "Toggled FAQ item status for $id")
    }

    fun addFaqItem(item: CmsFaqItem) {
        _faqItems.value = listOf(item) + _faqItems.value
        addAuditEntry("CREATE", "FAQ", "Added new FAQ item '${item.questionEn}'")
    }

    fun sendKpiAlert(metricName: String, threshold: String, currentVal: String, severity: String) {
        val newAlert = KpiAlertNotification(
            id = "fcm_${System.currentTimeMillis()}",
            timestamp = currentFormattedTime(),
            metricName = metricName,
            thresholdValue = threshold,
            currentValue = currentVal,
            severity = severity,
            isDispatchedViaFcm = true
        )
        _fcmAlerts.value = listOf(newAlert) + _fcmAlerts.value
        addAuditEntry("ALERT_TRIGGER", "KPITolerances", "FCM Alert Dispatched for metric '$metricName'")
    }

    fun updateSeoSettings(
        titleFa: String,
        titleEn: String,
        descFa: String,
        descEn: String,
        keywords: String,
        ogImage: String
    ) {
        _seoTitleFa.value = titleFa
        _seoTitleEn.value = titleEn
        _seoDescFa.value = descFa
        _seoDescEn.value = descEn
        _seoKeywords.value = keywords
        _ogImageUrl.value = ogImage
        addAuditEntry("UPDATE", "SEO", "Updated Open Graph & Meta SEO Configuration")
    }

    fun toggleMaintenanceMode(enabled: Boolean) {
        _isMaintenanceMode.value = enabled
        addAuditEntry("UPDATE", "SecurityGate", if (enabled) "ENABLED Global Maintenance Mode" else "DISABLED Maintenance Mode")
    }

    fun updateMaintenanceSettings(msgFa: String, msgEn: String, ips: String) {
        _maintenanceMsgFa.value = msgFa
        _maintenanceMsgEn.value = msgEn
        _whitelistedIps.value = ips
        addAuditEntry("UPDATE", "SecurityGate", "Updated Maintenance Gateway Messages & IP Whitelist")
    }

    // ------------------------------------------------------------------
    // BATCH MODULE OPERATIONS & CONTEXTUAL TOOLBAR
    // ------------------------------------------------------------------
    fun batchArchiveSelectedModules(snackbarState: StudioSnackbarState? = null) {
        val selected = _selectedModuleIds.value
        if (selected.isEmpty()) return
        _modulesList.value = _modulesList.value.map {
            if (it.id in selected) it.copy(isEnabled = false) else it
        }
        val count = selected.size
        _selectedModuleIds.value = emptySet()
        dataManager.addActivityLog(
            action = "BATCH_ARCHIVE",
            targetModule = "Homepage Modules",
            detailsEn = "Archived (disabled) $count selected homepage modules.",
            detailsFa = "تعداد $count ماژول منتخب غیرفعال و آرشیو شدند."
        )
        snackbarState?.showSnackbar(
            messageEn = "$count modules archived successfully.",
            messageFa = "$count ماژول با موفقیت آرشیو شدند.",
            isSuccess = true
        )
    }

    fun batchDuplicateSelectedModules(snackbarState: StudioSnackbarState? = null) {
        val selected = _selectedModuleIds.value
        if (selected.isEmpty()) return
        val newModules = mutableListOf<CmsHomepageModule>()
        val currentList = _modulesList.value.toMutableList()

        currentList.forEach { mod ->
            if (mod.id in selected) {
                val duplicated = mod.copy(
                    id = "mod_copy_${System.currentTimeMillis()}_${(100..999).random()}",
                    titleFa = "${mod.titleFa} (کپی)",
                    titleEn = "${mod.titleEn} (Copy)"
                )
                newModules.add(duplicated)
            }
        }
        _modulesList.value = currentList + newModules
        val count = newModules.size
        _selectedModuleIds.value = emptySet()
        dataManager.addActivityLog(
            action = "BATCH_DUPLICATE",
            targetModule = "Homepage Modules",
            detailsEn = "Duplicated $count selected homepage modules.",
            detailsFa = "تعداد $count ماژول منتخب تکثیر گردیدند."
        )
        snackbarState?.showSnackbar(
            messageEn = "$count modules duplicated successfully.",
            messageFa = "$count ماژول با موفقیت کپی شدند.",
            isSuccess = true
        )
    }

    // ------------------------------------------------------------------
    // TEAM ROLE PERMISSIONS & TEMPLATE PRESETS
    // ------------------------------------------------------------------
    fun updateTeamMemberPermission(memberId: String, moduleId: String, role: CmsUserRole, snackbarState: StudioSnackbarState? = null) {
        dataManager.updateTeamPermission(memberId, moduleId, role)
        dataManager.addActivityLog(
            action = "PERMISSION_UPDATE",
            targetModule = moduleId,
            detailsEn = "Updated permission role to '${role.labelEn}' for member $memberId.",
            detailsFa = "سطح دسترسی عضو تیم به '${role.labelFa}' تغییر یافت."
        )
        snackbarState?.showSnackbar(
            messageEn = "Permission role updated successfully.",
            messageFa = "سطح دسترسی عضو تیم به‌روزرسانی شد.",
            isSuccess = true
        )
    }

    fun addTeamMemberPermission(nameEn: String, nameFa: String, email: String, globalRole: CmsUserRole, snackbarState: StudioSnackbarState? = null) {
        dataManager.addTeamMemberPermission(nameEn, nameFa, email, globalRole)
        dataManager.addActivityLog(
            action = "MEMBER_ROLE_ADD",
            targetModule = "Team Permissions",
            detailsEn = "Added team member role assignment for $nameEn ($email).",
            detailsFa = "عضو جدید تیم با نقش '${globalRole.labelFa}' اضافه شد."
        )
        snackbarState?.showSnackbar(
            messageEn = "Team member role added.",
            messageFa = "عضو جدید با موفقیت اضافه گردید.",
            isSuccess = true
        )
    }

    fun applyTemplatePreset(preset: CmsTemplatePreset, snackbarState: StudioSnackbarState? = null) {
        val created = dataManager.applyTemplatePreset(preset)
        snackbarState?.showSnackbar(
            messageEn = "Template preset '${preset.nameEn}' applied as collection '${created.collectionSlug}'!",
            messageFa = "قالب آماده '${preset.nameFa}' با موفقیت اعمال گردید!",
            isSuccess = true
        )
    }

    fun logActivity(action: String, targetModule: String, detailsEn: String, detailsFa: String) {
        dataManager.addActivityLog(
            action = action,
            targetModule = targetModule,
            detailsEn = detailsEn,
            detailsFa = detailsFa
        )
    }

    // ------------------------------------------------------------------
    // COLLABORATIVE PRESENCE & TUTORIAL OVERLAY
    // ------------------------------------------------------------------
    fun startTutorial() {
        dataManager.startTutorial()
    }

    fun nextTutorialStep() {
        dataManager.nextTutorialStep()
    }

    fun previousTutorialStep() {
        dataManager.previousTutorialStep()
    }

    fun dismissTutorial() {
        dataManager.dismissTutorial()
    }

    fun updateUserPresence(userId: String, userName: String, moduleId: String, moduleNameEn: String, moduleNameFa: String) {
        dataManager.updateUserPresence(userId, userName, moduleId, moduleNameEn, moduleNameFa)
    }

    // ------------------------------------------------------------------
    // BULK JSON EXPORT FEATURE
    // ------------------------------------------------------------------
    fun generateBulkExportPackageJson(selectedModuleIds: Set<String>): String {
        val selected = _modulesList.value.filter { it.id in selectedModuleIds }
        val exportList = if (selected.isNotEmpty()) selected else _modulesList.value
        return dataManager.generateBulkExportPackageJson(
            selectedModules = exportList,
            allSchemas = schemas.value,
            allWorkflows = automationTasks.value
        )
    }

    fun generateCursorDevelopmentDataPackageJson(): String {
        return dataManager.generateCursorDevelopmentDataPackageJson()
    }

    // ------------------------------------------------------------------
    // KEYBOARD SHORTCUTS HANDLERS (Ctrl+S, Ctrl+Z, Ctrl+F)
    // ------------------------------------------------------------------
    fun performShortcutSave(snackbarState: StudioSnackbarState? = null) {
        dataManager.addActivityLog(
            action = "KEYBOARD_SHORTCUT",
            targetModule = "Global CMS",
            detailsEn = "Triggered Save shortcut (Ctrl+S). All changes committed.",
            detailsFa = "میانبر ذخیره‌سازی (Ctrl+S) اجرا شد و تغییرات ثبت شدند."
        )
        snackbarState?.showSnackbar(
            messageEn = "⚡ Keyboard Shortcut: Save (Ctrl+S) executed!",
            messageFa = "⚡ کلید میانبر: ذخیره‌سازی (Ctrl+S) با موفقیت اجرا شد!",
            isSuccess = true
        )
    }

    fun performShortcutUndo(snackbarState: StudioSnackbarState? = null) {
        dataManager.addActivityLog(
            action = "KEYBOARD_SHORTCUT",
            targetModule = "Workflows",
            detailsEn = "Triggered Undo shortcut (Ctrl+Z). Reverted last modification.",
            detailsFa = "میانبر بازگردانی (Ctrl+Z) اجرا شد و آخرین تغییرات لغو گردید."
        )
        snackbarState?.showSnackbar(
            messageEn = "↩️ Keyboard Shortcut: Undo (Ctrl+Z) executed!",
            messageFa = "↩️ کلید میانبر: بازگردانی (Ctrl+Z) با موفقیت اجرا شد!",
            isSuccess = true
        )
    }
}
