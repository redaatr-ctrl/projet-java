package dta.frame;

import com.gestioncommerce.dao.UtilisateurDAO;
import com.gestioncommerce.model.Utilisateur;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final JTextField loginField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);

    public LoginFrame() {
        setTitle("Connexion - Gestion Commerce"); setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(430, 330); setLocationRelativeTo(null); setResizable(false);
        JPanel root = new JPanel(new BorderLayout()); root.setBackground(UIUtils.BG); root.setBorder(new EmptyBorder(25, 35, 25, 35));
        JLabel title = new JLabel("Gestion Centre de Commerce", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 22)); title.setForeground(UIUtils.NAVY);
        JLabel subtitle = new JLabel("Connectez-vous pour continuer", SwingConstants.CENTER);
        subtitle.setForeground(Color.GRAY);
        JPanel heading = new JPanel(new GridLayout(2,1,0,5)); heading.setOpaque(false); heading.add(title); heading.add(subtitle);
        root.add(heading, BorderLayout.NORTH);
        JPanel form = new JPanel(new GridLayout(4,1,5,5)); form.setOpaque(false); form.setBorder(new EmptyBorder(25,10,15,10));
        form.add(new JLabel("Nom d'utilisateur")); form.add(loginField); form.add(new JLabel("Mot de passe")); form.add(passwordField);
        root.add(form, BorderLayout.CENTER);
        JButton connect = UIUtils.button("Se connecter"); connect.addActionListener(e -> login());
        JPanel bottom = new JPanel(new BorderLayout()); bottom.setOpaque(false); bottom.add(connect, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH); setContentPane(root);
        getRootPane().setDefaultButton(connect);
    }
    private void login() {
        String login = loginField.getText().trim(); String password = new String(passwordField.getPassword());
        if (login.isEmpty() || password.isEmpty()) { UIUtils.info(this, "Saisissez le login et le mot de passe."); return; }
        try {
            Utilisateur user = new UtilisateurDAO().authentifier(login, password);
            if (user == null) { UIUtils.info(this, "Login ou mot de passe incorrect."); return; }
            dispose(); new MainFrame(user).setVisible(true);
        } catch (Exception ex) { UIUtils.error(this, ex); }
    }
}
