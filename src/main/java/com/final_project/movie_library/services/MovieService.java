package com.final_project.movie_library.services;

import com.final_project.movie_library.models.Movie;

import java.util.List;

public interface MovieService {
    Movie create(Movie movie);

    List<Movie> getAll();

    Movie getById(int id);

    Movie update(Movie movie);

    void delete(int id);
}