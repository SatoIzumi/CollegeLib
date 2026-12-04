package com.college.collegelib.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface CacheDao {
    @Query("SELECT * FROM cached_search WHERE queryKey = :key")
    suspend fun getSearch(key: String): CachedSearchEntity?

    @Upsert
    suspend fun upsertSearch(entity: CachedSearchEntity)

    @Query("SELECT * FROM cached_details WHERE id = :id")
    suspend fun getDetails(id: String): CachedDetailsEntity?

    @Upsert
    suspend fun upsertDetails(entity: CachedDetailsEntity)
}