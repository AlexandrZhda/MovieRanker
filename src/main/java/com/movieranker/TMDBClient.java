
package com.movieranker;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class TMDBClient {

    // Stores the TMDB API Read Access Token used to authenticate requests
    private final String accessToken;

    // Handles sending HTTP requests and receiving responses from TMDB
    private final HttpClient httpClient;

    // Constructor: initializes the TMDB client and retrieves the API token
    public TMDBClient() {

        // Read the API token from the environment variable on the computer
        accessToken = System.getenv("TMDB_READ_ACCESS_TOKEN");

        // Make sure the API token exists before attempting any requests
        if (accessToken == null || accessToken.isEmpty()) {
            throw new IllegalStateException(
                    "TMDB access token not found!");
        }

        // Create an HTTP client that can be reused for multiple requests
        httpClient = HttpClient.newHttpClient();
    }

    // Retrieves detailed information about one movie using its TMDB ID
    public String getMovieDetails(int tmdbId)
            throws IOException, InterruptedException {

        // Build the URL using the movie's TMDB ID
        String url = "https://api.themoviedb.org/3/movie/" + tmdbId;

        // Create an HTTP GET request to retrieve the movie's information
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url)) // Specify the API endpoint
                .header("Authorization", "Bearer " + accessToken) // Authenticate
                .header("accept", "application/json") // Request JSON data
                .GET() // Specify that this is a GET request
                .build(); // Finish building the request

        // Send the request and store the response as a String
        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        // Check whether TMDB successfully processed the request
        if (response.statusCode() != 200) {
            throw new IOException(
                    "TMDB request failed: " + response.statusCode()
            );
        }

        // Return the JSON response so another class can process it
        return response.body();
    }

    // Retrieves a page of highly rated movies from TMDB's Discover API
    // reason for using the Discover API is to be able to filter movies by
    // highest ratings and minimum number of votes, so that I'm able to
    // minimize API requests to TMDB and avoid retrieving movies that with
    // possibly inflated ratings due to a small number of votes.
    public String discoverMovies(int page)
            throws IOException, InterruptedException {

        // Build the URL with filters and sorting options
        // only using movies with at least 5000 votes to unknown movies with a 
        // very small sample size of votes
        String url = "https://api.themoviedb.org/3/discover/movie"
                + "?sort_by=vote_average.desc" // Highest ratings first
                + "&vote_count.gte=5000"        // At least 5000 votes
                + "&include_adult=false"       // Exclude adult content
                + "&language=en-US"            // English movie information
                + "&page=" + page;             // Select which page to retrieve

        // Create an HTTP GET request to TMDB
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", "Bearer " + accessToken)
                .header("accept", "application/json")
                .GET()
                .build();

        // Send the request and store the response as a String
        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        // Check whether TMDB successfully processed the request
        if (response.statusCode() != 200) {
            throw new IOException(
                    "TMDB Discover request failed: "
                            + response.statusCode()
            );
        }

        // Return the JSON response so Jackson can parse it
        return response.body();
    }
}
