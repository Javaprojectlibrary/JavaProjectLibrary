package com.library.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Generic in-memory repository implementation backed by a {@link Map}.
 * Uses {@link LinkedHashMap} to preserve insertion order deterministically.
 *
 * @param <T>  entity type
 * @param <ID> identifier type
 */
public class InMemoryRepository<T, ID> implements Repository<T, ID> {

    private final Map<ID, T> storage = new LinkedHashMap<>();

    @Override
    public void save(ID id, T entity) {
        if (id == null) {
            throw new IllegalArgumentException("Entity ID must not be null.");
        }
        if (entity == null) {
            throw new IllegalArgumentException("Entity must not be null.");
        }
        storage.put(id, entity);
    }

    @Override
    public Optional<T> findById(ID id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public boolean deleteById(ID id) {
        if (id == null) {
            return false;
        }
        return storage.remove(id) != null;
    }

    @Override
    public boolean existsById(ID id) {
        if (id == null) {
            return false;
        }
        return storage.containsKey(id);
    }
}
