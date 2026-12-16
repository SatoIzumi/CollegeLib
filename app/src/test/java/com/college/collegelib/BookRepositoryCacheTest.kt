package com.college.collegelib

import com.college.collegelib.data.local.CacheDao
import com.college.collegelib.data.local.CachedDetailsEntity
import com.college.collegelib.data.local.CachedSearchEntity
import com.college.collegelib.data.remote.OpenLibraryApi
import com.college.collegelib.data.remote.dto.BookDocDto
import com.college.collegelib.data.remote.dto.SearchResponseDto
import com.college.collegelib.data.remote.dto.WorkDto
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import com.college.collegelib.data.BookRepository
import com.college.collegelib.domain.BlockEntry
import com.college.collegelib.domain.BlockList

private class FakeDao : CacheDao {
    val search = mutableMapOf<String, CachedSearchEntity>()
    val details = mutableMapOf<String, CachedDetailsEntity>()
    override suspend fun getSearch(key: String) = search[key]
    override suspend fun upsertSearch(entity: CachedSearchEntity) { search[entity.queryKey] = entity }
    override suspend fun getDetails(id: String) = details[id]
    override suspend fun upsertDetails(entity: CachedDetailsEntity) { details[entity.id] = entity }
}

private class FakeApi : OpenLibraryApi {
    var calls = 0
    var offline = false
    override suspend fun searchBooks(query: String, limit: Int, fields: String, lang: String?): SearchResponseDto {
        calls++
        if (offline) throw IOException("offline")
        return SearchResponseDto(1, listOf(BookDocDto(key = "/works/OL1W", title = "Test")))
    }
    override suspend fun getWork(id: String): WorkDto {
        calls++
        if (offline) throw IOException("offline")
        return WorkDto(title = "Test")
    }
}

class BookRepositoryCacheTest {
    private val api = FakeApi()
    private var time = 1_000_000L
    private val repo = BookRepository(api, FakeDao()) { time }

    @Test
    fun russianOnlyUsesSeparateCacheKey() = runBlocking<Unit> {
        repo.search("hobbit")
        repo.search("hobbit", russianOnly = true)
        assertEquals(2, api.calls)
    }

    @Test
    fun blockedBooksAreHidden() = runBlocking<Unit> {
        val blocked = BookRepository(api, FakeDao(), BlockList(listOf(BlockEntry(workId = "OL1W")))) { time }
        assertEquals(0, blocked.search("hobbit").getOrThrow().data.size)
    }

    @Test
    fun forceRefreshIgnoresFreshCache() = runBlocking<Unit> {
        repo.search("hobbit")
        repo.search("hobbit", forceRefresh = true)
        assertEquals(2, api.calls)
    }

    @Test
    fun forceRefreshOfflineReturnsStale() = runBlocking<Unit> {
        repo.search("hobbit")
        api.offline = true
        val result = repo.search("hobbit", forceRefresh = true).getOrThrow()
        assertTrue(result.isStale)
    }

    @Test
    fun freshCacheSkipsNetwork() = runBlocking<Unit> {
        repo.search("hobbit")
        repo.search("hobbit")
        assertEquals(1, api.calls)
    }

    @Test
    fun expiredCacheIsRefreshed() = runBlocking<Unit> {
        repo.search("hobbit")
        time += BookRepository.TTL_MS + 1
        repo.search("hobbit")
        assertEquals(2, api.calls)
    }

    @Test
    fun offlineReturnsStaleCache() = runBlocking<Unit> {
        repo.search("hobbit")
        time += BookRepository.TTL_MS + 1
        api.offline = true
        val result = repo.search("hobbit").getOrThrow()
        assertTrue(result.isStale)
        assertEquals(1, result.data.size)
    }

    @Test
    fun offlineWithoutCacheFails() = runBlocking<Unit> {
        api.offline = true
        assertTrue(repo.search("unknown").isFailure)
    }

    @Test
    fun detailsAreCachedToo() = runBlocking<Unit> {
        repo.getDetails("OL1W")
        val second = repo.getDetails("OL1W").getOrThrow()
        assertEquals(1, api.calls)
        assertFalse(second.isStale)
    }
}