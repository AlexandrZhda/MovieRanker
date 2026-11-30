# MovieRanker

MovieRanker is a Java application that combines movie ratings from multiple sources to generate a unified ranking of the top 250 movies of all time.

## The Problem

Different movie-rating websites have different user demographics and audiences, which can lead to discrepancies between their lists of the highest-rated movies. MovieRanker aims to address this by combining ratings from multiple sources into a unified ranking, providing a broader representation of highly rated movies.

## How It Works

1. **Retrieve Movie Data from MovieLens:** Download movie information and user ratings from the MovieLens Latest Small dataset.
2. **Retrieve Movie Data from TMDB:** Use the TMDB API to retrieve additional movie ratings and information.
3. **Match Movies:** Match movies between the two sources using their TMDB identifiers.
4. **Select Candidates:** Select up to 250 MovieLens movies that meet the minimum vote-count requirement and retrieve additional candidates from TMDB.
5. **Calculate Combined Scores:** Convert MovieLens ratings to a 10-point scale and combine them with TMDB ratings using an equal 50/50 weighting when both ratings are available.
6. **Generate Rankings:** Sort movies by their combined scores.
7. **Export Results:** Save the rankings to a CSV file.

<img width="592" height="472" alt="SystemDiagram drawio" src="https://github.com/user-attachments/assets/f3c4f068-e602-49b8-8ca7-ff4205c8b0bb" />

## Tech Stack

- **Language:** Java 25
- **Build Tool:** Maven
- **Libraries:** Jackson (JSON parsing), `java.net.http` (HTTP requests), `java.util` (data structures), `java.io` (file input/output), `java.nio.file` (file management), `java.util.zip` (ZIP extraction)
- **External Data Sources:** TMDB API, MovieLens Latest Small Dataset

## Setup

### Requirements

- Java 25 or later
- Maven
- A TMDB account and API Read Access Token

### Installing Maven

If Maven is not already installed, follow the instructions for your operating system.

**Windows**

1. Open PowerShell.
2. Run:

```powershell
winget install Apache.Maven
```

3. Verify the installation:

```powershell
mvn -version
```

If `winget` cannot find the package, follow the [official Maven installation instructions](https://maven.apache.org/install.html).

**macOS**

1. Open Terminal.
2. Check whether Homebrew is installed:

```bash
brew --version
```

3. If Homebrew is not installed, follow the instructions at [brew.sh](https://brew.sh/).
4. Install Maven:

```bash
brew install maven
```

5. Verify the installation:

```bash
mvn -version
```

### 1. Clone the Repository

```bash
git clone https://github.com/AlexandrZhda/MovieRanker.git
cd MovieRanker
```

### 2. Obtain a TMDB API Read Access Token

1. Create an account or sign in at [The Movie Database (TMDB)](https://www.themoviedb.org/).
2. Navigate to your [API settings](https://www.themoviedb.org/settings/api).
3. Follow the instructions to request API access.
4. When asked to provide your application details, use the following information:
   - **Application Name:** MovieRanker
   - **Application URL:** https://github.com/AlexandrZhda/MovieRanker
   - **Application Description:** MovieRanker is an educational Java project that uses the TMDB API to retrieve movie ratings and information and combine them with MovieLens ratings to generate a movie ranking.
5. Once API access is approved, locate the **API Read Access Token** in your API settings.

### 3. Configure Your API Token

Set your token as an environment variable in your terminal.

**Windows PowerShell:**

```powershell
$env:TMDB_READ_ACCESS_TOKEN="YOUR_TMDB_READ_ACCESS_TOKEN"
```

**macOS Terminal:**

```bash
export TMDB_READ_ACCESS_TOKEN="YOUR_TMDB_READ_ACCESS_TOKEN"
```

Replace the placeholder with your actual token. These commands only set the variable for the current terminal session, so you will need to set it again when opening a new terminal.

**Important:** Do not share your token or commit it to GitHub.

### 4. Compile the Project

```bash
mvn clean compile
```

### 5. Run MovieRanker

Run with the default minimum of **50 MovieLens votes**:

```bash
mvn exec:java "-Dexec.mainClass=com.movieranker.App"
```

You can customize the minimum number of MovieLens votes by adding a command-line argument after `-Dexec.args=`.

For example, to require at least **100 MovieLens votes**:

```bash
mvn exec:java "-Dexec.mainClass=com.movieranker.App" "-Dexec.args=100"
```

**Command-line argument: `minimumVotes`**

- Determines the minimum number of user ratings a movie must have in the MovieLens dataset to be considered as a MovieLens candidate.
- Defaults to `50` if no argument is provided.
- Must be a positive integer greater than zero.
- Only one argument is accepted.

To change the minimum, replace `100` in `-Dexec.args=100` with your desired number. For example, `-Dexec.args=200` sets the minimum to 200 votes.

The generated ranking will be saved to `output/top250.csv`.

## Ranking Methodology

- MovieLens ratings are originally on a 0.5–5.0 scale and are multiplied by 2 to convert them to a 1–10 scale.
- When a movie has ratings from both sources, its combined score is calculated using a 50/50 weighted average.
- If a movie only has a rating from one source, that rating is used as its combined score.
- Movies are sorted in descending order by their combined scores.

## Demo

Watch the [MovieRanker Video Walkthrough](https://www.youtube.com/watch?v=qXJ4vhd6GJ4) to see a demo the application in action

## Roadmap

### MVP (Version 1.0)

- [x] Collect movie data and ratings from the MovieLens dataset and TMDB API.
- [x] Match movies between the two sources using TMDB identifiers.
- [x] Calculate combined scores using ratings from both sources.
- [x] Sort movies based on their combined ratings.
- [x] Generate and export a unified ranking of up to 250 movies.

### Future Improvements (Version 2.0+)

- [x] Allow users to customize the minimum number of MovieLens votes through a command-line argument.
- [ ] Allow users to customize the weights assigned to different rating sources.
- [ ] Integrate additional movie-rating sources.
- [ ] Develop a GUI to display movie information and posters.
- [ ] Improve the candidate-selection process to include a broader range of movies.

## Author

Alexandr Zhdanov, https://github.com/AlexandrZhda
