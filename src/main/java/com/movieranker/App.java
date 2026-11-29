
package com.movieranker;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class App {

    public static void main(String[] args) {

        try {
            // checking argument validity before doing any reading

            // Using 50 MovieLens ratings as the default minimum.
            int minimumVotes = 50;

            // Allow the user to override the minimum using a command-line argument.
            if (args.length == 1) {
                minimumVotes = Integer.parseInt(args[0]);
            }

            // Make sure the minimum vote count is positive.
            if (minimumVotes <= 0) {
                throw new IllegalArgumentException(
                        "Minimum votes must be greater than zero.");
            }

            // Reject more than one command-line argument.
            if (args.length > 1) {
                throw new IllegalArgumentException(
                        "Provide at most one argument: minimum votes.");
            }


            // Initialize the MovieLens reader
            MovieLensReader reader = new MovieLensReader();

            // Download and extract the MovieLens dataset
            reader.downloadDataset();
            reader.extractDataset();

            // Read movie information and matching identifiers
            List<Movie> movieLensMovies = reader.readMovies();
            reader.readLinks(movieLensMovies);
            reader.readRatings(movieLensMovies);

            System.out.println("Loaded " +
                    movieLensMovies.size() + " MovieLens movies.");

            // Create the TMDB API and JSON processing objects
            TMDBClient tmdbClient = new TMDBClient();
            TMDBMovieData tmdbMovieData = new TMDBMovieData();

            // Store movies retrieved from TMDB
            List<Movie> tmdbMovies = new ArrayList<>();

            // Retrieve 15 pages of highly rated TMDB movies
            for (int page = 1; page <= 15; page++) {

                // Request a page of movies from TMDB
                String response = tmdbClient.discoverMovies(page);

                // Convert the JSON response into Movie objects
                List<Movie> pageMovies =
                        tmdbMovieData.parseDiscoverMovies(response);

                // Add the movies to our candidate list
                tmdbMovies.addAll(pageMovies);

                System.out.println("Retrieved TMDB page " + page);

                // Briefly pause between API requests
                if (page < 15) {
                    Thread.sleep(250);
                }
            }

            System.out.println("Loaded " +
                    tmdbMovies.size() + " TMDB candidates.");

            // Create the ranking engine
            RankingEngine rankingEngine = new RankingEngine();

            //select MovieLens candidates based on the minimum number of votes
            List<Movie> movieLensCandidates =
                    rankingEngine.selectMovieLensCandidates(movieLensMovies, minimumVotes);

            System.out.println("Selected " +
                    movieLensCandidates.size() +
                    " MovieLens candidates.");

            // Merge both candidate lists and calculate combined ratings
            List<Movie> combinedMovies =
                    rankingEngine.combineCandidates(
                            movieLensCandidates,
                            tmdbMovies
                    );

            // Sort movies from highest to lowest combined rating
            combinedMovies.sort(
                    Comparator.comparingDouble(
                            Movie::getCombinedScore
                    ).reversed()
            );

            // Display the total number of unique candidates
            System.out.println("\nTotal unique candidates: " +
                    combinedMovies.size());

            // Display the top 20 movies
            System.out.println("\nTOP 20 MOVIES:");

            // Create the movie exporter
            MovieExporter exporter = new MovieExporter();

            // Export the highest-ranked 250 movies to CSV
            exporter.exportTop250(combinedMovies);

            for (int i = 0;
                    i < Math.min(20, combinedMovies.size());
                    i++) {

                Movie movie = combinedMovies.get(i);

                System.out.println((i + 1) + ". " +
                        movie.getTitle() + " (" +
                        movie.getReleaseYear() + ")");

                System.out.println("Combined Score: " +
                        String.format("%.3f",
                                movie.getCombinedScore()));

                System.out.println("MovieLens Rating: " +
                        movie.getMovieLensAverageRating());

                System.out.println("TMDB Rating: " +
                        movie.getTmdbAverageRating());

                System.out.println();
            }

        } catch (IllegalArgumentException e) {
            System.out.println("Invalid input: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
