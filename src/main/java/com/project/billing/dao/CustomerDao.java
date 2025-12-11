package com.example.billing.dao;

import com.example.billing.model.Customer;
import com.example.billing.util.DataAccessException;
import java.sql.Connection;
import java.util.List;

public interface CustomerDao {
    Customer findById(Long id, Connection conn) throws DataAccessException;
    Customer findByMobileNumber(String mobileNumber, Connection conn) throws DataAccessException;
    List<Customer> findAll(Connection conn) throws DataAccessException;
    Long insert(Customer customer, Connection conn) throws DataAccessException;
    void update(Customer customer, Connection conn) throws DataAccessException;
    void delete(Long id, Connection conn) throws DataAccessException;
}
