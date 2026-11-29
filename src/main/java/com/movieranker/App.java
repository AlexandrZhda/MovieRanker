package com.movieranker;

import java.util.List;

public class App {

    public static void main(String[] args) {

        MovieLensReader reader = new MovieLensReader();

        try {
            reader.downloadDataset();
            reader.extractDataset();

            List<Movie> movies = reader.readMovies();
            reader.readLinks(movies);
            reader.readRatings(movies);

            // Display the first five movies
            for (int i = 0; i < 5; i++) {
                Movie movie = movies.get(i);

                System.out.println(movie.getTitle() + " (" +
                        movie.getReleaseYear() + ")");
                System.out.println("IMDb ID: " + movie.getImdbId());
                System.out.println("TMDB ID: " + movie.getTmdbId());
                System.out.println("MovieLens Average Rating: " +
                        movie.getMovieLensAverageRating());
                System.out.println("MovieLens Vote Count: " +
                        movie.getMovieLensVoteCount());
                System.out.println();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}