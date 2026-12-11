package com.ndaganiagrovet.pos.backoffice;

import com.ndaganiagrovet.pos.dao.ProductDAO;
import com.ndaganiagrovet.pos.dao.SaleDAO;
import com.ndaganiagrovet.pos.dao.impl.ProductDAOImpl;
import com.ndaganiagrovet.pos.dao.impl.SaleDAOImpl;
import com.ndaganiagrovet.pos.model.DailySalesRow;
import com.ndaganiagrovet.pos.model.Product;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Separate Java Swing Back-Office application for managing products and viewing daily sales reports.
 */
public class BackOfficeApp {

    private final ProductDAO productDAO = new ProductDAOImpl();
    private final SaleDAO saleDAO = new SaleDAOImpl();

    private JFrame frame;
    private JTabbedPane tabbedPane;

    // Product management components
    private JTextField idField;
    private JTextField nameField;
    private JTextField categoryField;
    private JTextField priceField;
    private JTextField stockField;
    private JTextField reorderField;
    private DefaultTableModel productTableModel;
    private JTable productTable;

    // Daily sales report components
    private JTextField reportDateField;
    private JButton loadReportButton;
    private JProgressBar reportProgressBar;
    private DefaultTableModel reportTableModel;
    private JLabel reportSummaryLabel;

    public static void main(String[] args) {
        launchBackOffice(false);
    }

    /**
     * Launches the Back-Office window on the Swing Event Dispatch Thread.
     *
     * @param disposeOnClose true when launched as a child window from JavaFX, false when standalone
     */
    public static void launchBackOffice(boolean disposeOnClose) {
        SwingUtilities.invokeLater(() -> new BackOfficeApp().createAndShowGui(disposeOnClose));
    }

    private void createAndShowGui(boolean disposeOnClose) {
        frame = new JFrame("Ndagani Agrovet - Back-Office Management");
        frame.setDefaultCloseOperation(
                disposeOnClose ? WindowConstants.DISPOSE_ON_CLOSE : WindowConstants.EXIT_ON_CLOSE);
        frame.setSize(960, 620);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());

        frame.setJMenuBar(createMenuBar());

        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Product Catalogue", createProductPanel());
        tabbedPane.addTab("Daily Sales Report", createSalesReportPanel());
        frame.add(tabbedPane, BorderLayout.CENTER);

        loadProducts();
        frame.setVisible(true);
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        JMenuItem refreshItem = new JMenuItem("Refresh Products");
        refreshItem.addActionListener(e -> loadProducts());
        JMenuItem exitItem = new JMenuItem("Close");
        exitItem.addActionListener(e -> frame.dispose());
        fileMenu.add(refreshItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenu viewMenu = new JMenu("View");
        JMenuItem productsItem = new JMenuItem("Product Catalogue");
        productsItem.addActionListener(e -> tabbedPane.setSelectedIndex(0));
        JMenuItem reportItem = new JMenuItem("Daily Sales Report");
        reportItem.addActionListener(e -> tabbedPane.setSelectedIndex(1));
        viewMenu.add(productsItem);
        viewMenu.add(reportItem);

        menuBar.add(fileMenu);
        menuBar.add(viewMenu);
        return menuBar;
    }

