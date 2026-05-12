package modele;

public class Note {
    private int    id;
    private int    idEtudiant;
    private int    idMatiere;
    private int    idEnseignant;
    private double valeur;

    public Note() {}

    public Note(int idEtudiant, int idMatiere, int idEnseignant, double valeur) {
        this.idEtudiant   = idEtudiant;
        this.idMatiere    = idMatiere;
        this.idEnseignant = idEnseignant;
        this.valeur       = valeur;
    }

    public Note(int id, int idEtudiant, int idMatiere, int idEnseignant, double valeur) {
        this.id           = id;
        this.idEtudiant   = idEtudiant;
        this.idMatiere    = idMatiere;
        this.idEnseignant = idEnseignant;
        this.valeur       = valeur;
    }

    public int    getId()                         { return id; }
    public void   setId(int id)                   { this.id = id; }
    public int    getIdEtudiant()                 { return idEtudiant; }
    public void   setIdEtudiant(int v)            { this.idEtudiant = v; }
    public int    getIdMatiere()                  { return idMatiere; }
    public void   setIdMatiere(int v)             { this.idMatiere = v; }
    public int    getIdEnseignant()               { return idEnseignant; }
    public void   setIdEnseignant(int v)          { this.idEnseignant = v; }
    public double getValeur()                     { return valeur; }
    public void   setValeur(double valeur)        { this.valeur = valeur; }
}
