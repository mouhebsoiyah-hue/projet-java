package vue;

import controleur.EtudiantControleur;
import dao.EnseignantDAOImpl;
import dao.MatiereDAOImpl;
import modele.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class FenetreEtudiant extends JFrame {
    private EtudiantControleur ctrl = new EtudiantControleur();
    private Etudiant            etudiantConnecte;
    private FenetreConnexion    fenetreConnexion;

    public FenetreEtudiant(Etudiant etudiant, FenetreConnexion fc) {
        this.etudiantConnecte = etudiant;
        this.fenetreConnexion = fc;
        setTitle("Interface Étudiant – " + etudiant.getPrenom() + " " + etudiant.getNom());
        setSize(760, 520);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Mes Matières", creerPanneauMatieres());
        onglets.addTab("Mes Notes",    creerPanneauNotes());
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

    private JPanel creerPanneauMatieres() {
        JPanel panel = new JPanel(new BorderLayout());
        DefaultTableModel m = new DefaultTableModel(new Object[]{"Nom de la Matière", "Code"}, 0);
        JTable table = new JTable(m);
        table.setEnabled(false);
        table.setRowHeight(26);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        try {
            for (Matiere mat : ctrl.listerMesMatières(etudiantConnecte.getId()))
                m.addRow(new Object[]{mat.getNom(), mat.getCode()});
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage()); }
        return panel;
    }

    private JPanel creerPanneauNotes() {
        JPanel panel = new JPanel(new BorderLayout(0, 5));

        // Colonnes lisibles : Nom matière, Nom enseignant, Note
        DefaultTableModel m = new DefaultTableModel(
            new Object[]{"Matière", "Code", "Enseignant", "Note /20"}, 0);
        JTable table = new JTable(m);
        table.setEnabled(false);
        table.setRowHeight(26);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));

        // Colorer les notes (rouge < 10, vert >= 10)
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(
                    JTable tbl, Object val, boolean sel, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(tbl, val, sel, focus, row, col);
                if (col == 3 && val != null) {
                    try {
                        double note = Double.parseDouble(val.toString());
                        if (!sel) setForeground(note >= 10 ? new Color(0, 120, 0) : new Color(180, 0, 0));
                        setFont(new Font("SansSerif", Font.BOLD, 13));
                    } catch (NumberFormatException e) { setForeground(Color.BLACK); }
                } else {
                    if (!sel) setForeground(Color.BLACK);
                    setFont(new Font("SansSerif", Font.PLAIN, 13));
                }
                return this;
            }
        });

        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        // Statistiques
        JPanel statPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 6));
        statPanel.setBackground(new Color(240, 245, 255));
        JLabel lblMoyenne  = new JLabel("Moyenne : --");
        JLabel lblNbNotes  = new JLabel("Nombre de notes : 0");
        JLabel lblMeilleure = new JLabel("Meilleure note : --");
        for (JLabel l : new JLabel[]{lblMoyenne, lblNbNotes, lblMeilleure}) {
            l.setFont(new Font("SansSerif", Font.BOLD, 13));
            statPanel.add(l);
        }
        panel.add(statPanel, BorderLayout.SOUTH);

        // Charger les notes avec résolution des noms
        try {
            // Préparer les maps id->nom pour matières et enseignants
            java.util.Map<Integer, Matiere>    matieres    = new java.util.HashMap<>();
            java.util.Map<Integer, Enseignant> enseignants = new java.util.HashMap<>();
            for (Matiere mat : new MatiereDAOImpl().trouverToutes())
                matieres.put(mat.getId(), mat);
            for (Enseignant ens : new EnseignantDAOImpl().trouverTous())
                enseignants.put(ens.getId(), ens);

            List<Note> notes = ctrl.consulterMesNotes(etudiantConnecte.getId());
            double somme = 0;
            double meilleure = Double.MIN_VALUE;
            for (Note n : notes) {
                Matiere    mat = matieres.get(n.getIdMatiere());
                Enseignant ens = enseignants.get(n.getIdEnseignant());
                String nomMat = mat != null ? mat.getNom() : "Matière " + n.getIdMatiere();
                String codeMat = mat != null ? mat.getCode() : "";
                String nomEns = ens != null ? ens.getPrenom() + " " + ens.getNom() : "Enseignant " + n.getIdEnseignant();
                m.addRow(new Object[]{nomMat, codeMat, nomEns, n.getValeur()});
                somme += n.getValeur();
                if (n.getValeur() > meilleure) meilleure = n.getValeur();
            }

            if (!notes.isEmpty()) {
                double moy = somme / notes.size();
                lblMoyenne.setText(String.format("Moyenne : %.2f / 20", moy));
                lblMoyenne.setForeground(moy >= 10 ? new Color(0, 120, 0) : new Color(180, 0, 0));
                lblNbNotes.setText("Nombre de notes : " + notes.size());
                lblMeilleure.setText(String.format("Meilleure note : %.2f / 20", meilleure));
            } else {
                lblMoyenne.setText("Aucune note disponible.");
                lblNbNotes.setText("");
                lblMeilleure.setText("");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur chargement notes : " + ex.getMessage());
        }

        return panel;
    }
}
