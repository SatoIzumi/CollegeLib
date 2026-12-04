package com.college.collegelib.domain

data class Loaded<T>(
    val data: T,
    val fetchedAt: Long,
    val isStale: Boolean
)