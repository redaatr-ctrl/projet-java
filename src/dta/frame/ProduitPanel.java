package dta.frame;

import com.gestioncommerce.dao.CategorieDAO;
import com.gestioncommerce.dao.ProduitDAO;
import com.gestioncommerce.model.Categorie;
import com.gestioncommerce.model.Produit;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class ProduitPanel extends JPanel implements Refreshable {
    private final JTextField designation = new JTextField(16), prix = new JTextField(9), stock = new JTextField(7);
    private final JComboBox<Categorie> categorie = new JComboBox<>();
    private final DefaultTableModel model = UIUtils.model("ID", "Désignation", "Prix (MAD)", "Stock", "Catégorie");
    private final JTable table = UIUtils.table(model);
    private int selectedId = -1;
    private final ProduitDAO dao = new ProduitDAO();

    public ProduitPanel() {
        setLayout(new BorderLayout(12,12)); setBackground(UIUtils.BG); setBorder(new javax.swing.border.EmptyBorder(22,24,22,24));
        JLabel title = new JLabel("Gestion des produits"); title.setFont(new Font("SansSerif",Font.BOLD,24)); title.setForeground(UIUtils.NAVY);
        JLabel sub = new JLabel("Ajouter, modifier ou supprimer les produits du stock"); sub.setForeground(Color.GRAY);
        JPanel header = new JPanel(new GridLayout(2,1,0,3)); header.setOpaque(false); header.add(title); header.add(sub); add(header,BorderLayout.NORTH);
        JPanel body = new JPanel(new BorderLayout(10,10)); body.setOpaque(false);
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT,10,8)); form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createTitledBorder("Informations du produit"));
        form.add(new JLabel("Désignation")); form.add(designation); form.add(new JLabel("Prix")); form.add(prix);
        form.add(new JLabel("Stock")); form.add(stock); form.add(new JLabel("Catégorie")); form.add(categorie);
        JButton add = UIUtils.button("Ajouter"), update = UIUtils.secondaryButton("Modifier"), delete = UIUtils.secondaryButton("Supprimer"), clear = UIUtils.secondaryButton("Vider");
        form.add(add); form.add(update); form.add(delete); form.add(clear);
        body.add(form,BorderLayout.NORTH); body.add(UIUtils.card(new JScrollPane(table)),BorderLayout.CENTER); add(body,BorderLayout.CENTER);
        add.addActionListener(e -> save(false)); update.addActionListener(e -> save(true)); delete.addActionListener(e -> delete()); clear.addActionListener(e -> clearForm());
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) fillForm(); });
        refreshData();
    }
    private void loadCategories() throws Exception {
        categorie.removeAllItems(); for (Categorie c : new CategorieDAO().getAll()) categorie.addItem(c);
    }
    private void save(boolean update) {
        try {
            String name = designation.getText().trim(); if (name.isEmpty()) throw new IllegalArgumentException("La désignation est obligatoire.");
            if (categorie.getSelectedItem() == null) throw new IllegalArgumentException("Créez d'abord une catégorie.");
            BigDecimal price = new BigDecimal(prix.getText().trim().replace(',', '.')); int quantity = Integer.parseInt(stock.getText().trim());
            if (price.compareTo(BigDecimal.ZERO) < 0 || quantity < 0) throw new IllegalArgumentException("Le prix et le stock doivent être positifs ou nuls.");
            Categorie cat = (Categorie) categorie.getSelectedItem(); Produit p = new Produit(selectedId,name,price,quantity,cat.getId(),cat.getDesignation());
            if (update) { if (selectedId < 0) throw new IllegalArgumentException("Sélectionnez un produit dans le tableau."); dao.update(p); }
            else dao.insert(p);
            UIUtils.info(this, update ? "Produit modifié." : "Produit ajouté."); clearForm(); refreshData();
        } catch (Exception ex) { UIUtils.error(this, ex); }
    }
    private void delete() {
        if (selectedId < 0) { UIUtils.info(this,"Sélectionnez un produit."); return; }
        if (JOptionPane.showConfirmDialog(this,"Supprimer ce produit ?","Confirmation",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION) {
            try { dao.delete(selectedId); clearForm(); refreshData(); } catch(Exception ex) { UIUtils.error(this,ex); }
        }
    }
    private void fillForm() {
        int r=table.getSelectedRow(); selectedId=(int)model.getValueAt(r,0); designation.setText(String.valueOf(model.getValueAt(r,1)));
        prix.setText(String.valueOf(model.getValueAt(r,2))); stock.setText(String.valueOf(model.getValueAt(r,3)));
        String catName=String.valueOf(model.getValueAt(r,4)); for(int i=0;i<categorie.getItemCount();i++) if(categorie.getItemAt(i).getDesignation().equals(catName)) categorie.setSelectedIndex(i);
    }
    private void clearForm() { selectedId=-1; designation.setText(""); prix.setText(""); stock.setText(""); table.clearSelection(); }
    @Override public void refreshData() {
        try { loadCategories(); model.setRowCount(0); List<Produit> list=dao.getAll();
            for(Produit p:list) model.addRow(new Object[]{p.getId(),p.getDesignation(),p.getPrixUnitaire(),p.getQuantiteStock(),p.getCategorieDesignation()});
        } catch(Exception ex) { UIUtils.error(this,ex); }
    }
}
