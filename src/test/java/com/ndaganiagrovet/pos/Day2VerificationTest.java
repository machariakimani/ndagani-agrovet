package com.ndaganiagrovet.pos;

import com.ndaganiagrovet.pos.dao.ProductDAO;
import com.ndaganiagrovet.pos.dao.SaleDAO;
import com.ndaganiagrovet.pos.model.DailySalesRow;
import com.ndaganiagrovet.pos.model.PaymentMethod;
import com.ndaganiagrovet.pos.model.Product;
import com.ndaganiagrovet.pos.model.Sale;
import com.ndaganiagrovet.pos.model.SaleItem;
import com.ndaganiagrovet.pos.payment.CashPayment;
import com.ndaganiagrovet.pos.payment.MpesaPayment;
import com.ndaganiagrovet.pos.payment.Payment;
import com.ndaganiagrovet.pos.payment.Receipt;
import com.ndaganiagrovet.pos.viewmodel.PosViewModel;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Unit verification runner for Day 2 (Task Three MVVM & Task Four Payment Design).
 */
public class Day2VerificationTest {

    public static void main(String[] args) throws Exception {
        testPaymentDesign();
        testPosViewModel();
        System.out.println("[PASS] All Day 2 unit tests passed.");
    }

    private static void testPaymentDesign() {
        // CashPayment through Payment reference
        Payment cash = new CashPayment(5000.00);
        Receipt cashReceipt = cash.process(3650.00);
        assertTrue(cashReceipt.getPaymentMethod() == PaymentMethod.CASH, "Cash method expected");
        assertTrue(Math.abs(cashReceipt.getChangeDue() - 1350.00) < 0.001, "Change due should be 1350.00");

        boolean insufficientCashRejected = false;
        try {
            new CashPayment(1000.00).process(3650.00);
        } catch (IllegalArgumentException expected) {
            insufficientCashRejected = true;
        }
        assertTrue(insufficientCashRejected, "Insufficient cash should be rejected");

        // MpesaPayment through Payment reference
        Payment mpesa = new MpesaPayment("qwe123rt45");
        Receipt mpesaReceipt = mpesa.process(1360.00);
        assertTrue(mpesaReceipt.getPaymentMethod() == PaymentMethod.MPESA, "MPESA method expected");
        assertTrue("QWE123RT45".equals(mpesaReceipt.getTransactionCode()), "M-Pesa code should normalize to uppercase");
        assertTrue(mpesaReceipt.getChangeDue() == 0.0, "M-Pesa change should be 0");

        for (String badCode : List.of("", "SHORT", "TOOLONG1234", "ABC12345!@")) {
            boolean rejected = false;
            try {
                new MpesaPayment(badCode);
            } catch (IllegalArgumentException expected) {
                rejected = true;
            }
            assertTrue(rejected, "Invalid M-Pesa code should be rejected: " + badCode);
        }
        System.out.println("[PASS] Payment, CashPayment, MpesaPayment, and Receipt tests passed.");
    }

    private static void testPosViewModel() throws SQLException {
        Product dap = new Product(1, "DAP Fertiliser 50kg", "Fertiliser", new BigDecimal("3650.00"), 4, 10);
        Product maize = new Product(5, "Hybrid Maize Seeds H614 2kg", "Seeds", new BigDecimal("680.00"), 40, 10);

        final Sale[] savedSaleHolder = new Sale[1];
        PosViewModel vm = new PosViewModel(new StubProductDAO(List.of(dap, maize)), new StubSaleDAO(savedSaleHolder));

        vm.addToCart(dap, 2);
        vm.addToCart(maize, 1);
        assertTrue(vm.getCart().size() == 2, "Cart should have 2 line items");
        assertTrue(Math.abs(vm.getTotal() - 7980.00) < 0.001, "Total should be 7980.00");

        // Exceeding stock must fail
        boolean stockExceededRejected = false;
        try {
            vm.addToCart(dap, 3); // 2 already in cart + 3 = 5 > stock 4
        } catch (IllegalArgumentException expected) {
            stockExceededRejected = true;
        }
        assertTrue(stockExceededRejected, "Adding beyond stock must be rejected");

        // Checkout through Payment reference
        Payment payment = new CashPayment(8000.00);
        Receipt receipt = vm.completeCheckout(1, payment, List.copyOf(vm.getCart()), vm.getTotal());
        assertTrue(Math.abs(receipt.getChangeDue() - 20.00) < 0.001, "Change due should be 20.00");
        assertTrue(savedSaleHolder[0] != null, "SaleDAO.saveSale should be invoked");
        assertTrue(savedSaleHolder[0].getItems().size() == 2, "Saved sale should contain 2 items");

        vm.clearCart();
        assertTrue(vm.getCart().isEmpty() && vm.getTotal() == 0.0, "Clear cart should reset total to 0");
        System.out.println("[PASS] PosViewModel MVVM & checkout tests passed.");
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Assertion failed: " + message);
        }
    }

    private static class StubProductDAO implements ProductDAO {
        private final List<Product> products;

        StubProductDAO(List<Product> products) {
            this.products = products;
        }

        @Override public List<Product> findAll() { return products; }
        @Override public Optional<Product> findById(int id) { return products.stream().filter(p -> p.getProductId() == id).findFirst(); }
        @Override public List<Product> searchByName(String keyword) { return products; }
        @Override public int getStock(int productId) { return 0; }
        @Override public Product create(Product product) { return product; }
        @Override public boolean update(Product product) { return true; }
        @Override public boolean delete(int productId) { return true; }
    }

    private static class StubSaleDAO implements SaleDAO {
        private final Sale[] holder;

        StubSaleDAO(Sale[] holder) {
            this.holder = holder;
        }

        @Override public int saveSale(Sale sale) { holder[0] = sale; return 101; }
        @Override public Optional<Sale> findById(int saleId) { return Optional.empty(); }
        @Override public List<Sale> findAll() { return List.of(); }
        @Override public List<SaleItem> findItemsBySaleId(int saleId) { return List.of(); }
        @Override public List<DailySalesRow> getDailySalesReport(LocalDate date) { return List.of(); }
        @Override public BigDecimal getDailyTotal(LocalDate date) { return BigDecimal.ZERO; }
    }
}
