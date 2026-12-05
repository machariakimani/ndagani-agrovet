package com.ndaganiagrovet.pos.dao;

import com.ndaganiagrovet.pos.model.DailySalesRow;
import com.ndaganiagrovet.pos.model.Sale;
import com.ndaganiagrovet.pos.model.SaleItem;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for recording and retrieving sales transactions.
 */
public interface SaleDAO {

    /**
     * Saves a sale, inserts all its sale items, and deducts product stock inside
     * a single all-or-nothing database transaction.
     *
     * @param sale the sale with its line items
     * @return the generated sale_id
     * @throws SQLException if stock is insufficient or any database step fails
     */
    int saveSale(Sale sale) throws SQLException;

    /**
     * Finds a sale and its line items by sale ID.
     *
     * @param saleId the sale ID
     * @return an Optional containing the Sale if found, or empty otherwise
     * @throws SQLException if a database error occurs
     */
    Optional<Sale> findById(int saleId) throws SQLException;

    /**
     * Retrieves all sales ordered from newest to oldest.
     *
     * @return list of all sales
     * @throws SQLException if a database error occurs
     */
    List<Sale> findAll() throws SQLException;

    /**
     * Retrieves all line items belonging to a specific sale.
     *
     * @param saleId the sale ID
     * @return list of SaleItem records
     * @throws SQLException if a database error occurs
     */
    List<SaleItem> findItemsBySaleId(int saleId) throws SQLException;

    /**
     * Loads the quantity sold and amount earned per product for a specific date.
     *
     * @param date the report date
     * @return list of aggregated daily sales rows
     * @throws SQLException if a database error occurs
     */
    List<DailySalesRow> getDailySalesReport(LocalDate date) throws SQLException;

    /**
     * Calculates the total sales revenue for a specific date.
     *
     * @param date the target date
     * @return total revenue in KES (zero if no sales)
     * @throws SQLException if a database error occurs
     */
    BigDecimal getDailyTotal(LocalDate date) throws SQLException;
}
