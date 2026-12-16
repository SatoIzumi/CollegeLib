package com.college.collegelib.data

import com.college.collegelib.data.local.SavedBookDao
import com.college.collegelib.data.local.SavedBookEntity
import com.college.collegelib.domain.SavedBook
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import com.college.collegelib.domain.BlockList

class SavedBooksRepository(
    private val dao: SavedBookDao,
    private val blockList: BlockList = BlockList.EMPTY,
    private val now: () -> Long = System::currentTimeMillis
) {
    fun observeAll(query: String = ""): Flow<List<SavedBook>> =
        dao.observeAll(query.trim()).map { list ->
            list.map { it.toDomain() }.filterNot { blockList.isBlocked(it.id, it.title) }
        }

    fun observe(id: String): Flow<SavedBook?> =
        dao.observe(id).map { it?.toDomain() }

    suspend fun save(id: String, title: String, coverUrl: String?) {
        dao.upsert(SavedBookEntity(id, title, coverUrl, note = "", savedAt = now()))
    }

    suspend fun updateNote(id: String, note: String) = dao.updateNote(id, note)

    suspend fun remove(id: String) = dao.delete(id)
}

private fun SavedBookEntity.toDomain() = SavedBook(id, title, coverUrl, note, savedAt)