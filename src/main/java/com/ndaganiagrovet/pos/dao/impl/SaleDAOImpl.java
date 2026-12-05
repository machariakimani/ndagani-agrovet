package com.ndaganiagrovet.pos.dao.impl;

import com.ndaganiagrovet.pos.dao.SaleDAO;
import com.ndaganiagrovet.pos.database.DatabaseConnection;
import com.ndaganiagrovet.pos.model.DailySalesRow;
import com.ndaganiagrovet.pos.model.PaymentMethod;
import com.ndaganiagrovet.pos.model.Sale;
import com.ndaganiagrovet.pos.model.SaleItem;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of {@link SaleDAO} with transactional stock verification.
 */
public class SaleDAOImpl implements SaleDAO {

    private static final String INSERT_SALE =
            "INSERT INTO sales (user_id, sale_time, payment_method, mpesa_code, total) VALUES (?, ?, ?, ?, ?)";
    private static final String INSERT_SALE_ITEM =
            "INSERT INTO sale_items (sale_id, product_id, quantity, line_total) VALUES (?, ?, ?, ?)";
    private static final String LOCK_PRODUCT_STOCK =
            "SELECT name, stock FROM products WHERE product_id = ? FOR UPDATE";
    private static final String DEDUCT_STOCK =
            "UPDATE products SET stock = stock - ? WHERE product_id = ? AND stock >= ?";
    private static final String SELECT_SALE_BY_ID =
            "SELECT sale_id, user_id, sale_time, payment_method, mpesa_code, total FROM sales WHERE sale_id = ?";
    private static final String SELECT_ALL_SALES =
            "SELECT sale_id, user_id, sale_time, payment_method, mpesa_code, total FROM sales ORDER BY sale_time DESC";
    private static final String SELECT_ITEMS_BY_SALE_ID =
            "SELECT sale_id, product_id, quantity, line_total FROM sale_items WHERE sale_id = ?";
    private static final String SELECT_DAILY_REPORT =
            "SELECT p.product_id, p.name, SUM(si.quantity) AS qty_sold, SUM(si.line_total) AS amount_earned "
            + "FROM sale_items si "
            + "JOIN sales s ON si.sale_id = s.sale_id "
            + "JOIN products p ON si.product_id = p.product_id "
            + "WHERE DATE(s.sale_time) = ? "
            + "GROUP BY p.product_id, p.name "
            + "ORDER BY amount_earned DESC";
    private static final String SELECT_DAILY_TOTAL =
            "SELECT COALESCE(SUM(total), 0) AS daily_total FROM sales WHERE DATE(sale_time) = ?";

