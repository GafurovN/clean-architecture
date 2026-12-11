package uz.ttpu.movieshelf

import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.ttpu.movieshelf.data.local.InMemoryMovieLocalDataSource
import uz.ttpu.movieshelf.data.remote.MovieDto
import uz.ttpu.movieshelf.data.remote.MovieRemoteDataSource
import uz.ttpu.movieshelf.data.repository.MovieRepositoryImpl
import uz.ttpu.movieshelf.domain.model.Movie

class MovieRepositoryImplTest {
    private val dtos = listOf(
        MovieDto(1, "A", 2020, 8.0),
        MovieDto(2, "B", 2021, 7.0),
    )

    @Test
    fun online_returns_fresh_data_with_favorite_flags() = runBlocking<Unit> {
        val local = InMemoryMovieLocalDataSource().also {
            it.saveMovies(listOf(MovieDto(3, "Stale", 2019, 6.0)))
            it.setFavorite(2, true)
        }
        val repository = MovieRepositoryImpl(FakeRemote(dtos), local)

        val result = repository.getMovies()

        assertFalse(result.isFromCache)
        assertEquals(listOf(Movie(1, "A", 2020, 8.0), Movie(2, "B", 2021, 7.0, true)), result.movies)
    }

    @Test
    fun offline_after_a_successful_load_returns_cache() = runBlocking<Unit> {
        val remote = FakeRemote(dtos)
        val repository = MovieRepositoryImpl(remote, InMemoryMovieLocalDataSource())
        val online = repository.getMovies()
        repository.toggleFavorite(2)
        remote.fail = true

        val offline = repository.getMovies()

        assertTrue(offline.isFromCache)
        assertEquals(online.movies.map(Movie::id), offline.movies.map(Movie::id))
        assertTrue(offline.movies.single { it.id == 2 }.isFavorite)
    }

    @Test(expected = IOException::class)
    fun offline_with_empty_cache_throws() = runBlocking<Unit> {
        MovieRepositoryImpl(FakeRemote(dtos, fail = true), InMemoryMovieLocalDataSource()).getMovies()
    }

    @Test
    fun toggle_returns_new_state() = runBlocking<Unit> {
        val repository = MovieRepositoryImpl(FakeRemote(dtos), InMemoryMovieLocalDataSource())

        assertTrue(repository.toggleFavorite(1))
        assertFalse(repository.toggleFavorite(1))
    }

    private class FakeRemote(
        private val movies: List<MovieDto>,
        var fail: Boolean = false,
    ) : MovieRemoteDataSource {
        override suspend fun fetchMovies(): List<MovieDto> {
            if (fail) throw IOException("offline")
            return movies
        }
    }
}
