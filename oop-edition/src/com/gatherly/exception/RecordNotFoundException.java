package com.gatherly.exception;

/**
 * EXCEPTION HANDLING (custom, checked exception)
 * Thrown by DAO classes when a lookup by id finds no matching row.
 */
public class RecordNotFoundException extends Exception {
    public RecordNotFoundException(String entity, int id) {
        super(entity + " with id " + id + " was not found.");
    }
}
