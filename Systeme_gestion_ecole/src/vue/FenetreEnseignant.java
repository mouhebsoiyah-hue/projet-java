package vue;

import controleur.EnseignantControleur;
import modele.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class FenetreEnseignant extends JFrame {
    private EnseignantControleur ctrl = new EnseignantControleur();
    private Enseignant            enseignantConnecte;
    private FenetreConnexion      fenetreConnexion;

    public FenetreEnseignant(Enseignant enseignant, FenetreConnexion fc) {
        this.enseignantConnecte = enseignant;
        this.fenetreConnexion   = fc;
        setTitle("Interface Enseignant – " + enseignant.getPrenom() + " " + enseignant.getNom());
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Mes Étudiants", creerPanneauEtudiants());
        onglets.addTab("Mes Matières",  creerPanneauMatieres());
        onglets.addTab("Gestion des Notes", creerPanneauNotes());
        add(onglets, BorderLayout.CENTER);

        // ---- Bouton déconnexion ----
        JButton btnExit = new JButton("⬅  Déconnexion");
        btnExit.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnExit.setBackground(new Color(180, 30, 30));
        btnExit.setForeground(Color.WHITE);
        btnExit.setFocusPainted(false); btnExit.setBorderPainted(false);
        btnExit.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnExit.addActionListener(ev -> retourConnexion());

        JPanel barreInf = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        barreInf.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));
        barreInf.add(btnExit);
        add(barreInf, BorderLayout.SOUTH);

        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent e) { retourConnexion(); }
        });
    }

    private void retourConnexion() {
        dispose();
        new FenetreConnexion().setVisible(true);
    }

    private JPanel creerPanneauEtudiants() {
        JPanel panel = new JPanel(new BorderLayout());
        DefaultTableModel m = new DefaultTableModel(
            new Object[]{"ID", "Prénom", "Nom", "Email", "Téléphone"}, 0);
        JTable table = new JTable(m);
        table.setEnabled(false);
        table.setRowHeight(24);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        try {
            for (Etudiant e : ctrl.listerMesEtudiants(enseignantConnecte.getId()))
                m.addRow(new Object[]{e.getId(), e.getPrenom(), e.getNom(), e.getEmail(), e.getTelephone()});
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage()); }
        return panel;
    }

    private JPanel creerPanneauMatieres() {
        JPanel panel = new JPanel(new BorderLayout());
        DefaultTableModel m = new DefaultTableModel(new Object[]{"ID", "Nom", "Code"}, 0);
        JTable table = new JTable(m);
        table.setEnabled(false);
        table.setRowHeight(24);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        try {
            for (Matiere mat : ctrl.listerMesMatières(enseignantConnecte.getId()))
                m.addRow(new Object[]{mat.getId(), mat.getNom(), mat.getCode()});
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage()); }
        return panel;
    }

    private JPanel creerPanneauNotes() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        // Charger les listes filtrées
        List<Etudiant> mesEtudiants;
        List<Matiere>  mesMatieres;
        try {
            mesEtudiants = ctrl.listerMesEtudiants(enseignantConnecte.getId());
            mesMatieres  = ctrl.listerMesMatières(enseignantConnecte.getId());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur chargement : " + ex.getMessage());
            return panel;
        }

        if (mesEtudiants.isEmpty() || mesMatieres.isEmpty()) {
            JLabel msg = new JLabel("<html><center><br><b>Aucun étudiant ou matière affecté(e).</b><br>" +
                "Contactez l'administrateur pour les affectations.</center></html>", SwingConstants.CENTER);
            msg.setForeground(new Color(180, 30, 30));
            msg.setFont(new Font("SansSerif", Font.PLAIN, 14));
            panel.add(msg, BorderLayout.CENTER);
            return panel;
        }

        DefaultComboBoxModel<Etudiant> modelEt  = new DefaultComboBoxModel<>();
        DefaultComboBoxModel<Matiere>  modelMat = new DefaultComboBoxModel<>();
        for (Etudiant e : mesEtudiants) modelEt.addElement(e);
        for (Matiere m : mesMatieres)   modelMat.addElement(m);

        JComboBox<Etudiant> comboEt  = new JComboBox<>(modelEt);
        JComboBox<Matiere>  comboMat = new JComboBox<>(modelMat);
        JTextField          champVal = new JTextField(6);
        JButton btnAjouter     = btnStyle("Ajouter Note",  new Color(0, 130, 0));
        JButton btnSupprimer   = btnStyle("Supprimer",     new Color(180, 30, 30));
        JButton btnSauvegarder = btnStyle("Enregistrer",   new Color(40, 80, 160));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        top.add(new JLabel("Étudiant :"));  top.add(comboEt);
        top.add(new JLabel("  Matière :")); top.add(comboMat);
        top.add(new JLabel("  Note /20 :")); top.add(champVal);
        top.add(btnAjouter); top.add(btnSupprimer); top.add(btnSauvegarder);
        panel.add(top, BorderLayout.NORTH);

        // Tableau de notes avec colonnes claires (noms au lieu d'IDs)
        DefaultTableModel modNotes = new DefaultTableModel(
            new Object[]{"ID Note", "Étudiant", "Matière", "Enseignant", "Note /20"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 4; }
        };
        JTable tableNotes = new JTable(modNotes);
        tableNotes.setRowHeight(24);
        tableNotes.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        // Colonne ID masquée visuellement mais présente
        tableNotes.getColumnModel().getColumn(0).setMinWidth(0);
        tableNotes.getColumnModel().getColumn(0).setMaxWidth(60);
        panel.add(new JScrollPane(tableNotes), BorderLayout.CENTER);

        // Map id_matiere -> Matiere pour résolution des noms
        java.util.Map<Integer, String> nomsMatieres = new java.util.HashMap<>();
        for (Matiere m : mesMatieres) nomsMatieres.put(m.getId(), m.getNom() + " [" + m.getCode() + "]");

        // Charger notes de l'étudiant sélectionné
        Runnable chargerNotes = () -> {
            Etudiant sel = (Etudiant) comboEt.getSelectedItem();
            if (sel == null) return;
            modNotes.setRowCount(0);
            try {
                List<Note> notes = ctrl.consulterNotesEtudiantPourEnseignant(
                    sel.getId(), enseignantConnecte.getId());
                for (Note n : notes) {
                    String nomMat = nomsMatieres.getOrDefault(n.getIdMatiere(), "Matière " + n.getIdMatiere());
                    modNotes.addRow(new Object[]{
                        n.getId(),
                        sel.getPrenom() + " " + sel.getNom(),
                        nomMat,
                        enseignantConnecte.getPrenom() + " " + enseignantConnecte.getNom(),
                        n.getValeur()
                    });
                }
            } catch (Exception ex) { JOptionPane.showMessageDialog(panel, "Erreur : " + ex.getMessage()); }
        };

        comboEt.addActionListener(ev -> chargerNotes.run());
        chargerNotes.run();

        // Ajouter note
        btnAjouter.addActionListener(ev -> {
            Etudiant et  = (Etudiant) comboEt.getSelectedItem();
            Matiere  mat = (Matiere)  comboMat.getSelectedItem();
            if (et == null || mat == null) return;
            try {
                double val = Double.parseDouble(champVal.getText().trim());
                if (val < 0 || val > 20) { JOptionPane.showMessageDialog(panel, "Note entre 0 et 20."); return; }
                Note n = new Note(et.getId(), mat.getId(), enseignantConnecte.getId(), val);
                ctrl.attribuerNote(n);
                JOptionPane.showMessageDialog(panel, "Note ajoutée !");
                champVal.setText("");
                chargerNotes.run();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(panel, "Valeur numérique invalide.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(panel, "Erreur : " + ex.getMessage());
            }
        });

        // Supprimer note
        btnSupprimer.addActionListener(ev -> {
            int row = tableNotes.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(panel, "Sélectionnez une note."); return; }
            Object idObj = modNotes.getValueAt(row, 0);
            if (idObj == null) { modNotes.removeRow(row); return; }
            try {
                ctrl.supprimerNote((Integer) idObj);
                chargerNotes.run();
            } catch (Exception ex) { JOptionPane.showMessageDialog(panel, "Erreur : " + ex.getMessage()); }
        });

        // Enregistrer modifications (valeurs éditées directement dans la colonne)
        btnSauvegarder.addActionListener(ev -> {
            try {
                for (int i = 0; i < modNotes.getRowCount(); i++) {
                    Object idObj = modNotes.getValueAt(i, 0);
                    if (idObj == null) continue;
                    Etudiant et  = (Etudiant) comboEt.getSelectedItem();
                    Matiere  mat = (Matiere)  comboMat.getSelectedItem();
                    double val   = Double.parseDouble(modNotes.getValueAt(i, 4).toString());
                    Note n = new Note((Integer)idObj,
                        et != null ? et.getId() : 0,
                        mat != null ? mat.getId() : 0,
                        enseignantConnecte.getId(), val);
                    ctrl.modifierNote(n);
                }
                JOptionPane.showMessageDialog(panel, "Notes enregistrées !");
                chargerNotes.run();
            } catch (Exception ex) { JOptionPane.showMessageDialog(panel, "Erreur : " + ex.getMessage()); }
        });

        return panel;
    }

    private JButton btnStyle(String t, Color bg) {
        JButton b = new JButton(t);
        b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
}
