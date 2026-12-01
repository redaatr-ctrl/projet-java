package dta.frame;

import com.gestioncommerce.model.Utilisateur;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);
    private final Map<String, JPanel> pages = new LinkedHashMap<>();

    public MainFrame(Utilisateur user) {
        setTitle("Gestion Centre de Commerce"); setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1050, 680)); setSize(1220, 760); setLocationRelativeTo(null);
        content.setBackground(UIUtils.BG);
        addPage("Accueil", new DashboardPanel());
        addPage("Produits", new ProduitPanel());
        addPage("Catégories", new CategoriePanel());
        addPage("Clients", new ClientPanel());
        addPage("Ventes", new VentePanel());
        addPage("Rapports", new RapportPanel());
        addPage("Utilisateurs", new UtilisateurPanel());

        JPanel sidebar = new JPanel(); sidebar.setBackground(UIUtils.NAVY); sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS)); sidebar.setBorder(new EmptyBorder(20, 14, 18, 14));
        JLabel logo = new JLabel("<html>COMMERCE<br>MANAGER</html>"); logo.setForeground(Color.WHITE); logo.setFont(new Font("SansSerif", Font.BOLD, 19));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT); sidebar.add(logo); sidebar.add(Box.createVerticalStrut(25));
        String[] names = {"Accueil", "Produits", "Catégories", "Clients", "Ventes", "Rapports", "Utilisateurs"};
        for (String name : names) {
            JButton b = new JButton(name); b.setAlignmentX(Component.LEFT_ALIGNMENT); b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            b.setHorizontalAlignment(SwingConstants.LEFT); b.setFocusPainted(false); b.setForeground(Color.WHITE);
            b.setBackground(name.equals("Accueil") ? UIUtils.BLUE : UIUtils.NAVY); b.setBorder(new EmptyBorder(8, 12, 8, 8));
            b.addActionListener(e -> showPage(name)); sidebar.add(b); sidebar.add(Box.createVerticalStrut(7));
        }
        sidebar.add(Box.createVerticalGlue());
        JLabel who = new JLabel("Connecté : " + user.getLogin()); who.setForeground(new Color(215,225,240)); who.setBorder(new EmptyBorder(0,4,12,4));
        sidebar.add(who);
        JButton logout = new JButton("Déconnexion"); logout.setAlignmentX(Component.LEFT_ALIGNMENT); logout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        logout.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); }); sidebar.add(logout);

        setLayout(new BorderLayout()); add(sidebar, BorderLayout.WEST); add(content, BorderLayout.CENTER);
    }
    private void addPage(String name, JPanel panel) { pages.put(name, panel); content.add(panel, name); }
    private void showPage(String name) {
        cardLayout.show(content, name);
        JPanel page = pages.get(name);
        if (page instanceof Refreshable) ((Refreshable) page).refreshData();
    }
}
