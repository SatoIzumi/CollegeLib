package com.college.collegelib.data

import android.content.Context
import com.college.collegelib.domain.BlockList
import com.college.collegelib.domain.BlockListFile
import kotlinx.serialization.json.Json

object BlockListLoader {
    fun load(context: Context): BlockList = try {
        val text = context.assets.open("blocklist.json").bufferedReader().use { it.readText() }
        val file = Json { ignoreUnknownKeys = true }.decodeFromString<BlockListFile>(text)
        BlockList(file.entries)
    } catch (e: Exception) {
        BlockList.EMPTY
    }
}