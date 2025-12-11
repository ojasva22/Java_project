package com.example.billing.dao;

import com.example.billing.model.Product;
import com.example.billing.util.DataAccessException;
import java.sql.Connection;
import java.util.List;

public interface ProductDao {
    Product findById(Long id, Connection conn) throws DataAccessException;
    List<Product> findAll(Connection conn) throws DataAccessException;
    List<Product> findActiveProducts(Connection conn) throws DataAccessException;
    Long insert(Product product, Connection conn) throws DataAccessException;
    void update(Product product, Connection conn) throws DataAccessException;
    void deactivate(Long id, Connection conn) throws DataAccessException;
}

