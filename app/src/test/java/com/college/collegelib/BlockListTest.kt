package com.college.collegelib

import com.college.collegelib.domain.BlockEntry
import com.college.collegelib.domain.BlockList
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BlockListTest {
    private val list = BlockList(
        listOf(BlockEntry(workId = "OL999W"), BlockEntry(title = "Тестовая Книга"))
    )

    @Test
    fun blocksById() = assertTrue(list.isBlocked("OL999W", "Anything"))

    @Test
    fun blocksByNormalizedTitle() = assertTrue(list.isBlocked("OL1W", "  тестовая   книга! "))

    @Test
    fun otherBooksPass() = assertFalse(list.isBlocked("OL1W", "The Hobbit"))

    @Test
    fun emptyListBlocksNothing() = assertFalse(BlockList.EMPTY.isBlocked("OL1W", "x"))
}