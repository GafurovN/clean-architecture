package uz.ttpu.movieshelf.data.repository

import java.io.IOException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import uz.ttpu.movieshelf.data.local.MovieLocalDataSource
import uz.ttpu.movieshelf.data.mapper.toDomain
import uz.ttpu.movieshelf.data.remote.MovieRemoteDataSource
import uz.ttpu.movieshelf.domain.model.MoviesResult
import uz.ttpu.movieshelf.domain.repository.MovieRepository

class MovieRepositoryImpl(
    private val remote: MovieRemoteDataSource,
    private val local: MovieLocalDataSource,
) : MovieRepository {
    private val mutex = Mutex()

    override suspend fun getMovies(): MoviesResult = mutex.withLock {
        val favoriteIds = local.getFavoriteIds()
        val fresh = try {
            remote.fetchMovies()
        } catch (error: IOException) {
            val cached = local.getCachedMovies() ?: throw error
            return@withLock MoviesResult(
                movies = cached.map { it.toDomain(it.id in favoriteIds) },
                isFromCache = true,
            )
        }
        local.saveMovies(fresh)
        MoviesResult(
            movies = fresh.map { it.toDomain(it.id in favoriteIds) },
            isFromCache = false,
        )
    }

    override suspend fun toggleFavorite(movieId: Int): Boolean = mutex.withLock {
        val favorite = movieId !in local.getFavoriteIds()
        local.setFavorite(movieId, favorite)
        favorite
    }
}
