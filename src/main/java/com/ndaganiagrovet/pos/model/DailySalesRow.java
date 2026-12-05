package com.ndaganiagrovet.pos.model;

import java.math.BigDecimal;

/**
 * Represents one aggregated product row in a daily sales report.
 */
public class DailySalesRow {

    private final int productId;
    private final String productName;
    private final int quantitySold;
    private final BigDecimal amountEarned;

    public DailySalesRow(int productId, String productName, int quantitySold, BigDecimal amountEarned) {
        this.productId = productId;
        this.productName = productName;
        this.quantitySold = quantitySold;
        this.amountEarned = amountEarned;
    }

    public int getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantitySold() {
        return quantitySold;
    }

    public BigDecimal getAmountEarned() {
        return amountEarned;
    }
}
