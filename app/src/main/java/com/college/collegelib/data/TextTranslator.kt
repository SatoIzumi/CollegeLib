package com.college.collegelib.data

import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.tasks.await
import java.util.concurrent.ConcurrentHashMap

interface TextTranslator {
    suspend fun toRussian(text: String): String
    suspend fun downloadModelIfNeeded()
}

class MlKitTextTranslator(
    private val clientProvider: (() -> Translator)? = null
) : TextTranslator {

    private val cache = ConcurrentHashMap<String, String>()

    private val client: Translator by lazy {
        clientProvider?.invoke() ?: run {
            val options = TranslatorOptions.Builder()
                .setSourceLanguage(TranslateLanguage.ENGLISH)
                .setTargetLanguage(TranslateLanguage.RUSSIAN)
                .build()
            Translation.getClient(options)
        }
    }

    override suspend fun downloadModelIfNeeded() {
        try {
            val conditions = DownloadConditions.Builder().build()
            client.downloadModelIfNeeded(conditions).await()
        } catch (_: Throwable) {
            // Ignore errors, do not throw exceptions
        }
    }

    override suspend fun toRussian(text: String): String {
        if (text.isEmpty() || hasCyrillic(text)) {
            return text
        }
        cache[text]?.let { return it }

        return try {
            downloadModelIfNeeded()
            val translated = client.translate(text).await()
            if (translated.isNullOrBlank()) {
                text
            } else {
                cache[text] = translated
                translated
            }
        } catch (_: Throwable) {
            text
        }
    }

    companion object {
        fun hasCyrillic(text: String): Boolean {
            return text.any { it in '\u0400'..'\u04FF' }
        }
    }
}
