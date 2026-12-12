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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.college.collegelib.domain.Book
import com.college.collegelib.ui.common.StaleBanner

@Composable
fun SearchScreen(
    onBookClick: (String) -> Unit,
    onOpenSaved: () -> Unit,
    viewModel: SearchViewModel = viewModel()
) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = viewModel::onQueryChange,
            label = { Text("Название или автор") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { viewModel.search() }),
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(onClick = viewModel::search) { Text("Найти") }
            TextButton(onClick = onOpenSaved) { Text("Сохранённые") }
        }

        when (val s = state) {
            SearchUiState.Idle -> Centered { Text("Введите запрос и нажмите «Найти»") }
            SearchUiState.Loading -> Centered { CircularProgressIndicator() }
            SearchUiState.Empty -> Centered { Text("Ничего не найдено") }
            is SearchUiState.Error -> Centered {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(s.message)
                    Button(onClick = viewModel::search, modifier = Modifier.padding(top = 8.dp)) {
                        Text("Повторить")
                    }
                }
            }
            is SearchUiState.Success -> Column {
                StaleBanner(s.fetchedAt, s.isStale)
                TextButton(onClick = viewModel::refresh) { Text("Обновить") }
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
                Text("Год: $it", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}