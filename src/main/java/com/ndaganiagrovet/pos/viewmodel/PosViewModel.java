package com.ndaganiagrovet.pos.viewmodel;

import com.ndaganiagrovet.pos.dao.ProductDAO;
import com.ndaganiagrovet.pos.dao.SaleDAO;
import com.ndaganiagrovet.pos.dao.impl.ProductDAOImpl;
import com.ndaganiagrovet.pos.dao.impl.SaleDAOImpl;
import com.ndaganiagrovet.pos.model.Product;
import com.ndaganiagrovet.pos.model.Sale;
import com.ndaganiagrovet.pos.model.SaleItem;
import com.ndaganiagrovet.pos.payment.Payment;
import com.ndaganiagrovet.pos.payment.Receipt;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.property.ReadOnlyDoubleWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * ViewModel for the Point-of-Sale screen following the MVVM pattern.
 * Holds the product list, observable cart, and bound cart total.
 */
public class PosViewModel {

    private final ProductDAO productDAO;
    private final SaleDAO saleDAO;

    private final ObservableList<Product> products = FXCollections.observableArrayList();
    private final ObservableList<CartItem> cart = FXCollections.observableArrayList();
    private final ReadOnlyDoubleWrapper total = new ReadOnlyDoubleWrapper(0.0);

    public PosViewModel() {
        this(new ProductDAOImpl(), new SaleDAOImpl());
    }

    public PosViewModel(ProductDAO productDAO, SaleDAO saleDAO) {
        this.productDAO = productDAO;
        this.saleDAO = saleDAO;
    }

    public ObservableList<Product> getProducts() {
        return products;
    }

    public ObservableList<CartItem> getCart() {
        return cart;
    }

    public double getTotal() {
        return total.get();
    }

    public ReadOnlyDoubleProperty totalProperty() {
        return total.getReadOnlyProperty();
    }

    /**
     * Queries products matching the keyword from the DAO (safe to run in a background Task).
     *
     * @param keyword search text, or empty for all products
     * @return matching products
     * @throws SQLException if a database error occurs
     */
    public List<Product> fetchProducts(String keyword) throws SQLException {
        if (keyword == null || keyword.isBlank()) {
            return productDAO.findAll();
        }
        return productDAO.searchByName(keyword);
    }

    /**
     * Replaces the observable product list on the JavaFX Application Thread.
     *
     * @param fetchedProducts products loaded from the database
     */
    public void setProducts(List<Product> fetchedProducts) {
        products.setAll(fetchedProducts == null ? List.of() : fetchedProducts);
    }

    /**
     * Returns the quantity of a product currently in the cart.
     *
     * @param productId the product ID
     * @return quantity in cart, or 0 if not present
     */
    public int getCartQuantityForProduct(int productId) {
        return cart.stream()
                .filter(item -> item.getProductId() == productId)
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    /**
     * Adds a quantity of the selected product to the cart after verifying available stock.
     *
     * @param product  selected product
     * @param quantity positive quantity to add
     */
    public void addToCart(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Please select a product first.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be a positive whole number.");
        }

        Optional<CartItem> existingOpt = cart.stream()
                .filter(item -> item.getProductId() == product.getProductId())
                .findFirst();

        int existingQty = existingOpt.map(CartItem::getQuantity).orElse(0);
        int newTotalQty = existingQty + quantity;
        if (newTotalQty > product.getStock()) {
            throw new IllegalArgumentException(
                    "Requested quantity (" + newTotalQty + ") exceeds available stock (" + product.getStock() + ").");
        }

        if (existingOpt.isPresent()) {
            existingOpt.get().setQuantity(newTotalQty);
        } else {
            cart.add(new CartItem(product, quantity));
        }
        recalculateTotal();
    }

    /**
     * Removes a single item from the cart and updates the total.
     *
     * @param item the cart item to remove
     */
    public void removeFromCart(CartItem item) {
        if (item != null) {
            cart.remove(item);
            recalculateTotal();
        }
    }

    /**
     * Clears all items from the cart and resets the total to zero.
     */
    public void clearCart() {
        cart.clear();
        recalculateTotal();
    }

    /**
     * Processes the payment through a {@link Payment} reference and persists the sale transaction.
     * Safe to run in a background Task as it does not mutate JavaFX-bound lists directly.
     *
     * @param userId        authenticated user ID
     * @param payment       payment processor instance
     * @param itemsSnapshot snapshot of cart items to sell
     * @param amountDue     total amount due
     * @return immutable Receipt for the completed sale
     * @throws SQLException if saving the sale or deducting stock fails
     */
    public Receipt completeCheckout(int userId, Payment payment, List<CartItem> itemsSnapshot, double amountDue)
            throws SQLException {
        if (payment == null) {
            throw new IllegalArgumentException("Payment method must not be null.");
        }
        if (itemsSnapshot == null || itemsSnapshot.isEmpty()) {
            throw new IllegalArgumentException("Cart is empty.");
        }

        Receipt receipt = payment.process(amountDue);

        List<SaleItem> saleItems = new ArrayList<>();
        for (CartItem cartItem : itemsSnapshot) {
            saleItems.add(new SaleItem(
                    cartItem.getProductId(),
                    cartItem.getQuantity(),
                    cartItem.getLineTotal()
            ));
        }

        Sale sale = new Sale(
                userId,
                LocalDateTime.now(),
                receipt.getPaymentMethod(),
                receipt.getTransactionCode(),
                BigDecimal.valueOf(receipt.getAmountDue()),
                saleItems
        );

        saleDAO.saveSale(sale);
        return receipt;
    }

    private void recalculateTotal() {
        BigDecimal sum = BigDecimal.ZERO;
        for (CartItem item : cart) {
            if (item.getLineTotal() != null) {
                sum = sum.add(item.getLineTotal());
            }
        }
        total.set(sum.doubleValue());
    }
}
