package dao;

import modele.Note;
import java.util.List;

public interface NoteDAO {
    List<Note> trouverParEtudiant(int idEtudiant) throws Exception;
    List<Note> trouverParEtudiantEtEnseignant(int idEtudiant, int idEnseignant)  throws Exception;
    void inserer(Note note) throws Exception;
    void modifier(Note note) throws Exception;
    void supprimer(int id) throws Exception;
}
