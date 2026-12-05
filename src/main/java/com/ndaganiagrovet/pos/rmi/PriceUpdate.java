package com.ndaganiagrovet.pos.rmi;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Immutable price update sent from the Chuka town head-office RMI service.
 */
public final class PriceUpdate implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int productId;
    private final String productName;
    private final BigDecimal newPrice;

    public PriceUpdate(int productId, String productName, BigDecimal newPrice) {
        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException("Product name must not be blank.");
        }
        if (newPrice == null || newPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("New price must be positive.");
        }
        this.productId = productId;
        this.productName = productName;
        this.newPrice = newPrice;
    }

    public int getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public BigDecimal getNewPrice() {
        return newPrice;
    }

    @Override
    public String toString() {
        return "PriceUpdate{"
                + "productId=" + productId
                + ", productName='" + productName + '\''
                + ", newPrice=" + newPrice
                + '}';
    }
}