    private JPanel createProductPanel() {
        JPanel container = new JPanel(new BorderLayout(10, 10));
        container.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Product form using GridBagLayout inside BorderLayout.NORTH
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Product Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        idField = new JTextField(8);
        idField.setEditable(false);
        nameField = new JTextField(20);
        categoryField = new JTextField(15);
        priceField = new JTextField(10);
        stockField = new JTextField(8);
        reorderField = new JTextField(8);

        addFormField(formPanel, gbc, 0, 0, "Product ID:", idField);
        addFormField(formPanel, gbc, 2, 0, "Name:", nameField);
        addFormField(formPanel, gbc, 4, 0, "Category:", categoryField);
        addFormField(formPanel, gbc, 0, 1, "Unit Price (KES):", priceField);
        addFormField(formPanel, gbc, 2, 1, "Stock:", stockField);
        addFormField(formPanel, gbc, 4, 1, "Reorder Level:", reorderField);

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton addButton = new JButton("Add Product");
        JButton updateButton = new JButton("Update Selected");
        JButton deleteButton = new JButton("Delete Selected");
        JButton clearButton = new JButton("Clear Form");

        addButton.addActionListener(e -> addProduct());
        updateButton.addActionListener(e -> updateProduct());
        deleteButton.addActionListener(e -> deleteProduct());
        clearButton.addActionListener(e -> clearProductForm());

        buttonBar.add(addButton);
        buttonBar.add(updateButton);
        buttonBar.add(deleteButton);
        buttonBar.add(clearButton);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 6;
        formPanel.add(buttonBar, gbc);

        container.add(formPanel, BorderLayout.NORTH);

        // Products JTable with custom TableCellRenderer
        productTableModel = new DefaultTableModel(
                new Object[]{"ID", "Name", "Category", "Unit Price", "Stock", "Reorder Level"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productTable = new JTable(productTableModel);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productTable.setRowHeight(24);
        ProductTableCellRenderer renderer = new ProductTableCellRenderer();
        for (int i = 0; i < productTable.getColumnCount(); i++) {
            productTable.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        productTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromSelection();
            }
        });

        container.add(new JScrollPane(productTable), BorderLayout.CENTER);
        return container;
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, int gridx, int gridy,
                              String labelText, JTextField field) {
        gbc.gridx = gridx;
        gbc.gridy = gridy;
        gbc.weightx = 0.0;
        panel.add(new JLabel(labelText), gbc);

        gbc.gridx = gridx + 1;
        gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    private JPanel createSalesReportPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        topControls.add(new JLabel("Report Date (YYYY-MM-DD):"));
        reportDateField = new JTextField(LocalDate.now().toString(), 12);
        loadReportButton = new JButton("Load Report");
        reportProgressBar = new JProgressBar(0, 100);
        reportProgressBar.setStringPainted(true);
        reportProgressBar.setPreferredSize(new java.awt.Dimension(180, 22));

        loadReportButton.addActionListener(e -> loadDailySalesReport());

        topControls.add(reportDateField);
        topControls.add(loadReportButton);
        topControls.add(reportProgressBar);
        panel.add(topControls, BorderLayout.NORTH);

        reportTableModel = new DefaultTableModel(
                new Object[]{"Product ID", "Product Name", "Quantity Sold", "Amount Earned"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable reportTable = new JTable(reportTableModel);
        reportTable.setRowHeight(24);
        reportTable.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                if (value instanceof BigDecimal amount) {
                    setText(String.format("KES %,.2f", amount));
                    setHorizontalAlignment(RIGHT);
                } else {
                    super.setValue(value);
                }
            }
        });
        panel.add(new JScrollPane(reportTable), BorderLayout.CENTER);

