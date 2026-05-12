package dao;

import modele.*;
import util.SingletonConnection;
import java.sql.*;

public class UtilisateurDAOImpl implements UtilisateurDAO {

    @Override
    public Utilisateur authentifier(String nomUtilisateur, String motDePasse) throws Exception {
        Connection conn = SingletonConnection.getInstance();

        String sql = "SELECT id, username, password, role FROM utilisateurs " +
                     "WHERE username = ? AND password = SHA2(?, 256)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nomUtilisateur);
            ps.setString(2, motDePasse);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null; 

                int    id       = rs.getInt("id");
                String uname    = rs.getString("username");
                String pwd      = rs.getString("password");
                String role     = rs.getString("role");

                switch (role) {
                    case "ADMIN":
                        return new Admin(id, uname, pwd);

                    case "ENSEIGNANT": {
                        String sql2 = "SELECT prenom, nom, email, telephone FROM enseignants " +
                                      "WHERE id_utilisateur = ?";
                        try (PreparedStatement ps2 = conn.prepareStatement(sql2)) {
                            ps2.setInt(1, id);
                            try (ResultSet rs2 = ps2.executeQuery()) {
                                if (rs2.next()) {
                                    return new Enseignant(id, uname, pwd,
                                        rs2.getString("prenom"), rs2.getString("nom"),
                                        rs2.getString("email"), rs2.getString("telephone"));
                                }
                            }
                        }
                        break;
                    }

                    case "ETUDIANT": {
                        String sql2 = "SELECT prenom, nom, email, telephone FROM etudiants " +
                                      "WHERE id_utilisateur = ?";
                        try (PreparedStatement ps2 = conn.prepareStatement(sql2)) {
                            ps2.setInt(1, id);
                            try (ResultSet rs2 = ps2.executeQuery()) {
                                if (rs2.next()) {
                                    return new Etudiant(id, uname, pwd,
                                        rs2.getString("prenom"), rs2.getString("nom"),
                                        rs2.getString("email"), rs2.getString("telephone"));
                                }
                            }
                        }
                        break;
                    }
                }
            }
        }
        return null;
    }
}
