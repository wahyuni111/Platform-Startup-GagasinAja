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
// [PBO - INTERFACE & GENERICS]: Interface adalah kontrak method tanpa isi (belum ada kodenya).
// Simbol <T, ID> artinya tipe data fleksibel (Generics) agar bisa dipakai ulang oleh semua kelas DAO.
public interface CrudRepository<T, ID> {

    // [PBO - ABSTRAKSI KONTRAK CRUD]: Setiap kelas DAO yang memakai 'implements CrudRepository'
    // wajib menuliskan isi dari ke-5 method Create, Read, Update, Delete di bawah ini.
    void save(T entity) throws DatabaseException;

    T findById(ID id) throws DatabaseException;

    List<T> findAll() throws DatabaseException;

    boolean update(T entity) throws DatabaseException;

    boolean deleteById(ID id) throws DatabaseException;
}
