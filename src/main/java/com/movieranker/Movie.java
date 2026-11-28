package com.movieranker;

/*
 * Class that will be used to store movies
 */
public class Movie {

    // Movie identification
    private int movieLensId;
    private Integer tmdbId;
    private String imdbId;

    // Movie information
    private String title;
    private int releaseYear;

    // MovieLens ratings
    private double movieLensAverageRating;
    private int movieLensVoteCount;

    // TMDB ratings
    private double tmdbAverageRating;
    private int tmdbVoteCount;

    // Final calculated ranking score
    private double combinedScore;

    public Movie(int movieLensId, Integer tmdbId, String imdbId,
                 String title, int releaseYear) {
        this.movieLensId = movieLensId;
        this.tmdbId = tmdbId;
        this.imdbId = imdbId;
        this.title = title;
        this.releaseYear = releaseYear;
    }

    public int getMovieLensId() {
        return movieLensId;
    }

    public Integer getTmdbId() {
        return tmdbId;
    }

    public void setTmdbId(Integer tmdbId) {
        this.tmdbId = tmdbId;
    }

    public String getImdbId() {
        return imdbId;
    }

    public void setImdbId(String imdbId) {
        this.imdbId = imdbId;
    }

    public String getTitle() {
        return title;
    }

    public int getReleaseYear() {
        return releaseYear;
    }

    public double getMovieLensAverageRating() {
        return movieLensAverageRating;
    }

    public void setMovieLensAverageRating(double rating) {
        this.movieLensAverageRating = rating;
    }

    public int getMovieLensVoteCount() {
        return movieLensVoteCount;
    }

    public void setMovieLensVoteCount(int count) {
        this.movieLensVoteCount = count;
    }

    public double getTmdbAverageRating() {
        return tmdbAverageRating;
    }

    public void setTmdbAverageRating(double rating) {
        this.tmdbAverageRating = rating;
    }

    public int getTmdbVoteCount() {
        return tmdbVoteCount;
    }

    public void setTmdbVoteCount(int count) {
        this.tmdbVoteCount = count;
    }

    public double getCombinedScore() {
        return combinedScore;
    }

    public void setCombinedScore(double score) {
        this.combinedScore = score;
    }
}