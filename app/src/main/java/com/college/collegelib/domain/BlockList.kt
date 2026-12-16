package com.college.collegelib.domain

import kotlinx.serialization.Serializable

@Serializable
data class BlockEntry(val workId: String? = null, val title: String? = null)

@Serializable
data class BlockListFile(val entries: List<BlockEntry> = emptyList())

class BlockList(entries: List<BlockEntry>) {
    private val ids: Set<String> =
        entries.mapNotNull { it.workId?.trim()?.ifEmpty { null } }.toSet()
    private val titles: Set<String> =
        entries.mapNotNull { e -> e.title?.let { normalize(it) }?.ifEmpty { null } }.toSet()

    fun isBlocked(id: String, title: String): Boolean =
        id in ids || normalize(title) in titles

    companion object {
        val EMPTY = BlockList(emptyList())

        private fun normalize(s: String): String =
            s.lowercase()
                .replace('ё', 'е')
                .filter { it.isLetterOrDigit() || it.isWhitespace() }
                .trim()
                .split(Regex("\\s+"))
                .joinToString(" ")
    }
}