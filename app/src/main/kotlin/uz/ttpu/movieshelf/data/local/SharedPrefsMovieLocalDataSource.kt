package uz.ttpu.movieshelf.data.local

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import uz.ttpu.movieshelf.data.remote.MovieDto

class SharedPrefsMovieLocalDataSource(context: Context) : MovieLocalDataSource {
    private val prefs by lazy {
        context.getSharedPreferences("movieshelf", Context.MODE_PRIVATE)
    }
    private var cached: List<MovieDto>? = null

    override suspend fun getCachedMovies(): List<MovieDto>? = cached

    override suspend fun saveMovies(movies: List<MovieDto>) {
        cached = movies.toList()
    }

    override suspend fun getFavoriteIds(): Set<Int> = withContext(Dispatchers.IO) {
        prefs.getStringSet(FAVORITES, emptySet()).orEmpty().mapNotNull { it.toIntOrNull() }.toSet()
    }

    override suspend fun setFavorite(id: Int, favorite: Boolean) {
        withContext(Dispatchers.IO) {
            val updated = prefs.getStringSet(FAVORITES, emptySet()).orEmpty().toMutableSet()
            if (favorite) updated.add(id.toString()) else updated.remove(id.toString())
            prefs.edit().putStringSet(FAVORITES, updated).apply()
        }
    }

    private companion object {
        const val FAVORITES = "favorites"
    }
}
