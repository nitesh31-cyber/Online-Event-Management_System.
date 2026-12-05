package com.gatherly.dao;

import com.gatherly.exception.RecordNotFoundException;
import java.sql.SQLException;
import java.util.List;

/**
 * COLLECTIONS & GENERICS
 * A generic interface: <T> is a placeholder for whatever entity a concrete
 * DAO works with (User, EventRecord, ...). Writing it once here means
 * UserDAO, EventDAO etc. all share the exact same CRUD contract without
 * copy-pasting method signatures, and each returns a properly-typed
 * List<T> instead of a raw, unchecked List.
 *
 * OOP — INTERFACES
 * This is also a plain interface: AbstractDAO<T> implements it, and every
 * concrete DAO inherits that implementation.
 */
public interface Repository<T> {
    T findById(int id) throws SQLException, RecordNotFoundException;
    List<T> findAll() throws SQLException;
    int save(T entity) throws SQLException;
    void update(T entity) throws SQLException;
    void deleteById(int id) throws SQLException;
}
