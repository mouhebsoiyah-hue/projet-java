package dao;

import modele.Matiere;
import util.SingletonConnection;
import java.sql.*;
import java.util.*;

public class MatiereDAOImpl implements MatiereDAO {

    @Override
    public List<Matiere> trouverToutes() throws Exception {
        List<Matiere> liste = new ArrayList<>();
        try (Connection c = SingletonConnection.getInstance();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM matieres");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next())
                liste.add(new Matiere(rs.getInt("id"), rs.getString("nom"), rs.getString("code")));
        }
        return liste;
    }

    @Override
    public Matiere trouverParId(int id) throws Exception {
        try (Connection c = SingletonConnection.getInstance();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM matieres WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return new Matiere(rs.getInt("id"), rs.getString("nom"), rs.getString("code"));
            }
        }
        return null;
    }

    @Override
    public void inserer(Matiere m) throws Exception {
        try (Connection c = SingletonConnection.getInstance();
             PreparedStatement ps = c.prepareStatement(
                 "INSERT INTO matieres(nom,code) VALUES(?,?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getNom()); ps.setString(2, m.getCode()); ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) { if (k.next()) m.setId(k.getInt(1)); }
        }
    }

    @Override
    public void modifier(Matiere m) throws Exception {
        try (Connection c = SingletonConnection.getInstance();
             PreparedStatement ps = c.prepareStatement("UPDATE matieres SET nom=?,code=? WHERE id=?")) {
            ps.setString(1, m.getNom()); ps.setString(2, m.getCode()); ps.setInt(3, m.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void supprimer(int id) throws Exception {
        try (Connection c = SingletonConnection.getInstance();
             PreparedStatement ps = c.prepareStatement("DELETE FROM matieres WHERE id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        }
    }
}
