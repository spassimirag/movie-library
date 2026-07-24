package com.final_project.movie_library.repositories;

import com.final_project.movie_library.exceptions.ResourceNotFoundException;
import com.final_project.movie_library.models.Movie;
import jakarta.persistence.EntityNotFoundException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class MovieRepositoryImpl implements MovieRepository {

    private final SessionFactory sessionFactory;

    @Autowired
    public MovieRepositoryImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public List<Movie> getAll() {
        try (Session session = sessionFactory.openSession()) {
            Query<Movie> query = session.createQuery(
                    "from Movie m",
                    Movie.class
            );

            return query.list();
        }
    }

    @Override
    public Movie getById(int id) {
        try (Session session = sessionFactory.openSession()) {
            Movie movie = session.find(Movie.class, id);

            if (movie == null) {
                throw new ResourceNotFoundException("Movie not found");
            }

            return movie;
        }
    }

    @Override
    public Movie create(Movie movie) {
        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();
            session.persist(movie);
            session.getTransaction().commit();
        }

        return movie;
    }

    @Override
    public Movie update(Movie movie) {
        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();
            session.merge(movie);
            session.getTransaction().commit();
        }
        return movie;
    }

    @Override
    public void delete(int id) {
        Movie movieToDelete = getById(id);

        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();
            session.remove(session.merge(movieToDelete));
            session.getTransaction().commit();
        }
    }
}
