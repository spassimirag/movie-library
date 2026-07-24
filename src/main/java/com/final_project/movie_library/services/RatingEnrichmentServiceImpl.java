package com.final_project.movie_library.services;

import com.final_project.movie_library.models.Movie;
import com.final_project.movie_library.models.dtos.OmdbResponseDTO;
import com.final_project.movie_library.repositories.MovieRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class RatingEnrichmentServiceImpl implements RatingEnrichmentService {

    private final RestTemplate restTemplate;
    private final MovieRepository movieRepository;

    @Value("${omdb.api.key}")
    private String apiKey;

    public RatingEnrichmentServiceImpl(RestTemplate restTemplate, MovieRepository movieRepository) {
        this.restTemplate = restTemplate;
        this.movieRepository = movieRepository;
    }

    @Override
    @Async("ratingExecutor")
    public void enrichRating(int movieId, String movieTitle) {

        try {
            String encodedTitle = URLEncoder.encode(movieTitle, StandardCharsets.UTF_8);
            String url = "http://www.omdbapi.com/?t=" + encodedTitle + "&apikey=" + apiKey;

            OmdbResponseDTO response = restTemplate.getForObject(url, OmdbResponseDTO.class);

            boolean found = response != null
                    && "True".equalsIgnoreCase(response.getResponse())
                    && response.getImdbRating() != null
                    && !"N/A".equalsIgnoreCase(response.getImdbRating());

            if (found) {
                Movie movie = movieRepository.getById(movieId);
                movie.setRating(Double.parseDouble(response.getImdbRating()));
                movieRepository.update(movie);
            }

            System.out.println("[" + Thread.currentThread().getName() + "] Finished enrichment for movie " + movieId);
        }

        catch (Exception e) {
            System.err.println("Rating enrichment failed for movie id " + movieId + ": " + e.getMessage());
        }
    }
}
