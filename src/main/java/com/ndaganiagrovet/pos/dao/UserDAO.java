package com.ndaganiagrovet.pos.dao;

import com.ndaganiagrovet.pos.model.User;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for managing system users.
 */
public interface UserDAO {

    /**
     * Finds a user by their unique username.
     *
     * @param username the username to look up
     * @return an Optional containing the User if found, or empty otherwise
     * @throws SQLException if a database error occurs
     */
    Optional<User> findByUsername(String username) throws SQLException;

    /**
     * Finds a user by their primary key ID.
     *
     * @param userId the user ID
     * @return an Optional containing the User if found, or empty otherwise
     * @throws SQLException if a database error occurs
     */
    Optional<User> findById(int userId) throws SQLException;

    /**
     * Retrieves all users ordered by username.
     *
     * @return list of all users
     * @throws SQLException if a database error occurs
     */
    List<User> findAll() throws SQLException;

    /**
     * Inserts a new user into the database and sets the generated userId.
     *
     * @param user the user to create
     * @return the created user with generated ID
     * @throws SQLException if a database error occurs
     */
    User create(User user) throws SQLException;
}
