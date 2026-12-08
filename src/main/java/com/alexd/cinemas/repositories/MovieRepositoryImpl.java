package com.alexd.cinemas.repositories;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.sql.DataSource;

import org.springframework.jdbc.datasource.init.UncategorizedScriptException;
import org.springframework.stereotype.Repository;

import com.alexd.cinemas.models.Movie;

@Repository
public class MovieRepositoryImpl implements MovieRepository {
    private final DataSource source;

    public MovieRepositoryImpl(DataSource source) {
        this.source = source;
    }

    private Movie extractMovie(ResultSet resultSet) throws SQLException {
        return new Movie(resultSet.getLong(1), resultSet.getString(2), resultSet.getInt(3));
    }

    @Override
    public List<Movie> findAll() {
        try {
            Connection connection = this.source.getConnection();
            PreparedStatement statement = connection.prepareStatement("SELECT * FROM movies;");
            List<Movie> movies = new ArrayList<>();
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                Movie movie = new Movie(resultSet.getLong(1), resultSet.getString(2), resultSet.getInt(3));
                movies.add(movie);
            }
            connection.close();
            return movies;
        } catch (SQLException e) {
            throw new UncategorizedScriptException("Error in findAll", e);
        }
    }

    @Override
    public Optional<Movie> findById(Long id) {
        try {
            PreparedStatement statement = this.source.getConnection().prepareStatement(
                    "SELECT * FROM movies WHERE id = ?;");
            statement.setLong(1, id);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return Optional.of(extractMovie(resultSet));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException("Error in findById", e);
        }
    }

    @Override
    public Movie create(Movie movie) {
        try {
            PreparedStatement statement = this.source.getConnection().prepareStatement(
                    "INSERT INTO movies (title, released) VALUES (?, ?);",
                    Statement.RETURN_GENERATED_KEYS);

            statement.setString(1, movie.title());
            statement.setInt(2, movie.released());
            int row = statement.executeUpdate();

            if (row == 0) {
                throw new SQLException("Failed to create Movie = " + movie.toString());
            }

            ResultSet generatedKeys = statement.getGeneratedKeys();
            if (generatedKeys.next()) {
                Long id = generatedKeys.getLong(1);
                return new Movie(id, movie.title(), movie.released());
            } else {
                throw new SQLException("Creating movie failed, no ID obtained.");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error in create", e);
        }
    }

    @Override
    public void deleteById(Long id) {
        try {
            PreparedStatement statement = this.source.getConnection().prepareStatement(
                    "DELETE FROM movies WHERE id=?;", Statement.RETURN_GENERATED_KEYS);

            statement.setLong(1, id);

            int row = statement.executeUpdate();

            if (row == 0) {
                throw new SQLException("Failed to delete Movie ID = " + id);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error in deleteById", e);
        }
    }
}
