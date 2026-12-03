package com.ndaganiagrovet.pos.model;

import java.math.BigDecimal;

/**
 * Represents a single line item in a sale, mapped to the sale_items table.
 */
public class SaleItem {

    private int saleId;
    private int productId;
    private int quantity;
    private BigDecimal lineTotal;

    public SaleItem() {
    }

    public SaleItem(int productId, int quantity, BigDecimal lineTotal) {
        this.productId = productId;
        this.quantity = quantity;
        this.lineTotal = lineTotal;
    }

    public SaleItem(int saleId, int productId, int quantity, BigDecimal lineTotal) {
        this.saleId = saleId;
        this.productId = productId;
        this.quantity = quantity;
        this.lineTotal = lineTotal;
    }

    public int getSaleId() {
        return saleId;
    }

    public void setSaleId(int saleId) {
        this.saleId = saleId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getLineTotal() {
        return lineTotal;
    }

    public void setLineTotal(BigDecimal lineTotal) {
        this.lineTotal = lineTotal;
    }

    @Override
    public String toString() {
        return "SaleItem{"
                + "saleId=" + saleId
                + ", productId=" + productId
                + ", quantity=" + quantity
                + ", lineTotal=" + lineTotal
                + '}';
    }
}
