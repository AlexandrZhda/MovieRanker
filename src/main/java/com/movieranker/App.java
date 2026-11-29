package com.movieranker;

import java.util.ArrayList;
import java.util.List;

public class App {

    public static void main(String[] args) {

        try {
            // Create the objects needed to communicate with TMDB
            TMDBClient tmdbClient = new TMDBClient();
            TMDBMovieData tmdbMovieData = new TMDBMovieData();

            // Store all movies retrieved from TMDB
            List<Movie> tmdbMovies = new ArrayList<>();

            // Retrieve the first 15 pages of highly rated movies
            for (int page = 1; page <= 15; page++) {

                // Request one page of movies from TMDB
                String response = tmdbClient.discoverMovies(page);

                // Convert the JSON response into Movie objects
                List<Movie> pageMovies =
                        tmdbMovieData.parseDiscoverMovies(response);

                // Add this page's movies to our full candidate list
                tmdbMovies.addAll(pageMovies);

                // Display progress
                System.out.println("Retrieved page " + page
                        + " (" + tmdbMovies.size() + " movies total)");

                // Briefly pause between requests
                if (page < 15) {
                    Thread.sleep(250);
                }
            }

            // Display the total number of movies retrieved
            System.out.println("\nTotal TMDB movies: " + tmdbMovies.size());

            // Display the first five movies
            System.out.println("\nFirst five results:");

            for (int i = 0; i < Math.min(5, tmdbMovies.size()); i++) {

                Movie movie = tmdbMovies.get(i);

                System.out.println(movie.getTitle() + " (" +
                        movie.getReleaseYear() + ")");
                System.out.println("TMDB Rating: " +
                        movie.getTmdbAverageRating());
                System.out.println("TMDB Votes: " +
                        movie.getTmdbVoteCount());
                System.out.println();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}