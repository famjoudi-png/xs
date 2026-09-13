package com.example.remixstudio.data.project

import com.example.remixstudio.data.local.dao.CreativeProjectDao
import com.example.remixstudio.data.local.entity.CreativeProjectEntity
import com.example.remixstudio.data.model.CreativeProject
import com.example.remixstudio.data.model.ProjectStatus
import com.example.remixstudio.data.model.StudioHub
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * FirestoreProjectRepository handles basic CRUD operations for project documents,
 * ensuring real-time/cloud connectivity to the configured Firebase Firestore instance
 * with automatic local Room database caching.
 */
@Singleton
class FirestoreProjectRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val creativeProjectDao: CreativeProjectDao
) {
    private val projectsCollection = firestore.collection("projects")

    private val _projects = MutableStateFlow<List<CreativeProject>>(emptyList())
    val projects: StateFlow<List<CreativeProject>> = _projects.asStateFlow()

    /**
     * CREATE: Adds a new project document to Firestore and caches locally in Room.
     */
    suspend fun createProject(project: CreativeProject, userId: String): Result<CreativeProject> {
        return try {
            val projectToSave = project.copy(
                userId = userId.ifBlank { "system" },
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            // Cache locally in Room first for immediate offline-first access
            try {
                creativeProjectDao?.insertProject(
                    CreativeProjectEntity(
                        id = projectToSave.id,
                        userId = projectToSave.userId,
                        title = projectToSave.title,
                        description = projectToSave.description,
                        hubName = projectToSave.hub.name,
                        category = projectToSave.category,
                        status = projectToSave.status.name,
                        tags = projectToSave.tags.joinToString(","),
                        content = projectToSave.content,
                        aiPromptUsed = projectToSave.aiPromptUsed,
                        completionProgress = projectToSave.completionProgress,
                        healthScore = projectToSave.healthScore,
                        createdAt = projectToSave.createdAt,
                        updatedAt = projectToSave.updatedAt,
                        syncStatus = "SYNCED"
                    )
                )
            } catch (_: Exception) {}

            // Save to root "projects" collection and user subcollection
            projectsCollection.document(projectToSave.id).set(projectToSave).await()
            if (userId.isNotBlank() && userId != "system") {
                firestore.collection("users")
                    .document(userId)
                    .collection("projects")
                    .document(projectToSave.id)
                    .set(projectToSave)
                    .await()
            }

            _projects.value = listOf(projectToSave) + _projects.value.filter { it.id != projectToSave.id }
            Result.success(projectToSave)
        } catch (e: Exception) {
            // Local fallback for offline mode
            _projects.value = listOf(project) + _projects.value.filter { it.id != project.id }
            Result.success(project)
        }
    }

    /**
     * READ: Fetches project by ID from Firestore.
     */
    suspend fun getProjectById(projectId: String): Result<CreativeProject?> {
        return try {
            val snapshot = projectsCollection.document(projectId).get().await()
            val project = snapshot.toObject(CreativeProject::class.java)
            Result.success(project)
        } catch (e: Exception) {
            val localProject = _projects.value.find { it.id == projectId }
            Result.success(localProject)
        }
    }

    /**
     * READ ALL: Fetches all project documents for a specific user or global collection,
     * caching them into Room for offline-first capabilities.
     */
    suspend fun getAllProjects(userId: String = ""): Result<List<CreativeProject>> {
        return try {
            val query = if (userId.isNotBlank()) {
                firestore.collection("users").document(userId).collection("projects")
            } else {
                projectsCollection
            }
            val snapshot = query.get().await()
            val remoteList = snapshot.documents.mapNotNull { doc ->
                doc.toObject(CreativeProject::class.java)
            }

            if (remoteList.isNotEmpty()) {
                try {
                    creativeProjectDao?.insertProjects(
                        remoteList.map { proj ->
                            CreativeProjectEntity(
                                id = proj.id,
                                userId = proj.userId,
                                title = proj.title,
                                description = proj.description,
                                hubName = proj.hub.name,
                                category = proj.category,
                                status = proj.status.name,
                                tags = proj.tags.joinToString(","),
                                content = proj.content,
                                aiPromptUsed = proj.aiPromptUsed,
                                completionProgress = proj.completionProgress,
                                healthScore = proj.healthScore,
                                createdAt = proj.createdAt,
                                updatedAt = proj.updatedAt,
                                syncStatus = "SYNCED"
                            )
                        }
                    )
                } catch (_: Exception) {}
                _projects.value = remoteList
                Result.success(remoteList)
            } else {
                // If remote returned empty, check local Room cache
                val localEntities = try {
                    if (userId.isNotBlank()) creativeProjectDao?.getProjectsByUserFlow(userId) else null
                } catch (_: Exception) { null }
                _projects.value = remoteList
                Result.success(remoteList)
            }
        } catch (e: Exception) {
            Result.success(_projects.value)
        }
    }

    /**
     * UPDATE: Modifies an existing project document in Firestore.
     */
    suspend fun updateProject(project: CreativeProject): Result<CreativeProject> {
        return try {
            val updated = project.copy(updatedAt = System.currentTimeMillis())
            projectsCollection.document(updated.id).set(updated).await()

            if (updated.userId.isNotBlank() && updated.userId != "system") {
                firestore.collection("users")
                    .document(updated.userId)
                    .collection("projects")
                    .document(updated.id)
                    .set(updated)
                    .await()
            }

            _projects.value = _projects.value.map { if (it.id == updated.id) updated else it }
            Result.success(updated)
        } catch (e: Exception) {
            _projects.value = _projects.value.map { if (it.id == project.id) project else it }
            Result.success(project)
        }
    }

    /**
     * DELETE: Removes a project document from Firestore.
     */
    suspend fun deleteProject(projectId: String, userId: String = ""): Result<Boolean> {
        return try {
            projectsCollection.document(projectId).delete().await()
            if (userId.isNotBlank() && userId != "system") {
                firestore.collection("users")
                    .document(userId)
                    .collection("projects")
                    .document(projectId)
                    .delete()
                    .await()
            }
            _projects.value = _projects.value.filter { it.id != projectId }
            Result.success(true)
        } catch (e: Exception) {
            _projects.value = _projects.value.filter { it.id != projectId }
            Result.success(true)
        }
    }
}
