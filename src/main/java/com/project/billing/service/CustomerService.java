package com.example.billing.service;

import com.example.billing.config.DatabaseConfig;
import com.example.billing.dao.CustomerDao;
import com.example.billing.dao.JdbcCustomerDao;
import com.example.billing.model.Customer;
import com.example.billing.util.DataAccessException;
import com.example.billing.util.ValidationException;
import com.example.billing.util.Validator;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;

public class CustomerService {
    private static final Logger logger = Logger.getLogger(CustomerService.class.getName());
    private final CustomerDao customerDao;

    public CustomerService() {
        this.customerDao = new JdbcCustomerDao();
    }

    public Customer findById(Long id) throws DataAccessException {
        try (Connection conn = DatabaseConfig.getConnection()) {
            return customerDao.findById(id, conn);
        } catch (SQLException e) {
            throw new DataAccessException("Error finding customer", e);
        }
    }

    public Customer findByMobileNumber(String mobileNumber) throws DataAccessException {
        try (Connection conn = DatabaseConfig.getConnection()) {
            return customerDao.findByMobileNumber(mobileNumber, conn);
        } catch (SQLException e) {
            throw new DataAccessException("Error finding customer by mobile", e);
        }
    }

    public List<Customer> findAll() throws DataAccessException {
        try (Connection conn = DatabaseConfig.getConnection()) {
            return customerDao.findAll(conn);
        } catch (SQLException e) {
            throw new DataAccessException("Error finding all customers", e);
        }
    }

    public Long createCustomer(Customer customer) throws ValidationException, DataAccessException {

        Validator.validateCustomerName(customer.getName());
        Validator.validateMobileNumber(customer.getMobileNumber());

        try (Connection conn = DatabaseConfig.getConnection()) {
            Customer existing = customerDao.findByMobileNumber(customer.getMobileNumber(), conn);
            if (existing != null) {
                throw new ValidationException("Customer with mobile number " + customer.getMobileNumber() + " already exists");
            }

            return customerDao.insert(customer, conn);
        } catch (SQLException e) {
            throw new DataAccessException("Error creating customer", e);
        }
    }

    public void updateCustomer(Customer customer) throws ValidationException, DataAccessException {
        Validator.validateCustomerName(customer.getName());

        try (Connection conn = DatabaseConfig.getConnection()) {
            customerDao.update(customer, conn);
        } catch (SQLException e) {
            throw new DataAccessException("Error updating customer", e);
        }
    }
}
