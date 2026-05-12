package dao;

import modele.Enseignant;
import modele.Matiere;
import java.util.List;

public interface EnseignantDAO {
    List<Enseignant> trouverTous()throws Exception;
    Enseignant trouverParId(int id)throws Exception;
    void inserer(Enseignant e)throws Exception;
    void  modifier(Enseignant e)throws Exception;
    void supprimer(int id)throws Exception;
    void affecterMatiere(int idEnseignant, int idMatiere)throws Exception;
    void retirerMatiere(int idEnseignant, int idMatiere)throws Exception;
    List<Matiere>listerMatieres(int idEnseignant)throws Exception;
}
