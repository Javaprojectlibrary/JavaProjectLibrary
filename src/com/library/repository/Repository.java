package com.library.repository;

import java.util.List;
import java.util.Optional;

/**
 * Generic repository interface defining standard CRUD operations.
 *
 * @param <T>  entity type stored by this repository
 * @param <ID> identifier type used to index entities
 */
public interface Repository<T, ID> {

    void save(ID id, T entity);

    Optional<T> findById(ID id);

    List<T> findAll();

    boolean deleteById(ID id);

    boolean existsById(ID id);
}
