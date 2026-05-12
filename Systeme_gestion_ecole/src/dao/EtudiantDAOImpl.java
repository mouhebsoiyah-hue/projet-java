package dao;

import modele.Etudiant;
import modele.Matiere;
import util.SingletonConnection;
import java.sql.*;
import java.util.*;

public class EtudiantDAOImpl implements EtudiantDAO {

    private static final String SELECT_ALL =
        "SELECT u.id, u.username, u.password, et.prenom, et.nom, et.email, et.telephone " +
        "FROM utilisateurs u JOIN etudiants et ON et.id_utilisateur = u.id";

    private Etudiant map(ResultSet rs) throws SQLException {
        return new Etudiant(rs.getInt("id"), rs.getString("username"),
            rs.getString("password"), rs.getString("prenom"), rs.getString("nom"),
            rs.getString("email"), rs.getString("telephone"));
    }

    @Override
    public List<Etudiant> trouverTous() throws Exception {
        List<Etudiant> liste = new ArrayList<>();
        try (Connection c = SingletonConnection.getInstance();
             PreparedStatement ps = c.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) liste.add(map(rs));
        }
        return liste;
    }

    @Override
    public Etudiant trouverParId(int id) throws Exception {
        String sql = SELECT_ALL + " WHERE u.id=?";
        try (Connection c = SingletonConnection.getInstance();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return map(rs); }
        }
        return null;
    }

    @Override
    public void inserer(Etudiant et) throws Exception {
        Connection c = SingletonConnection.getInstance();
        String sqlU = "INSERT INTO utilisateurs(username,password,role) VALUES(?,SHA2(?,256),'ETUDIANT')";
        try (PreparedStatement ps = c.prepareStatement(sqlU, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, et.getNomUtilisateur()); ps.setString(2, et.getMotDePasse());
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) { if (k.next()) et.setId(k.getInt(1)); }
        }
        String sqlE = "INSERT INTO etudiants(id_utilisateur,prenom,nom,email,telephone) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sqlE)) {
            ps.setInt(1, et.getId()); ps.setString(2, et.getPrenom());
            ps.setString(3, et.getNom()); ps.setString(4, et.getEmail());
            ps.setString(5, et.getTelephone()); ps.executeUpdate();
        }
    }

    @Override
    public void modifier(Etudiant et) throws Exception {
        Connection c = SingletonConnection.getInstance();
        try (PreparedStatement ps = c.prepareStatement("UPDATE utilisateurs SET username=? WHERE id=?")) {
            ps.setString(1, et.getNomUtilisateur()); ps.setInt(2, et.getId()); ps.executeUpdate();
        }
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE etudiants SET prenom=?,nom=?,email=?,telephone=? WHERE id_utilisateur=?")) {
            ps.setString(1, et.getPrenom()); ps.setString(2, et.getNom());
            ps.setString(3, et.getEmail()); ps.setString(4, et.getTelephone());
            ps.setInt(5, et.getId()); ps.executeUpdate();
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
    public void affecterMatiere(int idEt, int idM) throws Exception {
        try (Connection c = SingletonConnection.getInstance();
             PreparedStatement ps = c.prepareStatement(
                 "INSERT IGNORE INTO etudiant_matieres(id_etudiant,id_matiere) VALUES(?,?)")) {
            ps.setInt(1, idEt); ps.setInt(2, idM); ps.executeUpdate();
        }
    }

    @Override
    public void retirerMatiere(int idEt, int idM) throws Exception {
        try (Connection c = SingletonConnection.getInstance();
             PreparedStatement ps = c.prepareStatement(
                 "DELETE FROM etudiant_matieres WHERE id_etudiant=? AND id_matiere=?")) {
            ps.setInt(1, idEt); ps.setInt(2, idM); ps.executeUpdate();
        }
    }

    @Override
    public List<Matiere> listerMatieres(int idEt) throws Exception {
        List<Matiere> liste = new ArrayList<>();
        String sql = "SELECT m.id,m.nom,m.code FROM matieres m " +
                     "JOIN etudiant_matieres em ON em.id_matiere=m.id WHERE em.id_etudiant=?";
        try (Connection c = SingletonConnection.getInstance();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idEt);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    liste.add(new Matiere(rs.getInt("id"), rs.getString("nom"), rs.getString("code")));
            }
        }
        return liste;
    }

    @Override
    public List<Etudiant> trouverParEnseignant(int idEns) throws Exception {
        List<Etudiant> liste = new ArrayList<>();
        String sql = "SELECT DISTINCT u.id, u.username, u.password, et.prenom, et.nom, et.email, et.telephone " +
                     "FROM utilisateurs u JOIN etudiants et ON et.id_utilisateur=u.id " +
                     "JOIN etudiant_matieres etm ON etm.id_etudiant=u.id " +
                     "JOIN enseignant_matieres enm ON enm.id_matiere=etm.id_matiere " +
                     "WHERE enm.id_enseignant=?";
        try (Connection c = SingletonConnection.getInstance();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idEns);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) liste.add(map(rs)); }
        }
        return liste;
    }
}
