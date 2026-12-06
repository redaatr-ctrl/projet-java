package dta.frame;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.plaf.basic.BasicButtonUI;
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
    /**
     * Applique un style fiable aux boutons, même avec le Look & Feel Windows/Nimbus.
     * Certains Look & Feel ignorent setBackground() sur JButton et peuvent donc
     * afficher du texte blanc sur un fond blanc. BasicButtonUI respecte les
     * couleurs définies ici.
     */
    public static void styleButton(JButton button, Color background, Color foreground,
                                   Font font, EmptyBorder padding) {
        button.setUI(new BasicButtonUI());
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setRolloverEnabled(false);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFont(font);
        button.setBorder(padding);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static JButton button(String text) {
        JButton b = new JButton(text);
        styleButton(b, BLUE, Color.WHITE,
                new Font("SansSerif", Font.BOLD, 12), new EmptyBorder(9, 14, 9, 14));
        return b;
    }

    public static JButton secondaryButton(String text) {
        JButton b = new JButton(text);
        styleButton(b, new Color(230, 235, 243), TEXT,
                new Font("SansSerif", Font.PLAIN, 12), new EmptyBorder(9, 14, 9, 14));
        return b;
    }

    public static JButton sidebarButton(String text, boolean selected) {
        JButton b = new JButton(text);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        styleButton(b, selected ? BLUE : NAVY, Color.WHITE,
                new Font("SansSerif", selected ? Font.BOLD : Font.PLAIN, 13),
                new EmptyBorder(10, 12, 10, 8));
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
