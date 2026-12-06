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
    private JButton activeNavButton;

    public MainFrame(Utilisateur user) {
        setTitle("Gestion Centre de Commerce");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1050, 680));
        setSize(1220, 760);
        setLocationRelativeTo(null);

        boolean superAdmin = user.isSuperAdmin();
        content.setBackground(UIUtils.BG);

        // Tous les utilisateurs ont accès à l'accueil et à l'enregistrement des ventes.
        addPage("Accueil", new DashboardPanel());
        addPage("Ventes", new VentePanel());

        // Les pages d'administration sont réservées au super-administrateur.
        if (superAdmin) {
            addPage("Produits", new ProduitPanel());
            addPage("Catégories", new CategoriePanel());
            addPage("Clients", new ClientPanel());
            addPage("Rapports", new RapportPanel());
            addPage("Utilisateurs", new UtilisateurPanel(user));
        }

        JPanel sidebar = new JPanel();
        sidebar.setBackground(UIUtils.NAVY);
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(20, 14, 18, 14));

        JLabel logo = new JLabel("<html>COMMERCE<br>MANAGER</html>");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("SansSerif", Font.BOLD, 19));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(25));

        String[] names;
        if (superAdmin) {
            names = new String[]{"Accueil", "Produits", "Catégories", "Clients", "Ventes", "Rapports", "Utilisateurs"};
        } else {
            names = new String[]{"Accueil", "Ventes"};
        }

        for (String name : names) {
            JButton button = UIUtils.sidebarButton(name, name.equals("Accueil"));
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            button.setPreferredSize(new Dimension(180, 42));

            if (name.equals("Accueil")) {
                activeNavButton = button;
            }

            button.addActionListener(e -> {
                if (activeNavButton != null) {
                    styleNavigationButton(activeNavButton, false);
                }
                styleNavigationButton(button, true);
                activeNavButton = button;
                showPage(name);
            });

            sidebar.add(button);
            sidebar.add(Box.createVerticalStrut(7));
        }

        sidebar.add(Box.createVerticalGlue());

        JLabel who = new JLabel("Connecté : " + user.getLogin() + " (" + user.getRole() + ")");
        who.setForeground(new Color(215, 225, 240));
        who.setBorder(new EmptyBorder(0, 4, 12, 4));
        sidebar.add(who);

        JButton logout = UIUtils.secondaryButton("Déconnexion");
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        sidebar.add(logout);

        setLayout(new BorderLayout());
        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
    }

    private void styleNavigationButton(JButton button, boolean selected) {
        UIUtils.styleButton(
                button,
                selected ? UIUtils.BLUE : UIUtils.NAVY,
                Color.WHITE,
                new Font("SansSerif", selected ? Font.BOLD : Font.PLAIN, 13),
                new EmptyBorder(10, 12, 10, 8)
        );
    }

    private void addPage(String name, JPanel panel) {
        pages.put(name, panel);
        content.add(panel, name);
    }

    private void showPage(String name) {
        if (!pages.containsKey(name)) {
            return;
        }
        cardLayout.show(content, name);
        JPanel page = pages.get(name);
        if (page instanceof Refreshable) {
            ((Refreshable) page).refreshData();
        }
    }
}
