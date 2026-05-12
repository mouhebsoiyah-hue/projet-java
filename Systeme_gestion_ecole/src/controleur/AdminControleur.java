package controleur;

import dao.*;
import modele.*;
import java.util.List;

public class AdminControleur {
    private EtudiantDAO   etudiantDAO   = new EtudiantDAOImpl();
    private EnseignantDAO enseignantDAO = new EnseignantDAOImpl();
    private MatiereDAO    matiereDAO    = new MatiereDAOImpl();

    public List<Etudiant>   listerEtudiants()throws Exception { return etudiantDAO.trouverTous(); }
    public void ajouterEtudiant(Etudiant e)throws Exception { etudiantDAO.inserer(e); }
    public void modifierEtudiant(Etudiant e)throws Exception { etudiantDAO.modifier(e); }
    public void supprimerEtudiant(int id)throws Exception { etudiantDAO.supprimer(id); }

    public List<Enseignant> listerEnseignants()throws Exception { return enseignantDAO.trouverTous(); }
    public void ajouterEnseignant(Enseignant e)throws Exception { enseignantDAO.inserer(e); }
    public void modifierEnseignant(Enseignant e)throws Exception { enseignantDAO.modifier(e); }
    public void supprimerEnseignant(int id)throws Exception { enseignantDAO.supprimer(id); }

    public List<Matiere>    listerMatieres()throws Exception { return matiereDAO.trouverToutes(); }
    public void ajouterMatiere(Matiere m)throws Exception { matiereDAO.inserer(m); }
    public void modifierMatiere(Matiere m)throws Exception { matiereDAO.modifier(m); }
    public void supprimerMatiere(int id)throws Exception { matiereDAO.supprimer(id); }

    public void affecterMatiereEnseignant(int idE, int idM)throws Exception { enseignantDAO.affecterMatiere(idE, idM); }
    public void retirerMatiereEnseignant(int idE, int idM)throws Exception { enseignantDAO.retirerMatiere(idE, idM); }
    public List<Matiere> listerMatieresEnseignant(int idE)throws Exception { return enseignantDAO.listerMatieres(idE); }

    public void affecterMatiereEtudiant(int idEt, int idM)throws Exception { etudiantDAO.affecterMatiere(idEt, idM); }
    public void retirerMatiereEtudiant(int idEt, int idM)throws Exception { etudiantDAO.retirerMatiere(idEt, idM); }
    public List<Matiere> listerMatieresEtudiant(int idEt)throws Exception { return etudiantDAO.listerMatieres(idEt); }
}
