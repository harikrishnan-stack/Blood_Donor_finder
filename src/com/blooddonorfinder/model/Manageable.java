package com.blooddonorfinder.model;

import com.blooddonorfinder.exception.DonorNotFoundException;
import com.blooddonorfinder.exception.InvalidInputException;
import java.util.List;

/**
 * Common CRUD contract implemented by service classes managing domain entities.
 *
 * @param <T> the managed entity type
 */
public interface Manageable<T> {

    void add(T item) throws InvalidInputException;

    void update(T item) throws InvalidInputException, DonorNotFoundException;

    void delete(String id) throws DonorNotFoundException;

    T findById(String id) throws DonorNotFoundException;

    List<T> getAll();
}
