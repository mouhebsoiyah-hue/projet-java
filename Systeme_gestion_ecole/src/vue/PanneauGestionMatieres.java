package vue;

import controleur.AdminControleur;
import modele.Matiere;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PanneauGestionMatieres extends JPanel {

    private JTable            table;
    private DefaultTableModel modeleTable;
    private AdminControleur   ctrl = new AdminControleur();

    private JTextField champNom  = new JTextField(18);
    private JTextField champCode = new JTextField(10);

    private Integer idEnEdition = null;

    public PanneauGestionMatieres() {
        setLayout(new BorderLayout(5, 5));

        // ======== Tableau ========
        modeleTable = new DefaultTableModel(new Object[]{"ID", "Nom", "Code"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(modeleTable);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        add(new JScrollPane(table), BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) remplirFormulaire();
        });

        // ======== Formulaire du bas ========
        JPanel formPanel = new JPanel(new BorderLayout(5, 5));
        formPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(100, 130, 200)),
            "Informations matière", 0, 0,
            new Font("SansSerif", Font.BOLD, 12), new Color(40, 80, 160)));

        JPanel champs = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        champs.add(label("Nom :")); champs.add(champNom);
        champs.add(label("Code :")); champs.add(champCode);
        formPanel.add(champs, BorderLayout.CENTER);

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
        JButton btnNouveau   = btnStyle("Nouveau",     new Color(0, 130, 0));
        JButton btnEnreg     = btnStyle("Enregistrer", new Color(40, 80, 160));
        JButton btnSupprimer = btnStyle("Supprimer",   new Color(180, 30, 30));
        JButton btnAnnuler   = btnStyle("Annuler",     new Color(120, 120, 120));
        boutons.add(btnNouveau); boutons.add(btnEnreg);
        boutons.add(btnSupprimer); boutons.add(btnAnnuler);
        formPanel.add(boutons, BorderLayout.SOUTH);

        add(formPanel, BorderLayout.SOUTH);

        chargerDonnees();

        btnNouveau.addActionListener(ev -> {
            table.clearSelection();
            viderFormulaire();
            champNom.requestFocus();
        });

        btnEnreg.addActionListener(ev -> enregistrer());

        btnSupprimer.addActionListener(ev -> supprimer());

        btnAnnuler.addActionListener(ev -> {
            table.clearSelection();
            viderFormulaire();
        });
    }

    private void enregistrer() {
        String nom  = champNom.getText().trim();
        String code = champCode.getText().trim();
        if (nom.isEmpty() || code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Le nom et le code sont obligatoires."); return;
        }
        try {
            if (idEnEdition == null) {
                Matiere m = new Matiere(nom, code);
                ctrl.ajouterMatiere(m);
            } else {
                Matiere m = new Matiere(idEnEdition, nom, code);
                ctrl.modifierMatiere(m);
            }
            JOptionPane.showMessageDialog(this, "Matière enregistrée !");
            chargerDonnees();
            viderFormulaire();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage());
        }
    }

    private void supprimer() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez une matière."); return; }
        int c = JOptionPane.showConfirmDialog(this, "Supprimer cette matière ?",
            "Confirmation", JOptionPane.YES_NO_OPTION);
        if (c != JOptionPane.YES_OPTION) return;
        try {
            ctrl.supprimerMatiere((Integer) modeleTable.getValueAt(row, 0));
            chargerDonnees();
            viderFormulaire();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage());
        }
    }

    private void remplirFormulaire() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        idEnEdition = (Integer) modeleTable.getValueAt(row, 0);
        champNom.setText(str(modeleTable.getValueAt(row, 1)));
        champCode.setText(str(modeleTable.getValueAt(row, 2)));
    }

    private void viderFormulaire() {
        idEnEdition = null;
        champNom.setText(""); champCode.setText("");
    }

    private void chargerDonnees() {
        modeleTable.setRowCount(0);
        try {
            for (Matiere m : ctrl.listerMatieres())
                modeleTable.addRow(new Object[]{m.getId(), m.getNom(), m.getCode()});
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur chargement : " + ex.getMessage());
        }
    }

    private JLabel label(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        return l;
    }

    private JButton btnStyle(String t, Color bg) {
        JButton b = new JButton(t);
        b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private String str(Object o) { return o == null ? "" : o.toString(); }
}
