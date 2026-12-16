package com.college.collegelib.ui.common

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.college.collegelib.R
import java.text.DateFormat
import java.util.Date

@Composable
fun StaleBanner(fetchedAt: Long, isStale: Boolean) {
    val time = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
        .format(Date(fetchedAt))
    val text = if (isStale) stringResource(R.string.stale_fmt, time)
    else stringResource(R.string.updated_fmt, time)
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = if (isStale) MaterialTheme.colorScheme.error
        else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    )
}