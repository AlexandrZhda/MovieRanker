package com.movieranker;

import java.io.IOException;
import java.io.Reader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

// Downloads, extracts, and reads movie information and ratings from MovieLens.
public class MovieLensReader {

    // URL where the MovieLens dataset is hosted.
    private static final String DATASET_URL =
            "https://files.grouplens.org/datasets/movielens/ml-latest-small.zip";

    // Main folder where downloaded data is stored.
    private static final Path DATA_DIRECTORY = Paths.get("data");

    // Location of the downloaded ZIP file.
    private static final Path ZIP_FILE =
            DATA_DIRECTORY.resolve("ml-latest-small.zip");

    // Location where the dataset is extracted.
    private static final Path EXTRACT_DIRECTORY =
            DATA_DIRECTORY.resolve("ml-latest-small");

    // Pattern used to extract a four-digit release year from a movie title.
    private static final Pattern YEAR_PATTERN =
            Pattern.compile("\\((\\d{4})\\)$");

    // Downloads the MovieLens dataset ZIP file.
    public void downloadDataset() throws IOException, InterruptedException {

        // Create the data directory if it doesn't exist.
        Files.createDirectories(DATA_DIRECTORY);

        // Create an HTTP client to download the dataset.
        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(DATASET_URL))
                .GET()
                .build();

        // Send the request and save the response to the ZIP file.
        HttpResponse<Path> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofFile(ZIP_FILE)
        );

        // Check whether the download succeeded.
        if (response.statusCode() != 200) {
            throw new IOException(
                    "Failed to download MovieLens dataset. Status: "
                            + response.statusCode()
            );
        }

        System.out.println("MovieLens dataset downloaded successfully!");
    }

    // Extracts the downloaded ZIP file into the data directory.
    public void extractDataset() throws IOException {

        Path absoluteDirectory =
                EXTRACT_DIRECTORY.toAbsolutePath().normalize();

        Files.createDirectories(absoluteDirectory);

        // Open the ZIP file and process each entry.
        try (ZipInputStream zipInput = new ZipInputStream(
                Files.newInputStream(ZIP_FILE))) {

            ZipEntry entry;

            while ((entry = zipInput.getNextEntry()) != null) {

                // Determine where this entry should be extracted.
                Path outputPath = absoluteDirectory
                        .resolve(entry.getName())
                        .normalize();

                // Prevent ZIP entries from extracting files outside the data directory.
                if (!outputPath.startsWith(absoluteDirectory)) {
                    throw new IOException("Invalid ZIP entry path");
                }

                // Create directories or extract files.
                if (entry.isDirectory()) {
                    Files.createDirectories(outputPath);
                } else {
                    Files.createDirectories(outputPath.getParent());

                    Files.copy(
                            zipInput,
                            outputPath,
                            java.nio.file.StandardCopyOption.REPLACE_EXISTING
                    );
                }

                zipInput.closeEntry();
            }
        }

        System.out.println("MovieLens dataset extracted successfully!");
    }

    // Reads movie IDs and titles from movies.csv.
    public List<Movie> readMovies() throws IOException {

        Path moviesFile = EXTRACT_DIRECTORY
                .resolve("ml-latest-small")
                .resolve("movies.csv");

        List<Movie> movies = new ArrayList<>();

        try (Reader reader = Files.newBufferedReader(
                moviesFile, StandardCharsets.UTF_8);

             CSVParser csvParser = CSVFormat.DEFAULT.builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .get()
                     .parse(reader)) {

            for (CSVRecord record : csvParser) {

                int movieId = Integer.parseInt(record.get("movieId"));
                String title = record.get("title");

                // Extract the release year from the end of the movie title.
                int releaseYear = 0;

                Matcher matcher = YEAR_PATTERN.matcher(title);

                if (matcher.find()) {
                    releaseYear = Integer.parseInt(matcher.group(1));

                    // Remove the year from the title.
                    title = title.substring(0, matcher.start()).trim();
                }

                // Create a Movie object using the MovieLens information.
                Movie movie = new Movie(
                        movieId, null, title, releaseYear
                );

                movies.add(movie);
            }
        }

        System.out.println("Loaded " + movies.size() + " movies!");

        return movies;
    }

    // Matches MovieLens movies with their corresponding TMDB IDs using links.csv.
    public void readLinks(List<Movie> movies) throws IOException {

        // Create a map for quickly finding movies by their MovieLens ID.
        Map<Integer, Movie> movieMap = new HashMap<>();

        for (Movie movie : movies) {
            movieMap.put(movie.getMovieLensId(), movie);
        }

        Path linksFile = EXTRACT_DIRECTORY
                .resolve("ml-latest-small")
                .resolve("links.csv");

        try (Reader reader = Files.newBufferedReader(
                linksFile, StandardCharsets.UTF_8);

             CSVParser csvParser = CSVFormat.DEFAULT.builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .get()
                     .parse(reader)) {

            for (CSVRecord record : csvParser) {

                int movieId = Integer.parseInt(record.get("movieId"));
                Movie movie = movieMap.get(movieId);
                String tmdbId = record.get("tmdbId");

                // Store the TMDB ID if a matching movie and ID exist.
                if (movie != null && !tmdbId.isEmpty()) {
                    movie.setTmdbId(Integer.parseInt(tmdbId));
                }
            }
        }
    }

    // Calculates the average MovieLens rating and vote count for each movie.
    public void readRatings(List<Movie> movies) throws IOException {

        // Store the sum of ratings for each movie, using its MovieLens ID as the key.
        Map<Integer, Double> ratingSums = new HashMap<>();

        // Store the number of ratings for each movie.
        Map<Integer, Integer> ratingCounts = new HashMap<>();

        Path ratingsFile = EXTRACT_DIRECTORY
                .resolve("ml-latest-small")
                .resolve("ratings.csv");

        try (Reader reader = Files.newBufferedReader(
                ratingsFile, StandardCharsets.UTF_8);

             CSVParser csvParser = CSVFormat.DEFAULT.builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .get()
                     .parse(reader)) {

            // Calculate the total rating and vote count for each movie.
            for (CSVRecord record : csvParser) {

                int movieId = Integer.parseInt(record.get("movieId"));
                double rating = Double.parseDouble(record.get("rating"));

                ratingSums.put(
                        movieId,
                        ratingSums.getOrDefault(movieId, 0.0) + rating
                );

                ratingCounts.put(
                        movieId,
                        ratingCounts.getOrDefault(movieId, 0) + 1
                );
            }
        }

        // Calculate and store the average rating and vote count for each movie.
        for (Movie movie : movies) {

            int movieId = movie.getMovieLensId();

            int count = ratingCounts.getOrDefault(movieId, 0);
            double sum = ratingSums.getOrDefault(movieId, 0.0);

            if (count > 0) {
                movie.setMovieLensAverageRating(sum / count);
                movie.setMovieLensVoteCount(count);
            }
        }
    }
}
