package com.ndaganiagrovet.pos.service;

import com.ndaganiagrovet.pos.dao.UserDAO;
import com.ndaganiagrovet.pos.dao.impl.UserDAOImpl;
import com.ndaganiagrovet.pos.model.User;
import com.ndaganiagrovet.pos.security.PasswordUtil;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Service responsible for authenticating users against stored PBKDF2 password hashes.
 */
public class AuthService {

    private final UserDAO userDAO;

    public AuthService() {
        this(new UserDAOImpl());
    }

    public AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    /**
     * Authenticates a user by username and plain-text password.
     *
     * @param username the supplied username
     * @param password the supplied plain-text password
     * @return an Optional containing the authenticated User if credentials are valid
     * @throws SQLException if the database cannot be queried
     */
    public Optional<User> authenticate(String username, String password) throws SQLException {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            return Optional.empty();
        }

        Optional<User> userOpt = userDAO.findByUsername(username.trim());
        if (userOpt.isEmpty()) {
            return Optional.empty();
        }

        User user = userOpt.get();
        if (PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
            return Optional.of(user);
        }
        return Optional.empty();
    }
}
