package ma.dentalsoft.pilotage;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;

public class DashboardPanel extends JPanel {
    private static final Color VIOLET = new Color(0x673AB7);
    private static final Color BLEU = new Color(0x03A9F4);

    private final PilotageService service;
    private final JTextField mois = new JTextField(YearMonth.now().toString(), 7);
    private final JLabel patients = carte(), rdv = carte(), recettes = carte(), charges = carte(), resultat = carte();
    private final DefaultTableModel modele =
            new DefaultTableModel(new String[]{"N°", "Date", "Libellé", "Catégorie", "Montant"}, 0) {
                @Override public boolean isCellEditable(int l, int c) { return false; }
            };
    private final JTable table = new JTable(modele);

    public DashboardPanel(PilotageService service) {
        super(new BorderLayout(10, 10));
        this.service = service;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel filtre = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtre.add(new JLabel("Mois (AAAA-MM)"));
        filtre.add(mois);
        filtre.add(bouton("Actualiser", this::actualiser));

        JPanel cartes = new JPanel(new GridLayout(1, 5, 8, 8));
        String[] titres = {"Patients (total)", "Rendez-vous", "Recettes", "Charges", "Résultat"};
        JLabel[] valeurs = {patients, rdv, recettes, charges, resultat};
        for (int i = 0; i < titres.length; i++) {
            JPanel p = new JPanel(new BorderLayout());
            p.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(BLEU, 2), titres[i]));
            p.add(valeurs[i]);
            cartes.add(p);
        }
        JPanel haut = new JPanel(new BorderLayout(0, 8));
        haut.add(filtre, BorderLayout.NORTH);
        haut.add(cartes, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(bouton("Ajouter une charge", this::ajouter));
        actions.add(bouton("Supprimer", this::supprimer));

        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
        executer(this::actualiser);
    }

    private void actualiser() {
        YearMonth m = YearMonth.parse(mois.getText().strip());
        Indicateurs i = service.indicateurs(m);
        patients.setText(String.valueOf(i.patients()));
        rdv.setText(String.valueOf(i.rendezVous()));
        recettes.setText(i.recettes().toPlainString());
        charges.setText(i.charges().toPlainString());
        resultat.setText(i.resultat().toPlainString());
        modele.setRowCount(0);
        for (Charge c : service.charges(m))
            modele.addRow(new Object[]{c.id(), c.date(), c.libelle(), c.categorie(), c.montant()});
    }

    private void ajouter() {
        JTextField libelle = new JTextField(), categorie = new JTextField(), montant = new JTextField();
        JTextField date = new JTextField(LocalDate.now().toString());
        Object[] champs = {"Libellé", libelle, "Catégorie", categorie, "Montant", montant, "Date (AAAA-MM-JJ)", date};
        if (JOptionPane.showConfirmDialog(this, champs, "Nouvelle charge",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        LocalDate d = LocalDate.parse(date.getText().strip());
        service.ajouterCharge(libelle.getText(), categorie.getText(),
                new BigDecimal(montant.getText().strip().replace(',', '.')), d);
        mois.setText(YearMonth.from(d).toString());
        actualiser();
    }

    private void supprimer() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) throw new IllegalArgumentException("Sélectionnez une charge.");
        if (JOptionPane.showConfirmDialog(this, "Supprimer cette charge ?", "Confirmation",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        service.supprimerCharge((Long) modele.getValueAt(table.convertRowIndexToModel(ligne), 0));
        actualiser();
    }

    private void executer(Runnable action) {
        try {
            action.run();
        } catch (DateTimeParseException e) {
            erreur("Format de date invalide.");
        } catch (NumberFormatException e) {
            erreur("Montant invalide.");
        } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
            erreur(e.getMessage());
        }
    }

    private void erreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    private JButton bouton(String texte, Runnable action) {
        JButton b = new JButton(texte);
        b.setBackground(VIOLET);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.addActionListener(e -> executer(action));
        return b;
    }

    private static JLabel carte() {
        JLabel l = new JLabel("-", SwingConstants.CENTER);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 18f));
        l.setForeground(VIOLET);
        return l;
    }
}
