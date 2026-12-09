package ui;

import triage.Severity;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

public class SeverityCellRenderer extends DefaultTableCellRenderer {

    private final int severityColumn;

    public SeverityCellRenderer(int severityColumn) {
        this.severityColumn = severityColumn;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column) {
        Component cell = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        if (!isSelected) {
            cell.setBackground(colorFor(table.getValueAt(row, severityColumn)));
            cell.setForeground(Color.BLACK);
        }
        if (column == severityColumn) {
            cell.setFont(cell.getFont().deriveFont(Font.BOLD));
        }
        return cell;
    }

    public static Color colorFor(Object severity) {
        if (severity == Severity.CRITICAL) {
            return new Color(255, 170, 170);
        } else if (severity == Severity.URGENT) {
            return new Color(255, 205, 150);
        } else if (severity == Severity.MODERATE) {
            return new Color(255, 240, 160);
        } else if (severity == Severity.MINOR) {
            return new Color(195, 235, 195);
        }
        return Color.WHITE;
    }
}
