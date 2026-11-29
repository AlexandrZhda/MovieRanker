package com.movieranker;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

// Runs the MovieRanker application and coordinates the ranking process.
public class App {

    public static void main(String[] args) {

        try {
            // Reject more than one command-line argument.
            if (args.length > 1) {
                throw new IllegalArgumentException(
                        "Provide at most one argument: minimum votes.");
            }

            // Use 50 MovieLens ratings as the default minimum.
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

            // Download and extract the MovieLens dataset.
            MovieLensReader reader = new MovieLensReader();
            reader.downloadDataset();
            reader.extractDataset();

            // Read movie information, matching IDs, and ratings.
            List<Movie> movieLensMovies = reader.readMovies();
            reader.readLinks(movieLensMovies);
            reader.readRatings(movieLensMovies);

            System.out.println("Loaded "
                    + movieLensMovies.size() + " MovieLens movies.");

            // Initialize the TMDB API client and JSON processor.
            TMDBClient tmdbClient = new TMDBClient();
            TMDBMovieData tmdbMovieData = new TMDBMovieData();

            // Retrieve candidate movies from the first 15 TMDB pages.
            List<Movie> tmdbMovies = new ArrayList<>();

            for (int page = 1; page <= 15; page++) {

                // Request and parse the current page of movies.
                String response = tmdbClient.discoverMovies(page);
                List<Movie> pageMovies =
                        tmdbMovieData.parseDiscoverMovies(response);

                tmdbMovies.addAll(pageMovies);

                System.out.println("Retrieved TMDB page " + page);

                // Briefly pause between API requests.
                if (page < 15) {
                    Thread.sleep(250);
                }
            }

            System.out.println("Loaded "
                    + tmdbMovies.size() + " TMDB candidates.");

            // Select MovieLens candidates using the minimum vote count.
            RankingEngine rankingEngine = new RankingEngine();

            List<Movie> movieLensCandidates =
                    rankingEngine.selectMovieLensCandidates(
                            movieLensMovies, minimumVotes);

            System.out.println("Selected "
                    + movieLensCandidates.size()
                    + " MovieLens candidates.");

            // Merge both candidate lists and calculate combined ratings.
            List<Movie> combinedMovies =
                    rankingEngine.combineCandidates(
                            movieLensCandidates, tmdbMovies);

            // Sort movies from highest to lowest combined score.
            combinedMovies.sort(
                    Comparator.comparingDouble(
                            Movie::getCombinedScore
                    ).reversed()
            );

            System.out.println("\nTotal unique candidates: "
                    + combinedMovies.size());

            // Export the highest-ranked 250 movies to CSV.
            MovieExporter exporter = new MovieExporter();
            exporter.exportTop250(combinedMovies);

            // Display the top 20 movies in the console as a preview of the csv
            System.out.println("\nTOP 20 MOVIES:");

            for (int i = 0;
                    i < Math.min(20, combinedMovies.size());
                    i++) {

                Movie movie = combinedMovies.get(i);

                System.out.println((i + 1) + ". "
                        + movie.getTitle() + " ("
                        + movie.getReleaseYear() + ")");

                System.out.println("Combined Score: "
                        + String.format(
                                Locale.US,
                                "%.3f",
                                movie.getCombinedScore()));

                System.out.println("MovieLens Rating: "
                        + movie.getMovieLensAverageRating());

                System.out.println("TMDB Rating: "
                        + movie.getTmdbAverageRating());

                System.out.println();
            }

        } catch (NumberFormatException e) {
            System.out.println(
                    "Invalid input: Minimum votes must be a positive integer.");
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid input: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
