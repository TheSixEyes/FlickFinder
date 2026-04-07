package com.example.omdbfinal.model

/**
 * Represents detailed movie information from the OMDb detail endpoint (i= parameter).
 * Includes required fields (Title, Rating, Director, Plot) plus 5 additional fields.
 */
data class MovieDetail(
    // Required rubric fields
    val title: String,
    val rated: String,       // Rating (PG, PG-13, R, etc.)
    val director: String,
    val plot: String,

    // 5 additional fields of choice
    val year: String,
    val runtime: String,
    val genre: String,
    val actors: String,
    val imdbRating: String,

    // Poster URL for image display
    val poster: String
)
