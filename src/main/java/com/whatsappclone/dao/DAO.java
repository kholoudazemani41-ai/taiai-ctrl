package com.whatsappclone.dao;

import java.util.List;

public interface DAO<T, ID> {
    void create(T t);
    T findById(ID id);
    List<T> findAll();
    void update(T t);
    void delete(ID id);
}
