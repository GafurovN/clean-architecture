package uz.ttpu.movieshelf

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.ttpu.movieshelf.domain.model.Movie
import uz.ttpu.movieshelf.domain.model.MoviesResult
import uz.ttpu.movieshelf.domain.usecase.GetFavoriteMoviesUseCase
import uz.ttpu.movieshelf.domain.usecase.GetMoviesUseCase

class GetFavoriteMoviesUseCaseTest {
    @Test
    fun filters_favorites_preserving_sort_order_and_cache_status() = runBlocking<Unit> {
        val movies = listOf(
            Movie(1, "B", 2020, 8.0, true),
            Movie(2, "A", 2020, 8.0, true),
            Movie(3, "C", 2020, 9.1),
        )
        val repository = FakeMovieRepository(MoviesResult(movies, isFromCache = true))

        val result = GetFavoriteMoviesUseCase(GetMoviesUseCase(repository))()

        assertEquals(listOf("A", "B"), result.movies.map(Movie::title))
        assertTrue(result.isFromCache)
    }
}
