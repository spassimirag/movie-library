package com.final_project.movie_library.services;

import com.final_project.movie_library.models.Movie;
import com.final_project.movie_library.repositories.MovieRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MovieServiceImpl implements MovieService {

    private final MovieRepository movieRepository;
    private final RatingEnrichmentService ratingEnrichmentService;

    public MovieServiceImpl(MovieRepository movieRepository,
                            RatingEnrichmentService ratingEnrichmentService) {
        this.movieRepository = movieRepository;
        this.ratingEnrichmentService = ratingEnrichmentService;
    }

    @Override
    public Movie create(Movie movie) {
        Movie saved = movieRepository.create(movie);
        ratingEnrichmentService.enrichRating(saved.getId(), saved.getTitle());
        System.out.println("[" + Thread.currentThread().getName() + "] Handling POST request");
        return saved;
    }

    @Override
    public List<Movie> getAll() {
        return movieRepository.getAll();
    }

    @Override
    public Movie getById(int id) {
        return movieRepository.getById(id);
    }

    @Override
    public Movie update(Movie movie) {
        Movie existing = movieRepository.getById(movie.getId());

        existing.setTitle(movie.getTitle());
        existing.setDirector(movie.getDirector());
        existing.setReleaseYear(movie.getReleaseYear());

        return movieRepository.update(existing);
    }

    @Override
    public void delete(int id) {
        movieRepository.delete(id);
    }
}
