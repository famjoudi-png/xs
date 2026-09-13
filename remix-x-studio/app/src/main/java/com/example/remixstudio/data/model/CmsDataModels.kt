package com.example.remixstudio.data.model

import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Data types supported by X Studio Custom CMS Fields.
 */
enum class CmsFieldType(val labelEn: String, val labelFa: String) {
    STRING("Short Text", "متن کوتاه"),
    MARKDOWN("Long Text / Markdown", "متن بلند / مارک‌داون"),
    NUMBER("Numeric", "عددی"),
    BOOLEAN("Boolean Switch", "کلید دوحالته (بله/خیر)"),
    IMAGE_URL("Image URL / Asset", "آدرس تصویر / فایل"),
    DATE("Date / Timestamp", "تاریخ / زمان"),
    SELECT("Single Select", "انتخاب تک‌گزینه‌ای"),
    JSON("Structured JSON", "ساختار JSON")
}

/**
 * Field Definition for Dynamic CMS Schemas.
 */
data class CmsFieldDefinition(
    val fieldKey: String,
    val labelEn: String,
    val labelFa: String,
    val type: CmsFieldType = CmsFieldType.STRING,
    val isRequired: Boolean = false,
    val defaultValue: String = "",
    val optionsList: List<String> = emptyList() // For SELECT field types
)

/**
 * Dynamic CMS Data Model Schema Definition.
 * Allows creating custom CMS collections like "Blog Articles", "Video Blueprints", "Client Testimonials", etc.
 */
data class CmsDataModelSchema(
    val id: String,
    val collectionSlug: String,
    val nameEn: String,
    val nameFa: String,
    val descriptionEn: String,
    val descriptionFa: String,
    val hubCategory: String = "X Digital",
    val fields: List<CmsFieldDefinition> = emptyList(),
    val isSystemCore: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val itemCount: Int = 0
)

/**
 * Generic Dynamic Content Item adhering to a CmsDataModelSchema.
 */
