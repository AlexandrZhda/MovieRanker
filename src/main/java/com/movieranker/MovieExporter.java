
package com.movieranker;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class MovieExporter {

    // Exports the highest-ranked movies to a CSV file
    public void exportTop250(List<Movie> movies) throws IOException {

        // Create the output directory if it does not already exist
        Path outputDirectory = Paths.get("output");
        Files.createDirectories(outputDirectory);

        // Specify where the CSV file will be saved
        Path outputFile = outputDirectory.resolve("top250.csv");

        // Open the file for writing
        try (BufferedWriter writer =
                     Files.newBufferedWriter(outputFile)) {

            // Write the CSV column headers
            writer.write(
                    "Rank,Title,Release Year,MovieLens Rating,"
                    + "MovieLens Votes,TMDB Rating,TMDB Votes,"
                    + "Combined Score"
            );

            writer.newLine();

            // Export at most 250 movies
            int limit = Math.min(250, movies.size());

            for (int i = 0; i < limit; i++) {

                // Retrieve the movie at the current ranking position
                Movie movie = movies.get(i);

                // Write the movie's ranking and information
                writer.write(
                        (i + 1) + ","
                        + escapeCsv(movie.getTitle()) + ","
                        + movie.getReleaseYear() + ","
                        + movie.getMovieLensAverageRating() + ","
                        + movie.getMovieLensVoteCount() + ","
                        + movie.getTmdbAverageRating() + ","
                        + movie.getTmdbVoteCount() + ","
                        + String.format("%.3f", movie.getCombinedScore())
                );

                writer.newLine();
            }
        }

        // Display where the file was saved
        System.out.println(
                "\nTop 250 exported to: " + outputFile.toAbsolutePath()
        );
    }

    // Escapes special characters so movie titles remain valid CSV values
    private String escapeCsv(String value) {

        // Replace quotation marks with escaped quotation marks
        String escaped = value.replace("\"", "\"\"");

        // Wrap the title in quotation marks
        return "\"" + escaped + "\"";
    }
}
