package com.college.collegelib.ui.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.college.collegelib.R
import com.college.collegelib.domain.Book
import com.college.collegelib.ui.common.StaleBanner
import com.college.collegelib.ui.common.asText

@Composable
fun SearchScreen(
    onBookClick: (String) -> Unit,
    onOpenSaved: () -> Unit,
    viewModel: SearchViewModel = viewModel()
) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val russianOnly by viewModel.russianOnly.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = viewModel::onQueryChange,
            label = { Text(stringResource(R.string.search_label)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { viewModel.search() }),
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(stringResource(R.string.only_russian), modifier = Modifier.weight(1f))
            Switch(checked = russianOnly, onCheckedChange = viewModel::onRussianOnlyChange)
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(onClick = viewModel::search) { Text(stringResource(R.string.search_button)) }
            TextButton(onClick = onOpenSaved) { Text(stringResource(R.string.saved_button)) }
        }

        when (val s = state) {
            SearchUiState.Idle -> Centered { Text(stringResource(R.string.hint_idle)) }
            SearchUiState.Loading -> Centered { CircularProgressIndicator() }
            SearchUiState.Empty -> Centered { Text(stringResource(R.string.nothing_found)) }
            is SearchUiState.Error -> Centered {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(s.error.asText())
                    Button(onClick = viewModel::search, modifier = Modifier.padding(top = 8.dp)) {
                        Text(stringResource(R.string.retry))
                    }
                }
            }
            is SearchUiState.Success -> Column {
                StaleBanner(s.fetchedAt, s.isStale)
                TextButton(onClick = viewModel::refresh) { Text(stringResource(R.string.refresh)) }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(s.books) { book -> BookItem(book) { onBookClick(book.id) } }
                }
            }
        }
    }
}

@Composable
private fun Centered(content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { content() }
}

@Composable
private fun BookItem(book: Book, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(book.title, style = MaterialTheme.typography.titleMedium)
            if (book.authors.isNotEmpty()) {
                Text(book.authors.joinToString(", "), style = MaterialTheme.typography.bodyMedium)
            }
            book.firstPublishYear?.let {
                Text(stringResource(R.string.year_fmt, it.toString()), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}