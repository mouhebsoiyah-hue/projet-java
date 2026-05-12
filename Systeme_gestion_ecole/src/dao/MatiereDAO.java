package dao;

import modele.Matiere;
import java.util.List;

public interface MatiereDAO {
    List<Matiere> trouverToutes() throws Exception;
    Matiere trouverParId(int id) throws Exception;
    void inserer(Matiere m) throws Exception;
    void modifier(Matiere m) throws Exception;
    void supprimer(int id) throws Exception;
}
