package com.ecommerce.gui;
import java.awt.*; import java.util.List; import java.util.function.IntConsumer; import javax.swing.*; import javax.swing.table.DefaultTableModel;
final class Ui {
    static JTable table(String... columns) {
        return new JTable(new DefaultTableModel(columns, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } });
    }
    static void fill(JTable t, List<Object[]> rows) {
        var m = (DefaultTableModel) t.getModel(); m.setRowCount(0); rows.forEach(m::addRow);
    }
    static JButton button(String text, Runnable action) { var b = new JButton(text); b.addActionListener(e -> action.run()); return b; }
    static void selected(JTable t, IntConsumer action) { if (t.getSelectedRow() >= 0) action.accept(t.getSelectedRow()); }
    static int id(JTable t, int row) { return ((Number) t.getValueAt(row, 0)).intValue(); }
    static boolean confirm(Component p) { return JOptionPane.showConfirmDialog(p, "Are you sure?", "Confirm", JOptionPane.YES_NO_OPTION) == 0; }
    static JPanel page(JTable t, JComponent... tools) {
        var bar = new JPanel(new FlowLayout(FlowLayout.LEFT)); for (var x : tools) bar.add(x);
        var p = new JPanel(new BorderLayout()); p.add(bar, BorderLayout.NORTH); p.add(new JScrollPane(t)); return p;
    }
}
