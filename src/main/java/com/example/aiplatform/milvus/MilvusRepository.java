package com.example.aiplatform.milvus;

import java.util.List;

public interface MilvusRepository<T, ID> {

    T save(T entity);
    List<T> saveAll(List<T> entities);
    T findById(ID id);
    List<T> findAll();
    void deleteById(ID id);
    void delete(T entity);
    boolean existsById(ID id);
    long count();

}
