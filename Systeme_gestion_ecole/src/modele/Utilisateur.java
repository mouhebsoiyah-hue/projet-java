package modele;

public class Utilisateur {
    private int    id;
    private String nomUtilisateur;
    private String motDePasse;
    private String role;

    public Utilisateur() {}

    public Utilisateur(int id, String nomUtilisateur, String motDePasse, String role) {
        this.id             = id;
        this.nomUtilisateur = nomUtilisateur;
        this.motDePasse     = motDePasse;
        this.role           = role;
    }

    public Utilisateur(String nomUtilisateur, String motDePasse, String role) {
        this.nomUtilisateur = nomUtilisateur;
        this.motDePasse     = motDePasse;
        this.role           = role;
    }

    public int    getId()                        { return id; }
    public void   setId(int id)                  { this.id = id; }
    public String getNomUtilisateur()            { return nomUtilisateur; }
    public void   setNomUtilisateur(String n)    { this.nomUtilisateur = n; }
    public String getMotDePasse()                { return motDePasse; }
    public void   setMotDePasse(String m)        { this.motDePasse = m; }
    public String getRole()                      { return role; }
    public void   setRole(String role)           { this.role = role; }

    @Override
    public String toString() { return nomUtilisateur + " (" + role + ")"; }
}
