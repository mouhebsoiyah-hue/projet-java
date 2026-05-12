package modele;

public class Admin extends Utilisateur {
    public Admin() { super(); setRole("ADMIN"); }
    public Admin(int id, String nomUtilisateur, String motDePasse) {
        super(id, nomUtilisateur, motDePasse, "ADMIN");
    }
    public Admin(String nomUtilisateur, String motDePasse) {
        super(nomUtilisateur, motDePasse, "ADMIN");
    }
    @Override
    public String toString() { return "Administrateur : " + getNomUtilisateur(); }
}
