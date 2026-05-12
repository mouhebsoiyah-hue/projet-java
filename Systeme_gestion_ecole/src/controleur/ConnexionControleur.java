package controleur;

import dao.UtilisateurDAO;
import dao.UtilisateurDAOImpl;
import modele.Utilisateur;

public class ConnexionControleur {
    private UtilisateurDAO utilisateurDAO = new UtilisateurDAOImpl();

    public Utilisateur authentifier(String nomUtilisateur, String motDePasse) throws Exception {
        return utilisateurDAO.authentifier(nomUtilisateur, motDePasse);
    }
}
