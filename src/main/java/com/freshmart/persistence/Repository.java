package com.freshmart.persistence;

import java.util.List;
import java.util.Optional;

// basic storage operations for one entity type
public interface Repository<T, ID> {

    // load all records
    List<T> findAll();

    // find one record by ID
    Optional<T> findById(ID id);

    // insert or update record
    T save(T item);

    // delete record by ID
    void delete(ID id);
}
