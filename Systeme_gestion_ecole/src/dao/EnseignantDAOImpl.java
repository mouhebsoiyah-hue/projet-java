package dao;

import modele.Enseignant;
import modele.Matiere;
import util.SingletonConnection;
import java.sql.*;
import java.util.*;

public class EnseignantDAOImpl implements EnseignantDAO {

    private static final String SELECT_ALL =
        "SELECT u.id, u.username, u.password, e.prenom, e.nom, e.email, e.telephone " +
        "FROM utilisateurs u JOIN enseignants e ON e.id_utilisateur = u.id";

    private Enseignant map(ResultSet rs) throws SQLException {
        return new Enseignant(rs.getInt("id"), rs.getString("username"),
            rs.getString("password"), rs.getString("prenom"), rs.getString("nom"),
            rs.getString("email"), rs.getString("telephone"));
    }

    @Override
    public List<Enseignant> trouverTous() throws Exception {
        List<Enseignant> liste = new ArrayList<>();
        try (Connection c = SingletonConnection.getInstance();
             PreparedStatement ps = c.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) liste.add(map(rs));
        }
        return liste;
    }

    @Override
    public Enseignant trouverParId(int id) throws Exception {
        String sql = SELECT_ALL + " WHERE u.id=?";
        try (Connection c = SingletonConnection.getInstance();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return map(rs); }
        }
        return null;
    }

    @Override
    public void inserer(Enseignant ens) throws Exception {
        Connection c = SingletonConnection.getInstance();
        String sqlU = "INSERT INTO utilisateurs(username,password,role) VALUES(?,SHA2(?,256),'ENSEIGNANT')";
        try (PreparedStatement ps = c.prepareStatement(sqlU, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, ens.getNomUtilisateur());
            ps.setString(2, ens.getMotDePasse());
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) { if (k.next()) ens.setId(k.getInt(1)); }
        }
        String sqlE = "INSERT INTO enseignants(id_utilisateur,prenom,nom,email,telephone) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sqlE)) {
            ps.setInt(1, ens.getId()); ps.setString(2, ens.getPrenom());
            ps.setString(3, ens.getNom()); ps.setString(4, ens.getEmail());
            ps.setString(5, ens.getTelephone()); ps.executeUpdate();
        }
    }

    @Override
    public void modifier(Enseignant ens) throws Exception {
        Connection c = SingletonConnection.getInstance();
        try (PreparedStatement ps = c.prepareStatement("UPDATE utilisateurs SET username=? WHERE id=?")) {
            ps.setString(1, ens.getNomUtilisateur()); ps.setInt(2, ens.getId()); ps.executeUpdate();
        }
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE enseignants SET prenom=?,nom=?,email=?,telephone=? WHERE id_utilisateur=?")) {
            ps.setString(1, ens.getPrenom()); ps.setString(2, ens.getNom());
            ps.setString(3, ens.getEmail()); ps.setString(4, ens.getTelephone());
            ps.setInt(5, ens.getId()); ps.executeUpdate();
        }
    }

    @Override
    public void supprimer(int id) throws Exception {
        try (Connection c = SingletonConnection.getInstance();
             PreparedStatement ps = c.prepareStatement("DELETE FROM utilisateurs WHERE id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        }
    }

    @Override
    public void affecterMatiere(int idE, int idM) throws Exception {
        try (Connection c = SingletonConnection.getInstance();
             PreparedStatement ps = c.prepareStatement(
                 "INSERT IGNORE INTO enseignant_matieres(id_enseignant,id_matiere) VALUES(?,?)")) {
            ps.setInt(1, idE); ps.setInt(2, idM); ps.executeUpdate();
        }
    }

    @Override
    public void retirerMatiere(int idE, int idM) throws Exception {
        try (Connection c = SingletonConnection.getInstance();
             PreparedStatement ps = c.prepareStatement(
                 "DELETE FROM enseignant_matieres WHERE id_enseignant=? AND id_matiere=?")) {
            ps.setInt(1, idE); ps.setInt(2, idM); ps.executeUpdate();
        }
    }

    @Override
    public List<Matiere> listerMatieres(int idE) throws Exception {
        List<Matiere> liste = new ArrayList<>();
        String sql = "SELECT m.id,m.nom,m.code FROM matieres m " +
                     "JOIN enseignant_matieres em ON em.id_matiere=m.id WHERE em.id_enseignant=?";
        try (Connection c = SingletonConnection.getInstance();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idE);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    liste.add(new Matiere(rs.getInt("id"), rs.getString("nom"), rs.getString("code")));
            }
        }
        return liste;
    }
}
