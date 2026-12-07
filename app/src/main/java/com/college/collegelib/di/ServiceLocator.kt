package com.college.collegelib.di

import android.content.Context
import com.college.collegelib.data.BookRepository
import com.college.collegelib.data.SavedBooksRepository
import com.college.collegelib.data.local.AppDatabase
import com.college.collegelib.data.remote.ApiProvider

object ServiceLocator {
    lateinit var repository: BookRepository
        private set
    lateinit var savedRepository: SavedBooksRepository
        private set

    fun init(context: Context) {
        val db = AppDatabase.get(context)
        repository = BookRepository(ApiProvider.openLibraryApi, db.cacheDao())
        savedRepository = SavedBooksRepository(db.savedBookDao())
    }
}