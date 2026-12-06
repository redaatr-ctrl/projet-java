package dta.frame;

import com.gestioncommerce.dao.UtilisateurDAO;
import com.gestioncommerce.model.Utilisateur;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class UtilisateurPanel extends JPanel implements Refreshable {

    private final Utilisateur currentUser;
    private final JTextField login = new JTextField(13);
    private final JPasswordField password = new JPasswordField(13);
    private final JComboBox<String> role = new JComboBox<>(new String[]{
        Utilisateur.ROLE_EMPLOYE,
        Utilisateur.ROLE_ADMIN_SUP
    });

    private final DefaultTableModel model = UIUtils.model("ID", "Login", "Rôle");
    private final JTable table = UIUtils.table(model);
    private final UtilisateurDAO dao = new UtilisateurDAO();

    public UtilisateurPanel(Utilisateur currentUser) {
        this.currentUser = currentUser;

        setLayout(new BorderLayout(12, 12));
        setBackground(UIUtils.BG);
        setBorder(new EmptyBorder(22, 24, 22, 24));

        JLabel title = new JLabel("Gestion des utilisateurs");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(UIUtils.NAVY);

        JLabel subtitle = new JLabel("Créer des comptes et définir leurs niveaux d'accès");
        subtitle.setForeground(Color.GRAY);

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 3));
        header.setOpaque(false);
        header.add(title);
        header.add(subtitle);
        add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(10, 10));
        body.setOpaque(false);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 8));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createTitledBorder("Nouveau compte"));
        form.add(new JLabel("Login"));
        form.add(login);
        form.add(new JLabel("Mot de passe"));
        form.add(password);
        form.add(new JLabel("Niveau"));
        form.add(role);

        JButton addButton = UIUtils.button("Créer utilisateur");
        JButton deleteButton = UIUtils.secondaryButton("Supprimer sélection");
        form.add(addButton);
        form.add(deleteButton);

        body.add(form, BorderLayout.NORTH);
        body.add(UIUtils.card(new JScrollPane(table)), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        addButton.addActionListener(e -> createUser());
        deleteButton.addActionListener(e -> deleteUser());

        refreshData();
    }

    private void createUser() {
        try {
            String userLogin = login.getText().trim();
            String userPassword = new String(password.getPassword());
            String selectedRole = (String) role.getSelectedItem();

            if (userLogin.isEmpty() || userPassword.isEmpty()) {
                UIUtils.info(this, "Le login et le mot de passe sont obligatoires.");
                return;
            }
            if (userPassword.length() < 6) {
                UIUtils.info(this, "Le mot de passe doit contenir au moins 6 caractères.");
                return;
            }

            dao.insert(userLogin, userPassword, selectedRole, currentUser.getId());

            login.setText("");
            password.setText("");
            role.setSelectedItem(Utilisateur.ROLE_EMPLOYE);
            refreshData();
            UIUtils.info(this, "Utilisateur créé avec le rôle " + selectedRole + ".");
        } catch (Exception ex) {
            UIUtils.error(this, ex);
        }
    }

    private void deleteUser() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            UIUtils.info(this, "Sélectionnez un utilisateur.");
            return;
        }

        int row = table.convertRowIndexToModel(selectedRow);
        int id = ((Number) model.getValueAt(row, 0)).intValue();
        String selectedLogin = String.valueOf(model.getValueAt(row, 1));
        String selectedRole = String.valueOf(model.getValueAt(row, 2));

        if (id == currentUser.getId()) {
            UIUtils.info(this, "Vous ne pouvez pas supprimer votre propre compte.");
            return;
        }

        String adminPassword = null;

        // Un mot de passe supplémentaire est demandé uniquement pour supprimer un ADMIN_SUP.
        if (Utilisateur.ROLE_ADMIN_SUP.equalsIgnoreCase(selectedRole)) {
            JPasswordField passwordConfirmation = new JPasswordField(18);
            JPanel message = new JPanel(new GridLayout(0, 1, 4, 4));
            message.add(new JLabel("Vous allez supprimer le compte ADMIN_SUP : " + selectedLogin));
            message.add(new JLabel("Saisissez le mot de passe de votre compte administrateur :"));
            message.add(passwordConfirmation);

            int answer = JOptionPane.showConfirmDialog(
                    this,
                    message,
                    "Confirmation administrateur",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (answer != JOptionPane.OK_OPTION) {
                return;
            }

            adminPassword = new String(passwordConfirmation.getPassword());
            if (adminPassword.isEmpty()) {
                UIUtils.info(this, "Le mot de passe administrateur est obligatoire.");
                return;
            }
        }

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Confirmer la suppression de l'utilisateur '" + selectedLogin + "' ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            dao.delete(id, currentUser.getId(), adminPassword);
            refreshData();
            UIUtils.info(this, "Utilisateur supprimé.");
        } catch (Exception ex) {
            UIUtils.error(this, ex);
        }
    }

    @Override
    public void refreshData() {
        try {
            model.setRowCount(0);
            for (Utilisateur user : dao.getAll(currentUser.getId())) {
                model.addRow(new Object[]{user.getId(), user.getLogin(), user.getRole()});
            }
        } catch (Exception ex) {
            UIUtils.error(this, ex);
        }
    }
}
