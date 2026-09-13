package com.example.remixstudio.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.remixstudio.data.model.CreativeProject
import com.example.remixstudio.data.model.ProjectStatus
import com.example.remixstudio.data.model.StudioHub
import com.example.remixstudio.data.project.FirestoreProjectRepository
import com.example.remixstudio.ui.components.StudioSnackbarState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ProjectViewModel manages project documents in Firestore and provides CRUD operations
 * for the CMS and Project Management interfaces using Hilt for dependency injection.
 */
@HiltViewModel
class ProjectViewModel @Inject constructor(
    private val firestoreRepository: FirestoreProjectRepository
) : ViewModel() {

    val projects: StateFlow<List<CreativeProject>> = firestoreRepository.projects

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _selectedProject = MutableStateFlow<CreativeProject?>(null)
    val selectedProject: StateFlow<CreativeProject?> = _selectedProject.asStateFlow()

    init {
        fetchProjects()
    }

    /**
     * Fetches all project documents from Firestore for the given user (or globally).
     */
    fun fetchProjects(userId: String = "") {
        viewModelScope.launch {
            _isLoading.value = true
            firestoreRepository.getAllProjects(userId)
            _isLoading.value = false
        }
    }

    /**
     * Creates a new project document in Firestore.
     */
    fun createProject(
        project: CreativeProject,
        userId: String = "",
        snackbarState: StudioSnackbarState? = null
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = firestoreRepository.createProject(project, userId)
            _isLoading.value = false

            result.onSuccess { created ->
                _selectedProject.value = created
                snackbarState?.showSnackbar(
                    messageEn = "Project '${created.title}' successfully created in Firestore!",
                    messageFa = "پروژه '${created.title}' با موفقیت در فایراستور ایجاد شد!",
                    isSuccess = true
                )
            }.onFailure { error ->
                snackbarState?.showSnackbar(
                    messageEn = "Failed to create project: ${error.message}",
                    messageFa = "خطا در ایجاد پروژه: ${error.message}",
                    isSuccess = false
                )
            }
        }
    }

    /**
     * Updates an existing project document in Firestore.
     */
    fun updateProject(
        project: CreativeProject,
        snackbarState: StudioSnackbarState? = null
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = firestoreRepository.updateProject(project)
            _isLoading.value = false

            result.onSuccess { updated ->
                _selectedProject.value = updated
                snackbarState?.showSnackbar(
                    messageEn = "Project '${updated.title}' updated in Firestore.",
                    messageFa = "پروژه '${updated.title}' در فایراستور بروزرسانی شد.",
                    isSuccess = true
                )
            }.onFailure { error ->
                snackbarState?.showSnackbar(
                    messageEn = "Failed to update project: ${error.message}",
                    messageFa = "خطا در بروزرسانی پروژه: ${error.message}",
                    isSuccess = false
                )
            }
        }
    }

    /**
     * Deletes a project document from Firestore.
     */
    fun deleteProject(
        projectId: String,
        userId: String = "",
        snackbarState: StudioSnackbarState? = null
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = firestoreRepository.deleteProject(projectId, userId)
            _isLoading.value = false

            result.onSuccess {
                if (_selectedProject.value?.id == projectId) {
                    _selectedProject.value = null
                }
                snackbarState?.showSnackbar(
                    messageEn = "Project deleted from Firestore.",
                    messageFa = "پروژه از فایراستور حذف شد.",
                    isSuccess = true
                )
            }.onFailure { error ->
                snackbarState?.showSnackbar(
                    messageEn = "Failed to delete project: ${error.message}",
                    messageFa = "خطا در حذف پروژه: ${error.message}",
                    isSuccess = false
                )
            }
        }
    }

    fun selectProject(project: CreativeProject?) {
        _selectedProject.value = project
    }
}
