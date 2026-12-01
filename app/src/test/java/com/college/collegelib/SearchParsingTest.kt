package com.college.collegelib

import com.college.collegelib.data.remote.dto.SearchResponseDto
import com.college.collegelib.data.toBook
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class SearchParsingTest {
    private val json = Json { ignoreUnknownKeys = true }

    private fun loadSample(): String =
        javaClass.classLoader!!.getResource("search_sample.json")!!.readText()

    @Test
    fun parsesDocsIntoBooks() {
        val dto = json.decodeFromString<SearchResponseDto>(loadSample())
        val books = dto.docs.mapNotNull { it.toBook() }
        assertEquals(dto.docs.size, books.size)
        assertNotNull(books.first().title)
    }

    @Test
    fun missingOptionalFieldsDoNotCrash() {
        val dto = json.decodeFromString<SearchResponseDto>(
            """{"docs":[{"key":"/works/OL1W","title":"No author"}]}"""
        )
        val book = dto.docs.first().toBook()!!
        assertEquals(emptyList<String>(), book.authors)
        assertEquals(null, book.coverUrl)
    }
}