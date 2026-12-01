package dta.frame;

import com.gestioncommerce.dao.ClientDAO;
import com.gestioncommerce.model.Client;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ClientPanel extends JPanel implements Refreshable {
    private final JTextField nom=new JTextField(15), telephone=new JTextField(12), email=new JTextField(18);
    private final DefaultTableModel model=UIUtils.model("ID","Nom","Téléphone","Email"); private final JTable table=UIUtils.table(model);
    private final ClientDAO dao=new ClientDAO(); private int selectedId=-1;
    public ClientPanel(){setLayout(new BorderLayout(12,12));setBackground(UIUtils.BG);setBorder(new javax.swing.border.EmptyBorder(22,24,22,24));
        JLabel t=new JLabel("Gestion des clients");t.setFont(new Font("SansSerif",Font.BOLD,24));t.setForeground(UIUtils.NAVY);JLabel s=new JLabel("Enregistrer et gérer les informations des clients");s.setForeground(Color.GRAY);JPanel h=new JPanel(new GridLayout(2,1,0,3));h.setOpaque(false);h.add(t);h.add(s);add(h,BorderLayout.NORTH);
        JPanel body=new JPanel(new BorderLayout(10,10));body.setOpaque(false);JPanel f=new JPanel(new FlowLayout(FlowLayout.LEFT,10,8));f.setBackground(Color.WHITE);f.setBorder(BorderFactory.createTitledBorder("Informations du client"));f.add(new JLabel("Nom"));f.add(nom);f.add(new JLabel("Téléphone"));f.add(telephone);f.add(new JLabel("Email"));f.add(email);
        JButton a=UIUtils.button("Ajouter"),u=UIUtils.secondaryButton("Modifier"),d=UIUtils.secondaryButton("Supprimer"),c=UIUtils.secondaryButton("Vider");f.add(a);f.add(u);f.add(d);f.add(c);body.add(f,BorderLayout.NORTH);body.add(UIUtils.card(new JScrollPane(table)),BorderLayout.CENTER);add(body,BorderLayout.CENTER);
        a.addActionListener(e->save(false));u.addActionListener(e->save(true));d.addActionListener(e->delete());c.addActionListener(e->clear());table.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&table.getSelectedRow()>=0)fill();});refreshData();}
    private void save(boolean update){try{String n=nom.getText().trim();if(n.isEmpty())throw new IllegalArgumentException("Le nom est obligatoire.");Client x=new Client(selectedId,n,telephone.getText().trim(),email.getText().trim());if(update){if(selectedId<0)throw new IllegalArgumentException("Sélectionnez un client.");dao.update(x);}else dao.insert(x);clear();refreshData();UIUtils.info(this,"Opération effectuée.");}catch(Exception ex){UIUtils.error(this,ex);}}
    private void delete(){if(selectedId<0){UIUtils.info(this,"Sélectionnez un client.");return;}if(JOptionPane.showConfirmDialog(this,"Supprimer ce client ?","Confirmation",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){try{dao.delete(selectedId);clear();refreshData();}catch(Exception ex){UIUtils.error(this,ex);}}}
    private void fill(){int r=table.getSelectedRow();selectedId=(int)model.getValueAt(r,0);nom.setText(String.valueOf(model.getValueAt(r,1)));telephone.setText(String.valueOf(model.getValueAt(r,2)));email.setText(String.valueOf(model.getValueAt(r,3)));}
    private void clear(){selectedId=-1;nom.setText("");telephone.setText("");email.setText("");table.clearSelection();}
    @Override public void refreshData(){try{model.setRowCount(0);for(Client x:dao.getAll())model.addRow(new Object[]{x.getId(),x.getNom(),x.getTelephone(),x.getEmail()});}catch(Exception ex){UIUtils.error(this,ex);}}
}
