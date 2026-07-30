package com.final_project.movie_library.models.dtos;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class MovieRequestDTO {

    @NotBlank(message = "Title is required")
    @Size(min = 5, message = "Title must be at least 5 symbols")
    @Size(max = 255, message = "Title must be no longer than 255 symbols")
    private String title;

    private String director;

    @Min(value = 1888, message = "Release year must be after 1888")
    @Max(value = 2100, message = "Release year must be realistic")
    private Integer releaseYear;

    public MovieRequestDTO() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDirector() {
        return director;
    }

    public void setDirector(String director) {
        this.director = director;
    }

    public Integer getReleaseYear() {
        return releaseYear;
    }

    public void setReleaseYear(Integer releaseYear) {
        this.releaseYear = releaseYear;
    }
}
