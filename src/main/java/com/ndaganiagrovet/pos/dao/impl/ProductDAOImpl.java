package com.ndaganiagrovet.pos.dao.impl;

import com.ndaganiagrovet.pos.dao.ProductDAO;
import com.ndaganiagrovet.pos.database.DatabaseConnection;
import com.ndaganiagrovet.pos.model.Product;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of {@link ProductDAO}.
 */
public class ProductDAOImpl implements ProductDAO {

    private static final String SELECT_ALL =
            "SELECT product_id, name, category, unit_price, stock, reorder_level FROM products ORDER BY name";
    private static final String SELECT_BY_ID =
            "SELECT product_id, name, category, unit_price, stock, reorder_level FROM products WHERE product_id = ?";
    private static final String SEARCH_BY_NAME =
            "SELECT product_id, name, category, unit_price, stock, reorder_level FROM products WHERE name LIKE ? ORDER BY name";
    private static final String SELECT_STOCK =
            "SELECT stock FROM products WHERE product_id = ?";
    private static final String INSERT_PRODUCT =
            "INSERT INTO products (name, category, unit_price, stock, reorder_level) VALUES (?, ?, ?, ?, ?)";
    private static final String UPDATE_PRODUCT =
            "UPDATE products SET name = ?, category = ?, unit_price = ?, stock = ?, reorder_level = ? WHERE product_id = ?";
    private static final String DELETE_PRODUCT =
            "DELETE FROM products WHERE product_id = ?";

    @Override
    public List<Product> findAll() throws SQLException {
        List<Product> products = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                products.add(mapRow(rs));
            }
        }
        return products;
    }

    @Override
    public Optional<Product> findById(int productId) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Product> searchByName(String keyword) throws SQLException {
        List<Product> products = new ArrayList<>();
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SEARCH_BY_NAME)) {
            ps.setString(1, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapRow(rs));
                }
            }
        }
        return products;
    }

    @Override
    public int getStock(int productId) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_STOCK)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("stock");
                }
            }
        }
        throw new SQLException("Product not found with ID: " + productId);
    }

    @Override
    public Product create(Product product) throws SQLException {
        if (product == null) {
            throw new IllegalArgumentException("Product must not be null.");
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_PRODUCT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, product.getName());
            ps.setString(2, product.getCategory());
            ps.setBigDecimal(3, product.getUnitPrice());
            ps.setInt(4, product.getStock());
            ps.setInt(5, product.getReorderLevel());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    product.setProductId(keys.getInt(1));
                }
            }
        }
        return product;
    }

    @Override
    public boolean update(Product product) throws SQLException {
        if (product == null) {
            throw new IllegalArgumentException("Product must not be null.");
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_PRODUCT)) {
            ps.setString(1, product.getName());
            ps.setString(2, product.getCategory());
            ps.setBigDecimal(3, product.getUnitPrice());
            ps.setInt(4, product.getStock());
            ps.setInt(5, product.getReorderLevel());
            ps.setInt(6, product.getProductId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int productId) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_PRODUCT)) {
            ps.setInt(1, productId);
            return ps.executeUpdate() > 0;
        }
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        return new Product(
                rs.getInt("product_id"),
                rs.getString("name"),
                rs.getString("category"),
                rs.getBigDecimal("unit_price"),
                rs.getInt("stock"),
                rs.getInt("reorder_level")
        );
    }
}
