package com.main.android_projekt.api

import retrofit2.http.GET
import retrofit2.http.Query

data class MovieResult(
    val Title: String,
    val Year: String,
    val imdbID: String,
    val Poster: String
)

data class SearchResponse(
    val Search: List<MovieResult>?
)

data class MovieDetail(
    val Title: String,
    val Year: String,
    val Rated: String,
    val Runtime: String,
    val Genre: String,
    val Director: String,
    val Actors: String,
    val Plot: String,
    val Poster: String,
    val imdbRating: String,
    val imdbID: String
)

interface ApiHandler {
    @GET("/")
    suspend fun search(
        @Query("s") query: String,
        @Query("apikey") apiKey: String = "54d9cb74"
    ): SearchResponse

    @GET("/")
    suspend fun getMovie(
        @Query("i") imdbId: String,
        @Query("apikey") apiKey: String = "54d9cb74"
    ): MovieDetail
}