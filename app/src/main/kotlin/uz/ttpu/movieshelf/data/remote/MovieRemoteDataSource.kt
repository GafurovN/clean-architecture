package uz.ttpu.movieshelf.data.remote

data class MovieDto(
    val id: Int,
    val title: String,
    val releaseYear: Int,
    val score: Double,
)

interface MovieRemoteDataSource {
    // Implementations suspend or dispatch I/O so it does not block the main thread.
    suspend fun fetchMovies(): List<MovieDto>
}
