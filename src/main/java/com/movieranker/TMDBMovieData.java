package com.movieranker;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

// Parses movie information from TMDB API JSON responses.
public class TMDBMovieData {

    // Converts JSON strings into objects that Java can navigate.
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Extracts movies from a TMDB Discover API response.
    public List<Movie> parseDiscoverMovies(String json)
            throws IOException {

        // Convert the JSON response into a structure Jackson can navigate.
        JsonNode root = objectMapper.readTree(json);

        // Get the array containing the movies returned by TMDB.
        JsonNode results = root.get("results");

        // Create a list to store the movies we extract.
        List<Movie> movies = new ArrayList<>();

        // Return an empty list if the response does not contain a movie array.
        if (results == null || !results.isArray()) {
            return movies;
        }

        // Loop through every movie in the results array.
        for (JsonNode result : results) {

            // Extract the movie's TMDB ID and title.
            int tmdbId = result.path("id").asInt();
            String title = result.path("title").asText("");

            // Extract the release year from the release date.
            String releaseDate = result.path("release_date").asText("");
            int releaseYear = 0;

            if (releaseDate.length() >= 4) {
                try {
                    releaseYear = Integer.parseInt(
                            releaseDate.substring(0, 4)
                    );
                } catch (NumberFormatException e) {
                    // Keep the year as 0 if the release date is invalid.
                }
            }

            // Extract the TMDB rating and vote count.
            double rating = result.path("vote_average").asDouble();
            int voteCount = result.path("vote_count").asInt();

            // Create a Movie object using the available TMDB information.
            // -1 indicates that this candidate has no MovieLens ID.
            Movie movie = new Movie(-1, tmdbId, title, releaseYear);

            // Store the TMDB rating information in the Movie object.
            movie.setTmdbAverageRating(rating);
            movie.setTmdbVoteCount(voteCount);

            // Add the completed movie to the list.
            movies.add(movie);
        }

        return movies;
    }
}
