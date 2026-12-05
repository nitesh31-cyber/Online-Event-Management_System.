package com.gatherly.service;

import com.gatherly.dao.UserDAO;
import com.gatherly.exception.DuplicateEmailException;
import com.gatherly.exception.InvalidCredentialsException;
import com.gatherly.exception.RecordNotFoundException;
import com.gatherly.model.User;

import java.sql.SQLException;

/**
 * EXCEPTION HANDLING in practice: this class deliberately converts a "row not
 * found" (RecordNotFoundException, from the DAO) into InvalidCredentialsException,
 * so a failed login never reveals whether the problem was the email or the
 * password — that distinction matters for security, not just for style.
 */
public class AuthService {

    private final UserDAO userDAO;

    public AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public User login(String email, String password) throws SQLException, InvalidCredentialsException {
        try {
            String storedHash = userDAO.findPasswordHash(email);
            if (!PasswordHasher.verify(password, storedHash)) {
                throw new InvalidCredentialsException();
            }
            return userDAO.findByEmail(email);
        } catch (RecordNotFoundException noSuchEmail) {
            // Translated into the same exception a wrong password would throw (see class comment above).
            throw new InvalidCredentialsException();
        }
    }

    public int signUp(String name, String email, String rawPassword, String title, String role)
            throws SQLException, DuplicateEmailException {
        String hash = PasswordHasher.hash(rawPassword);
        return userDAO.save(name, email, hash, title, role);
    }
}
