package com.college.collegelib

import com.college.collegelib.data.SavedBooksRepository
import com.college.collegelib.data.local.SavedBookDao
import com.college.collegelib.data.local.SavedBookEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

private class FakeSavedDao : SavedBookDao {
    val items = MutableStateFlow<List<SavedBookEntity>>(emptyList())

    override fun observeAll(query: String): Flow<List<SavedBookEntity>> =
        items.map { list ->
            list.filter {
                it.title.contains(query, ignoreCase = true) ||
                        it.note.contains(query, ignoreCase = true)
            }
        }

    override fun observe(id: String): Flow<SavedBookEntity?> =
        items.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun upsert(entity: SavedBookEntity) {
        items.value = items.value.filter { it.id != entity.id } + entity
    }

    override suspend fun updateNote(id: String, note: String) {
        items.value = items.value.map { if (it.id == id) it.copy(note = note) else it }
    }

    override suspend fun delete(id: String) {
        items.value = items.value.filter { it.id != id }
    }
}

class SavedBooksRepositoryTest {
    private val repo = SavedBooksRepository(FakeSavedDao()) { 100L }

    @Test
    fun savedBookAppearsInList() = runBlocking<Unit> {
        repo.save("OL1W", "The Hobbit", null)
        val list = repo.observeAll().first()
        assertEquals(1, list.size)
        assertEquals("The Hobbit", list.first().title)
        assertEquals("", list.first().note)
    }

    @Test
    fun removeDeletesBook() = runBlocking<Unit> {
        repo.save("OL1W", "The Hobbit", null)
        repo.remove("OL1W")
        assertNull(repo.observe("OL1W").first())
    }

    @Test
    fun updateNoteChangesOnlyNote() = runBlocking<Unit> {
        repo.save("OL1W", "The Hobbit", null)
        repo.updateNote("OL1W", "Для курсовой")
        val book = repo.observe("OL1W").first()!!
        assertEquals("Для курсовой", book.note)
        assertEquals("The Hobbit", book.title)
    }

    @Test
    fun searchFindsByTitleAndNote() = runBlocking<Unit> {
        repo.save("OL1W", "The Hobbit", null)
        repo.save("OL2W", "Dune", null)
        repo.updateNote("OL2W", "Читать на каникулах")
        assertEquals(1, repo.observeAll("hobbit").first().size)
        assertEquals("OL2W", repo.observeAll("каникулах").first().first().id)
    }
}