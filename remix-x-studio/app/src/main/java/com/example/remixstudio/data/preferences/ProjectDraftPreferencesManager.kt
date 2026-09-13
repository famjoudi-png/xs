package com.example.remixstudio.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.draftDataStore: DataStore<Preferences> by preferencesDataStore(name = "x_studio_project_draft_prefs")

data class ProjectDraft(
    val title: String = "",
    val description: String = "",
    val status: String = "DRAFT",
    val tags: List<String> = emptyList()
)

data class EditorProjectDraft(
    val projectId: String = "",
    val title: String = "",
    val description: String = "",
    val content: String = "",
    val hub: String = "X_CREATIVE",
    val status: String = "DRAFT",
    val tags: List<String> = emptyList(),
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * ProjectDraftPreferencesManager
 *
 * Auto-saves and retrieves draft content for AddProjectDialog and Editor Screen using Jetpack DataStore.
 */
class ProjectDraftPreferencesManager(private val context: Context) {

    companion object {
        val KEY_DRAFT_TITLE = stringPreferencesKey("draft_project_title")
        val KEY_DRAFT_DESCRIPTION = stringPreferencesKey("draft_project_description")
        val KEY_DRAFT_STATUS = stringPreferencesKey("draft_project_status")
        val KEY_DRAFT_TAGS = stringPreferencesKey("draft_project_tags")
    }

    val draftFlow: Flow<ProjectDraft> = context.draftDataStore.data.map { prefs ->
        val title = prefs[KEY_DRAFT_TITLE] ?: ""
        val description = prefs[KEY_DRAFT_DESCRIPTION] ?: ""
        val status = prefs[KEY_DRAFT_STATUS] ?: "DRAFT"
        val tagsString = prefs[KEY_DRAFT_TAGS] ?: ""
        val tags = if (tagsString.isBlank()) emptyList() else tagsString.split(",")

        ProjectDraft(
            title = title,
            description = description,
            status = status,
            tags = tags
        )
    }

    suspend fun saveDraft(title: String, description: String, status: String, tags: List<String>) {
        context.draftDataStore.edit { prefs ->
            prefs[KEY_DRAFT_TITLE] = title
            prefs[KEY_DRAFT_DESCRIPTION] = description
            prefs[KEY_DRAFT_STATUS] = status
            prefs[KEY_DRAFT_TAGS] = tags.joinToString(",")
        }
    }

    suspend fun clearDraft() {
        context.draftDataStore.edit { prefs ->
            prefs.remove(KEY_DRAFT_TITLE)
            prefs.remove(KEY_DRAFT_DESCRIPTION)
            prefs.remove(KEY_DRAFT_STATUS)
            prefs.remove(KEY_DRAFT_TAGS)
        }
    }

    fun getEditorDraftFlow(projectId: String): Flow<EditorProjectDraft?> = context.draftDataStore.data.map { prefs ->
        val savedId = prefs[stringPreferencesKey("editor_draft_project_id_$projectId")] ?: ""
        if (savedId != projectId) return@map null

        EditorProjectDraft(
            projectId = savedId,
            title = prefs[stringPreferencesKey("editor_draft_title_$projectId")] ?: "",
            description = prefs[stringPreferencesKey("editor_draft_description_$projectId")] ?: "",
            content = prefs[stringPreferencesKey("editor_draft_content_$projectId")] ?: "",
            hub = prefs[stringPreferencesKey("editor_draft_hub_$projectId")] ?: "X_CREATIVE",
            status = prefs[stringPreferencesKey("editor_draft_status_$projectId")] ?: "DRAFT",
            tags = prefs[stringPreferencesKey("editor_draft_tags_$projectId")]?.split(",")?.filter { it.isNotBlank() } ?: emptyList(),
            timestamp = prefs[androidx.datastore.preferences.core.longPreferencesKey("editor_draft_timestamp_$projectId")] ?: 0L
        )
    }

    suspend fun saveEditorDraft(
        projectId: String,
        title: String,
        description: String,
        content: String,
        hub: String,
        status: String,
        tags: List<String>
    ) {
        if (projectId.isBlank()) return
        context.draftDataStore.edit { prefs ->
            prefs[stringPreferencesKey("editor_draft_project_id_$projectId")] = projectId
            prefs[stringPreferencesKey("editor_draft_title_$projectId")] = title
            prefs[stringPreferencesKey("editor_draft_description_$projectId")] = description
            prefs[stringPreferencesKey("editor_draft_content_$projectId")] = content
            prefs[stringPreferencesKey("editor_draft_hub_$projectId")] = hub
            prefs[stringPreferencesKey("editor_draft_status_$projectId")] = status
            prefs[stringPreferencesKey("editor_draft_tags_$projectId")] = tags.joinToString(",")
            prefs[androidx.datastore.preferences.core.longPreferencesKey("editor_draft_timestamp_$projectId")] = System.currentTimeMillis()
        }
    }

    suspend fun clearEditorDraft(projectId: String) {
        if (projectId.isBlank()) return
        context.draftDataStore.edit { prefs ->
            prefs.remove(stringPreferencesKey("editor_draft_project_id_$projectId"))
            prefs.remove(stringPreferencesKey("editor_draft_title_$projectId"))
            prefs.remove(stringPreferencesKey("editor_draft_description_$projectId"))
            prefs.remove(stringPreferencesKey("editor_draft_content_$projectId"))
            prefs.remove(stringPreferencesKey("editor_draft_hub_$projectId"))
            prefs.remove(stringPreferencesKey("editor_draft_status_$projectId"))
            prefs.remove(stringPreferencesKey("editor_draft_tags_$projectId"))
            prefs.remove(androidx.datastore.preferences.core.longPreferencesKey("editor_draft_timestamp_$projectId"))
        }
    }
}
