package org.heriberto.app.repository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface Repository<T> {

    List<T> findAll() throws SQLException;
    T byId(Long id) throws SQLException;
    T update(T t) throws SQLException;
    void remove(Long id) throws SQLException;
}
