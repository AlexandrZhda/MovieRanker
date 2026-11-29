
package com.movieranker;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class TMDBMovieData {

    // Jackson object used to convert JSON Strings into readable Java objects
    private final ObjectMapper objectMapper;

    public TMDBMovieData() {
        objectMapper = new ObjectMapper();
    }

    // Extracts TMDB rating information from JSON and updates a Movie object
    public void updateMovie(Movie movie, String json)
            throws IOException {

        // Convert the JSON String into a tree of JSON nodes
        JsonNode root = objectMapper.readTree(json);

        // Extract the movie's average rating and total number of votes
        double rating = root.get("vote_average").asDouble();
        int voteCount = root.get("vote_count").asInt();

        // Store the extracted TMDB information in the Movie object
        movie.setTmdbAverageRating(rating);
        movie.setTmdbVoteCount(voteCount);
    }


    // Extracts multiple movies from a TMDB Discover API response
    public List<Movie> parseDiscoverMovies(String json)
            throws IOException {

        // Convert the JSON response into a structure Jackson can navigate
        JsonNode root = objectMapper.readTree(json);

        // Get the array containing the movies returned by TMDB
        JsonNode results = root.get("results");

        // Create a list to store the movies we extract
        List<Movie> movies = new ArrayList<>();

        // Check that the response actually contains a movie array
        if (results == null || !results.isArray()) {
            return movies;
        }

        // Loop through every movie in the results array
        for (JsonNode result : results) {

            // Extract the movie's TMDB ID and title
            int tmdbId = result.path("id").asInt();
            String title = result.path("title").asText("");

            // Extract the release date and get its year
            String releaseDate = result.path("release_date").asText("");
            int releaseYear = 0;

            if (releaseDate.length() >= 4) {
                try {
                    releaseYear = Integer.parseInt(
                            releaseDate.substring(0, 4)
                    );
                } catch (NumberFormatException e) {
                    releaseYear = 0;
                }
            }

            // Extract the TMDB rating and vote count
            double rating = result.path("vote_average").asDouble();
            int voteCount = result.path("vote_count").asInt();

            // Create a Movie object using the available TMDB information
            // -1 indicates that this candidate has no MovieLens ID yet
            Movie movie = new Movie(
                    -1, tmdbId, null, title, releaseYear
            );

            // Store the TMDB rating information in the Movie object
            movie.setTmdbAverageRating(rating);
            movie.setTmdbVoteCount(voteCount);

            // Add the completed movie to our list
            movies.add(movie);
        }

        // Return all movies extracted from the Discover response
        return movies;
    }
}
