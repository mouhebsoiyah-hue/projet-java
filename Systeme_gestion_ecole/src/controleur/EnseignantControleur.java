package controleur;

import dao.*;
import modele.*;
import java.util.List;

public class EnseignantControleur {
    private NoteDAO       noteDAO       = new NoteDAOImpl();
    private EtudiantDAO   etudiantDAO   = new EtudiantDAOImpl();
    private EnseignantDAO enseignantDAO = new EnseignantDAOImpl();

    public List<Matiere>  listerMesMatières(int idEnseignant)  throws Exception
    { return enseignantDAO.listerMatieres(idEnseignant); }

    public List<Etudiant> listerMesEtudiants(int idEnseignant) throws Exception
    { return etudiantDAO.trouverParEnseignant(idEnseignant); }

    public List<Note> consulterNotesEtudiantPourEnseignant(int idEtudiant, int idEnseignant) throws Exception
    { return noteDAO.trouverParEtudiantEtEnseignant(idEtudiant, idEnseignant); }

    public void attribuerNote(Note n)throws Exception { noteDAO.inserer(n); }
    public void modifierNote(Note n)throws Exception { noteDAO.modifier(n); }
    public void supprimerNote(int id)throws Exception { noteDAO.supprimer(id); }
}
