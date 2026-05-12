package vue;

import controleur.AdminControleur;
import modele.Etudiant;
import modele.Matiere;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PanneauGestionEtudiants extends JPanel {

    private JTable             table;
    private DefaultTableModel  modeleTable;
    private AdminControleur    ctrl = new AdminControleur();

    // Champs de saisie dans le formulaire du bas
    private JTextField champUsername  = new JTextField(12);
    private JTextField champMdp       = new JPasswordField(12);
    private JTextField champPrenom    = new JTextField(10);
    private JTextField champNom       = new JTextField(10);
    private JTextField champEmail     = new JTextField(14);
    private JTextField champTel       = new JTextField(10);

    private static final String[] COLONNES = {"ID", "Username", "Prénom", "Nom", "Email", "Téléphone"};
    // ID de la ligne en cours d'édition (null = nouvelle)
    private Integer idEnEdition = null;

    public PanneauGestionEtudiants() {
        setLayout(new BorderLayout(5, 5));

        // ======== Tableau ========
        modeleTable = new DefaultTableModel(COLONNES, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(modeleTable);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Sélection → remplir le formulaire
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) remplirFormulaire();
        });

        // ======== Formulaire du bas ========
        JPanel formPanel = new JPanel(new BorderLayout(5, 5));
        formPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(100, 130, 200)),
            "Informations étudiant", 0, 0,
            new Font("SansSerif", Font.BOLD, 12), new Color(40, 80, 160)));

        JPanel champs = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        champs.add(label("Username :")); champs.add(champUsername);
        champs.add(label("Mot de passe :")); champs.add(champMdp);
        champs.add(label("Prénom :"));   champs.add(champPrenom);
        champs.add(label("Nom :"));      champs.add(champNom);
        champs.add(label("Email :"));    champs.add(champEmail);
        champs.add(label("Téléphone :")); champs.add(champTel);
        formPanel.add(champs, BorderLayout.CENTER);

        // Boutons
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
        JButton btnNouveau    = btnStyle("Nouveau",           new Color(0, 130, 0));
        JButton btnEnreg      = btnStyle("Enregistrer",       new Color(40, 80, 160));
        JButton btnSupprimer  = btnStyle("Supprimer",         new Color(180, 30, 30));
        JButton btnAnnuler    = btnStyle("Annuler",           new Color(120, 120, 120));
        JButton btnAffectation = btnStyle("Affecter Matières",new Color(150, 80, 0));
        boutons.add(btnNouveau); boutons.add(btnEnreg);
        boutons.add(btnSupprimer); boutons.add(btnAnnuler); boutons.add(btnAffectation);
        formPanel.add(boutons, BorderLayout.SOUTH);

        add(formPanel, BorderLayout.SOUTH);

        chargerDonnees();
        viderFormulaire();

        // ---- Actions ----

        btnNouveau.addActionListener(ev -> {
            table.clearSelection();
            viderFormulaire();
            idEnEdition = null;
            champUsername.requestFocus();
        });

        btnEnreg.addActionListener(ev -> enregistrer());

        btnSupprimer.addActionListener(ev -> supprimer());

        btnAnnuler.addActionListener(ev -> {
            table.clearSelection();
            viderFormulaire();
        });

        btnAffectation.addActionListener(ev -> {
            int row = table.getSelectedRow();
            if (row < 0 || idEnEdition == null) {
                JOptionPane.showMessageDialog(this, "Sélectionnez un étudiant existant.");
                return;
            }
            affecterMatieresDialog(idEnEdition, str(modeleTable.getValueAt(row, 1)));
        });
    }

    private void enregistrer() {
        String uname  = champUsername.getText().trim();
        String mdp    = ((JPasswordField)champMdp).getText().trim();
        String prenom = champPrenom.getText().trim();
        String nom    = champNom.getText().trim();
        String email  = champEmail.getText().trim();
        String tel    = champTel.getText().trim();

        if (uname.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Le username est obligatoire."); return;
        }

        try {
            if (idEnEdition == null) {
                // Nouveau
                if (mdp.isEmpty()) { JOptionPane.showMessageDialog(this, "Le mot de passe est obligatoire."); return; }
                Etudiant e = new Etudiant(uname, mdp, prenom, nom, email, tel);
                ctrl.ajouterEtudiant(e);
                idEnEdition = e.getId();
                // Proposer affectation matières
                affecterMatieresDialog(idEnEdition, uname);
            } else {
                // Modification
                Etudiant e = new Etudiant(idEnEdition, uname, "", prenom, nom, email, tel);
                ctrl.modifierEtudiant(e);
            }
            JOptionPane.showMessageDialog(this, "Étudiant enregistré avec succès !");
            chargerDonnees();
            viderFormulaire();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage());
        }
    }

    private void supprimer() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez un étudiant."); return; }
        int c = JOptionPane.showConfirmDialog(this, "Supprimer cet étudiant ?",
            "Confirmation", JOptionPane.YES_NO_OPTION);
        if (c != JOptionPane.YES_OPTION) return;
        try {
            ctrl.supprimerEtudiant((Integer) modeleTable.getValueAt(row, 0));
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
        champUsername.setText(str(modeleTable.getValueAt(row, 1)));
        champMdp.setText("");
        champPrenom.setText(str(modeleTable.getValueAt(row, 2)));
        champNom.setText(str(modeleTable.getValueAt(row, 3)));
        champEmail.setText(str(modeleTable.getValueAt(row, 4)));
        champTel.setText(str(modeleTable.getValueAt(row, 5)));
    }

    private void viderFormulaire() {
        idEnEdition = null;
        champUsername.setText(""); champMdp.setText("");
        champPrenom.setText(""); champNom.setText("");
        champEmail.setText(""); champTel.setText("");
    }

    private void affecterMatieresDialog(int idEtudiant, String nomEtudiant) {
        try {
            List<Matiere> toutes    = ctrl.listerMatieres();
            List<Matiere> affectees = ctrl.listerMatieresEtudiant(idEtudiant);
            if (toutes.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Aucune matière disponible. Créez des matières d'abord."); return;
            }
            JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
            panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
            JCheckBox[] cases = new JCheckBox[toutes.size()];
            for (int i = 0; i < toutes.size(); i++) {
                Matiere m = toutes.get(i);
                boolean deja = affectees.stream().anyMatch(a -> a.getId() == m.getId());
                cases[i] = new JCheckBox(m.toString(), deja);
                panel.add(cases[i]);
            }
            JScrollPane scroll = new JScrollPane(panel);
            scroll.setPreferredSize(new Dimension(300, Math.min(300, toutes.size() * 28 + 20)));
            int res = JOptionPane.showConfirmDialog(this, scroll,
                "Matières pour : " + nomEtudiant,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (res != JOptionPane.OK_OPTION) return;
            for (int i = 0; i < toutes.size(); i++) {
                Matiere m    = toutes.get(i);
                boolean etait = affectees.stream().anyMatch(a -> a.getId() == m.getId());
                boolean coche = cases[i].isSelected();
                if (coche && !etait)  ctrl.affecterMatiereEtudiant(idEtudiant, m.getId());
                if (!coche && etait)  ctrl.retirerMatiereEtudiant(idEtudiant, m.getId());
            }
            JOptionPane.showMessageDialog(this, "Affectations mises à jour !");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage());
        }
    }

    private void chargerDonnees() {
        modeleTable.setRowCount(0);
        try {
            for (Etudiant e : ctrl.listerEtudiants())
                modeleTable.addRow(new Object[]{e.getId(), e.getNomUtilisateur(),
                    e.getPrenom(), e.getNom(), e.getEmail(), e.getTelephone()});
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
