package com.ndaganiagrovet.pos;

import com.ndaganiagrovet.pos.backoffice.ProductTableCellRenderer;
import com.ndaganiagrovet.pos.rmi.HeadOfficeServiceImpl;
import com.ndaganiagrovet.pos.rmi.PriceUpdate;
import java.awt.Color;
import java.awt.Component;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Unit verification runner for Day 3 (Task Five Swing renderer & Task Six RMI).
 */
public class Day3VerificationTest {

    public static void main(String[] args) throws Exception {
        testPriceUpdateAndRmiService();
        testSwingTableRenderer();
        System.out.println("[PASS] All Day 3 unit tests passed.");
    }

    private static void testPriceUpdateAndRmiService() throws Exception {
        PriceUpdate original = new PriceUpdate(1, "DAP Fertiliser 50kg", new BigDecimal("3700.00"));
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(original);
        }
        PriceUpdate deserialized;
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            deserialized = (PriceUpdate) ois.readObject();
        }
        assertTrue(deserialized.getProductId() == 1, "Deserialized productId mismatch");
        assertTrue("DAP Fertiliser 50kg".equals(deserialized.getProductName()), "Deserialized name mismatch");
        assertTrue(new BigDecimal("3700.00").compareTo(deserialized.getNewPrice()) == 0, "Deserialized price mismatch");

        HeadOfficeServiceImpl service = new HeadOfficeServiceImpl();
        List<PriceUpdate> updates = service.getPriceUpdates();
        assertTrue(!updates.isEmpty(), "HeadOfficeService should return price updates");
        service.submitDailyTotal("NDAGANI-01", LocalDate.now(), 12500.00);
        System.out.println("[PASS] PriceUpdate serialization & HeadOfficeServiceImpl tests passed.");
    }

    private static void testSwingTableRenderer() {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"ID", "Name", "Category", "Unit Price", "Stock", "Reorder Level"}, 0);
        model.addRow(new Object[]{1, "DAP Fertiliser 50kg", "Fertiliser", new BigDecimal("1250.00"), 4, 10});
        model.addRow(new Object[]{2, "CAN Fertiliser 50kg", "Fertiliser", new BigDecimal("3100.00"), 25, 8});

        JTable table = new JTable(model);
        ProductTableCellRenderer renderer = new ProductTableCellRenderer();

        Component priceCell = renderer.getTableCellRendererComponent(
                table, model.getValueAt(0, 3), false, false, 0, 3);
        assertTrue("KES 1,250.00".equals(((JLabel) priceCell).getText()),
                "Price should format as 'KES 1,250.00'");

        Component lowStockCell = renderer.getTableCellRendererComponent(
                table, model.getValueAt(0, 4), false, false, 0, 4);
        assertTrue(!Color.WHITE.equals(lowStockCell.getBackground()),
                "Low stock cell (4 <= 10) should be highlighted in red");

        Component normalStockCell = renderer.getTableCellRendererComponent(
                table, model.getValueAt(1, 4), false, false, 1, 4);
        assertTrue(Color.WHITE.equals(normalStockCell.getBackground()),
                "Normal stock cell (25 > 8) should have white background");

        System.out.println("[PASS] ProductTableCellRenderer formatting and low-stock highlighting tests passed.");
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Assertion failed: " + message);
        }
    }
}
