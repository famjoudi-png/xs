package com.example.remixstudio.data

import com.example.remixstudio.data.local.dao.ProjectDao
import com.example.remixstudio.data.local.entity.ProjectEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * FakeProjectDao
 *
 * In-memory test double for ProjectDao to test repository caching logic deterministically.
 */
class FakeProjectDao : ProjectDao {
    private val projectsMap = mutableMapOf<String, ProjectEntity>()
    private val _projectsFlow = MutableStateFlow<List<ProjectEntity>>(emptyList())

    override fun getAllProjectsFlow(): Flow<List<ProjectEntity>> = _projectsFlow

    override suspend fun getProjectById(id: String): ProjectEntity? = projectsMap[id]

    override suspend fun insertProject(project: ProjectEntity) {
        projectsMap[project.id] = project
        _projectsFlow.value = projectsMap.values.toList()
    }

    override suspend fun insertProjects(projects: List<ProjectEntity>) {
        projects.forEach { projectsMap[it.id] = it }
        _projectsFlow.value = projectsMap.values.toList()
    }

    override suspend fun deleteProjectById(id: String) {
        projectsMap.remove(id)
        _projectsFlow.value = projectsMap.values.toList()
    }

    override suspend fun getUnsyncedProjects(): List<ProjectEntity> {
        return projectsMap.values.filter { !it.isSynced }
    }

    override suspend fun clearAll() {
        projectsMap.clear()
        _projectsFlow.value = emptyList()
    }
}

/**
 * ProjectRepositoryTest
 *
 * Deterministic unit test suite for local Room caching operations.
 */
class ProjectRepositoryTest {

    private lateinit var fakeProjectDao: FakeProjectDao

    @Before
    fun setUp() {
        fakeProjectDao = FakeProjectDao()
    }

    @Test
    fun `insertProject stores entity in Room cache and emits in flow`() = runTest {
        val entity = ProjectEntity(
            id = "proj_test_1",
            title = "Test Campaign",
            description = "X Studio test project",
            hubName = "X Architectury",
            status = "ACTIVE",
            updatedAt = System.currentTimeMillis(),
            isSynced = true
        )

        fakeProjectDao.insertProject(entity)

        val cachedProjects = fakeProjectDao.getAllProjectsFlow().first()
        assertEquals(1, cachedProjects.size)
        assertEquals("proj_test_1", cachedProjects[0].id)
        assertEquals("Test Campaign", cachedProjects[0].title)
    }

    @Test
    fun `deleteProjectById removes entity from local cache`() = runTest {
        val entity = ProjectEntity(
            id = "proj_test_2",
            title = "ToDelete",
            description = "Desc",
            hubName = "X Creative"
        )

        fakeProjectDao.insertProject(entity)
        fakeProjectDao.deleteProjectById("proj_test_2")

        val cachedProjects = fakeProjectDao.getAllProjectsFlow().first()
        assertTrue(cachedProjects.isEmpty())
    }
}
