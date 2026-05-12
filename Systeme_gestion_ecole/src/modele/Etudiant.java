package modele;

public class Etudiant extends Utilisateur {
    private String prenom;
    private String nom;
    private String email;
    private String telephone;

    public Etudiant() { super(); setRole("ETUDIANT"); }

    public Etudiant(int id, String nomUtilisateur, String motDePasse,
                    String prenom, String nom, String email, String telephone) {
        super(id, nomUtilisateur, motDePasse, "ETUDIANT");
        this.prenom = prenom; this.nom = nom;
        this.email = email;   this.telephone = telephone;
    }

    public Etudiant(String nomUtilisateur, String motDePasse,
                    String prenom, String nom, String email, String telephone) {
        super(nomUtilisateur, motDePasse, "ETUDIANT");
        this.prenom = prenom; this.nom = nom;
        this.email = email;   this.telephone = telephone;
    }

    public String getPrenom()              { return prenom; }
    public void   setPrenom(String p)      { this.prenom = p; }
    public String getNom()                 { return nom; }
    public void   setNom(String n)         { this.nom = n; }
    public String getEmail()               { return email; }
    public void   setEmail(String e)       { this.email = e; }
    public String getTelephone()           { return telephone; }
    public void   setTelephone(String t)   { this.telephone = t; }

    @Override
    public String toString() { return prenom + " " + nom + " (" + getNomUtilisateur() + ")"; }
}
