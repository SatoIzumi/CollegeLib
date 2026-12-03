package com.college.collegelib.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class WorkDto(
    val key: String? = null,
    val title: String? = null,
    val description: JsonElement? = null,
    val subjects: List<String>? = null,
    val covers: List<Long>? = null,
    @SerialName("first_publish_date") val firstPublishDate: String? = null
)