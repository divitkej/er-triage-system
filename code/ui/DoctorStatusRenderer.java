package ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

public class DoctorStatusRenderer extends DefaultTableCellRenderer {

    public static final String AVAILABLE = "Available";
    public static final String BUSY = "Busy";

    private static final Color AVAILABLE_COLOR = new Color(205, 240, 205);
    private static final Color BUSY_COLOR = new Color(255, 220, 180);

    private final int statusColumn;

    public DoctorStatusRenderer(int statusColumn) {
        this.statusColumn = statusColumn;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column) {
        Component cell = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        if (!isSelected) {
            if (AVAILABLE.equals(table.getValueAt(row, statusColumn))) {
                cell.setBackground(AVAILABLE_COLOR);
            } else {
                cell.setBackground(BUSY_COLOR);
            }
            cell.setForeground(Color.BLACK);
        }
        if (column == statusColumn) {
            cell.setFont(cell.getFont().deriveFont(Font.BOLD));
        }
        return cell;
    }
}
