package com.college.collegelib.data.remote

import com.college.collegelib.data.remote.dto.SearchResponseDto
import com.college.collegelib.data.remote.dto.WorkDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface OpenLibraryApi {
    @GET("search.json")
    suspend fun searchBooks(
        @Query("q") query: String,
        @Query("limit") limit: Int = 20,
        @Query("fields") fields: String = "key,title,author_name,first_publish_year,cover_i",
        @Query("lang") lang: String? = null
    ): SearchResponseDto

    @GET("works/{id}.json")
    suspend fun getWork(@Path("id") id: String): WorkDto
}