        reportSummaryLabel = new JLabel("Select a date and click Load Report.");
        reportSummaryLabel.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        panel.add(reportSummaryLabel, BorderLayout.SOUTH);
        return panel;
    }

    private void loadProducts() {
        try {
            List<Product> products = productDAO.findAll();
            productTableModel.setRowCount(0);
            for (Product p : products) {
                productTableModel.addRow(new Object[]{
                        p.getProductId(),
                        p.getName(),
                        p.getCategory(),
                        p.getUnitPrice(),
                        p.getStock(),
                        p.getReorderLevel()
                });
            }
        } catch (SQLException e) {
            showError("Failed to load products: " + e.getMessage());
        }
    }

    private void populateFormFromSelection() {
        int row = productTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        idField.setText(String.valueOf(productTableModel.getValueAt(row, 0)));
        nameField.setText(String.valueOf(productTableModel.getValueAt(row, 1)));
        categoryField.setText(String.valueOf(productTableModel.getValueAt(row, 2)));
        priceField.setText(String.valueOf(productTableModel.getValueAt(row, 3)));
        stockField.setText(String.valueOf(productTableModel.getValueAt(row, 4)));
        reorderField.setText(String.valueOf(productTableModel.getValueAt(row, 5)));
    }

    private void addProduct() {
        try {
            Product product = parseProductFromForm(false);
            productDAO.create(product);
            loadProducts();
            clearProductForm();
            showSuccess("Product '" + product.getName() + "' added successfully.");
        } catch (IllegalArgumentException | SQLException e) {
            showError("Unable to add product: " + e.getMessage());
        }
    }

    private void updateProduct() {
        try {
            Product product = parseProductFromForm(true);
            if (!productDAO.update(product)) {
                showError("Product not found for update.");
                return;
            }
            loadProducts();
            showSuccess("Product '" + product.getName() + "' updated successfully.");
        } catch (IllegalArgumentException | SQLException e) {
            showError("Unable to update product: " + e.getMessage());
        }
    }

    private void deleteProduct() {
        if (idField.getText().isBlank()) {
            showError("Select a product from the table first.");
            return;
        }
        String productName = nameField.getText().trim();
        int confirm = JOptionPane.showConfirmDialog(
                frame,
                "Delete selected product '" + productName + "'?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            int productId = Integer.parseInt(idField.getText().trim());
            if (!productDAO.delete(productId)) {
                showError("Product not found for deletion.");
                return;
            }
            loadProducts();
            clearProductForm();
            showSuccess("Product '" + productName + "' deleted successfully.");
        } catch (SQLException e) {
            showError("Unable to delete product (it may be referenced by existing sales): " + e.getMessage());
        }
    }

    private Product parseProductFromForm(boolean requireId) {
        String name = nameField.getText().trim();
        String category = categoryField.getText().trim();
        if (name.isEmpty() || category.isEmpty()) {
            throw new IllegalArgumentException("Product name and category are required.");
        }

        BigDecimal unitPrice;
        int stock;
        int reorderLevel;
        try {
            unitPrice = new BigDecimal(priceField.getText().trim());
            stock = Integer.parseInt(stockField.getText().trim());
            reorderLevel = Integer.parseInt(reorderField.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Price, stock, and reorder level must be valid numbers.");
        }

        if (unitPrice.compareTo(BigDecimal.ZERO) <= 0 || stock < 0 || reorderLevel < 0) {
            throw new IllegalArgumentException("Price must be positive, and stock/reorder level cannot be negative.");
        }

        if (requireId) {
            if (idField.getText().isBlank()) {
                throw new IllegalArgumentException("Select a product to update.");
            }
            int id = Integer.parseInt(idField.getText().trim());
            return new Product(id, name, category, unitPrice, stock, reorderLevel);
        }
        return new Product(name, category, unitPrice, stock, reorderLevel);
    }

    private void clearProductForm() {
        idField.setText("");
        nameField.setText("");
        categoryField.setText("");
        priceField.setText("");
        stockField.setText("");
        reorderField.setText("");
        productTable.clearSelection();
    }

    private void loadDailySalesReport() {
        LocalDate date;
        try {
            date = LocalDate.parse(reportDateField.getText().trim());
        } catch (DateTimeParseException e) {
            showError("Enter a valid date in YYYY-MM-DD format.");
            return;
        }

        loadReportButton.setEnabled(false);
        reportProgressBar.setValue(0);
        reportTableModel.setRowCount(0);
        reportSummaryLabel.setText("Loading sales report for " + date + "...");

        SwingWorker<List<DailySalesRow>, Integer> worker = new SwingWorker<>() {
            @Override
            protected List<DailySalesRow> doInBackground() throws Exception {
                publish(20);
                List<DailySalesRow> rows = saleDAO.getDailySalesReport(date);
                publish(75);
                Thread.sleep(150);
                publish(100);
                return rows;
            }

            @Override
            protected void process(List<Integer> chunks) {
                if (!chunks.isEmpty()) {
                    reportProgressBar.setValue(chunks.get(chunks.size() - 1));
                }
            }

            @Override
            protected void done() {
                loadReportButton.setEnabled(true);
                try {
                    List<DailySalesRow> rows = get();
                    BigDecimal grandTotal = BigDecimal.ZERO;
                    for (DailySalesRow row : rows) {
                        reportTableModel.addRow(new Object[]{
                                row.getProductId(),
                                row.getProductName(),
                                row.getQuantitySold(),
                                row.getAmountEarned()
                        });
                        grandTotal = grandTotal.add(row.getAmountEarned());
                    }
                    reportSummaryLabel.setText(
                            String.format("Date: %s | Products Sold: %d | Total Revenue: KES %,.2f",
                                    date, rows.size(), grandTotal));
                } catch (InterruptedException | ExecutionException e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    reportProgressBar.setValue(0);
                    reportSummaryLabel.setText("Failed to load report.");
                    showError("Error loading daily sales report: " + cause.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(frame, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(frame, message, "Back-Office Error", JOptionPane.ERROR_MESSAGE);
    }
}
