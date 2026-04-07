package com.example.omdbfinal.model

/**
 * Represents a movie from the OMDb search results (s= parameter).
 * Contains the fields returned by the search endpoint.
 */
data class Movie(
    val title: String,
    val year: String,
    val imdbID: String,
    val type: String,
    val poster: String
)
