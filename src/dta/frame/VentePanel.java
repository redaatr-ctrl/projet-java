package dta.frame;

import com.gestioncommerce.dao.ClientDAO;
import com.gestioncommerce.dao.ProduitDAO;
import com.gestioncommerce.dao.VenteDAO;
import com.gestioncommerce.model.Client;
import com.gestioncommerce.model.Produit;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

public class VentePanel extends JPanel implements Refreshable {
    private final JComboBox<Client> clientBox=new JComboBox<>(); private final JComboBox<Produit> productBox=new JComboBox<>();
    private final JSpinner quantity=new JSpinner(new SpinnerNumberModel(1,1,9999,1));
    private final DefaultTableModel cartModel=UIUtils.model("ID produit","Produit","Prix unitaire","Quantité","Sous-total");
    private final JTable cartTable=UIUtils.table(cartModel); private final JLabel totalLabel=new JLabel("Total : 0.00 MAD");
    private final Map<Integer,Integer> cart=new LinkedHashMap<>(); private final Map<Integer,Produit> productMap=new LinkedHashMap<>();
    public VentePanel(){setLayout(new BorderLayout(12,12));setBackground(UIUtils.BG);setBorder(new javax.swing.border.EmptyBorder(22,24,22,24));
        JLabel t=new JLabel("Enregistrer une vente");t.setFont(new Font("SansSerif",Font.BOLD,24));t.setForeground(UIUtils.NAVY);JLabel s=new JLabel("Choisir un client et ajouter un ou plusieurs produits");s.setForeground(Color.GRAY);JPanel h=new JPanel(new GridLayout(2,1,0,3));h.setOpaque(false);h.add(t);h.add(s);add(h,BorderLayout.NORTH);
        JPanel body=new JPanel(new BorderLayout(10,10));body.setOpaque(false);JPanel form=new JPanel(new FlowLayout(FlowLayout.LEFT,10,8));form.setBackground(Color.WHITE);form.setBorder(BorderFactory.createTitledBorder("Nouvelle vente"));form.add(new JLabel("Client"));form.add(clientBox);form.add(new JLabel("Produit"));form.add(productBox);form.add(new JLabel("Quantité"));form.add(quantity);
        JButton add=UIUtils.button("Ajouter au panier"),remove=UIUtils.secondaryButton("Retirer la ligne"),clear=UIUtils.secondaryButton("Vider le panier");form.add(add);form.add(remove);form.add(clear);body.add(form,BorderLayout.NORTH);
        JPanel center=new JPanel(new BorderLayout(8,8));center.setOpaque(false);center.add(UIUtils.card(new JScrollPane(cartTable)),BorderLayout.CENTER);JPanel bottom=new JPanel(new BorderLayout());bottom.setOpaque(false);totalLabel.setFont(new Font("SansSerif",Font.BOLD,18));totalLabel.setForeground(UIUtils.NAVY);JButton validate=UIUtils.button("Valider la vente");bottom.add(totalLabel,BorderLayout.WEST);bottom.add(validate,BorderLayout.EAST);center.add(bottom,BorderLayout.SOUTH);body.add(center,BorderLayout.CENTER);add(body,BorderLayout.CENTER);
        add.addActionListener(e->addProduct());remove.addActionListener(e->removeLine());clear.addActionListener(e->clearCart());validate.addActionListener(e->validateSale());refreshData();}
    private void addProduct(){Produit p=(Produit)productBox.getSelectedItem();if(p==null){UIUtils.info(this,"Aucun produit disponible en stock.");return;}int q=(Integer)quantity.getValue();int current=cart.getOrDefault(p.getId(),0);if(current+q>p.getQuantiteStock()){UIUtils.info(this,"Stock insuffisant. Disponible : "+p.getQuantiteStock());return;}cart.put(p.getId(),current+q);rebuildCart();}
    private void removeLine(){int r=cartTable.getSelectedRow();if(r<0){UIUtils.info(this,"Sélectionnez une ligne du panier.");return;}int id=(int)cartModel.getValueAt(r,0);cart.remove(id);rebuildCart();}
    private void clearCart(){cart.clear();rebuildCart();}
    private void rebuildCart(){cartModel.setRowCount(0);BigDecimal total=BigDecimal.ZERO;for(Map.Entry<Integer,Integer> e:cart.entrySet()){Produit p=productMap.get(e.getKey());if(p==null)continue;BigDecimal sub=p.getPrixUnitaire().multiply(BigDecimal.valueOf(e.getValue()));total=total.add(sub);cartModel.addRow(new Object[]{p.getId(),p.getDesignation(),p.getPrixUnitaire(),e.getValue(),sub});}totalLabel.setText("Total : "+total.toPlainString()+" MAD");}
    private void validateSale(){try{Client cl=(Client)clientBox.getSelectedItem();if(cl==null)throw new IllegalArgumentException("Ajoutez d'abord un client.");if(cart.isEmpty())throw new IllegalArgumentException("Le panier est vide.");BigDecimal total=new VenteDAO().enregistrerVente(cl.getId(),cart);clearCart();refreshData();UIUtils.info(this,"Vente enregistrée. Total : "+total.toPlainString()+" MAD. Le stock a été mis à jour.");}catch(Exception ex){UIUtils.error(this,ex);}}
    @Override public void refreshData(){try{clientBox.removeAllItems();for(Client c:new ClientDAO().getAll())clientBox.addItem(c);productBox.removeAllItems();productMap.clear();for(Produit p:new ProduitDAO().getAvailable()){productBox.addItem(p);productMap.put(p.getId(),p);}rebuildCart();}catch(Exception ex){UIUtils.error(this,ex);}}
}
