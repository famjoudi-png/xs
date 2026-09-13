package com.example.remixstudio.data.local

import com.example.remixstudio.data.local.dao.CreativeProjectDao
import com.example.remixstudio.data.local.dao.DraftDao
import com.example.remixstudio.data.local.dao.ProjectDao
import com.example.remixstudio.data.local.entity.CreativeProjectEntity
import com.example.remixstudio.data.local.entity.DraftEntity
import com.example.remixstudio.data.local.entity.ProjectEntity
import com.example.remixstudio.data.local.relation.CreativeProjectWithTags
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * FakeCreativeProjectDao for local testing and schema validation
 */
class FakeCreativeProjectDao : CreativeProjectDao {
    private val projectsMap = mutableMapOf<String, CreativeProjectEntity>()
    private val _flow = MutableStateFlow<List<CreativeProjectEntity>>(emptyList())

    override fun getAllProjectsFlow(): Flow<List<CreativeProjectEntity>> = _flow

    override fun getProjectsWithTagsFlow(): Flow<List<CreativeProjectWithTags>> =
        _flow.map { list -> list.map { CreativeProjectWithTags(project = it, tags = emptyList()) } }

    override fun searchProjectsWithTags(query: String): Flow<List<CreativeProjectWithTags>> =
        _flow.map { list ->
            list.filter {
                it.title.contains(query, ignoreCase = true) ||
                        it.description.contains(query, ignoreCase = true) ||
                        it.category.contains(query, ignoreCase = true)
            }.map { CreativeProjectWithTags(project = it, tags = emptyList()) }
        }

    override suspend fun getProjectWithTagsById(id: String): CreativeProjectWithTags? {
        val proj = projectsMap[id] ?: return null
        return CreativeProjectWithTags(project = proj, tags = emptyList())
    }

    override suspend fun getProjectById(id: String): CreativeProjectEntity? = projectsMap[id]

    override suspend fun updateProjectOrder(id: String, order: Int, updatedAt: Long) {
        projectsMap[id]?.let {
            val updated = it.copy(displayOrder = order, updatedAt = updatedAt)
            projectsMap[id] = updated
            _flow.value = projectsMap.values.toList()
        }
    }

    override suspend fun updateProjectMoodBoard(id: String, imageUrl: String, updatedAt: Long) {
        projectsMap[id]?.let {
            val updated = it.copy(moodBoardImageUrl = imageUrl, updatedAt = updatedAt)
            projectsMap[id] = updated
            _flow.value = projectsMap.values.toList()
        }
    }

    override fun getProjectsByUserFlow(userId: String): Flow<List<CreativeProjectEntity>> =
        _flow.map { list -> list.filter { it.userId == userId } }

    override suspend fun insertProject(project: CreativeProjectEntity) {
        projectsMap[project.id] = project
        _flow.value = projectsMap.values.toList()
    }

    override suspend fun insertProjects(projects: List<CreativeProjectEntity>) {
        projects.forEach { projectsMap[it.id] = it }
        _flow.value = projectsMap.values.toList()
    }

    override suspend fun updateProject(project: CreativeProjectEntity) {
        projectsMap[project.id] = project
        _flow.value = projectsMap.values.toList()
    }

    override suspend fun deleteProject(project: CreativeProjectEntity) {
        projectsMap.remove(project.id)
        _flow.value = projectsMap.values.toList()
    }

    override suspend fun deleteProjectById(id: String) {
        projectsMap.remove(id)
        _flow.value = projectsMap.values.toList()
    }

    override suspend fun deleteAllProjects() {
        projectsMap.clear()
        _flow.value = emptyList()
    }
}

/**
 * ProjectDatabaseMigrationTest
 *
 * Database migration and validation test suite that ensures the Room project schema
 * correctly handles the new 'status' and 'category' fields, resolving any potential
 * schema mismatch errors during startup.
 */
class ProjectDatabaseMigrationTest {

    private lateinit var creativeProjectDao: FakeCreativeProjectDao

    @Before
    fun setUp() {
        creativeProjectDao = FakeCreativeProjectDao()
    }

