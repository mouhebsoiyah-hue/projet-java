package vue;

import controleur.ConnexionControleur;
import modele.*;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class FenetreConnexion extends JFrame {

    private JTextField     champUtilisateur = new JTextField(18);
    private JPasswordField champMotDePasse  = new JPasswordField(18);
    private JButton        boutonConnexion  = new JButton("Se connecter");

    public FenetreConnexion() {
        setTitle("Connexion – Système de Gestion d'École");
        setSize(420, 260);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // ---- Panneau principal ----
        JPanel main = new JPanel(new BorderLayout(0, 0));
        main.setBackground(new Color(245, 247, 250));

        // Titre
        JLabel titre = new JLabel("Connexion", SwingConstants.CENTER);
        titre.setFont(new Font("SansSerif", Font.BOLD, 22));
        titre.setForeground(new Color(40, 80, 160));
        titre.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));
        main.add(titre, BorderLayout.NORTH);

        // Formulaire
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(BorderFactory.createEmptyBorder(10, 40, 10, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        form.add(new JLabel("Utilisateur :"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(champUtilisateur, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        form.add(new JLabel("Mot de passe :"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(champMotDePasse, gbc);

        main.add(form, BorderLayout.CENTER);

        // Bouton
        boutonConnexion.setFont(new Font("SansSerif", Font.BOLD, 13));
        boutonConnexion.setBackground(new Color(40, 80, 160));
        boutonConnexion.setForeground(Color.WHITE);
        boutonConnexion.setFocusPainted(false);
        boutonConnexion.setBorderPainted(false);
        boutonConnexion.setPreferredSize(new Dimension(160, 36));
        boutonConnexion.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel sudPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        sudPanel.setOpaque(false);
        sudPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        sudPanel.add(boutonConnexion);
        main.add(sudPanel, BorderLayout.SOUTH);

        setContentPane(main);

        boutonConnexion.addActionListener(ev -> tenterConnexion());
        champMotDePasse.addActionListener(ev -> tenterConnexion());
        champUtilisateur.addActionListener(ev -> champMotDePasse.requestFocus());
    }

    private void tenterConnexion() {
        String username = champUtilisateur.getText().trim();
        String password = new String(champMotDePasse.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Veuillez remplir les deux champs.", "Champs manquants",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            ConnexionControleur ctrl = new ConnexionControleur();
            Utilisateur u = ctrl.authentifier(username, password);

            if (u != null) {
                dispose(); // ferme la fenêtre de connexion

                if (u instanceof Admin) {
                    new FenetreAdmin(this).setVisible(true);
                } else if (u instanceof Enseignant) {
                    new FenetreEnseignant((Enseignant) u, this).setVisible(true);
                } else if (u instanceof Etudiant) {
                    new FenetreEtudiant((Etudiant) u, this).setVisible(true);
                }
            } else {
                JOptionPane.showMessageDialog(this,
                    "Identifiants incorrects. Vérifiez votre nom d'utilisateur et mot de passe.",
                    "Échec de connexion", JOptionPane.ERROR_MESSAGE);
                champMotDePasse.setText("");
                champMotDePasse.requestFocus();
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Erreur de connexion à la base de données :\n" + ex.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
