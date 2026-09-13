package com.example.remixstudio.data.repository

import com.example.remixstudio.data.cms.CmsDataManager
import com.example.remixstudio.data.model.*
import kotlinx.coroutines.flow.StateFlow

/**
 * CmsRepository Interface
 *
 * Clean Architecture repository layer isolating CMS data management,
 * JSON schemas, automation workflows, and Cursor development export utilities.
 */
interface CmsRepository {
    val schemas: StateFlow<List<CmsDataModelSchema>>
    val contentItems: StateFlow<List<CmsContentItem>>
    val automationTasks: StateFlow<List<CmsAutomationTask>>
    val activityLogs: StateFlow<List<CmsContentActivityLog>>
    val teamPermissions: StateFlow<List<CmsTeamMemberPermission>>
    val templatePresets: StateFlow<List<CmsTemplatePreset>>
    val activeCollaborators: StateFlow<List<CmsCollaborativeUserPresence>>

    fun createSchema(
        slug: String,
        nameEn: String,
        nameFa: String,
        descEn: String,
        descFa: String,
        hubCategory: String,
        fields: List<CmsFieldDefinition>
    ): CmsDataModelSchema

    fun updateSchema(schema: CmsDataModelSchema)
    fun deleteSchema(id: String)

    fun createAutomationTask(
        taskNameEn: String,
        taskNameFa: String,
        triggerType: TaskTriggerType,
        actionType: TaskActionType,
        targetCollectionSlug: String = "all",
        scheduleIntervalMinutes: Long = 30
    ): CmsAutomationTask

    suspend fun executeAutomationTask(taskId: String): Boolean

    fun logActivity(
        action: String,
        targetModule: String,
        detailsEn: String,
        detailsFa: String
    )

    fun exportSchemasToJson(): String
    fun generateCursorDevelopmentDataPackageJson(): String
}

/**
 * CmsRepositoryImpl
 *
 * Implementation of [CmsRepository] wrapping [CmsDataManager] for decoupled execution.
 */
class CmsRepositoryImpl(
    private val dataManager: CmsDataManager = CmsDataManager.getInstance()
) : CmsRepository {

    override val schemas: StateFlow<List<CmsDataModelSchema>> = dataManager.schemas
    override val contentItems: StateFlow<List<CmsContentItem>> = dataManager.contentItems
    override val automationTasks: StateFlow<List<CmsAutomationTask>> = dataManager.automationTasks
    override val activityLogs: StateFlow<List<CmsContentActivityLog>> = dataManager.activityLogs
    override val teamPermissions: StateFlow<List<CmsTeamMemberPermission>> = dataManager.teamPermissions
    override val templatePresets: StateFlow<List<CmsTemplatePreset>> = dataManager.templatePresets
    override val activeCollaborators: StateFlow<List<CmsCollaborativeUserPresence>> = dataManager.activeCollaborators

    override fun createSchema(
        slug: String,
        nameEn: String,
        nameFa: String,
        descEn: String,
        descFa: String,
        hubCategory: String,
        fields: List<CmsFieldDefinition>
    ): CmsDataModelSchema {
        return dataManager.createSchema(slug, nameEn, nameFa, descEn, descFa, hubCategory, fields)
    }

    override fun updateSchema(schema: CmsDataModelSchema) {
        dataManager.updateSchema(schema)
    }

    override fun deleteSchema(id: String) {
        dataManager.deleteSchema(id)
    }

    override fun createAutomationTask(
        taskNameEn: String,
        taskNameFa: String,
        triggerType: TaskTriggerType,
        actionType: TaskActionType,
        targetCollectionSlug: String,
        scheduleIntervalMinutes: Long
    ): CmsAutomationTask {
        return dataManager.createAutomationTask(
            taskNameEn, taskNameFa, triggerType, actionType, targetCollectionSlug, scheduleIntervalMinutes
        )
    }

    override suspend fun executeAutomationTask(taskId: String): Boolean {
        return dataManager.runAutomationTaskNow(taskId)
    }

    override fun logActivity(
        action: String,
        targetModule: String,
        detailsEn: String,
        detailsFa: String
    ) {
        dataManager.addActivityLog(
            action = action,
            targetModule = targetModule,
            detailsEn = detailsEn,
            detailsFa = detailsFa
        )
    }

    override fun exportSchemasToJson(): String {
        return dataManager.exportCmsDatabaseBackupJson()
    }

    override fun generateCursorDevelopmentDataPackageJson(): String {
        return dataManager.generateCursorDevelopmentDataPackageJson()
    }
}
