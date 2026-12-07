package com.college.collegelib.di

import android.content.Context
import com.college.collegelib.data.local.AppDatabase
import com.college.collegelib.data.remote.ApiProvider
import com.college.collegelib.data.BookRepository
object ServiceLocator {
    lateinit var repository: BookRepository
        private set

    fun init(context: Context) {
        repository = BookRepository(
            ApiProvider.openLibraryApi,
            AppDatabase.get(context).cacheDao()
        )
    }
}