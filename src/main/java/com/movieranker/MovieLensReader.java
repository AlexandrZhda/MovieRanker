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

public class MovieLensReader {
    // URL where im downloading MovieLens dataset from
    private static final String DATASET_URL =
        "https://files.grouplens.org/datasets/movielens/ml-latest-small.zip";

    // Main folder where downloaded data is stored
    private static final Path DATA_DIRECTORY = Paths.get("data");

    // location of downloaded zip file
    private static final Path ZIP_FILE =
        DATA_DIRECTORY.resolve("ml-latest-small.zip");

    // location of extracted dataset
    private static final Path EXTRACT_DIRECTORY =
        DATA_DIRECTORY.resolve("ml-latest-small");

    public void downloadDataset() throws IOException, InterruptedException {
        // Create the data directory if it doesn't exist
        Files.createDirectories(DATA_DIRECTORY);

        // Create an HTTP client
        HttpClient client = HttpClient.newHttpClient();

        // Create a request to download the MovieLens dataset
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(DATASET_URL))
                .GET()
                .build();

        // Send the request and save the response to the ZIP file
        HttpResponse<Path> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofFile(ZIP_FILE)
        );

        // Check whether the download succeeded
        if (response.statusCode() != 200) {
            throw new IOException("Failed to download MovieLens dataset. Status: "
                    + response.statusCode());
        }

        System.out.println("MovieLens dataset downloaded successfully!");
    }

    public void extractDataset() throws IOException {
        // Get the absolute path of the extraction directory
        Path absoluteDirectory = EXTRACT_DIRECTORY.toAbsolutePath().normalize();

        // Create the extraction directory
        Files.createDirectories(absoluteDirectory);

        // Open the ZIP file
        try (ZipInputStream zipInput = new ZipInputStream(
                Files.newInputStream(ZIP_FILE))) {

            ZipEntry entry;

            // Process each file inside the ZIP
            while ((entry = zipInput.getNextEntry()) != null) {

                // Determine where this file should be extracted
                Path outputPath = absoluteDirectory.resolve(entry.getName())
                        .normalize();

                // Make sure the file stays inside the extraction directory
                if (!outputPath.startsWith(absoluteDirectory)) {
                    throw new IOException("Invalid ZIP entry path");
                }

                // Create directories or extract files
                if (entry.isDirectory()) {
                    Files.createDirectories(outputPath);
                } else {
                    Files.createDirectories(outputPath.getParent());

                    Files.copy(zipInput, outputPath,
                            java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                }

                zipInput.closeEntry();
            }
        }

        System.out.println("MovieLens dataset extracted successfully!");
    }

    public List<Movie> readMovies() throws IOException {
        // Locate movies.csv
        Path moviesFile = EXTRACT_DIRECTORY
                .resolve("ml-latest-small")
                .resolve("movies.csv");

        // Create a list to store our Movie objects
        List<Movie> movies = new ArrayList<>();

        // Open and read the CSV file
        try (Reader reader = Files.newBufferedReader(
                moviesFile, StandardCharsets.UTF_8);

            CSVParser csvParser = CSVFormat.DEFAULT.builder()
                    .setHeader()
                    .setSkipHeaderRecord(true)
                    .get()
                    .parse(reader)) {

            // Read each row in the CSV file
            for (CSVRecord record : csvParser) {

                // Extract the movie ID and title
                int movieId = Integer.parseInt(record.get("movieId"));
                String title = record.get("title");

                // Extract the release year from the title
                int releaseYear = 0;

                Matcher matcher = Pattern.compile("\\((\\d{4})\\)$")
                        .matcher(title);

                if (matcher.find()) {
                    releaseYear = Integer.parseInt(matcher.group(1));

                    // Remove the year from the title
                    title = title.substring(0, matcher.start()).trim();
                }

                // Create a Movie object
                Movie movie = new Movie(
                        movieId,
                        null,
                        null,
                        title,
                        releaseYear
                );

                // Add the movie to our list
                movies.add(movie);
            }
        }

        System.out.println("Loaded " + movies.size() + " movies!");

        return movies;
    }

    public void readLinks(List<Movie> movies) throws IOException {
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
                String imdbId = record.get("imdbId");
                String tmdbId = record.get("tmdbId");
                if (movie != null) {
                    if (!imdbId.isEmpty()) {
                        movie.setImdbId(imdbId);
                    }

                    if (!tmdbId.isEmpty()) {
                        movie.setTmdbId(Integer.parseInt(tmdbId));
                    }
                }
            }
        }
    }

    public void readRatings(List<Movie> movies) throws IOException {
        // stores the sum of ratings for each movie key is movieId
        Map<Integer, Double> ratingSums = new HashMap<>();
        // stores the count of ratings for each movie key is movieId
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
            for (CSVRecord record : csvParser) {
                int movieId = Integer.parseInt(record.get("movieId"));
                double rating = Double.parseDouble(record.get("rating"));
                
                // getorDefault gets value for key if it exists, otherwise returns default value (0.0 for sums, 0 for counts)
                ratingSums.put(movieId,
                        ratingSums.getOrDefault(movieId, 0.0) + rating);

                ratingCounts.put(movieId,
                        ratingCounts.getOrDefault(movieId, 0) + 1);
            }
        }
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