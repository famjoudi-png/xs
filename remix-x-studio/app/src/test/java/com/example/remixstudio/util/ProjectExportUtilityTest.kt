package com.example.remixstudio.util

import com.example.remixstudio.data.model.CreativeProject
import com.example.remixstudio.data.model.ProjectMilestone
import com.example.remixstudio.data.model.StudioHub
import org.junit.Assert.assertTrue
import org.junit.Test

class ProjectExportUtilityTest {

    @Test
    fun `generateFormattedProjectJson includes required system headers and project metadata`() {
        val sampleProject = CreativeProject(
            id = "PRJ-EXPORT-001",
            title = "X Studio Cinema Test",
            description = "Cinematic AI video production with RTL support",
            hub = StudioHub.X_PRODUCTION,
            tags = listOf("Cinematic", "AI", "Persian"),
            content = "Detailed script for scene 1 with \"quoted\" text &\nnewline characters.",
            milestones = listOf(
                ProjectMilestone(id = "m1", titleEn = "Storyboarding", titleFa = "استوری‌بورد", isCompleted = true)
            )
        )

        val jsonResult = ProjectExportUtility.generateFormattedProjectJson(sampleProject)

        assertTrue("JSON output should contain system header", jsonResult.contains("X Studio Universal Content OS"))
        assertTrue("JSON output should contain project ID", jsonResult.contains("PRJ-EXPORT-001"))
        assertTrue("JSON output should contain project title", jsonResult.contains("X Studio Cinema Test"))
        assertTrue("JSON output should escape quotes safely", jsonResult.contains("\\\"quoted\\\""))
        assertTrue("JSON output should contain hub name", jsonResult.contains("X_PRODUCTION"))
        assertTrue("JSON output should contain tags", jsonResult.contains("Cinematic"))
        assertTrue("JSON output should contain milestones", jsonResult.contains("m1"))
    }
}
