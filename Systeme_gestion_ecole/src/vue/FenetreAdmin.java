package vue;

import javax.swing.*;
import java.awt.*;

public class FenetreAdmin extends JFrame {
    private FenetreConnexion fenetreConnexion;

    public FenetreAdmin(FenetreConnexion fenetreConnexion) {
        this.fenetreConnexion = fenetreConnexion;
        setTitle("Interface Administrateur");
        setSize(950, 620);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);

        // ---- Onglets ----
        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Gestion des Étudiants",  new PanneauGestionEtudiants());
        onglets.addTab("Gestion des Enseignants", new PanneauGestionEnseignants());
        onglets.addTab("Gestion des Matières",    new PanneauGestionMatieres());
        add(onglets, BorderLayout.CENTER);

        // ---- Barre du bas avec bouton Exit ----
        JButton btnExit = new JButton("⬅  Déconnexion");
        btnExit.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnExit.setBackground(new Color(180, 30, 30));
        btnExit.setForeground(Color.WHITE);
        btnExit.setFocusPainted(false);
        btnExit.setBorderPainted(false);
        btnExit.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnExit.addActionListener(ev -> retourConnexion());

        JPanel barreInf = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        barreInf.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));
        barreInf.add(btnExit);
        add(barreInf, BorderLayout.SOUTH);

        // Fermeture fenêtre = retour connexion
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent e) { retourConnexion(); }
        });
    }

    private void retourConnexion() {
        dispose();
        fenetreConnexion = new FenetreConnexion();
        fenetreConnexion.setVisible(true);
    }
}
