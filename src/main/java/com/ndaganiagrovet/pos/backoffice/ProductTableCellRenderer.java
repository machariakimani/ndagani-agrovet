package com.ndaganiagrovet.pos.backoffice;

import java.awt.Color;
import java.awt.Component;
import java.math.BigDecimal;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Custom TableCellRenderer for the Back-Office products table.
 * Formats prices as "KES 1,250.00" and highlights stock at or below reorder level in red.
 */
public class ProductTableCellRenderer extends DefaultTableCellRenderer {

    private static final int PRICE_COLUMN = 3;
    private static final int STOCK_COLUMN = 4;
    private static final int REORDER_COLUMN = 5;

    private static final Color LOW_STOCK_BG = new Color(255, 228, 228);
    private static final Color LOW_STOCK_FG = new Color(183, 28, 28);

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        if (column == PRICE_COLUMN && value instanceof BigDecimal price) {
            setText(String.format("KES %,.2f", price));
            setHorizontalAlignment(SwingConstants.RIGHT);
        } else if (column == 0 || column == STOCK_COLUMN || column == REORDER_COLUMN) {
            setHorizontalAlignment(SwingConstants.RIGHT);
        } else {
            setHorizontalAlignment(SwingConstants.LEFT);
        }

        if (!isSelected) {
            comp.setBackground(Color.WHITE);
            comp.setForeground(Color.DARK_GRAY);

            if (column == STOCK_COLUMN) {
                Object stockObj = table.getValueAt(row, STOCK_COLUMN);
                Object reorderObj = table.getValueAt(row, REORDER_COLUMN);
                if (stockObj instanceof Number stockNum && reorderObj instanceof Number reorderNum) {
                    if (stockNum.intValue() <= reorderNum.intValue()) {
                        comp.setBackground(LOW_STOCK_BG);
                        comp.setForeground(LOW_STOCK_FG);
                    }
                }
            }
        }
        return comp;
    }
}