    @Override
    public int saveSale(Sale sale) throws SQLException {
        if (sale == null || sale.getItems() == null || sale.getItems().isEmpty()) {
            throw new IllegalArgumentException("Sale must contain at least one item.");
        }

        Connection conn = DatabaseConnection.getConnection();
        try {
            conn.setAutoCommit(false);

            int saleId = insertSaleHeader(conn, sale);
            sale.setSaleId(saleId);

            try (PreparedStatement lockStmt = conn.prepareStatement(LOCK_PRODUCT_STOCK);
                 PreparedStatement itemStmt = conn.prepareStatement(INSERT_SALE_ITEM);
                 PreparedStatement stockStmt = conn.prepareStatement(DEDUCT_STOCK)) {

                for (SaleItem item : sale.getItems()) {
                    if (item.getQuantity() <= 0) {
                        throw new SQLException("Quantity must be positive for product ID: " + item.getProductId());
                    }

                    // Lock the product row in this transaction to prevent negative stock races.
                    lockStmt.setInt(1, item.getProductId());
                    try (ResultSet rs = lockStmt.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Product not found with ID: " + item.getProductId());
                        }
                        String productName = rs.getString("name");
                        int availableStock = rs.getInt("stock");
                        if (availableStock < item.getQuantity()) {
                            throw new SQLException(
                                    "Insufficient stock for " + productName
                                            + ": available " + availableStock
                                            + ", requested " + item.getQuantity());
                        }
                    }

                    item.setSaleId(saleId);
                    itemStmt.setInt(1, saleId);
                    itemStmt.setInt(2, item.getProductId());
                    itemStmt.setInt(3, item.getQuantity());
                    itemStmt.setBigDecimal(4, item.getLineTotal());
                    itemStmt.executeUpdate();

                    stockStmt.setInt(1, item.getQuantity());
                    stockStmt.setInt(2, item.getProductId());
                    stockStmt.setInt(3, item.getQuantity());
                    int updatedRows = stockStmt.executeUpdate();
                    if (updatedRows == 0) {
                        throw new SQLException("Failed to deduct stock for product ID: " + item.getProductId());
                    }
                }
            }

            conn.commit();
            return saleId;
        } catch (SQLException | RuntimeException e) {
            try {
                conn.rollback();
            } catch (SQLException rollbackEx) {
                e.addSuppressed(rollbackEx);
            }
            if (e instanceof SQLException sqlEx) {
                throw sqlEx;
            }
            throw new SQLException("Sale transaction failed and was rolled back.", e);
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
                // Best effort before closing connection.
            }
            conn.close();
        }
    }

    private int insertSaleHeader(Connection conn, Sale sale) throws SQLException {
        LocalDateTime saleTime = sale.getSaleTime() != null ? sale.getSaleTime() : LocalDateTime.now();
        String mpesaCode = sale.getMpesaCode() != null ? sale.getMpesaCode().trim() : "";

        try (PreparedStatement ps = conn.prepareStatement(INSERT_SALE, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, sale.getUserId());
            ps.setTimestamp(2, Timestamp.valueOf(saleTime));
            ps.setString(3, sale.getPaymentMethod().name());
            ps.setString(4, mpesaCode);
            ps.setBigDecimal(5, sale.getTotal());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Creating sale failed, no sale_id generated.");
    }

    @Override
    public Optional<Sale> findById(int saleId) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_SALE_BY_ID)) {
            ps.setInt(1, saleId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Sale sale = mapSaleRow(rs);
                    sale.setItems(findItemsBySaleId(saleId));
                    return Optional.of(sale);
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Sale> findAll() throws SQLException {
        List<Sale> sales = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL_SALES);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                sales.add(mapSaleRow(rs));
            }
        }
        return sales;
    }

    @Override
    public List<SaleItem> findItemsBySaleId(int saleId) throws SQLException {
        List<SaleItem> items = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ITEMS_BY_SALE_ID)) {
            ps.setInt(1, saleId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(new SaleItem(
                            rs.getInt("sale_id"),
                            rs.getInt("product_id"),
                            rs.getInt("quantity"),
                            rs.getBigDecimal("line_total")
                    ));
                }
            }
        }
        return items;
    }

    @Override
    public List<DailySalesRow> getDailySalesReport(LocalDate date) throws SQLException {
        if (date == null) {
            throw new IllegalArgumentException("Report date must not be null.");
        }
        List<DailySalesRow> rows = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_DAILY_REPORT)) {
            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new DailySalesRow(
                            rs.getInt("product_id"),
                            rs.getString("name"),
                            rs.getInt("qty_sold"),
                            rs.getBigDecimal("amount_earned")
                    ));
                }
            }
        }
        return rows;
    }

    @Override
    public BigDecimal getDailyTotal(LocalDate date) throws SQLException {
        if (date == null) {
            throw new IllegalArgumentException("Date must not be null.");
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_DAILY_TOTAL)) {
            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal total = rs.getBigDecimal("daily_total");
                    return total != null ? total : BigDecimal.ZERO;
                }
            }
        }
        return BigDecimal.ZERO;
    }

    private Sale mapSaleRow(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("sale_time");
        return new Sale(
                rs.getInt("sale_id"),
                rs.getInt("user_id"),
                ts != null ? ts.toLocalDateTime() : null,
                PaymentMethod.valueOf(rs.getString("payment_method")),
                rs.getString("mpesa_code"),
                rs.getBigDecimal("total")
        );
    }
}
