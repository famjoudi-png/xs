package com.example.remixstudio.data.repository

import com.example.remixstudio.data.local.dao.DraftDao
import com.example.remixstudio.data.local.entity.DraftEntity
import com.example.remixstudio.data.model.CreativeProject
import com.example.remixstudio.data.model.ProjectStatus
import com.example.remixstudio.data.model.StudioHub
import com.example.remixstudio.util.XLogger
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * DraftRepository
 *
 * Repository for managing offline creative drafts in Room DB and synchronizing
 * them with Firebase Firestore when network connectivity is established.
 */
@Singleton
class DraftRepository @Inject constructor(
    private val draftDao: DraftDao,
    private val firestore: FirebaseFirestore
) {
    val allDrafts: Flow<List<DraftEntity>> = draftDao.getAllDraftsFlow()
    val unsyncedDrafts: Flow<List<DraftEntity>> = draftDao.getUnsyncedDraftsFlow()
    val unsyncedCount: Flow<Int> = draftDao.getUnsyncedDraftCountFlow()

    fun getDraftsByUser(userId: String): Flow<List<DraftEntity>> {
        return draftDao.getDraftsByUserIdFlow(userId)
    }

    suspend fun getDraftById(id: String): DraftEntity? = withContext(Dispatchers.IO) {
        draftDao.getDraftById(id)
    }

    suspend fun saveDraft(draft: DraftEntity) = withContext(Dispatchers.IO) {
        draftDao.insertDraft(draft.copy(updatedAt = System.currentTimeMillis()))
        XLogger.d("Draft saved to Room: ${draft.id} - ${draft.title}")
    }

    suspend fun deleteDraft(id: String) = withContext(Dispatchers.IO) {
        draftDao.deleteDraftById(id)
        XLogger.d("Draft deleted from Room: $id")
    }

    /**
     * Synchronizes a specific draft from local Room to Firebase Firestore.
     */
    suspend fun syncSingleDraftToFirestore(draftId: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val draft = draftDao.getDraftById(draftId)
                ?: return@withContext Result.failure(Exception("Draft not found: $draftId"))

            val projectMap = hashMapOf(
                "id" to draft.id,
                "userId" to draft.userId,
                "title" to draft.title,
                "description" to draft.description,
                "hub" to draft.hubName,
                "category" to draft.category,
                "status" to ProjectStatus.DRAFT.name,
                "content" to draft.content,
                "aiPrompt" to draft.aiPromptUsed,
                "tags" to draft.tags.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                "createdAt" to draft.createdAt,
                "updatedAt" to System.currentTimeMillis(),
                "syncStatus" to "SYNCED"
            )

            firestore.collection("creative_projects")
                .document(draft.id)
                .set(projectMap, SetOptions.merge())
                .await()

            draftDao.markDraftAsSynced(draft.id)
            XLogger.i("Draft synced to Firestore successfully: ${draft.id}")
            Result.success(true)
        } catch (e: Exception) {
            XLogger.e("Failed to sync draft $draftId to Firestore: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Synchronizes all unsynced local drafts to Firebase Firestore.
     */
    suspend fun syncAllUnsyncedDrafts(): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val unsyncedList = draftDao.getUnsyncedDrafts()
            var successCount = 0

            for (draft in unsyncedList) {
                try {
                    val projectMap = hashMapOf(
                        "id" to draft.id,
                        "userId" to draft.userId,
                        "title" to draft.title,
                        "description" to draft.description,
                        "hub" to draft.hubName,
                        "category" to draft.category,
                        "status" to ProjectStatus.DRAFT.name,
                        "content" to draft.content,
                        "aiPrompt" to draft.aiPromptUsed,
                        "tags" to draft.tags.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                        "createdAt" to draft.createdAt,
                        "updatedAt" to System.currentTimeMillis(),
                        "syncStatus" to "SYNCED"
                    )

                    firestore.collection("creative_projects")
                        .document(draft.id)
                        .set(projectMap, SetOptions.merge())
                        .await()

                    draftDao.markDraftAsSynced(draft.id)
                    successCount++
                } catch (e: Exception) {
                    XLogger.w("Failed syncing individual draft ${draft.id}: ${e.message}")
                }
            }

            XLogger.i("Synced $successCount out of ${unsyncedList.size} drafts to Firestore")
            Result.success(successCount)
        } catch (e: Exception) {
            XLogger.e("Batch draft sync failed: ${e.message}")
            Result.failure(e)
        }
    }
}
