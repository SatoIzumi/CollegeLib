package com.college.collegelib.data

import com.college.collegelib.data.remote.dto.WorkDto
import com.college.collegelib.domain.BookDetails
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

fun WorkDto.toDetails(id: String): BookDetails? {
    val title = title ?: return null
    return BookDetails(
        id = id,
        title = title,
        description = description.asText(),
        subjects = subjects.orEmpty().take(10),
        coverUrl = covers?.firstOrNull { it > 0 }
            ?.let { "https://covers.openlibrary.org/b/id/$it-L.jpg" },
        firstPublishDate = firstPublishDate
    )
}

internal fun JsonElement?.asText(): String? = when (this) {
    is JsonPrimitive -> if (isString) content else null
    is JsonObject -> (get("value") as? JsonPrimitive)?.takeIf { it.isString }?.content
    else -> null
}