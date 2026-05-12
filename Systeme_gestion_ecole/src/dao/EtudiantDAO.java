package dao;

import modele.Etudiant;
import modele.Matiere;
import java.util.List;

public interface EtudiantDAO {
    List<Etudiant> trouverTous() throws Exception;
    Etudiant trouverParId(int id) throws Exception;
    void inserer(Etudiant e) throws Exception;
    void modifier(Etudiant e)  throws Exception;
    void supprimer(int id) throws Exception;
    void affecterMatiere(int idEtudiant, int idMatiere) throws Exception;
    void retirerMatiere(int idEtudiant, int idMatiere) throws Exception;
    List<Matiere> listerMatieres(int idEtudiant) throws Exception;
    List<Etudiant> trouverParEnseignant(int idEnseignant) throws Exception;
}
