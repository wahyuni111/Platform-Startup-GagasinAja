package com.gagasinaja.contract;

import com.gagasinaja.exception.DatabaseException;
import java.util.List;

/**
 * Interface generik kontrak operasi CRUD dasar pada lapisan JDBC DAO.
 * Setiap kelas DAO mengimplementasikan interface ini (Relasi Realization).
 *
 * @param <T>  Tipe entitas domain (Model)
 * @param <ID> Tipe primary key entitas
 */
public interface CrudRepository<T, ID> {

    void save(T entity) throws DatabaseException;

    T findById(ID id) throws DatabaseException;

    List<T> findAll() throws DatabaseException;

    boolean update(T entity) throws DatabaseException;

    boolean deleteById(ID id) throws DatabaseException;
}
