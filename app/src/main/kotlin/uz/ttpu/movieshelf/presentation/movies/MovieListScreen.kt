package uz.ttpu.movieshelf.presentation.movies

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import uz.ttpu.movieshelf.R
import uz.ttpu.movieshelf.domain.model.Movie
import uz.ttpu.movieshelf.presentation.theme.MovieShelfTheme

@Composable
fun MovieListScreen(
    state: MovieListUiState,
    onFavoriteClick: (Int) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    onFavoritesOnlyChange: (Boolean) -> Unit = {},
) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when (state) {
            MovieListUiState.Loading -> {
                val label = stringResource(R.string.loading_movies)
                CircularProgressIndicator(Modifier.semantics { contentDescription = label })
            }

            is MovieListUiState.Error -> Column(
                modifier = Modifier.widthIn(max = 360.dp).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(state.message, textAlign = TextAlign.Center)
                Button(onClick = onRefresh) { Text(stringResource(R.string.retry)) }
            }

            is MovieListUiState.Success -> Column(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxSize(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FilterChip(
                        selected = state.favoritesOnly,
                        onClick = { onFavoritesOnlyChange(!state.favoritesOnly) },
                        label = { Text(stringResource(R.string.favorites_only)) },
                    )
                    TextButton(onClick = onRefresh) { Text(stringResource(R.string.refresh)) }
                }

                if (state.isFromCache) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = stringResource(R.string.offline_banner),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }

                if (state.movies.isEmpty()) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(if (state.favoritesOnly) R.string.no_favorites else R.string.no_movies),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                    ) {
                        items(state.movies, key = Movie::id) { movie ->
                            MovieItem(movie, onFavoriteClick = { onFavoriteClick(movie.id) })
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MovieItem(movie: Movie, onFavoriteClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = movie.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(R.string.movie_details, movie.year, movie.rating),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = onFavoriteClick) {
            Icon(
                imageVector = if (movie.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = stringResource(
                    if (movie.isFavorite) R.string.remove_favorite else R.string.add_favorite,
                    movie.title,
                ),
                tint = if (movie.isFavorite) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
    }
}

private val previewMovies = listOf(
    Movie(6, "Echoes of Khiva", 2022, 9.0, isFavorite = true),
    Movie(3, "Registan Rhapsody", 2018, 8.4),
    Movie(1, "The Silk Road Express", 2019, 8.4),
)

@Preview(name = "Loading", widthDp = 360, heightDp = 520)
@Composable
private fun LoadingPreview() = PreviewScreen(MovieListUiState.Loading)

@Preview(name = "Success", widthDp = 360, heightDp = 520)
@Composable
private fun SuccessPreview() = PreviewScreen(MovieListUiState.Success(previewMovies, isFromCache = false))

@Preview(name = "Cached success", widthDp = 360, heightDp = 520)
@Composable
private fun CachedSuccessPreview() = PreviewScreen(MovieListUiState.Success(previewMovies, isFromCache = true))

@Preview(name = "Error", widthDp = 360, heightDp = 520)
@Composable
private fun ErrorPreview() = PreviewScreen(MovieListUiState.Error(stringResource(R.string.load_error)))

@Composable
private fun PreviewScreen(state: MovieListUiState) {
    MovieShelfTheme {
        Surface {
            MovieListScreen(state = state, onFavoriteClick = {}, onRefresh = {})
        }
    }
}
