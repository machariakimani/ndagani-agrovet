package com.ndaganiagrovet.pos.controller;

import com.ndaganiagrovet.pos.model.PaymentMethod;
import com.ndaganiagrovet.pos.model.Product;
import com.ndaganiagrovet.pos.model.User;
import com.ndaganiagrovet.pos.payment.CashPayment;
import com.ndaganiagrovet.pos.payment.MpesaPayment;
import com.ndaganiagrovet.pos.payment.Payment;
import com.ndaganiagrovet.pos.payment.Receipt;
import com.ndaganiagrovet.pos.security.SessionManager;
import com.ndaganiagrovet.pos.viewmodel.CartItem;
import com.ndaganiagrovet.pos.viewmodel.PosViewModel;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * Controller for the JavaFX Point-of-Sale screen.
 * Delegates state and data operations to {@link PosViewModel} and runs I/O in background Tasks.
 */
public class PosController {

    private static final String INVALID_CSS_CLASS = "invalid-input";

    @FXML
    private TextField searchField;

    @FXML
    private ProgressIndicator progressIndicator;

    @FXML
    private TableView<Product> productsTable;

    @FXML
    private TableColumn<Product, String> prodNameCol;

    @FXML
    private TableColumn<Product, String> prodCategoryCol;

    @FXML
    private TableColumn<Product, BigDecimal> prodPriceCol;

    @FXML
    private TableColumn<Product, Integer> prodStockCol;

    @FXML
    private TextField quantityField;

    @FXML
    private Button addToCartButton;

    @FXML
    private Label quantityErrorLabel;

    @FXML
    private TableView<CartItem> cartTable;

    @FXML
    private TableColumn<CartItem, String> cartProductCol;

    @FXML
    private TableColumn<CartItem, Integer> cartQtyCol;

    @FXML
    private TableColumn<CartItem, BigDecimal> cartPriceCol;

    @FXML
    private TableColumn<CartItem, BigDecimal> cartTotalCol;

    @FXML
    private ComboBox<PaymentMethod> paymentMethodCombo;

    @FXML
    private Label paymentInputLabel;

    @FXML
    private TextField cashTenderedField;

    @FXML
    private TextField mpesaCodeField;

    @FXML
    private Label totalLabel;

    @FXML
    private Button checkoutButton;

    private final PosViewModel viewModel = new PosViewModel();
    private final BooleanProperty taskRunning = new SimpleBooleanProperty(false);

    @FXML
    public void initialize() {
        setupTables();
        setupBindings();
        setupQuantityValidation();
        setupPaymentControls();
        runProductSearch("");
    }

    private void setupTables() {
        prodNameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        prodCategoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        prodPriceCol.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        prodStockCol.setCellValueFactory(new PropertyValueFactory<>("stock"));
        formatCurrencyColumn(prodPriceCol);
        productsTable.setItems(viewModel.getProducts());

        cartProductCol.setCellValueFactory(cellData -> cellData.getValue().productNameProperty());
        cartQtyCol.setCellValueFactory(cellData -> cellData.getValue().quantityProperty().asObject());
        cartPriceCol.setCellValueFactory(cellData -> cellData.getValue().unitPriceProperty());
        cartTotalCol.setCellValueFactory(cellData -> cellData.getValue().lineTotalProperty());
        formatCurrencyColumn(cartPriceCol);
        formatCurrencyColumn(cartTotalCol);
        cartTable.setItems(viewModel.getCart());
    }

