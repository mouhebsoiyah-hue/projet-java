package controleur;

import dao.*;
import modele.*;
import java.util.List;

public class EtudiantControleur {
    private NoteDAO    noteDAO    = new NoteDAOImpl();
    private MatiereDAO matiereDAO = new MatiereDAOImpl();
    private EtudiantDAO etudiantDAO = new EtudiantDAOImpl();

    public List<Note>    consulterMesNotes(int idEtudiant) throws Exception
    { return noteDAO.trouverParEtudiant(idEtudiant); }

    public List<Matiere> listerMesMatières(int idEtudiant) throws Exception
    { return etudiantDAO.listerMatieres(idEtudiant); }
}
