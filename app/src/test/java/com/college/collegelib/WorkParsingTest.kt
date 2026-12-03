package com.college.collegelib

import com.college.collegelib.data.remote.dto.WorkDto
import com.college.collegelib.data.toDetails
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WorkParsingTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun descriptionAsPlainString() {
        val dto = json.decodeFromString<WorkDto>(
            """{"title":"A","description":"Plain text"}"""
        )
        assertEquals("Plain text", dto.toDetails("OL1W")!!.description)
    }

    @Test
    fun descriptionAsObject() {
        val dto = json.decodeFromString<WorkDto>(
            """{"title":"A","description":{"type":"/type/text","value":"From object"}}"""
        )
        assertEquals("From object", dto.toDetails("OL1W")!!.description)
    }

    @Test
    fun missingFieldsAreHandled() {
        val dto = json.decodeFromString<WorkDto>("""{"title":"A","covers":[-1]}""")
        val details = dto.toDetails("OL1W")!!
        assertNull(details.description)
        assertNull(details.coverUrl)
    }
}