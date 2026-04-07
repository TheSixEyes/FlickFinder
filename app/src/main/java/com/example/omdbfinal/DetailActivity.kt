package com.example.omdbfinal

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.ImageRequest
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.example.omdbfinal.databinding.ActivityDetailBinding
import com.example.omdbfinal.model.MovieDetail

/**
 * Detail/show screen for a selected movie.
 * Fetches and displays full movie information from the OMDb detail endpoint.
 * Required fields: Title, Rating, Director, Plot Summary.
 * Additional fields: Year, Runtime, Genre, Actors, IMDb Rating.
 */
class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding

    companion object {
        private val API_KEY = BuildConfig.OMDB_API_KEY
        private const val BASE_URL = "http://www.omdbapi.com/"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Retrieve the IMDb ID passed from the search results
        val imdbId = intent.getStringExtra("IMDB_ID") ?: run {
            Toast.makeText(this, "No movie ID provided", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupNavigation()
        fetchMovieDetails(imdbId)
    }

    /**
     * Configures both the toolbar back arrow and the bottom back button.
     */
    private fun setupNavigation() {
        // Toolbar back arrow
        binding.toolbarDetail.setNavigationOnClickListener { finish() }
        // Bottom "Back to Search" button
        binding.btnBack.setOnClickListener { finish() }
    }

    /**
     * Fetches detailed movie info from the OMDb API using the IMDb ID.
     *
     * @param imdbId The movie's IMDb identifier (e.g., "tt0082580")
     */
    private fun fetchMovieDetails(imdbId: String) {
        val url = "${BASE_URL}?i=$imdbId&apikey=$API_KEY"

        val request = JsonObjectRequest(
            Request.Method.GET, url, null,
            { response ->
                if (response.getString("Response") == "True") {
                    val movie = MovieDetail(
                        title = response.getString("Title"),
                        rated = response.getString("Rated"),
                        director = response.getString("Director"),
                        plot = response.getString("Plot"),
                        year = response.getString("Year"),
                        runtime = response.getString("Runtime"),
                        genre = response.getString("Genre"),
                        actors = response.getString("Actors"),
                        imdbRating = response.getString("imdbRating"),
                        poster = response.getString("Poster")
                    )
                    displayMovieDetails(movie)
                } else {
                    Toast.makeText(this, "Movie details not found", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                Toast.makeText(this, "Network error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        )

        Volley.newRequestQueue(this).add(request)
    }

    /**
     * Populates the UI with the fetched movie details and loads the poster image.
     */
    private fun displayMovieDetails(movie: MovieDetail) {
        // Update toolbar title to the movie name
        binding.toolbarDetail.title = movie.title

        // Required rubric fields
        binding.tvDetailTitle.text = movie.title
        binding.tvDetailRating.text = movie.rated              // Chip badge style
        binding.tvDetailImdbRating.text = "★ ${movie.imdbRating}" // Gold star badge
        binding.tvDetailDirector.text = "Directed by ${movie.director}"
        binding.tvDetailPlot.text = movie.plot

        // 5 additional fields
        binding.tvDetailYear.text = "📅  Year: ${movie.year}"
        binding.tvDetailRuntime.text = "⏱  Runtime: ${movie.runtime}"
        binding.tvDetailGenre.text = "🎬  Genre: ${movie.genre}"
        binding.tvDetailActors.text = "🎭  Actors: ${movie.actors}"

        // Load and display the poster image using Volley's ImageRequest
        loadPosterImage(movie.poster)

        // Set up click listener to view full poster in PosterActivity
        binding.ivPoster.setOnClickListener {
            val intent = Intent(this, PosterActivity::class.java).apply {
                putExtra("POSTER_URL", movie.poster)
                putExtra("MOVIE_TITLE", movie.title)
            }
            startActivity(intent)
        }
    }

    /**
     * Downloads and displays the poster image using Volley's ImageRequest.
     * Uses the approach specified in the assignment instructions.
     *
     * @param imageUrl The poster image URL from the API response
     */
    private fun loadPosterImage(imageUrl: String) {
        if (imageUrl == "N/A") return // Some movies have no poster

        // Create a Volley ImageRequest as specified in the assignment
        val imageRequest = ImageRequest(
            imageUrl,
            { response ->
                // Decode the bitmap from the response stream
                binding.ivPoster.setImageBitmap(response)
            },
            0, 0, // Max width/height (0 = no constraint)
            android.widget.ImageView.ScaleType.FIT_CENTER,
            android.graphics.Bitmap.Config.RGB_565,
            { error ->
                // Handle the error
                Toast.makeText(this, "Error loading poster", Toast.LENGTH_SHORT).show()
            }
        )

        // Start the request
        Volley.newRequestQueue(this).add(imageRequest)
    }
}
