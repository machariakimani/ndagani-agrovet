package com.ndaganiagrovet.pos;

import com.ndaganiagrovet.pos.dao.ProductDAO;
import com.ndaganiagrovet.pos.dao.SaleDAO;
import com.ndaganiagrovet.pos.dao.UserDAO;
import com.ndaganiagrovet.pos.dao.impl.ProductDAOImpl;
import com.ndaganiagrovet.pos.dao.impl.SaleDAOImpl;
import com.ndaganiagrovet.pos.dao.impl.UserDAOImpl;
import com.ndaganiagrovet.pos.model.PaymentMethod;
import com.ndaganiagrovet.pos.model.Product;
import com.ndaganiagrovet.pos.model.Sale;
import com.ndaganiagrovet.pos.model.SaleItem;
import com.ndaganiagrovet.pos.model.User;
import com.ndaganiagrovet.pos.model.UserRole;
import com.ndaganiagrovet.pos.security.PasswordUtil;
import com.ndaganiagrovet.pos.security.SessionManager;
import com.ndaganiagrovet.pos.service.AuthService;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Verification runner for Day 1 (Task One & Task Two).
 * Tests PBKDF2 password hashing, SessionManager RBAC, DAO operations,
 * and transactional saveSale() commit and rollback behaviour.
 */
public class Day1VerificationTest {

    public static void main(String[] args) throws Exception {
        testPasswordAndSessionLogic();

        boolean runDbTests = args.length > 0 && "--with-db".equalsIgnoreCase(args[0]);
        if (runDbTests) {
            testDatabaseAndTransactions();
        } else {
            System.out.println("Offline unit checks passed. Run with --with-db after configuring db.properties and importing schema.sql.");
        }
    }

    private static void testPasswordAndSessionLogic() {
        String hash = PasswordUtil.hashPassword("secret123");
        assertTrue(PasswordUtil.verifyPassword("secret123", hash), "PasswordUtil should verify valid password");
        assertTrue(!PasswordUtil.verifyPassword("wrong", hash), "PasswordUtil should reject wrong password");

        // Verify seed hashes match expected initial passwords
        assertTrue(PasswordUtil.verifyPassword("cashier123",
                "65536:Oi/48s7EImAVsBEOKZGNhw==:cDvrmtrFzVoIWXOc5pjUp6zT2PAOSYyPgYuT87iPHwQ="),
                "cashier1 seed hash mismatch");
        assertTrue(PasswordUtil.verifyPassword("super123",
                "65536:8+fTEfgujqIi3Jkz7EZ9Cg==:z/8w37dFcZCwXTPsQ7HlmszkQRiBluwRSVwzcxflAIw="),
                "supervisor1 seed hash mismatch");
        assertTrue(PasswordUtil.verifyPassword("admin123",
                "65536:mldtK0TX2tEApMhjxaBpTQ==:JdqEJP2aEl5wkc0BJodSSgAB5U/8XZ/k5QbUvDChefk="),
                "admin1 seed hash mismatch");

        // Verify SessionManager RBAC
        SessionManager.login(new User(1, "cashier1", "h", UserRole.CASHIER));
        assertTrue(SessionManager.canSell(), "Cashier can sell");
        assertTrue(!SessionManager.canViewStock(), "Cashier cannot view stock");
        assertTrue(!SessionManager.canSyncHeadOffice(), "Cashier cannot sync");
        assertTrue(!SessionManager.canOpenBackOffice(), "Cashier cannot open back-office");
        assertTrue(!SessionManager.canManageAdmin(), "Cashier cannot manage admin");

        SessionManager.login(new User(2, "supervisor1", "h", UserRole.SUPERVISOR));
        assertTrue(SessionManager.canSell(), "Supervisor can sell");
        assertTrue(SessionManager.canViewStock(), "Supervisor can view stock");
        assertTrue(SessionManager.canSyncHeadOffice(), "Supervisor can sync");
        assertTrue(SessionManager.canOpenBackOffice(), "Supervisor can open back-office");
        assertTrue(!SessionManager.canManageAdmin(), "Supervisor cannot manage admin");

        SessionManager.login(new User(3, "admin1", "h", UserRole.ADMIN));
        assertTrue(SessionManager.canSell() && SessionManager.canViewStock()
                && SessionManager.canSyncHeadOffice() && SessionManager.canOpenBackOffice()
                && SessionManager.canManageAdmin(), "Admin has all permissions");

        SessionManager.logout();
        assertTrue(!SessionManager.isAuthenticated(), "Logout clears session");
        System.out.println("[PASS] PasswordUtil & SessionManager RBAC tests passed.");
    }

