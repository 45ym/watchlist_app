package com.main.android_projekt.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movies")
data class MovieEntity(
    @PrimaryKey val imdbID: String,
    val title: String,
    val poster: String,
    val year: String,
    val inWatchlist: Boolean = false,
    val inWatched: Boolean = false
)