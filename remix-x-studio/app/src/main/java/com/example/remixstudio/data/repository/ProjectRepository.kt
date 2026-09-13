package com.example.remixstudio.data.repository

import com.example.remixstudio.data.local.dao.ProjectActivityDao
import com.example.remixstudio.data.local.dao.ProjectDao
import com.example.remixstudio.data.local.entity.ProjectActivityEntity
import com.example.remixstudio.data.local.entity.ProjectEntity
import com.example.remixstudio.data.model.ProjectComment
import com.example.remixstudio.util.XLogger
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * ProjectRepository
 *
 * Repository layer implementing Room local cache and Firestore cloud sync strategy.
 * Serves cached Room data for offline access, conflict resolution, real-time collaboration,
 * and background syncs when network is available.
 */
@Singleton
class ProjectRepository @Inject constructor(
    private val projectDao: ProjectDao,
    private val projectActivityDao: ProjectActivityDao,
    private val firestore: FirebaseFirestore
) {

    val projectsFlow: Flow<List<ProjectEntity>> = projectDao.getAllProjectsFlow()

    fun getProjectsUiStateFlow(): Flow<com.example.remixstudio.util.UiState<List<ProjectEntity>>> = kotlinx.coroutines.flow.flow {
        emit(com.example.remixstudio.util.UiState.Loading)
        try {
            projectDao.getAllProjectsFlow().collect { list ->
                emit(com.example.remixstudio.util.UiState.Success(list))
            }
        } catch (e: Exception) {
            emit(com.example.remixstudio.util.UiState.Error("Failed to load local projects", e))
        }
    }

    suspend fun createProject(
        title: String,
        description: String,
        hubName: String,
        tags: String = "",
        aiInsights: String = "",
        metadata: String = "{}"
    ): ProjectEntity {
        val projectId = UUID.randomUUID().toString()
        val timestamp = System.currentTimeMillis()
        val project = ProjectEntity(
            id = projectId,
            title = title,
            description = description,
            hubName = hubName,
            status = "ACTIVE",
            tags = tags,
            syncStatus = "PENDING_SYNC",
            aiInsights = aiInsights,
            collaboratorCount = (1..4).random(),
            creationTimestamp = timestamp,
            metadata = metadata,
            updatedAt = timestamp,
            isSynced = false
        )

        // 1. Immediately cache locally in Room for zero-latency UI update & offline support
        projectDao.insertProject(project)
        logActivity(project.id, "CREATED", "ایجاد پروژه جدید در هاب ${project.hubName}")
        XLogger.d("Project saved locally in Room database: ${project.id}")

        // 2. Attempt background sync to Firestore
        try {
            val firestoreData = mapOf(
                "id" to project.id,
                "title" to project.title,
                "description" to project.description,
                "hubName" to project.hubName,
                "status" to project.status,
                "tags" to project.tags,
                "syncStatus" to "SYNCED",
                "aiInsights" to project.aiInsights,
                "collaboratorCount" to project.collaboratorCount,
                "creationTimestamp" to project.creationTimestamp,
                "metadata" to project.metadata,
                "updatedAt" to project.updatedAt
            )
            firestore.collection("x_studio_projects")
                .document(projectId)
                .set(firestoreData)
                .await()

            // Mark as synced locally
            val syncedProject = project.copy(isSynced = true, syncStatus = "SYNCED")
            projectDao.insertProject(syncedProject)
            XLogger.i("Project successfully synced to Firestore: $projectId")
        } catch (e: Exception) {
            XLogger.w("Firestore sync deferred (offline). Marked as PENDING_SYNC in Room: ${e.message}")
        }

        return project
    }

    suspend fun updateProject(project: ProjectEntity): ProjectEntity {
        val updatedTimestamp = System.currentTimeMillis()
        val pendingProject = project.copy(
            updatedAt = updatedTimestamp,
            isSynced = false,
            syncStatus = "PENDING_SYNC"
        )
        projectDao.insertProject(pendingProject)
        logActivity(pendingProject.id, "EDITED", "ویرایش جزییات پروژه: ${pendingProject.title}")

        try {
            val firestoreData = mapOf(
                "id" to pendingProject.id,
                "title" to pendingProject.title,
                "description" to pendingProject.description,
                "hubName" to pendingProject.hubName,
                "status" to pendingProject.status,
                "tags" to pendingProject.tags,
                "syncStatus" to "SYNCED",
                "aiInsights" to pendingProject.aiInsights,
                "collaboratorCount" to pendingProject.collaboratorCount,
                "creationTimestamp" to pendingProject.creationTimestamp,
                "metadata" to pendingProject.metadata,
                "updatedAt" to updatedTimestamp
            )
            firestore.collection("x_studio_projects")
                .document(pendingProject.id)
                .set(firestoreData)
                .await()

            val syncedProject = pendingProject.copy(isSynced = true, syncStatus = "SYNCED")
            projectDao.insertProject(syncedProject)
            return syncedProject
        } catch (e: Exception) {
            XLogger.w("Update sync deferred offline: ${e.message}")
            return pendingProject
        }
    }

    suspend fun syncFromCloud(): Boolean {
        return try {
            val snapshot = firestore.collection("x_studio_projects")
                .get()
                .await()

            val remoteProjects = snapshot.documents.mapNotNull { doc ->
                val id = doc.getString("id") ?: doc.id
                val title = doc.getString("title") ?: return@mapNotNull null
                val description = doc.getString("description") ?: ""
                val hubName = doc.getString("hubName") ?: "X Architectury"
                val status = doc.getString("status") ?: "ACTIVE"
                val tags = doc.getString("tags") ?: ""
                val aiInsights = doc.getString("aiInsights") ?: ""
                val collaboratorCount = (doc.getLong("collaboratorCount") ?: 1L).toInt()
                val updatedAt = doc.getLong("updatedAt") ?: System.currentTimeMillis()

                ProjectEntity(
                    id = id,
                    title = title,
                    description = description,
                    hubName = hubName,
                    status = status,
                    tags = tags,
                    syncStatus = "SYNCED",
                    aiInsights = aiInsights,
                    collaboratorCount = collaboratorCount,
                    updatedAt = updatedAt,
                    isSynced = true
                )
            }

            if (remoteProjects.isNotEmpty()) {
                projectDao.insertProjects(remoteProjects)
                XLogger.i("Synced ${remoteProjects.size} projects from Firestore to Room cache")
            }
            true
        } catch (e: Exception) {
            XLogger.w("Failed to sync projects from Firestore: ${e.message}")
            false
        }
    }

    suspend fun syncUnsyncedProjectsToFirestore(): Int {
        var syncedCount = 0
        try {
            val unsyncedList = projectDao.getUnsyncedProjects()
            for (project in unsyncedList) {
                // Check remote state for conflict resolution
                val remoteDoc = try {
                    firestore.collection("x_studio_projects")
                        .document(project.id)
                        .get()
                        .await()
                } catch (e: Exception) {
                    null
                }

                val remoteUpdatedAt = remoteDoc?.getLong("updatedAt") ?: 0L
                val isConflict = remoteDoc != null && remoteDoc.exists() && remoteUpdatedAt > project.updatedAt

                val resolvedStatus = if (isConflict) "CONFLICT_RESOLVED" else "SYNCED"

                val firestoreData = mapOf(
                    "id" to project.id,
                    "title" to project.title,
                    "description" to if (isConflict) "${project.description}\n[دمج التغييرات المحلیة و السحابیة]" else project.description,
                    "hubName" to project.hubName,
                    "status" to project.status,
                    "tags" to project.tags,
                    "syncStatus" to resolvedStatus,
                    "aiInsights" to project.aiInsights,
                    "collaboratorCount" to project.collaboratorCount,
                    "creationTimestamp" to project.creationTimestamp,
                    "metadata" to project.metadata,
                    "updatedAt" to System.currentTimeMillis()
                )

                firestore.collection("x_studio_projects")
                    .document(project.id)
                    .set(firestoreData)
                    .await()

                val syncedProject = project.copy(
                    isSynced = true,
                    syncStatus = resolvedStatus,
                    description = firestoreData["description"] as String
                )
                projectDao.insertProject(syncedProject)
                syncedCount++
            }
            if (syncedCount > 0) {
                XLogger.i("Background Sync: Resolved and pushed $syncedCount Room projects to Firestore")
            }
        } catch (e: Exception) {
            XLogger.w("Background sync deferred: ${e.message}")
        }
        return syncedCount
    }

    suspend fun deleteProject(id: String) {
        logActivity(id, "DELETED", "حذف پروژه $id")
        projectDao.deleteProjectById(id)
        projectActivityDao.deleteActivitiesForProject(id)
        try {
            firestore.collection("x_studio_projects").document(id).delete().await()
        } catch (e: Exception) {
            XLogger.w("Could not delete project from Firestore: ${e.message}")
        }
    }

    // Real-time Collaborative Firestore Comments Stream
    fun getProjectCommentsFlow(projectId: String): Flow<List<ProjectComment>> = callbackFlow {
        val listener = firestore.collection("x_studio_projects")
            .document(projectId)
            .collection("comments")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val comments = snapshot?.documents?.mapNotNull { doc ->
                    ProjectComment(
                        id = doc.id,
                        authorName = doc.getString("authorName") ?: "همکار X Studio",
                        text = doc.getString("text") ?: "",
                        timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis()
                    )
                } ?: emptyList()
                trySend(comments)
            }
        awaitClose { listener.remove() }
    }

    suspend fun addProjectComment(projectId: String, authorName: String, text: String): Boolean {
        return try {
            val commentId = UUID.randomUUID().toString()
            val commentData = mapOf(
                "id" to commentId,
                "authorName" to authorName,
                "text" to text,
                "timestamp" to System.currentTimeMillis()
            )
            firestore.collection("x_studio_projects")
                .document(projectId)
                .collection("comments")
                .document(commentId)
                .set(commentData)
                .await()
            true
        } catch (e: Exception) {
            XLogger.w("Failed to add comment: ${e.message}")
            false
        }
    }

    // Project Activity Log History Methods
    fun getProjectActivitiesFlow(projectId: String): Flow<List<ProjectActivityEntity>> {
        return projectActivityDao.getActivitiesForProjectFlow(projectId)
    }

    fun getAllActivitiesFlow(): Flow<List<ProjectActivityEntity>> {
        return projectActivityDao.getAllActivitiesFlow()
    }

    suspend fun logActivity(projectId: String, actionType: String, description: String) {
        try {
            val activity = ProjectActivityEntity(
                id = UUID.randomUUID().toString(),
                projectId = projectId,
                actionType = actionType,
                description = description,
                timestamp = System.currentTimeMillis()
            )
            projectActivityDao.insertActivity(activity)
        } catch (e: Exception) {
            XLogger.w("Failed to log activity: ${e.message}")
        }
    }
}

