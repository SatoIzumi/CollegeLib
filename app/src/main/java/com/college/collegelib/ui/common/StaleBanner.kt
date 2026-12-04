package com.college.collegelib.ui.common

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StaleBanner(fetchedAt: Long, isStale: Boolean) {
    val time = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(fetchedAt))
    val text = if (isStale) {
        "Нет связи с сервером, показаны сохранённые данные от $time"
    } else {
        "Обновлено: $time"
    }
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = if (isStale) MaterialTheme.colorScheme.error
        else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    )
}