data class CmsContentItem(
    val id: String,
    val schemaId: String,
    val collectionSlug: String,
    val titleEn: String,
    val titleFa: String,
    val status: String = "PUBLISHED", // DRAFT, PUBLISHED, ARCHIVED
    val fieldData: Map<String, String> = emptyMap(), // fieldKey -> stringified value
    val author: String = "Chief Admin",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Trigger Types for CMS Automation Tasks.
 */
enum class TaskTriggerType(val labelEn: String, val labelFa: String) {
    ON_CONTENT_CREATE("On Content Created", "هنگام ایجاد محتوای جدید"),
    ON_CONTENT_PUBLISH("On Content Published", "هنگام انتشار محتوا"),
    SCHEDULED_CRON("Scheduled Interval / Cron", "زمان‌بندی دوره‌ای / کرون"),
    ON_KPI_THRESHOLD("On KPI Threshold Breach", "هنگام عبور از آستانه KPI"),
    ON_LEAD_INTAKE("On Phase 0 Lead Intake", "هنگام دریافت لید جدید")
}

/**
 * Action Types executed by CMS Automation Tasks.
 */
enum class TaskActionType(val labelEn: String, val labelFa: String) {
    AUTO_SEO_GENERATE("Auto-Generate SEO & OG Meta (Gemini AI)", "تولید خودکار سئو و متاداده با Gemini"),
    AI_PERSIAN_TRANSLATION("AI Bilingual Persian Translation", "ترجمه و بومی‌سازی هوشمند فارسی"),
    NOTIFY_ADMIN_FCM("Send FCM Admin Alert", "ارسال هشدار پیامکی/نوتیفیکیشن FCM"),
    AUTO_EXPIRE_SCHEDULED("Expire/Archive Scheduled Items", "آرشیو و انقضای خودکار محتوای زمان‌بندی شده"),
    DATABASE_BACKUP_EXPORT("Database JSON Backup Export", "تهیه خروجی پشتیبان JSON از دیتابیس"),
    WEBHOOK_DISPATCH("Dispatch Production Webhook", "ارسال وب‌هوک به سرور تولید")
}

/**
 * CMS Automation Task Status.
 */
enum class CmsTaskStatus(val labelEn: String, val labelFa: String) {
    ACTIVE("Active / Running", "فعال / در حال اجرا"),
    PAUSED("Paused", "متوقف شده"),
    FAILED("Failed", "خطا در اجرا"),
    COMPLETED("Completed", "تکمیل شده")
}

/**
 * Execution Log Entry for Automation Workflows.
 */
data class TaskExecutionLog(
    val id: String,
    val taskId: String,
    val taskName: String,
    val timestamp: String,
    val status: CmsTaskStatus,
    val detailsEn: String,
    val detailsFa: String,
    val affectedCollection: String = ""
)

/**
 * CMS Automation Task Model.
 */
data class CmsAutomationTask(
    val id: String,
    val taskNameEn: String,
    val taskNameFa: String,
    val triggerType: TaskTriggerType,
    val actionType: TaskActionType,
    val targetCollectionSlug: String = "all",
    val status: CmsTaskStatus = CmsTaskStatus.ACTIVE,
    val scheduleIntervalMinutes: Long = 60,
    val lastExecutedTime: String = "Never",
    val executionCount: Int = 0,
    val parameters: Map<String, String> = emptyMap(),
    val isAutoRetryEnabled: Boolean = true
)

/**
 * Standard CMS entities.
 */
data class CmsClientLogo(
    val id: String,
    var nameEn: String,
    var nameFa: String,
    var industry: String,
    var websiteUrl: String = "https://xstudio.ai",
    var isActive: Boolean = true
)

data class CmsTeamMember(
    val id: String,
    var nameFa: String,
    var nameEn: String,
    var roleFa: String,
    var roleEn: String,
    var hub: String,
    var bioFa: String,
    var isActive: Boolean = true
)

data class CmsPackage(
    val id: String,
    var nameFa: String,
    var nameEn: String,
    var priceFa: String,
    var priceEn: String,
    var featuresFa: String,
    var isPopular: Boolean = false
)

data class CmsCaseStudy(
    val id: String,
    var titleFa: String,
    var titleEn: String,
    var clientName: String,
    var resultMetric: String,
    var isFeatured: Boolean = true
)

data class CmsFaqItem(
    val id: String,
    var questionFa: String,
    var questionEn: String,
    var answerFa: String,
    var answerEn: String,
    var isPublished: Boolean
)

data class CmsHomepageModule(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val icon: ImageVector,
    var isEnabled: Boolean
)

data class CmsModuleSnapshot(
    val versionId: String,
    val timestamp: String,
    val modifiedBy: String,
    val summary: String,
    val titleFa: String,
    val titleEn: String,
    val isEnabled: Boolean
)

data class CmsAuditLog(
    val id: String,
    val timestamp: String,
    val adminName: String,
    val actionType: String,
    val targetCollection: String,
    val details: String
)

data class KpiAlertNotification(
    val id: String,
    val timestamp: String,
    val metricName: String,
    val thresholdValue: String,
    val currentValue: String,
    val severity: String,
    val isDispatchedViaFcm: Boolean
)

/**
 * Granular Team Permissions & Roles.
 */
enum class CmsUserRole(val labelEn: String, val labelFa: String) {
    ADMIN("Admin (Full Access)", "مدیر کل (دسترسی کامل)"),
    EDITOR("Editor (Content & Schemas)", "ویرایشگر (محتوا و اسکیما)"),
    VIEWER("Viewer (Read-Only)", "بیننده (فقط مشاهده)")
}

data class CmsTeamMemberPermission(
    val id: String,
    val nameEn: String,
    val nameFa: String,
    val email: String,
    val globalRole: CmsUserRole = CmsUserRole.EDITOR,
    val modulePermissions: Map<String, CmsUserRole> = emptyMap() // moduleId -> role
)

/**
 * Template Gallery Preset for CMS Data Structures & Workflows.
 */
data class CmsTemplatePreset(
    val id: String,
    val nameEn: String,
    val nameFa: String,
    val descriptionEn: String,
    val descriptionFa: String,
    val category: String,
    val schemaPreset: CmsDataModelSchema,
    val tags: List<String> = emptyList()
)

/**
 * Detailed Activity Log for CMS Content & Module changes.
 */
data class CmsContentActivityLog(
    val id: String,
    val timestamp: String,
    val userId: String,
    val userName: String,
    val action: String, // CREATE, UPDATE, ARCHIVE, BATCH_UPDATE, DUPLICATE
    val targetModule: String,
    val detailsEn: String,
    val detailsFa: String
)

/**
 * Real-time Collaborative Workspace User Presence (Firestore Realtime updates).
 */
data class CmsCollaborativeUserPresence(
    val userId: String,
    val userName: String,
    val userRole: CmsUserRole = CmsUserRole.EDITOR,
    val editingModuleId: String,
    val moduleNameEn: String,
    val moduleNameFa: String,
    val avatarColorHex: String = "#00F2FE",
    val lastActiveTimestamp: String = "Just Now",
    val isFirestoreConnected: Boolean = true
)

/**
 * Interactive Overlay Tutorial Step definition for onboarding.
 */
data class CmsTutorialStep(
    val stepIndex: Int,
    val titleFa: String,
    val titleEn: String,
    val descriptionFa: String,
    val descriptionEn: String,
    val targetTab: Int, // Tab index in CMS manager
    val highlightTargetTag: String
)

/**
 * Bulk CMS Export Package structure for downloading unified JSON bundle.
 */
data class CmsHomepageModuleExport(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val isEnabled: Boolean,
    val associatedWorkflowIds: List<String> = emptyList()
)

data class CmsExportPackage(
    val exportTimestamp: String,
    val exportedBy: String,
    val appVersion: String = "X Studio OS 1.0",
    val selectedModules: List<CmsHomepageModuleExport>,
    val schemas: List<CmsDataModelSchema> = emptyList(),
    val workflows: List<CmsAutomationTask> = emptyList()
)
