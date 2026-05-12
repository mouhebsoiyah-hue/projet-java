package dao;

import modele.Utilisateur;

public interface UtilisateurDAO {
 
    Utilisateur authentifier(String nomUtilisateur, String motDePasse) throws Exception;
}