    private static void testDatabaseAndTransactions() throws SQLException {
        UserDAO userDAO = new UserDAOImpl();
        ProductDAO productDAO = new ProductDAOImpl();
        SaleDAO saleDAO = new SaleDAOImpl();
        AuthService authService = new AuthService(userDAO);

        // 1. AuthService tests
        assertTrue(authService.authenticate("cashier1", "cashier123").isPresent(), "cashier1 login should succeed");
        assertTrue(authService.authenticate("supervisor1", "super123").isPresent(), "supervisor1 login should succeed");
        assertTrue(authService.authenticate("admin1", "admin123").isPresent(), "admin1 login should succeed");
        assertTrue(authService.authenticate("cashier1", "wrongpass").isEmpty(), "Wrong password should fail");
        assertTrue(authService.authenticate("nonexistent", "cashier123").isEmpty(), "Unknown user should fail");
        assertTrue(authService.authenticate("", "cashier123").isEmpty(), "Empty username should fail");
        System.out.println("[PASS] AuthService database login tests passed.");

        // 2. ProductDAO check
        List<Product> products = productDAO.findAll();
        assertTrue(products.size() >= 15, "At least 15 seed products expected");
        Optional<Product> dapOpt = productDAO.findById(1);
        assertTrue(dapOpt.isPresent(), "DAP Fertiliser (ID 1) should exist");
        Product dap = dapOpt.get();
        int initialStock = dap.getStock();

        // 3. Valid sale transaction (sell 1 bag)
        User cashier = userDAO.findByUsername("cashier1").orElseThrow();
        Sale validSale = new Sale(
                cashier.getUserId(),
                LocalDateTime.now(),
                PaymentMethod.CASH,
                "",
                dap.getUnitPrice(),
                List.of(new SaleItem(dap.getProductId(), 1, dap.getUnitPrice()))
        );
        int saleId = saleDAO.saveSale(validSale);
        assertTrue(saleId > 0, "Generated sale_id should be positive");
        assertTrue(productDAO.getStock(dap.getProductId()) == initialStock - 1, "Stock should decrease by 1");
        assertTrue(saleDAO.findItemsBySaleId(saleId).size() == 1, "sale_items row should be inserted");
        System.out.println("[PASS] Valid saveSale() transaction committed and deducted stock.");

        // 4. Failed sale transaction (attempt to sell more than available stock)
        int stockBeforeFail = productDAO.getStock(dap.getProductId());
        int salesCountBeforeFail = saleDAO.findAll().size();
        int excessiveQty = stockBeforeFail + 10;

        Sale invalidSale = new Sale(
                cashier.getUserId(),
                LocalDateTime.now(),
                PaymentMethod.MPESA,
                "QWE123RT45",
                dap.getUnitPrice().multiply(BigDecimal.valueOf(excessiveQty)),
                List.of(new SaleItem(dap.getProductId(), excessiveQty,
                        dap.getUnitPrice().multiply(BigDecimal.valueOf(excessiveQty))))
        );

        boolean failedAsExpected = false;
        try {
            saleDAO.saveSale(invalidSale);
        } catch (SQLException expected) {
            failedAsExpected = true;
            System.out.println("[PASS] Excessive-stock sale rejected as expected: " + expected.getMessage());
        }
        assertTrue(failedAsExpected, "Sale exceeding available stock must throw SQLException");
        assertTrue(productDAO.getStock(dap.getProductId()) == stockBeforeFail,
                "Stock must remain unchanged after rollback");
        assertTrue(saleDAO.findAll().size() == salesCountBeforeFail,
                "No sale row should be saved after rollback");
        System.out.println("[PASS] Rollback verified: database left unchanged.");
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Assertion failed: " + message);
        }
    }
}
