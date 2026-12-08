package com.college.collegelib

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.college.collegelib.data.local.AppDatabase
import com.college.collegelib.data.local.MIGRATION_1_2
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {
    private val dbName = "migration-test"

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java
    )

    @Test
    fun migrate1To2_keepsOldDataAndCreatesSavedBooks() {
        helper.createDatabase(dbName, 1).apply {
            execSQL(
                "INSERT INTO cached_details " +
                        "(id, title, description, subjectsJson, coverUrl, firstPublishDate, fetchedAt) " +
                        "VALUES ('OL1W', 'The Hobbit', NULL, '[]', NULL, NULL, 123)"
            )
            close()
        }

        val db = helper.runMigrationsAndValidate(dbName, 2, true, MIGRATION_1_2)

        db.query("SELECT title, fetchedAt FROM cached_details WHERE id = 'OL1W'").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("The Hobbit", c.getString(0))
            assertEquals(123L, c.getLong(1))
        }

        db.execSQL(
            "INSERT INTO saved_books (id, title, coverUrl, note, savedAt) " +
                    "VALUES ('OL1W', 'The Hobbit', NULL, 'Для курсовой', 456)"
        )
        db.query("SELECT note FROM saved_books WHERE id = 'OL1W'").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("Для курсовой", c.getString(0))
        }
    }
}