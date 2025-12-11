package com.example.billing.dao;

import com.example.billing.model.Product;
import com.example.billing.util.DataAccessException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class JdbcProductDao implements ProductDao {
    
    @Override
    public Product findById(Long id, Connection conn) throws DataAccessException {
        String sql = "SELECT id, name, description, unit_price, tax_rate, is_active FROM PRODUCT WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToProduct(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error finding product by id: " + id, e);
        }
    }
    
    @Override
    public List<Product> findAll(Connection conn) throws DataAccessException {
        String sql = "SELECT id, name, description, unit_price, tax_rate, is_active FROM PRODUCT ORDER BY name";
        List<Product> products = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                products.add(mapRowToProduct(rs));
            }
            return products;
        } catch (SQLException e) {
            throw new DataAccessException("Error finding all products", e);
        }
    }
    
    @Override
    public List<Product> findActiveProducts(Connection conn) throws DataAccessException {
        String sql = "SELECT id, name, description, unit_price, tax_rate, is_active FROM PRODUCT WHERE is_active = TRUE ORDER BY name";
        List<Product> products = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                products.add(mapRowToProduct(rs));
            }
            return products;
        } catch (SQLException e) {
            throw new DataAccessException("Error finding active products", e);
        }
    }
    
    @Override
    public Long insert(Product product, Connection conn) throws DataAccessException {
        String sql = "INSERT INTO PRODUCT (name, description, unit_price, tax_rate, is_active) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, product.getName());
            stmt.setString(2, product.getDescription());
            stmt.setBigDecimal(3, product.getUnitPrice());
            stmt.setBigDecimal(4, product.getTaxRate());
            stmt.setBoolean(5, product.getIsActive());
            stmt.executeUpdate();
            
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
                throw new DataAccessException("Failed to get generated product id");
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error inserting product", e);
        }
    }
    
    @Override
    public void update(Product product, Connection conn) throws DataAccessException {
        String sql = "UPDATE PRODUCT SET name = ?, description = ?, unit_price = ?, tax_rate = ?, is_active = ? WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, product.getName());
            stmt.setString(2, product.getDescription());
            stmt.setBigDecimal(3, product.getUnitPrice());
            stmt.setBigDecimal(4, product.getTaxRate());
            stmt.setBoolean(5, product.getIsActive());
            stmt.setLong(6, product.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error updating product", e);
        }
    }
    
    @Override
    public void deactivate(Long id, Connection conn) throws DataAccessException {
        String sql = "UPDATE PRODUCT SET is_active = FALSE WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error deactivating product", e);
        }
    }
    
    private Product mapRowToProduct(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setId(rs.getLong("id"));
        product.setName(rs.getString("name"));
        product.setDescription(rs.getString("description"));
        product.setUnitPrice(rs.getBigDecimal("unit_price"));
        product.setTaxRate(rs.getBigDecimal("tax_rate"));
        product.setIsActive(rs.getBoolean("is_active"));
        return product;
    }
}

