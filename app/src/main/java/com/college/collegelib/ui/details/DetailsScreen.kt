package com.college.collegelib.ui.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.college.collegelib.R
import com.college.collegelib.ui.common.StaleBanner
import com.college.collegelib.ui.common.asText

@Composable
fun DetailsScreen(
    onBack: () -> Unit,
    viewModel: DetailsViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val savedBook by viewModel.saved.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }

        when (val s = state) {
            DetailsUiState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                CircularProgressIndicator()
            }
            is DetailsUiState.Error -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(s.error.asText())
                    Button(onClick = viewModel::load, modifier = Modifier.padding(top = 8.dp)) {
                        Text(stringResource(R.string.retry))
                    }
                }
            }
            is DetailsUiState.Success -> {
                val d = s.details
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StaleBanner(s.fetchedAt, s.isStale)
                    TextButton(onClick = viewModel::refresh) { Text(stringResource(R.string.refresh)) }
                    Text(d.title, style = MaterialTheme.typography.headlineSmall)
                    d.firstPublishDate?.let {
                        Text(
                            stringResource(R.string.first_published_fmt, it),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Text(
                        d.description ?: stringResource(R.string.no_description),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (d.subjects.isNotEmpty()) {
                        Text(
                            stringResource(R.string.subjects_fmt, d.subjects.joinToString(", ")),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Button(onClick = { viewModel.toggleSaved(d) }) {
                        Text(
                            if (savedBook == null) stringResource(R.string.save_to_library)
                            else stringResource(R.string.remove_from_library)
                        )
                    }
                    savedBook?.let { saved ->
                        NoteEditor(initial = saved.note, onSave = viewModel::saveNote)
                    }
                }
            }
        }
    }
}

@Composable
private fun NoteEditor(initial: String, onSave: (String) -> Unit) {
    var text by rememberSaveable(initial) { mutableStateOf(initial) }
    OutlinedTextField(
        value = text,
        onValueChange = { text = it },
        label = { Text(stringResource(R.string.note_label)) },
        modifier = Modifier.fillMaxWidth()
    )
    Button(onClick = { onSave(text) }, enabled = text.trim() != initial) {
        Text(stringResource(R.string.save_note))
    }
}