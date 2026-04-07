package com.example.omdbfinal

import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.example.omdbfinal.adapter.MovieAdapter
import com.example.omdbfinal.databinding.ActivityMainBinding
import com.example.omdbfinal.model.Movie
import org.json.JSONObject

/**
 * Main search screen.
 * Provides a search input and button to query the OMDb API.
 * Results are displayed in a RecyclerView with Title, Year, imdbID, and Type.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var movieAdapter: MovieAdapter

    companion object {
        private val API_KEY = BuildConfig.OMDB_API_KEY
        private const val BASE_URL = "http://www.omdbapi.com/"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupSearchButton()
    }

    /**
     * Initializes the RecyclerView with a LinearLayoutManager and empty adapter.
     */
    private fun setupRecyclerView() {
        movieAdapter = MovieAdapter(emptyList()) { movie ->
            // Navigate to DetailActivity when a movie cell is clicked
            val intent = Intent(this, DetailActivity::class.java).apply {
                putExtra("IMDB_ID", movie.imdbID)
            }
            startActivity(intent)
        }

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = movieAdapter
        }
    }

    /**
     * Configures the search button and keyboard IME action to trigger a search.
     */
    private fun setupSearchButton() {
        binding.btnSearch.setOnClickListener { performSearch() }

        // Also trigger search when the keyboard "Search" action is pressed
        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch()
                true
            } else false
        }
    }

    /**
     * Validates input and initiates the OMDb API search.
     */
    private fun performSearch() {
        val query = binding.etSearch.text.toString().trim()

        if (query.isEmpty()) {
            Toast.makeText(this, "Please enter a search term", Toast.LENGTH_SHORT).show()
            return
        }

        searchMovies(query)
    }

    /**
     * Queries the OMDb API search endpoint and populates the RecyclerView.
     *
     * @param query The user's search term
     */
    private fun searchMovies(query: String) {
        val url = "${BASE_URL}?s=$query&apikey=$API_KEY"

        val request = JsonObjectRequest(
            Request.Method.GET, url, null,
            { response ->
                // Check if the API returned valid results
                if (response.getString("Response") == "True") {
                    val movies = parseSearchResults(response)
                    movieAdapter.updateMovies(movies)
                } else {
                    // API returned an error (e.g., "Movie not found!")
                    val error = response.optString("Error", "No results found")
                    Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
                    movieAdapter.updateMovies(emptyList())
                }
            },
            { error ->
                Toast.makeText(this, "Network error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        )

        // Add request to the Volley request queue
        Volley.newRequestQueue(this).add(request)
    }

    /**
     * Parses the JSON search response into a list of Movie objects.
     */
    private fun parseSearchResults(response: JSONObject): List<Movie> {
        val movies = mutableListOf<Movie>()
        val searchArray = response.getJSONArray("Search")

        for (i in 0 until searchArray.length()) {
            val item = searchArray.getJSONObject(i)
            movies.add(
                Movie(
                    title = item.getString("Title"),
                    year = item.getString("Year"),
                    imdbID = item.getString("imdbID"),
                    type = item.getString("Type"),
                    poster = item.getString("Poster")
                )
            )
        }

        return movies
    }
}
