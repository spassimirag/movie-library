package com.final_project.movie_library.helpers;

import com.final_project.movie_library.models.Movie;
import com.final_project.movie_library.models.dtos.MovieRequestDTO;
import com.final_project.movie_library.models.dtos.MovieResponseDTO;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MovieMapper {

    public Movie fromDTO(MovieRequestDTO dto) {
        Movie movie = new Movie();
        movie.setTitle(dto.getTitle());
        movie.setDirector(dto.getDirector());
        movie.setReleaseYear(dto.getReleaseYear());
        return movie;
    }

    public Movie fromDTO(int id, MovieRequestDTO dto) {
        Movie movie = fromDTO(dto);
        movie.setId(id);
        return movie;
    }

    public MovieResponseDTO toDTO(Movie movie) {
        return new MovieResponseDTO(
                movie.getId(),
                movie.getTitle(),
                movie.getDirector(),
                movie.getReleaseYear(),
                movie.getRating()
        );
    }

    public List<MovieResponseDTO> toDTO(List<Movie> movies) {
        return movies.stream().map(this::toDTO).toList();
    }
}