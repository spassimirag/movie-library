package com.final_project.movie_library.models.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;

public class OmdbResponseDTO {

    @JsonProperty("Title")
    private String title;

    private String imdbRating;

    @JsonProperty("Response")
    private String response;     // OMDb returns "True"/"False" as a string


    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getImdbRating() {
        return imdbRating;
    }

    public void setImdbRating(String imdbRating) {
        this.imdbRating = imdbRating;
    }

    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
    }
}
