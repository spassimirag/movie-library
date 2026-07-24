package com.final_project.movie_library.controllers;

import com.final_project.movie_library.helpers.MovieMapper;
import com.final_project.movie_library.models.Movie;
import com.final_project.movie_library.models.dtos.MovieRequestDTO;
import com.final_project.movie_library.models.dtos.MovieResponseDTO;
import com.final_project.movie_library.services.MovieService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movies")
public class MovieRestController {

    private final MovieService movieService;
    private final MovieMapper movieMapper;

    public MovieRestController(MovieService movieService, MovieMapper movieMapper) {
        this.movieService = movieService;
        this.movieMapper = movieMapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MovieResponseDTO create(@Valid @RequestBody MovieRequestDTO dto) {
        Movie movie = movieMapper.fromDTO(dto);
        Movie saved = movieService.create(movie);
        return movieMapper.toDTO(saved);
    }

    @GetMapping
    public List<MovieResponseDTO> getAll() {
        List<Movie> movies = movieService.getAll();
        return movieMapper.toDTO(movies);
    }

    @GetMapping("/{id}")
    public MovieResponseDTO getById(@PathVariable int id) {
        Movie movie = movieService.getById(id);
        return movieMapper.toDTO(movie);
    }

    @PutMapping("/{id}")
    public MovieResponseDTO update(@PathVariable int id, @Valid @RequestBody MovieRequestDTO dto) {
        Movie movie = movieMapper.fromDTO(id, dto);
        Movie updated = movieService.update(movie);
        return movieMapper.toDTO(updated);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable int id) {
        movieService.delete(id);
    }
}