package com.alexd.cinemas.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.datasource.init.UncategorizedScriptException;

import com.alexd.cinemas.models.Movie;

@ExtendWith(MockitoExtension.class)
class MovieRepositoryImplErrorTest {
    @Mock
    private DataSource source;

    @Mock
    private Connection connection;

    @Mock
    private PreparedStatement statement;

    @Mock
    private ResultSet resultSet;

    private MovieRepository repo;

    @BeforeEach
    void setUp() {
        repo = new MovieRepositoryImpl(source);
    }

    @Test
    void findAll_should_wrapSQLException() throws Exception {
        SQLException failure = new SQLException("connection failed");
        when(source.getConnection()).thenThrow(failure);

        UncategorizedScriptException exception = assertThrows(UncategorizedScriptException.class,
                () -> repo.findAll());

        assertEquals("Error in findAll", exception.getMessage());
        assertEquals(failure, exception.getCause());
    }

    @Test
    void findById_should_wrapSQLException() throws Exception {
        SQLException failure = new SQLException("connection failed");
        when(source.getConnection()).thenThrow(failure);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> repo.findById(1L));

        assertEquals("Error in findById", exception.getMessage());
        assertEquals(failure, exception.getCause());
    }

    @Test
    void create_should_wrapSQLException_when_noRowsInserted() throws Exception {
        when(source.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString(), eq(Statement.RETURN_GENERATED_KEYS)))
                .thenReturn(statement);
        when(statement.executeUpdate()).thenReturn(0);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> repo.create(new Movie(0L, "A Movie", 2024)));

        assertEquals("Error in create", exception.getMessage());
        assertInstanceOf(SQLException.class, exception.getCause());
    }

    @Test
    void create_should_wrapSQLException_when_noGeneratedKeyReturned() throws Exception {
        when(source.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString(), eq(Statement.RETURN_GENERATED_KEYS)))
                .thenReturn(statement);
        when(statement.executeUpdate()).thenReturn(1);
        when(statement.getGeneratedKeys()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(false);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> repo.create(new Movie(0L, "A Movie", 2024)));

        assertEquals("Error in create", exception.getMessage());
        assertEquals("Creating movie failed, no ID obtained.", exception.getCause().getMessage());
    }

    @Test
    void deleteById_should_wrapSQLException_when_noRowsDeleted() throws Exception {
        when(source.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString(), eq(Statement.RETURN_GENERATED_KEYS)))
                .thenReturn(statement);
        when(statement.executeUpdate()).thenReturn(0);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> repo.deleteById(99L));

        assertEquals("Error in deleteById", exception.getMessage());
        assertEquals("Failed to delete Movie ID = 99", exception.getCause().getMessage());
        verify(statement).setLong(1, 99L);
    }
}
