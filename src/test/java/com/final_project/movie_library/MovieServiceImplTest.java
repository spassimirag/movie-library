package com.final_project.movie_library;

import com.final_project.movie_library.models.Movie;
import com.final_project.movie_library.repositories.MovieRepository;
import com.final_project.movie_library.services.MovieServiceImpl;
import com.final_project.movie_library.services.RatingEnrichmentService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class MovieServiceImplTest {

    @Mock
    MovieRepository movieRepository;

    @Mock
    RatingEnrichmentService ratingEnrichmentService;

    @InjectMocks
    MovieServiceImpl movieService;

    Movie movie;

    @BeforeEach
    void setUp() {
        movie = new Movie();
        movie.setId(1);
        movie.setTitle("Inception");
        movie.setDirector("Christopher Nolan");
        movie.setReleaseYear(2010);
    }

    @Test
    void create_Should_SaveMovieAndTriggerEnrichment() {
        Mockito.when(movieRepository.create(movie))
                .thenReturn(movie);

        Movie result = movieService.create(movie);

        Assertions.assertEquals(movie, result);
        Mockito.verify(movieRepository, times(1)).create(movie);
        Mockito.verify(ratingEnrichmentService, times(1))
                .enrichRating(movie.getId(), movie.getTitle());
    }

    @Test
    void getAll_Should_ReturnAllMovies() {
        Mockito.when(movieRepository.getAll())
                .thenReturn(List.of(movie));

        List<Movie> result = movieService.getAll();

        Assertions.assertEquals(1, result.size());
        Mockito.verify(movieRepository, times(1)).getAll();
    }

    @Test
    void getById_Should_ReturnMovie_When_MovieExists() {
        Mockito.when(movieRepository.getById(1))
                .thenReturn(movie);

        Movie result = movieService.getById(1);

        Assertions.assertEquals(movie, result);
    }

    @Test
    void update_Should_ModifyFieldsAndSaveMovie() {
        Movie incomingChanges = new Movie();
        incomingChanges.setId(1);
        incomingChanges.setTitle("Inception (Updated)");
        incomingChanges.setDirector("Christopher Nolan");
        incomingChanges.setReleaseYear(2010);

        Mockito.when(movieRepository.getById(1))
                .thenReturn(movie);
        Mockito.when(movieRepository.update(movie))
                .thenReturn(movie);

        movieService.update(incomingChanges);

        Assertions.assertEquals("Inception (Updated)", movie.getTitle());
        Mockito.verify(movieRepository, times(1)).update(movie);
    }

    @Test
    void delete_Should_CallRepositoryDelete() {
        movieService.delete(1);

        Mockito.verify(movieRepository, times(1)).delete(1);
    }
}