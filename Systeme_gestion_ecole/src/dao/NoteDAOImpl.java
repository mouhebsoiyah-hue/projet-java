package dao;

import modele.Note;
import util.SingletonConnection;
import java.sql.*;
import java.util.*;

public class NoteDAOImpl implements NoteDAO {

    @Override
    public List<Note> trouverParEtudiant(int idEtudiant) throws Exception {
        List<Note> notes = new ArrayList<>();
        try (Connection c = SingletonConnection.getInstance();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM notes WHERE id_etudiant=?")) {
            ps.setInt(1, idEtudiant);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    notes.add(new Note(rs.getInt("id"), rs.getInt("id_etudiant"),
                        rs.getInt("id_matiere"), rs.getInt("id_enseignant"), rs.getDouble("valeur")));
            }
        }
        return notes;
    }

    @Override
    public List<Note> trouverParEtudiantEtEnseignant(int idEtudiant, int idEnseignant) throws Exception {
        List<Note> notes = new ArrayList<>();
        String sql = "SELECT n.* FROM notes n " +
                     "JOIN enseignant_matieres em ON em.id_matiere=n.id_matiere " +
                     "WHERE n.id_etudiant=? AND em.id_enseignant=?";
        try (Connection c = SingletonConnection.getInstance();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idEtudiant); ps.setInt(2, idEnseignant);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    notes.add(new Note(rs.getInt("id"), rs.getInt("id_etudiant"),
                        rs.getInt("id_matiere"), rs.getInt("id_enseignant"), rs.getDouble("valeur")));
            }
        }
        return notes;
    }

    @Override
    public void inserer(Note n) throws Exception {
        String sql = "INSERT INTO notes(id_etudiant,id_matiere,id_enseignant,valeur) VALUES(?,?,?,?)";
        try (Connection c = SingletonConnection.getInstance();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, n.getIdEtudiant()); ps.setInt(2, n.getIdMatiere());
            ps.setInt(3, n.getIdEnseignant()); ps.setDouble(4, n.getValeur());
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) { if (k.next()) n.setId(k.getInt(1)); }
        }
    }

    @Override
    public void modifier(Note n) throws Exception {
        String sql = "UPDATE notes SET id_etudiant=?,id_matiere=?,id_enseignant=?,valeur=? WHERE id=?";
        try (Connection c = SingletonConnection.getInstance();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, n.getIdEtudiant()); ps.setInt(2, n.getIdMatiere());
            ps.setInt(3, n.getIdEnseignant()); ps.setDouble(4, n.getValeur());
            ps.setInt(5, n.getId()); ps.executeUpdate();
        }
    }

    @Override
    public void supprimer(int id) throws Exception {
        try (Connection c = SingletonConnection.getInstance();
             PreparedStatement ps = c.prepareStatement("DELETE FROM notes WHERE id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        }
    }
}
