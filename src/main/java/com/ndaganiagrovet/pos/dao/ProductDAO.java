package com.ndaganiagrovet.pos.dao;

import com.ndaganiagrovet.pos.model.Product;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for managing agrovet products.
 */
public interface ProductDAO {

    /**
     * Retrieves all products ordered by name.
     *
     * @return list of all products
     * @throws SQLException if a database error occurs
     */
    List<Product> findAll() throws SQLException;

    /**
     * Finds a product by its primary key ID.
     *
     * @param productId the product ID
     * @return an Optional containing the Product if found, or empty otherwise
     * @throws SQLException if a database error occurs
     */
    Optional<Product> findById(int productId) throws SQLException;

    /**
     * Searches products whose name contains the given keyword (case-insensitive).
     *
     * @param keyword search text
     * @return matching products
     * @throws SQLException if a database error occurs
     */
    List<Product> searchByName(String keyword) throws SQLException;

    /**
     * Retrieves the current stock quantity for a product.
     *
     * @param productId the product ID
     * @return current stock quantity
     * @throws SQLException if the product is not found or a database error occurs
     */
    int getStock(int productId) throws SQLException;

    /**
     * Inserts a new product and populates its generated productId.
     *
     * @param product the product to create
     * @return the created product with generated ID
     * @throws SQLException if a database error occurs
     */
    Product create(Product product) throws SQLException;

    /**
     * Updates an existing product's details.
     *
     * @param product the product with updated values
     * @return true if a row was updated, false otherwise
     * @throws SQLException if a database error occurs
     */
    boolean update(Product product) throws SQLException;

    /**
     * Deletes a product by ID.
     *
     * @param productId the product ID to delete
     * @return true if a row was deleted, false otherwise
     * @throws SQLException if a database error occurs
     */
    boolean delete(int productId) throws SQLException;
}
