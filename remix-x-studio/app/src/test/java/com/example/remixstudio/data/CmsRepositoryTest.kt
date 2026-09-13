package com.example.remixstudio.data

import com.example.remixstudio.data.model.CmsFieldDefinition
import com.example.remixstudio.data.model.CmsFieldType
import com.example.remixstudio.data.model.CmsDataModelSchema
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

/**
 * CmsRepositoryTest
 *
 * Unit test suite validating CMS schema creation and field definition models.
 */
class CmsRepositoryTest {

    @Test
    fun `cmsDataModelSchema creation and field configuration`() {
        val fields = listOf(
            CmsFieldDefinition("f1", "Title", "عنوان", type = CmsFieldType.STRING, isRequired = true)
        )

        val schema = CmsDataModelSchema(
            id = "schema_1",
            collectionSlug = "test_articles",
            nameEn = "Test Articles",
            nameFa = "مقالات تست",
            descriptionEn = "Test collection",
            descriptionFa = "کالکشن تست",
            hubCategory = "Content Hub",
            fields = fields
        )

        assertEquals("schema_1", schema.id)
        assertEquals("test_articles", schema.collectionSlug)
        assertEquals(1, schema.fields.size)
        assertEquals(CmsFieldType.STRING, schema.fields[0].type)
    }
}
