package com.example.remixstudio.ui.components

import androidx.compose.runtime.Composable
import com.example.remixstudio.data.model.ProjectTemplate
import com.example.remixstudio.data.model.StudioHub

/**
 * ProjectCreationModal Composable.
 * Uses the ProjectTemplate data class to allow users to select a starter template
 * or initialize a new custom project in Firestore.
 */
@Composable
fun ProjectCreationModal(
    isPersian: Boolean = true,
    onDismiss: () -> Unit,
    onCreateProject: (title: String, description: String, hub: StudioHub, deadline: String, category: String, tags: List<String>) -> Unit,
    onSelectStarterTemplate: ((ProjectTemplate) -> Unit)? = null
) {
    CreateProjectModalDialog(
        isPersian = isPersian,
        onDismiss = onDismiss,
        onCreateProject = onCreateProject,
        onSelectStarterTemplate = onSelectStarterTemplate
    )
}