    private <T> void formatCurrencyColumn(TableColumn<T, BigDecimal> column) {
        column.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : String.format("%,.2f", item));
            }
        });
    }

    private void setupBindings() {
        totalLabel.textProperty().bind(Bindings.createStringBinding(
                () -> String.format("Total: KES %,.2f", viewModel.getTotal()),
                viewModel.totalProperty()
        ));

        checkoutButton.disableProperty().bind(
                Bindings.isEmpty(viewModel.getCart()).or(taskRunning)
        );

        progressIndicator.visibleProperty().bind(taskRunning);
        progressIndicator.managedProperty().bind(taskRunning);
    }

    private void setupQuantityValidation() {
        addToCartButton.setDisable(true);

        quantityField.textProperty().addListener((obs, oldVal, newVal) -> validateQuantityInput());
        productsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> validateQuantityInput());
    }

    private void setupPaymentControls() {
        paymentMethodCombo.getItems().setAll(PaymentMethod.CASH, PaymentMethod.MPESA);
        paymentMethodCombo.setValue(PaymentMethod.CASH);
        paymentMethodCombo.valueProperty().addListener((obs, oldMethod, newMethod) -> {
            boolean isCash = newMethod == PaymentMethod.CASH;
            paymentInputLabel.setText(isCash ? "Cash Tendered (KES):" : "M-Pesa Code:");
            cashTenderedField.setVisible(isCash);
            cashTenderedField.setManaged(isCash);
            mpesaCodeField.setVisible(!isCash);
            mpesaCodeField.setManaged(!isCash);
        });
    }

    private boolean validateQuantityInput() {
        String text = quantityField.getText() == null ? "" : quantityField.getText().trim();
        Product selected = productsTable.getSelectionModel().getSelectedItem();

        if (text.isEmpty()) {
            setQuantityValidState(false, selected == null ? "Select a product and enter quantity." : "");
            quantityField.getStyleClass().remove(INVALID_CSS_CLASS);
            return false;
        }

        int qty;
        try {
            qty = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            setQuantityValidState(false, "Enter a positive whole number.");
            addInvalidBorder();
            return false;
        }

        if (qty <= 0) {
            setQuantityValidState(false, "Quantity must be greater than 0.");
            addInvalidBorder();
            return false;
        }

        if (selected == null) {
            setQuantityValidState(false, "Select a product first.");
            addInvalidBorder();
            return false;
        }

        int inCart = viewModel.getCartQuantityForProduct(selected.getProductId());
        if (qty + inCart > selected.getStock()) {
            setQuantityValidState(false, "Exceeds available stock (" + selected.getStock() + ").");
            addInvalidBorder();
            return false;
        }

        setQuantityValidState(true, "");
        quantityField.getStyleClass().remove(INVALID_CSS_CLASS);
        return true;
    }

    private void addInvalidBorder() {
        if (!quantityField.getStyleClass().contains(INVALID_CSS_CLASS)) {
            quantityField.getStyleClass().add(INVALID_CSS_CLASS);
        }
    }

    private void setQuantityValidState(boolean valid, String message) {
        addToCartButton.setDisable(!valid);
        quantityErrorLabel.setText(message);
    }

    @FXML
    private void handleSearch() {
        runProductSearch(searchField.getText());
    }

    @FXML
    private void handleShowAll() {
        searchField.clear();
        runProductSearch("");
    }

    private void runProductSearch(String keyword) {
        Task<List<Product>> searchTask = new Task<>() {
            @Override
            protected List<Product> call() throws Exception {
                return viewModel.fetchProducts(keyword);
            }
        };

        taskRunning.set(true);
        searchTask.setOnSucceeded(event -> {
            taskRunning.set(false);
            viewModel.setProducts(searchTask.getValue());
            validateQuantityInput();
        });
        searchTask.setOnFailed(event -> {
            taskRunning.set(false);
            Throwable ex = searchTask.getException();
            showAlert(Alert.AlertType.ERROR, "Database Error",
                    "Failed to load products: " + (ex != null ? ex.getMessage() : "Unknown error"));
        });

        Thread worker = new Thread(searchTask, "pos-product-search");
        worker.setDaemon(true);
        worker.start();
    }

    @FXML
    private void handleAddToCart() {
        if (!validateQuantityInput()) {
            return;
        }
        Product selected = productsTable.getSelectionModel().getSelectedItem();
        int qty = Integer.parseInt(quantityField.getText().trim());
        try {
            viewModel.addToCart(selected, qty);
            quantityField.clear();
            validateQuantityInput();
        } catch (IllegalArgumentException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid Quantity", e.getMessage());
        }
    }

    @FXML
    private void handleRemoveItem() {
        CartItem selected = cartTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            viewModel.removeFromCart(selected);
            validateQuantityInput();
        }
    }

    @FXML
    private void handleClearCart() {
        viewModel.clearCart();
        validateQuantityInput();
    }

    @FXML
    private void handleCheckout() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser == null || !SessionManager.canSell()) {
            showAlert(Alert.AlertType.ERROR, "Access Denied", "You are not authorized to complete sales.");
            return;
        }
        if (viewModel.getCart().isEmpty()) {
            return;
        }

        Payment payment;
        try {
            payment = buildPayment();
        } catch (IllegalArgumentException e) {
            showAlert(Alert.AlertType.WARNING, "Payment Validation", e.getMessage());
            return;
        }

        List<CartItem> itemsSnapshot = new ArrayList<>(viewModel.getCart());
        double amountDue = viewModel.getTotal();

        Task<Receipt> checkoutTask = new Task<>() {
            @Override
            protected Receipt call() throws Exception {
                return viewModel.completeCheckout(currentUser.getUserId(), payment, itemsSnapshot, amountDue);
            }
        };

        taskRunning.set(true);
        checkoutTask.setOnSucceeded(event -> {
            taskRunning.set(false);
            Receipt receipt = checkoutTask.getValue();
            viewModel.clearCart();
            cashTenderedField.clear();
            mpesaCodeField.clear();
            runProductSearch(searchField.getText());
            showAlert(Alert.AlertType.INFORMATION, "Sale Completed", receipt.formatSummary());
        });
        checkoutTask.setOnFailed(event -> {
            taskRunning.set(false);
            Throwable ex = checkoutTask.getException();
            showAlert(Alert.AlertType.ERROR, "Checkout Failed",
                    ex != null ? ex.getMessage() : "Unable to complete sale.");
        });

        Thread worker = new Thread(checkoutTask, "pos-checkout");
        worker.setDaemon(true);
        worker.start();
    }

    private Payment buildPayment() {
        PaymentMethod method = paymentMethodCombo.getValue();
        if (method == PaymentMethod.CASH) {
            String raw = cashTenderedField.getText() == null ? "" : cashTenderedField.getText().trim();
            if (raw.isEmpty()) {
                throw new IllegalArgumentException("Please enter the cash amount tendered.");
            }
            double tendered;
            try {
                tendered = Double.parseDouble(raw);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Cash tendered must be a valid number.");
            }
            return new CashPayment(tendered);
        }
        return new MpesaPayment(mpesaCodeField.getText());
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
