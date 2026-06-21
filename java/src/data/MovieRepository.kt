// data/MovieRepository.kt
package com.main.android_projekt.data

import android.content.Context
import com.main.android_projekt.api.MovieDetail
import kotlinx.coroutines.flow.Flow

class MovieRepository(context: Context) {

    private val dao = AppDatabase.get(context).movieDao()

    val watchlist: Flow<List<MovieEntity>> = dao.watchlist()
    val watched: Flow<List<MovieEntity>> = dao.watched()

    // Called when either button is toggled on the detail screen
    suspend fun setFlags(movie: MovieDetail, inWatchlist: Boolean, inWatched: Boolean) {
        val existing = dao.getById(movie.imdbID)
        dao.upsert(
            MovieEntity(
                imdbID  = movie.imdbID,
                title   = movie.Title,
                poster  = movie.Poster,
                year    = movie.Year,
                inWatchlist = inWatchlist,
                inWatched   = inWatched
            )
        )
    }

    suspend fun getFlags(imdbId: String): Pair<Boolean, Boolean> {
        val e = dao.getById(imdbId) ?: return Pair(false, false)
        return Pair(e.inWatchlist, e.inWatched)
    }
}