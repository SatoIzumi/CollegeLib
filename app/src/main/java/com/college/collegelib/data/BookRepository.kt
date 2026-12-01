package com.college.collegelib.data

import com.college.collegelib.data.remote.OpenLibraryApi
import com.college.collegelib.domain.Book
import kotlin.coroutines.cancellation.CancellationException

class BookRepository(private val api: OpenLibraryApi) {

    suspend fun search(query: String): Result<List<Book>> =
        try {
            val books = api.searchBooks(query).docs.mapNotNull { it.toBook() }
            Result.success(books)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
}