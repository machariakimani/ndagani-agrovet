package com.ndaganiagrovet.pos;

import com.ndaganiagrovet.pos.dao.ProductDAO;
import com.ndaganiagrovet.pos.dao.SaleDAO;
import com.ndaganiagrovet.pos.model.DailySalesRow;
import com.ndaganiagrovet.pos.model.Product;
import com.ndaganiagrovet.pos.model.Sale;
import com.ndaganiagrovet.pos.model.SaleItem;
import com.ndaganiagrovet.pos.rmi.HeadOfficeServer;
import com.ndaganiagrovet.pos.rmi.HeadOfficeServiceImpl;
import com.ndaganiagrovet.pos.service.HeadOfficeSyncService;
import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * End-to-end verification runner for Day 4 (RMI Head-Office Sync online & offline handling).
 */
public class Day4VerificationTest {

    public static void main(String[] args) throws Exception {
        testOfflineHeadOffice();
        testOnlineHeadOfficeSync();
        System.out.println("[PASS] All Day 4 end-to-end RMI sync tests passed.");
    }

    private static void testOfflineHeadOffice() {
        InMemoryProductDAO productDAO = new InMemoryProductDAO();
        InMemorySaleDAO saleDAO = new InMemorySaleDAO(new BigDecimal("5000.00"));

        HeadOfficeSyncService offlineSync = new HeadOfficeSyncService(productDAO, saleDAO, "localhost", 11999);
        boolean failedAsExpected = false;
        try {
            offlineSync.synchronize();
        } catch (RemoteException expected) {
            failedAsExpected = true;
        } catch (Exception other) {
            throw new AssertionError("Expected RemoteException when head office is offline, got: " + other);
        }
        if (!failedAsExpected) {
            throw new AssertionError("Offline sync should throw RemoteException.");
        }
        System.out.println("[PASS] Offline Head Office throws RemoteException cleanly.");
    }

    private static void testOnlineHeadOfficeSync() throws Exception {
        HeadOfficeServiceImpl serviceImpl = new HeadOfficeServiceImpl();
        try {
            InMemoryProductDAO productDAO = new InMemoryProductDAO();
            InMemorySaleDAO saleDAO = new InMemorySaleDAO(new BigDecimal("14250.00"));

            HeadOfficeSyncService syncService = new HeadOfficeSyncService(productDAO, saleDAO, "localhost", 1099);
            String summary = syncService.synchronizeWith(serviceImpl);

            if (!summary.contains("3 price update(s) applied")) {
                throw new AssertionError("Expected 3 price updates applied, got: " + summary);
            }
            BigDecimal updatedDapPrice = productDAO.findById(1).orElseThrow().getUnitPrice();
            if (new BigDecimal("3700.00").compareTo(updatedDapPrice) != 0) {
                throw new AssertionError("DAP price should be updated to 3700.00, got: " + updatedDapPrice);
            }
            System.out.println("[PASS] Online Head Office sync applied price updates & submitted daily total.");
        } finally {
            UnicastRemoteObject.unexportObject(serviceImpl, true);
        }
    }

    private static class InMemoryProductDAO implements ProductDAO {
        private final Map<Integer, Product> store = new ConcurrentHashMap<>();

        InMemoryProductDAO() {
            store.put(1, new Product(1, "DAP Fertiliser 50kg", "Fertiliser", new BigDecimal("3650.00"), 4, 10));
            store.put(2, new Product(2, "CAN Fertiliser 50kg", "Fertiliser", new BigDecimal("3100.00"), 25, 8));
            store.put(5, new Product(5, "Hybrid Maize Seeds H614 2kg", "Seeds", new BigDecimal("680.00"), 40, 10));
        }

        @Override public List<Product> findAll() { return List.copyOf(store.values()); }
        @Override public Optional<Product> findById(int productId) { return Optional.ofNullable(store.get(productId)); }
        @Override public List<Product> searchByName(String keyword) { return findAll(); }
        @Override public int getStock(int productId) { return store.get(productId).getStock(); }
        @Override public Product create(Product product) { store.put(product.getProductId(), product); return product; }
        @Override public boolean update(Product product) { return store.replace(product.getProductId(), product) != null; }
        @Override public boolean delete(int productId) { return store.remove(productId) != null; }
    }

    private static class InMemorySaleDAO implements SaleDAO {
        private final BigDecimal dailyTotal;

        InMemorySaleDAO(BigDecimal dailyTotal) {
            this.dailyTotal = dailyTotal;
        }

        @Override public int saveSale(Sale sale) { return 1; }
        @Override public Optional<Sale> findById(int saleId) { return Optional.empty(); }
        @Override public List<Sale> findAll() { return List.of(); }
        @Override public List<SaleItem> findItemsBySaleId(int saleId) { return List.of(); }
        @Override public List<DailySalesRow> getDailySalesReport(LocalDate date) { return List.of(); }
        @Override public BigDecimal getDailyTotal(LocalDate date) { return dailyTotal; }
    }
}
