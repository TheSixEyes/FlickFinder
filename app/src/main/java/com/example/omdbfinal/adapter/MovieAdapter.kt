package com.example.omdbfinal.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.toolbox.ImageRequest
import com.android.volley.toolbox.Volley
import com.example.omdbfinal.R
import com.example.omdbfinal.databinding.ItemMovieBinding
import com.example.omdbfinal.model.Movie

/**
 * RecyclerView adapter for displaying movie search results.
 * Each cell shows a poster thumbnail, Title, Year, imdbID, and Type.
 *
 * @param movies List of movies from the OMDb search API
 * @param onMovieClick Callback invoked when a movie cell is tapped
 */
class MovieAdapter(
    private var movies: List<Movie>,
    private val onMovieClick: (Movie) -> Unit
) : RecyclerView.Adapter<MovieAdapter.MovieViewHolder>() {

    inner class MovieViewHolder(
        private val binding: ItemMovieBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(movie: Movie) {
            // Populate required fields: Title, Year, imdbID, Type
            binding.tvTitle.text = movie.title
            binding.tvYear.text = movie.year
            binding.tvImdbId.text = movie.imdbID
            binding.tvType.text = movie.type.replaceFirstChar { it.uppercase() }

            // Load poster thumbnail via Volley
            loadThumbnail(movie.poster)

            // Set click listener to navigate to detail/show page
            binding.root.setOnClickListener { onMovieClick(movie) }
        }

        /**
         * Loads a small poster thumbnail into the card's ImageView.
         */
        private fun loadThumbnail(posterUrl: String) {
            // Reset to placeholder while loading
            binding.ivThumbnail.setImageResource(android.R.color.darker_gray)

            if (posterUrl == "N/A" || posterUrl.isEmpty()) return

            val request = ImageRequest(
                posterUrl,
                { bitmap -> binding.ivThumbnail.setImageBitmap(bitmap) },
                200, 300, // Max dimensions for thumbnail (keeps it lightweight)
                android.widget.ImageView.ScaleType.CENTER_CROP,
                android.graphics.Bitmap.Config.RGB_565,
                { /* Silently fail — placeholder stays visible */ }
            )

            Volley.newRequestQueue(binding.root.context).add(request)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val binding = ItemMovieBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return MovieViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        holder.bind(movies[position])
    }

    override fun getItemCount(): Int = movies.size

    /**
     * Updates the adapter's dataset and refreshes the RecyclerView.
     */
    fun updateMovies(newMovies: List<Movie>) {
        movies = newMovies
        notifyDataSetChanged()
    }
}
