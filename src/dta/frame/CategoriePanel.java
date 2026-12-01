package dta.frame;

import com.gestioncommerce.dao.CategorieDAO;
import com.gestioncommerce.model.Categorie;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class CategoriePanel extends JPanel implements Refreshable {
    private final JTextField designation=new JTextField(18), description=new JTextField(28);
    private final DefaultTableModel model=UIUtils.model("ID","Désignation","Description");
    private final JTable table=UIUtils.table(model); private int selectedId=-1; private final CategorieDAO dao=new CategorieDAO();
    public CategoriePanel() {
        setLayout(new BorderLayout(12,12)); setBackground(UIUtils.BG); setBorder(new javax.swing.border.EmptyBorder(22,24,22,24));
        JLabel title=new JLabel("Gestion des catégories"); title.setFont(new Font("SansSerif",Font.BOLD,24)); title.setForeground(UIUtils.NAVY);
        JLabel sub=new JLabel("Organiser les produits par catégorie"); sub.setForeground(Color.GRAY);
        JPanel h=new JPanel(new GridLayout(2,1,0,3)); h.setOpaque(false); h.add(title); h.add(sub); add(h,BorderLayout.NORTH);
        JPanel body=new JPanel(new BorderLayout(10,10)); body.setOpaque(false);
        JPanel f=new JPanel(new FlowLayout(FlowLayout.LEFT,10,8)); f.setBackground(Color.WHITE); f.setBorder(BorderFactory.createTitledBorder("Informations"));
        f.add(new JLabel("Désignation"));f.add(designation);f.add(new JLabel("Description"));f.add(description);
        JButton a=UIUtils.button("Ajouter"),u=UIUtils.secondaryButton("Modifier"),d=UIUtils.secondaryButton("Supprimer"),c=UIUtils.secondaryButton("Vider");f.add(a);f.add(u);f.add(d);f.add(c);
        body.add(f,BorderLayout.NORTH);body.add(UIUtils.card(new JScrollPane(table)),BorderLayout.CENTER);add(body,BorderLayout.CENTER);
        a.addActionListener(e->save(false));u.addActionListener(e->save(true));d.addActionListener(e->delete());c.addActionListener(e->clear());
        table.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&table.getSelectedRow()>=0)fill();}); refreshData();
    }
    private void save(boolean update){try{String n=designation.getText().trim();if(n.isEmpty())throw new IllegalArgumentException("La désignation est obligatoire.");Categorie x=new Categorie(selectedId,n,description.getText().trim());if(update){if(selectedId<0)throw new IllegalArgumentException("Sélectionnez une catégorie.");dao.update(x);}else dao.insert(x);clear();refreshData();UIUtils.info(this,"Opération effectuée.");}catch(Exception ex){UIUtils.error(this,ex);}}
    private void delete(){if(selectedId<0){UIUtils.info(this,"Sélectionnez une catégorie.");return;}if(JOptionPane.showConfirmDialog(this,"Supprimer cette catégorie ?","Confirmation",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){try{dao.delete(selectedId);clear();refreshData();}catch(Exception ex){UIUtils.error(this,ex);}}}
    private void fill(){int r=table.getSelectedRow();selectedId=(int)model.getValueAt(r,0);designation.setText(String.valueOf(model.getValueAt(r,1)));description.setText(String.valueOf(model.getValueAt(r,2)));}
    private void clear(){selectedId=-1;designation.setText("");description.setText("");table.clearSelection();}
    @Override public void refreshData(){try{model.setRowCount(0);for(Categorie x:dao.getAll())model.addRow(new Object[]{x.getId(),x.getDesignation(),x.getDescription()});}catch(Exception ex){UIUtils.error(this,ex);}}
}
