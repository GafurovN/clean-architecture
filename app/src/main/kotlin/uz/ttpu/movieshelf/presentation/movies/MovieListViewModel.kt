package uz.ttpu.movieshelf.presentation.movies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import uz.ttpu.movieshelf.domain.model.Movie
import uz.ttpu.movieshelf.domain.usecase.GetFavoriteMoviesUseCase
import uz.ttpu.movieshelf.domain.usecase.GetMoviesUseCase
import uz.ttpu.movieshelf.domain.usecase.ToggleFavoriteUseCase

/*
 * The heart click flows through MovieItem, MovieListViewModel, ToggleFavoriteUseCase,
 * MovieRepositoryImpl, and SharedPrefsMovieLocalDataSource. The new flag returns to
 * the ViewModel, which publishes a new state for the screen to render.
 *
 * The UI depends on the ViewModel, and the ViewModel depends on the domain use case.
 * At runtime the use case calls MovieRepositoryImpl. In source code the use case
 * knows only MovieRepository, so MovieRepositoryImpl depends inward on that domain
 * interface. The repository also depends on the data layer's local source interface,
 * which SharedPrefsMovieLocalDataSource implements.
 *
 * The domain module has no Android SDK dependency, so it cannot call Log.d.
 * To log from the domain, define a Logger interface there and inject an implementation
 * from the outer layer that delegates to Logcat.
 */
sealed interface MovieListUiState {
    data object Loading : MovieListUiState

    data class Success(
        val movies: List<Movie>,
        val isFromCache: Boolean,
        val favoritesOnly: Boolean = false,
    ) : MovieListUiState

    data class Error(val message: String) : MovieListUiState
}

class MovieListViewModel(
    private val getMovies: GetMoviesUseCase,
    private val getFavoriteMovies: GetFavoriteMoviesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    private val loadErrorMessage: String,
) : ViewModel() {
    private val _state = MutableStateFlow<MovieListUiState>(MovieListUiState.Loading)
    val state: StateFlow<MovieListUiState> = _state.asStateFlow()

    private val favoriteChanges = Mutex()
    private var loadJob: Job? = null
    private var favoritesOnly = false

    init {
        load()
    }

    fun onRefresh() = load()

    fun onFavoritesOnlyChange(enabled: Boolean) {
        if (favoritesOnly == enabled) return
        favoritesOnly = enabled
        load()
    }

    fun onFavoriteClick(movieId: Int) {
        viewModelScope.launch {
            favoriteChanges.withLock {
                val current = _state.value as? MovieListUiState.Success ?: return@withLock
                if (current.movies.none { it.id == movieId }) return@withLock

                val favorite = toggleFavorite(movieId)
                _state.update { state ->
                    if (state !is MovieListUiState.Success) return@update state

                    val movies = if (state.favoritesOnly && !favorite) {
                        state.movies.filterNot { it.id == movieId }
                    } else {
                        state.movies.map { movie ->
                            if (movie.id == movieId) movie.copy(isFavorite = favorite) else movie
                        }
                    }
                    state.copy(movies = movies)
                }
            }
        }
    }

    private fun load() {
        loadJob?.cancel()
        val onlyFavorites = favoritesOnly
        _state.value = MovieListUiState.Loading
        loadJob = viewModelScope.launch {
            try {
                favoriteChanges.withLock { /* Wait for a preceding heart tap to finish. */ }
                val result = if (onlyFavorites) getFavoriteMovies() else getMovies()
                _state.value = MovieListUiState.Success(
                    movies = result.movies,
                    isFromCache = result.isFromCache,
                    favoritesOnly = onlyFavorites,
                )
            } catch (_: IOException) {
                _state.value = MovieListUiState.Error(loadErrorMessage)
            }
        }
    }
}
