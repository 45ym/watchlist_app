package com.main.android_projekt.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieDao {

    @Upsert
    suspend fun upsert(movie: MovieEntity)

    @Query("SELECT * FROM movies WHERE imdbID = :id")
    suspend fun getById(id: String): MovieEntity?

    @Query("SELECT * FROM movies WHERE inWatchlist = 1")
    fun watchlist(): Flow<List<MovieEntity>>

    @Query("SELECT * FROM movies WHERE inWatched = 1")
    fun watched(): Flow<List<MovieEntity>>
}