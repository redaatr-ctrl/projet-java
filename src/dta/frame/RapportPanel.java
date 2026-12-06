package dta.frame;

import com.gestioncommerce.dao.VenteDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class RapportPanel extends JPanel implements Refreshable {

    private final JComboBox<Integer> month = new JComboBox<>();

    private final JSpinner year = new JSpinner(
        new SpinnerNumberModel(LocalDate.now().getYear(), 2000, 2100, 1)
    );

    private final JLabel count = new JLabel("-");
    private final JLabel turnover = new JLabel("-");

    private final DefaultTableModel model =
        UIUtils.model("Produit", "Quantité vendue");

    public RapportPanel() {

        // Afficher l'année sans séparateur de milliers
        JSpinner.NumberEditor yearEditor =
            new JSpinner.NumberEditor(year, "0");

        year.setEditor(yearEditor);

        setLayout(new BorderLayout(12, 12));
        setBackground(UIUtils.BG);
        setBorder(new javax.swing.border.EmptyBorder(22, 24, 22, 24));

        JLabel t = new JLabel("Rapports mensuels");
        t.setFont(new Font("SansSerif", Font.BOLD, 24));
        t.setForeground(UIUtils.NAVY);

        JLabel s = new JLabel(
            "Nombre de ventes, chiffre d'affaires et produits les plus vendus"
        );
        s.setForeground(Color.GRAY);

        JPanel h = new JPanel(new GridLayout(2, 1, 0, 3));
        h.setOpaque(false);
        h.add(t);
        h.add(s);

        add(h, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(10, 10));
        body.setOpaque(false);

        JPanel filter = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 8)
        );

        filter.setBackground(Color.WHITE);
        filter.setBorder(
            BorderFactory.createTitledBorder("Période")
        );

        String[] months = {
            "Janvier",
            "Février",
            "Mars",
            "Avril",
            "Mai",
            "Juin",
            "Juillet",
            "Août",
            "Septembre",
            "Octobre",
            "Novembre",
            "Décembre"
        };

        for (int i = 1; i <= 12; i++) {
            month.addItem(i);
        }

        month.setRenderer(
            new DefaultListCellRenderer() {

                @Override
                public Component getListCellRendererComponent(
                    JList<?> l,
                    Object v,
                    int index,
                    boolean sel,
                    boolean focus
                ) {

                    super.getListCellRendererComponent(
                        l, v, index, sel, focus
                    );

                    if (v instanceof Integer) {
                        setText(months[(Integer) v - 1]);
                    }

                    return this;
                }
            }
        );

        month.setSelectedItem(
            LocalDate.now().getMonthValue()
        );

        JButton refresh =
            UIUtils.button("Afficher le bilan");

        filter.add(new JLabel("Mois"));
        filter.add(month);

        filter.add(new JLabel("Année"));
        filter.add(year);

        filter.add(refresh);

        body.add(filter, BorderLayout.NORTH);

        JPanel stats =
            new JPanel(new GridLayout(1, 2, 12, 0));

        stats.setOpaque(false);

        stats.add(
            metric("Nombre de ventes", count)
        );

        stats.add(
            metric("Chiffre d'affaires", turnover)
        );

        JPanel center =
            new JPanel(new BorderLayout(10, 10));

        center.setOpaque(false);

        center.add(stats, BorderLayout.NORTH);

        center.add(
            UIUtils.card(
                new JScrollPane(
                    UIUtils.table(model)
                )
            ),
            BorderLayout.CENTER
        );

        body.add(center, BorderLayout.CENTER);

        add(body, BorderLayout.CENTER);

        refresh.addActionListener(
            e -> refreshData()
        );

        refreshData();
    }

    private JPanel metric(
        String name,
        JLabel value
    ) {

        JPanel p =
            new JPanel(new GridLayout(2, 1, 0, 8));

        p.setBackground(Color.WHITE);

        p.setBorder(
            BorderFactory.createEmptyBorder(
                15, 15, 15, 15
            )
        );

        JLabel n = new JLabel(name);
        n.setForeground(Color.GRAY);

        value.setFont(
            new Font(
                "SansSerif",
                Font.BOLD,
                22
            )
        );

        value.setForeground(UIUtils.NAVY);

        p.add(n);
        p.add(value);

        return p;
    }

    @Override
    public void refreshData() {

        try {

            int m = (Integer) month.getSelectedItem();

            int y = (Integer) year.getValue();

            VenteDAO dao = new VenteDAO();

            count.setText(
                String.valueOf(
                    dao.getSalesCount(m, y)
                )
            );

            BigDecimal ca =
                dao.getTurnover(m, y);

            turnover.setText(
                ca.toPlainString() + " MAD"
            );

            model.setRowCount(0);

            for (Object[] row :
                    dao.getTopProducts(m, y)) {

                model.addRow(row);
            }

        } catch (Exception ex) {

            UIUtils.error(this, ex);
        }
    }
}