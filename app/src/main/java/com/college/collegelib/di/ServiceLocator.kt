package com.college.collegelib.di

import android.content.Context
import com.college.collegelib.data.BlockListLoader
import com.college.collegelib.data.BookRepository
import com.college.collegelib.data.MlKitTextTranslator
import com.college.collegelib.data.SavedBooksRepository
import com.college.collegelib.data.TextTranslator
import com.college.collegelib.data.local.AppDatabase
import com.college.collegelib.data.remote.ApiProvider

object ServiceLocator {
    lateinit var repository: BookRepository
        private set
    lateinit var savedRepository: SavedBooksRepository
        private set
    lateinit var translator: TextTranslator
        private set

    fun init(context: Context, textTranslator: TextTranslator = MlKitTextTranslator()) {
        val db = AppDatabase.get(context)
        val blockList = BlockListLoader.load(context)
        repository = BookRepository(ApiProvider.openLibraryApi, db.cacheDao(), blockList)
        savedRepository = SavedBooksRepository(db.savedBookDao(), blockList)
        translator = textTranslator
    }
}