package dta.frame;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public final class UIUtils {
    public static final Color NAVY = new Color(24, 48, 82);
    public static final Color BLUE = new Color(35, 108, 210);
    public static final Color BG = new Color(245, 247, 251);
    public static final Color TEXT = new Color(35, 45, 65);
    private UIUtils() { }

    public static JPanel page(String title, String subtitle) {
        JPanel page = new JPanel(new BorderLayout(12, 12));
        page.setBackground(BG);
        page.setBorder(new EmptyBorder(22, 24, 22, 24));
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 3));
        header.setOpaque(false);
        JLabel h = new JLabel(title); h.setFont(new Font("SansSerif", Font.BOLD, 25)); h.setForeground(NAVY);
        JLabel s = new JLabel(subtitle); s.setFont(new Font("SansSerif", Font.PLAIN, 13)); s.setForeground(new Color(105, 115, 130));
        header.add(h); header.add(s); page.add(header, BorderLayout.NORTH);
        return page;
    }
    public static JButton button(String text) {
        JButton b = new JButton(text); b.setFocusPainted(false); b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setBackground(BLUE); b.setForeground(Color.WHITE); b.setBorder(new EmptyBorder(9, 14, 9, 14));
        return b;
    }
    public static JButton secondaryButton(String text) {
        JButton b = new JButton(text); b.setFocusPainted(false); b.setFont(new Font("SansSerif", Font.PLAIN, 12));
        b.setBackground(new Color(230, 235, 243)); b.setForeground(TEXT); b.setBorder(new EmptyBorder(9, 14, 9, 14));
        return b;
    }
    public static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) { @Override public boolean isCellEditable(int row, int col) { return false; } };
    }
    public static JTable table(DefaultTableModel model) {
        JTable t = new JTable(model); t.setRowHeight(27); t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        t.setFont(new Font("SansSerif", Font.PLAIN, 12)); return t;
    }
    public static JPanel card(JComponent component) {
        JPanel p = new JPanel(new BorderLayout()); p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(222, 228, 238)), new EmptyBorder(14,14,14,14)));
        p.add(component); return p;
    }
    public static void error(Component parent, Exception ex) {
        JOptionPane.showMessageDialog(parent, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
    }
    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }
}
