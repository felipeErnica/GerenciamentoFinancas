package com.santacarolina.areas.duplicatas.pgDuplicatasNaoPagas;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;

import com.santacarolina.model.Duplicata;
import com.santacarolina.util.StringConversor;

public class DupNaoPagaRenderer implements TableCellRenderer {

    private final Color INCOME_BLUE = UIManager.getColor("Duplicatas.incomeColor");
    private final Color LATE_EXPENSE_COLOR = UIManager.getColor("Duplicatas.lateExpenseColor");
    private final Color TO_EXPIRE_COLOR = UIManager.getColor("Duplicatas.expiringColor");
    private final Color FOREGROUND_COLOR = UIManager.getColor("@foreground");
    private final Color BOOKED_COLOR = UIManager.getColor("Duplicatas.bookedColor");

    private DefaultTableCellRenderer cellRenderer;
    private DupNaoPagaTableModel model;
    private Font boldFont;
    private Font normalFont;

    public DupNaoPagaRenderer(DupNaoPagaTableModel model) {
        this.cellRenderer = new DefaultTableCellRenderer();
        this.model = model;
        normalFont = cellRenderer.getFont();
        boldFont = normalFont.deriveFont(Font.BOLD);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        JLabel c = (JLabel) cellRenderer.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        int modelrow = table.convertRowIndexToModel(row);
        Duplicata dup = model.getObject(modelrow);

        switch (column) {
            case 2 -> {
                c.setHorizontalAlignment(SwingConstants.CENTER);
                c.setText(dup.getDataVencimento().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            }
            case 1, 3, 4 -> c.setHorizontalAlignment(SwingConstants.CENTER);
            case 5 -> c.setHorizontalAlignment(SwingConstants.LEFT);
            case 6 -> {
                c.setText(StringConversor.getCurrency(dup.getValor()));
                c.setHorizontalAlignment(SwingConstants.LEFT);
            }
        }

        if (dup.isAgendada()) {
            c.setForeground(BOOKED_COLOR);
            c.setFont(boldFont);
            return c;
        }

        if (dup.getValor() > 0) {
            c.setForeground(INCOME_BLUE);
            c.setFont(boldFont);
        } else {
            if (dup.getDataVencimento().isBefore(LocalDate.now())) {
                c.setForeground(LATE_EXPENSE_COLOR);
                c.setFont(normalFont);
            } else if (dup.getDataVencimento().isEqual(LocalDate.now())) {
                c.setForeground(TO_EXPIRE_COLOR);
                c.setFont(boldFont);
            } else {
                c.setForeground(FOREGROUND_COLOR);
                c.setFont(normalFont);
            }
        }

        return c;
    }

}
