package com.example.billing.service;

import com.example.billing.config.DatabaseConfig;
import com.example.billing.dao.JdbcProductDao;
import com.example.billing.dao.ProductDao;
import com.example.billing.model.Product;
import com.example.billing.util.DataAccessException;
import com.example.billing.util.ValidationException;
import com.example.billing.util.Validator;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;

public class ProductService {
    private static final Logger logger = Logger.getLogger(ProductService.class.getName());
    private final ProductDao productDao;

    public ProductService() {
        this.productDao = new JdbcProductDao();
    }

    public Product findById(Long id) throws DataAccessException {
        try (Connection conn = DatabaseConfig.getConnection()) {
            return productDao.findById(id, conn);
        } catch (SQLException e) {
            throw new DataAccessException("Error finding product", e);
        }
    }

    public List<Product> findAll() throws DataAccessException {
        try (Connection conn = DatabaseConfig.getConnection()) {
            return productDao.findAll(conn);
        } catch (SQLException e) {
            throw new DataAccessException("Error finding all products", e);
        }
    }

    public List<Product> findActiveProducts() throws DataAccessException {
        try (Connection conn = DatabaseConfig.getConnection()) {
            return productDao.findActiveProducts(conn);
        } catch (SQLException e) {
            throw new DataAccessException("Error finding active products", e);
        }
    }

    public Long createProduct(Product product) throws ValidationException, DataAccessException {
        Validator.validateProductName(product.getName());
        Validator.validatePrice(product.getUnitPrice());
        Validator.validateTaxRate(product.getTaxRate());

        try (Connection conn = DatabaseConfig.getConnection()) {
            return productDao.insert(product, conn);
        } catch (SQLException e) {
            throw new DataAccessException("Error creating product", e);
        }
    }

    public void updateProduct(Product product) throws ValidationException, DataAccessException {
        Validator.validateProductName(product.getName());
        Validator.validatePrice(product.getUnitPrice());
        Validator.validateTaxRate(product.getTaxRate());

        try (Connection conn = DatabaseConfig.getConnection()) {
            productDao.update(product, conn);
        } catch (SQLException e) {
            throw new DataAccessException("Error updating product", e);
        }
    }

    public void deactivateProduct(Long id) throws DataAccessException {
        try (Connection conn = DatabaseConfig.getConnection()) {
            productDao.deactivate(id, conn);
        } catch (SQLException e) {
            throw new DataAccessException("Error deactivating product", e);
        }
    }
}
