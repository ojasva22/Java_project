package com.example.billing.dao;

import com.example.billing.model.Customer;
import com.example.billing.util.DataAccessException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcCustomerDao implements CustomerDao {

    @Override
    public Customer findById(Long id, Connection conn) throws DataAccessException {
        String sql = "SELECT id, name, mobile_number, email, address, created_at, updated_at FROM CUSTOMER WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToCustomer(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error finding customer by id: " + id, e);
        }
    }

    @Override
    public Customer findByMobileNumber(String mobileNumber, Connection conn) throws DataAccessException {
        String sql = "SELECT id, name, mobile_number, email, address, created_at, updated_at FROM CUSTOMER WHERE mobile_number = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, mobileNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToCustomer(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error finding customer by mobile number: " + mobileNumber, e);
        }
    }

    @Override
    public List<Customer> findAll(Connection conn) throws DataAccessException {
        String sql = "SELECT id, name, mobile_number, email, address, created_at, updated_at FROM CUSTOMER ORDER BY name";
        List<Customer> customers = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                customers.add(mapRowToCustomer(rs));
            }
            return customers;
        } catch (SQLException e) {
            throw new DataAccessException("Error finding all customers", e);
        }
    }

    @Override
    public Long insert(Customer customer, Connection conn) throws DataAccessException {
        String sql = "INSERT INTO CUSTOMER (name, mobile_number, email, address) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, customer.getName());
            stmt.setString(2, customer.getMobileNumber());
            stmt.setString(3, customer.getEmail());
            stmt.setString(4, customer.getAddress());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
                throw new DataAccessException("Failed to get generated customer id");
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error inserting customer", e);
        }
    }

    @Override
    public void update(Customer customer, Connection conn) throws DataAccessException {
        String sql = "UPDATE CUSTOMER SET name = ?, email = ?, address = ? WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, customer.getName());
            stmt.setString(2, customer.getEmail());
            stmt.setString(3, customer.getAddress());
            stmt.setLong(4, customer.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error updating customer", e);
        }
    }

    @Override
    public void delete(Long id, Connection conn) throws DataAccessException {
        String sql = "DELETE FROM CUSTOMER WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error deleting customer", e);
        }
    }

    private Customer mapRowToCustomer(ResultSet rs) throws SQLException {
        Customer customer = new Customer();
        customer.setId(rs.getLong("id"));
        customer.setName(rs.getString("name"));
        customer.setMobileNumber(rs.getString("mobile_number"));
        customer.setEmail(rs.getString("email"));
        customer.setAddress(rs.getString("address"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            customer.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            customer.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        return customer;
    }
}