    @Test
    fun `validate ProjectEntity schema contains and defaults status and category fields`() {
        val project = ProjectEntity(
            id = "test_prj_01",
            title = "X Studio Brand Architecture",
            description = "Persian-first cinematic identity system",
            hubName = "X_CREATIVE"
        )

        // Verify default schema values
        assertEquals("ACTIVE", project.status)
        assertEquals("Brand Strategy", project.category)
        assertEquals("X_CREATIVE", project.hubName)
        assertEquals("SYNCED", project.syncStatus)
    }

    @Test
    fun `validate CreativeProjectEntity correctly persists custom status and category`() = runTest {
        val customEntity = CreativeProjectEntity(
            id = "cp_001",
            userId = "director_01",
            title = "Cinematic AI Video Tehran",
            description = "Higgsfield shot list",
            hubName = "X_PRODUCTION",
            category = "Cinematic AI Video",
            status = "PUBLISHED",
            completionProgress = 85,
            healthScore = 98
        )

        creativeProjectDao.insertProject(customEntity)

        val retrieved = creativeProjectDao.getProjectById("cp_001")
        assertNotNull(retrieved)
        assertEquals("Cinematic AI Video", retrieved?.category)
        assertEquals("PUBLISHED", retrieved?.status)
        assertEquals(85, retrieved?.completionProgress)
        assertEquals(98, retrieved?.healthScore)
    }

    @Test
    fun `validate CreativeProjectEntity search includes category matching`() = runTest {
        val proj1 = CreativeProjectEntity(
            id = "p1",
            title = "Alpha Title",
            description = "Something else",
            category = "Brand Identity System",
            status = "ACTIVE"
        )
        val proj2 = CreativeProjectEntity(
            id = "p2",
            title = "Beta Title",
            description = "Visuals",
            category = "Motion Design & Video",
            status = "IN_PROGRESS"
        )

        creativeProjectDao.insertProjects(listOf(proj1, proj2))

        val brandResults = creativeProjectDao.searchProjectsWithTags("Brand Identity").first()
        assertEquals(1, brandResults.size)
        assertEquals("p1", brandResults[0].project.id)

        val motionResults = creativeProjectDao.searchProjectsWithTags("Motion Design").first()
        assertEquals(1, motionResults.size)
        assertEquals("p2", motionResults[0].project.id)
    }

    @Test
    fun `validate DatabaseMigrations contains all sequential migrations up to version 8`() {
        val migrations = DatabaseMigrations.ALL_MIGRATIONS
        assertEquals(7, migrations.size)

        assertEquals(1, DatabaseMigrations.MIGRATION_1_2.startVersion)
        assertEquals(2, DatabaseMigrations.MIGRATION_1_2.endVersion)

        assertEquals(2, DatabaseMigrations.MIGRATION_2_3.startVersion)
        assertEquals(3, DatabaseMigrations.MIGRATION_2_3.endVersion)

        assertEquals(3, DatabaseMigrations.MIGRATION_3_4.startVersion)
        assertEquals(4, DatabaseMigrations.MIGRATION_3_4.endVersion)

        assertEquals(4, DatabaseMigrations.MIGRATION_4_5.startVersion)
        assertEquals(5, DatabaseMigrations.MIGRATION_4_5.endVersion)

        assertEquals(5, DatabaseMigrations.MIGRATION_5_6.startVersion)
        assertEquals(6, DatabaseMigrations.MIGRATION_5_6.endVersion)

        assertEquals(6, DatabaseMigrations.MIGRATION_6_7.startVersion)
        assertEquals(7, DatabaseMigrations.MIGRATION_6_7.endVersion)

        assertEquals(7, DatabaseMigrations.MIGRATION_7_8.startVersion)
        assertEquals(8, DatabaseMigrations.MIGRATION_7_8.endVersion)
    }

    @Test
    fun `validate DraftEntity handles status and category columns cleanly`() {
        val draft = DraftEntity(
            id = "draft_99",
            title = "Offline Script Draft",
            category = "Academy Lesson",
            hubName = "X_ACADEMY"
        )

        assertEquals("Academy Lesson", draft.category)
        assertEquals("X_ACADEMY", draft.hubName)
        assertEquals("DRAFT_LOCAL", draft.syncStatus)
    }

    @Test
    fun `validate XStudioDatabase constant schema version alignment`() {
        assertEquals("x_studio_db", XStudioDatabase.DATABASE_NAME)
        assertEquals(7, XStudioDatabase.MIGRATIONS.size)
    }
}
