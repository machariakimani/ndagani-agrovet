package com.ndaganiagrovet.pos.viewmodel;

import com.ndaganiagrovet.pos.model.Product;
import java.math.BigDecimal;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/**
 * Represents a line item in the POS shopping cart with JavaFX properties for TableView binding.
 */
public class CartItem {

    private final Product product;
    private final StringProperty productName = new SimpleStringProperty();
    private final ObjectProperty<BigDecimal> unitPrice = new SimpleObjectProperty<>();
    private final IntegerProperty quantity = new SimpleIntegerProperty();
    private final ObjectProperty<BigDecimal> lineTotal = new SimpleObjectProperty<>();

    public CartItem(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Product must not be null.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }
        this.product = product;
        this.productName.set(product.getName());
        this.unitPrice.set(product.getUnitPrice());
        setQuantity(quantity);
    }

    public Product getProduct() {
        return product;
    }

    public int getProductId() {
        return product.getProductId();
    }

    public String getProductName() {
        return productName.get();
    }

    public StringProperty productNameProperty() {
        return productName;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice.get();
    }

    public ObjectProperty<BigDecimal> unitPriceProperty() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity.get();
    }

    public void setQuantity(int newQuantity) {
        if (newQuantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }
        this.quantity.set(newQuantity);
        BigDecimal price = product.getUnitPrice() == null ? BigDecimal.ZERO : product.getUnitPrice();
        this.lineTotal.set(price.multiply(BigDecimal.valueOf(newQuantity)));
    }

    public IntegerProperty quantityProperty() {
        return quantity;
    }

    public BigDecimal getLineTotal() {
        return lineTotal.get();
    }

    public ObjectProperty<BigDecimal> lineTotalProperty() {
        return lineTotal;
    }
}
