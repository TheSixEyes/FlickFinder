package com.example.omdbfinal

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.toolbox.ImageRequest
import com.android.volley.toolbox.Volley
import com.example.omdbfinal.databinding.ActivityPosterBinding

/**
 * Full-screen poster image display.
 * Loads and shows the movie poster from the OMDb "Poster" URL field.
 * Includes a button to navigate back to the detail page.
 */
class PosterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPosterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPosterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val posterUrl = intent.getStringExtra("POSTER_URL") ?: ""
        val movieTitle = intent.getStringExtra("MOVIE_TITLE") ?: "Movie Poster"

        binding.tvPosterTitle.text = movieTitle

        // Back button returns to the detail page
        binding.btnBackToDetail.setOnClickListener { finish() }

        // Load the full poster image
        if (posterUrl.isNotEmpty() && posterUrl != "N/A") {
            loadFullPoster(posterUrl)
        }
    }

    /**
     * Downloads and displays the full-size poster using Volley's ImageRequest.
     */
    private fun loadFullPoster(imageUrl: String) {
        val imageRequest = ImageRequest(
            imageUrl,
            { response ->
                binding.ivFullPoster.setImageBitmap(response)
            },
            0, 0,
            android.widget.ImageView.ScaleType.FIT_CENTER,
            android.graphics.Bitmap.Config.RGB_565,
            { error ->
                Toast.makeText(this, "Error downloading image", Toast.LENGTH_LONG).show()
            }
        )

        // Start the request
        Volley.newRequestQueue(this).add(imageRequest)
    }
}
