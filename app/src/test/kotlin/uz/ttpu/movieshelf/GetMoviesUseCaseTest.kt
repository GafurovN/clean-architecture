package uz.ttpu.movieshelf

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.ttpu.movieshelf.domain.model.Movie
import uz.ttpu.movieshelf.domain.model.MoviesResult
import uz.ttpu.movieshelf.domain.repository.MovieRepository
import uz.ttpu.movieshelf.domain.usecase.GetMoviesUseCase

internal class FakeMovieRepository(private val result: MoviesResult) : MovieRepository {
    override suspend fun getMovies(): MoviesResult = result
    override suspend fun toggleFavorite(movieId: Int): Boolean = true
}

class GetMoviesUseCaseTest {
    @Test
    fun movies_are_sorted_by_rating_desc_then_title() = runBlocking<Unit> {
        val movies = listOf(
            Movie(1, "B", 2020, 8.0),
            Movie(2, "A", 2020, 8.0),
            Movie(3, "C", 2020, 9.1),
        )
        val getMovies = GetMoviesUseCase(FakeMovieRepository(MoviesResult(movies, false)))

        assertEquals(listOf("C", "A", "B"), getMovies().movies.map(Movie::title))
    }

    @Test
    fun is_from_cache_flag_is_passed_through() = runBlocking<Unit> {
        val getMovies = GetMoviesUseCase(FakeMovieRepository(MoviesResult(emptyList(), true)))

        assertTrue(getMovies().isFromCache)
    }
}
