package com.movieranker;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Selects movie candidates and calculates their combined ranking scores.
public class RankingEngine {

    // Selects the top 250 MovieLens movies that meet the minimum vote count.
    public List<Movie> selectMovieLensCandidates(
            List<Movie> movies, int minimumVotes) {

        // Create a separate list so we don't modify the original movie list.
        List<Movie> candidates = new ArrayList<>(movies);

        // Exclude movies with too few votes to reduce the effect of
        // potentially inflated ratings from small vote samples.
        candidates.removeIf(
                movie -> movie.getMovieLensVoteCount() < minimumVotes
        );

        // Sort from highest to lowest MovieLens rating.
        candidates.sort(
                Comparator.comparingDouble(
                        Movie::getMovieLensAverageRating
                ).reversed()
        );

        // Keep only the top 250 candidates.
        if (candidates.size() > 250) {
            candidates = new ArrayList<>(candidates.subList(0, 250));
        }

        return candidates;
    }

    // Combines MovieLens and TMDB candidates using their TMDB IDs.
    public List<Movie> combineCandidates(
            List<Movie> movieLensMovies,
            List<Movie> tmdbMovies) {

        // Use a map to prevent duplicate movies.
        Map<Integer, Movie> movieMap = new HashMap<>();

        // Store movies that do not have TMDB IDs separately.
        List<Movie> unmatchedMovies = new ArrayList<>();

        // Add MovieLens candidates first.
        for (Movie movie : movieLensMovies) {

            if (movie.getTmdbId() == null) {
                unmatchedMovies.add(movie);
            } else {
                movieMap.put(movie.getTmdbId(), movie);
            }
        }

        // Add TMDB candidates and merge matching movies.
        for (Movie tmdbMovie : tmdbMovies) {

            int tmdbId = tmdbMovie.getTmdbId();

            // Check whether this movie already exists in the map.
            Movie existingMovie = movieMap.get(tmdbId);

            if (existingMovie != null) {

                // Copy the TMDB rating information into the existing movie.
                existingMovie.setTmdbAverageRating(
                        tmdbMovie.getTmdbAverageRating()
                );

                existingMovie.setTmdbVoteCount(
                        tmdbMovie.getTmdbVoteCount()
                );

            } else {

                // Add movies found only in TMDB.
                movieMap.put(tmdbId, tmdbMovie);
            }
        }

        // Convert the map into a list.
        List<Movie> combinedMovies =
                new ArrayList<>(movieMap.values());

        // Include movies without TMDB IDs.
        combinedMovies.addAll(unmatchedMovies);

        // Calculate a combined score for each movie.
        for (Movie movie : combinedMovies) {
            calculateCombinedScore(movie);
        }

        return combinedMovies;
    }

    // Calculates the combined rating using available rating sources.
    private void calculateCombinedScore(Movie movie) {

        boolean hasMovieLensRating =
                movie.getMovieLensVoteCount() > 0;

        boolean hasTMDBRating =
                movie.getTmdbVoteCount() > 0;

        // Convert MovieLens ratings from a 5-point to a 10-point scale.
        double movieLensRating =
                movie.getMovieLensAverageRating() * 2.0;

        // Give both sources equal weight when both are available.
        if (hasMovieLensRating && hasTMDBRating) {

            movie.setCombinedScore(
                    (movieLensRating + movie.getTmdbAverageRating()) / 2.0
            );

        } else if (hasMovieLensRating) {

            // Use MovieLens if TMDB data is unavailable.
            movie.setCombinedScore(movieLensRating);

        } else if (hasTMDBRating) {

            // Use TMDB if MovieLens data is unavailable.
            movie.setCombinedScore(movie.getTmdbAverageRating());

        } else {

            // Assign zero if neither source has a rating.
            movie.setCombinedScore(0.0);
        }
    }
}
