USE movie_library;

CREATE TABLE IF NOT EXISTS movies (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    title         VARCHAR(255) NOT NULL,
    director      VARCHAR(255),
    release_year  INT,
    rating        DOUBLE
    );