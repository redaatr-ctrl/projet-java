package dta.frame;

import com.gestioncommerce.dao.UtilisateurDAO;
import com.gestioncommerce.model.Utilisateur;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class UtilisateurPanel extends JPanel implements Refreshable {
    private final JTextField login=new JTextField(15); private final JPasswordField password=new JPasswordField(15);
    private final DefaultTableModel model=UIUtils.model("ID","Login"); private final JTable table=UIUtils.table(model); private final UtilisateurDAO dao=new UtilisateurDAO();
    public UtilisateurPanel(){setLayout(new BorderLayout(12,12));setBackground(UIUtils.BG);setBorder(new javax.swing.border.EmptyBorder(22,24,22,24));JLabel t=new JLabel("Gestion des utilisateurs");t.setFont(new Font("SansSerif",Font.BOLD,24));t.setForeground(UIUtils.NAVY);JLabel s=new JLabel("Créer des comptes qui peuvent accéder à l'application");s.setForeground(Color.GRAY);JPanel h=new JPanel(new GridLayout(2,1,0,3));h.setOpaque(false);h.add(t);h.add(s);add(h,BorderLayout.NORTH);
        JPanel body=new JPanel(new BorderLayout(10,10));body.setOpaque(false);JPanel f=new JPanel(new FlowLayout(FlowLayout.LEFT,10,8));f.setBackground(Color.WHITE);f.setBorder(BorderFactory.createTitledBorder("Nouveau compte"));f.add(new JLabel("Login"));f.add(login);f.add(new JLabel("Mot de passe"));f.add(password);JButton add=UIUtils.button("Créer utilisateur"),del=UIUtils.secondaryButton("Supprimer sélection");f.add(add);f.add(del);body.add(f,BorderLayout.NORTH);body.add(UIUtils.card(new JScrollPane(table)),BorderLayout.CENTER);add(body,BorderLayout.CENTER);
        add.addActionListener(e->create());del.addActionListener(e->delete());refreshData();}
    private void create(){try{String l=login.getText().trim(),p=new String(password.getPassword());if(l.isEmpty()||p.isEmpty())throw new IllegalArgumentException("Le login et le mot de passe sont obligatoires.");if(p.length()<6)throw new IllegalArgumentException("Choisissez un mot de passe d'au moins 6 caractères.");dao.insert(l,p);login.setText("");password.setText("");refreshData();UIUtils.info(this,"Utilisateur créé.");}catch(Exception ex){UIUtils.error(this,ex);}}
    private void delete(){int r=table.getSelectedRow();if(r<0){UIUtils.info(this,"Sélectionnez un utilisateur.");return;}int id=(int)model.getValueAt(r,0);if(JOptionPane.showConfirmDialog(this,"Supprimer cet utilisateur ?","Confirmation",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){try{dao.delete(id);refreshData();}catch(Exception ex){UIUtils.error(this,ex);}}}
    @Override public void refreshData(){try{model.setRowCount(0);for(Utilisateur u:dao.getAll())model.addRow(new Object[]{u.getId(),u.getLogin()});}catch(Exception ex){UIUtils.error(this,ex);}}
}
