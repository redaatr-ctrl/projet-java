package dta.frame;

import com.gestioncommerce.dao.ClientDAO;
import com.gestioncommerce.dao.ProduitDAO;
import com.gestioncommerce.dao.VenteDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;

public class DashboardPanel extends JPanel implements Refreshable {
    private final JLabel sales = valueLabel();
    private final JLabel turnover = valueLabel();
    private final JLabel clients = valueLabel();
    private final JLabel products = valueLabel();
    private final DefaultTableModel tableModel = UIUtils.model("N° vente", "Date", "Client", "Total (MAD)");

    public DashboardPanel() {
        setLayout(new BorderLayout(14,14)); setBackground(UIUtils.BG); setBorder(new javax.swing.border.EmptyBorder(22,24,22,24));
        JLabel title = new JLabel("Tableau de bord"); title.setFont(new Font("SansSerif",Font.BOLD,25)); title.setForeground(UIUtils.NAVY);
        JLabel sub = new JLabel("Vue générale de votre centre de commerce"); sub.setForeground(Color.GRAY);
        JPanel head = new JPanel(new GridLayout(2,1,0,3)); head.setOpaque(false); head.add(title); head.add(sub); add(head,BorderLayout.NORTH);
        JPanel center = new JPanel(new BorderLayout(12,12)); center.setOpaque(false);
        JPanel stats = new JPanel(new GridLayout(1,4,12,0)); stats.setOpaque(false);
        stats.add(statCard("Ventes", sales, new Color(38,105,204)));
        stats.add(statCard("Chiffre d'affaires", turnover, new Color(30,155,112)));
        stats.add(statCard("Clients", clients, new Color(111,83,190)));
        stats.add(statCard("Produits", products, new Color(220,145,36)));
        center.add(stats,BorderLayout.NORTH);
        JTable table = UIUtils.table(tableModel); center.add(UIUtils.card(new JScrollPane(table)),BorderLayout.CENTER);
        add(center,BorderLayout.CENTER); refreshData();
    }
    private static JLabel valueLabel() { JLabel l = new JLabel("-"); l.setFont(new Font("SansSerif",Font.BOLD,23)); l.setForeground(UIUtils.NAVY); return l; }
    private JPanel statCard(String label, JLabel value, Color accent) {
        JPanel p = new JPanel(new GridLayout(2,1,0,7)); p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,4,0,0,accent), BorderFactory.createEmptyBorder(15,15,15,15)));
        JLabel name = new JLabel(label); name.setForeground(Color.GRAY); name.setFont(new Font("SansSerif",Font.PLAIN,13)); p.add(name); p.add(value); return p;
    }
    @Override public void refreshData() {
        try {
            VenteDAO v = new VenteDAO(); sales.setText(String.valueOf(v.getSalesCountAll()));
            BigDecimal total = v.getTurnoverAll(); turnover.setText(total.toPlainString() + " MAD");
            clients.setText(String.valueOf(new ClientDAO().getAll().size())); products.setText(String.valueOf(new ProduitDAO().getAll().size()));
            tableModel.setRowCount(0); for (Object[] row : v.getRecentSales()) tableModel.addRow(row);
        } catch (Exception ex) { UIUtils.error(this, ex); }
    }
}
