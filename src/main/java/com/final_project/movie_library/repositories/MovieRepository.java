package com.final_project.movie_library.repositories;

import com.final_project.movie_library.models.Movie;

import java.util.List;

public interface MovieRepository {

    List<Movie> getAll();

    Movie getById(int id);

    Movie create(Movie movie);

    Movie update(Movie movie);

    void delete(int id);
}
