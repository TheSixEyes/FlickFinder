# FlickFinder

An Android movie search app powered by the [OMDb API](https://www.omdbapi.com/). Search for movies, series, and episodes, view detailed information, and browse full-screen poster art.

## Features

- **Search** — query OMDb by title with results displayed in a RecyclerView (Title, Year, IMDb ID, Type)
- **Detail view** — tap any result to see full details: rating, director, plot, genre, runtime, and more
- **Poster viewer** — full-screen poster images with a back button
- **Network security** — configured for OMDb API cleartext traffic

## Setup

This app requires a free OMDb API key:

1. Get a key at [omdbapi.com/apikey.aspx](https://www.omdbapi.com/apikey.aspx)
2. Add it to your `local.properties` (this file is gitignored):
   ```properties
   omdb.apiKey=YOUR_KEY_HERE
   ```
3. Build and run — the key is injected via `BuildConfig.OMDB_API_KEY`

## Tech Stack

- Kotlin
- Android SDK (API 27+)
- Volley (HTTP requests)
- ViewBinding
- RecyclerView
- OMDb REST API

## Author

**Taylor Bethke** — [GitHub (@TheSixEyes)](https://github.com/TheSixEyes)
