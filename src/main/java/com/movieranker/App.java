package com.movieranker;

import java.util.List;

public class App {

    public static void main(String[] args) {

        MovieLensReader reader = new MovieLensReader();

        try {
            reader.downloadDataset();
            reader.extractDataset();

            List<Movie> movies = reader.readMovies();

            // Display the first five movies
            for (int i = 0; i < 5; i++) {
                Movie movie = movies.get(i);

                System.out.println(
                        movie.getTitle() + " (" +
                        movie.getReleaseYear() + ")"
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}