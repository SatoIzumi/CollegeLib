package com.college.collegelib.data

import com.college.collegelib.data.local.CacheDao
import com.college.collegelib.data.local.CachedDetailsEntity
import com.college.collegelib.data.local.CachedSearchEntity
import com.college.collegelib.data.remote.OpenLibraryApi
import com.college.collegelib.domain.BlockList
import com.college.collegelib.domain.Book
import com.college.collegelib.domain.BookDetails
import com.college.collegelib.domain.Loaded
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlin.coroutines.cancellation.CancellationException

class BookRepository(
    private val api: OpenLibraryApi,
    private val dao: CacheDao,
    private val blockList: BlockList = BlockList.EMPTY,
    private val now: () -> Long = System::currentTimeMillis
) {
    private val booksSerializer = ListSerializer(Book.serializer())
    private val stringsSerializer = ListSerializer(String.serializer())

    private fun isFresh(fetchedAt: Long) = now() - fetchedAt < TTL_MS

    private fun Loaded<List<Book>>.visible() =
        copy(data = data.filterNot { blockList.isBlocked(it.id, it.title) })

    suspend fun search(
        query: String,
        russianOnly: Boolean = false,
        lang: String? = null,
        forceRefresh: Boolean = false
    ): Result<Loaded<List<Book>>> {
        val text = query.trim().lowercase()
        val key = (if (russianOnly) "ru|" else "all|") + (lang ?: "") + "|" + text
        val apiQuery = if (russianOnly) "$text language:rus" else text

        val cached = dao.getSearch(key)?.let {
            Loaded(Json.decodeFromString(booksSerializer, it.booksJson), it.fetchedAt, false)
        }
        if (!forceRefresh && cached != null && isFresh(cached.fetchedAt)) {
            return Result.success(cached.visible())
        }
        return try {
            val books = api.searchBooks(apiQuery, lang = lang).docs.mapNotNull { it.toBook() }
            val ts = now()
            dao.upsertSearch(
                CachedSearchEntity(key, Json.encodeToString(booksSerializer, books), ts)
            )
            Result.success(Loaded(books, ts, false).visible())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (cached != null) Result.success(cached.copy(isStale = true).visible())
            else Result.failure(e)
        }
    }

    suspend fun getDetails(id: String, forceRefresh: Boolean = false): Result<Loaded<BookDetails>> {
        val cached = dao.getDetails(id)?.let {
            Loaded(it.toDomain(), it.fetchedAt, false)
        }
        if (!forceRefresh && cached != null && isFresh(cached.fetchedAt)) {
            return Result.success(cached)
        }
        return try {
            val details = api.getWork(id).toDetails(id)
                ?: return fallback(cached, IllegalStateException("Empty response"))
            val ts = now()
            dao.upsertDetails(
                CachedDetailsEntity(
                    id = id,
                    title = details.title,
                    description = details.description,
                    subjectsJson = Json.encodeToString(stringsSerializer, details.subjects),
                    coverUrl = details.coverUrl,
                    firstPublishDate = details.firstPublishDate,
                    fetchedAt = ts
                )
            )
            Result.success(Loaded(details, ts, false))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            fallback(cached, e)
        }
    }

    private fun <T> fallback(cached: Loaded<T>?, error: Exception): Result<Loaded<T>> =
        if (cached != null) Result.success(cached.copy(isStale = true))
        else Result.failure(error)

    private fun CachedDetailsEntity.toDomain() = BookDetails(
        id = id,
        title = title,
        description = description,
        subjects = Json.decodeFromString(stringsSerializer, subjectsJson),
        coverUrl = coverUrl,
        firstPublishDate = firstPublishDate
    )

    companion object {
        const val TTL_MS = 24L * 60 * 60 * 1000
    }
}