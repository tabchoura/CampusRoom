package model;

public class Enseignant {
    private String matricule, nom, departement, email;
    public Enseignant(String matricule, String nom, String departement, String email) {
        this.matricule = matricule; this.nom = nom; this.departement = departement; this.email = email;
    }
    public String getMatricule() { return matricule; }
    public String getNom() { return nom; }
    public String getDepartement() { return departement; }
    public String getEmail() { return email; }
    public void setMatricule(String matricule) { this.matricule = matricule; }
    public void setNom(String nom) { this.nom = nom; }
    public void setDepartement(String departement) { this.departement = departement; }
    public void setEmail(String email) { this.email = email; }
    @Override public String toString() { return nom + " (" + matricule + ")"; }
}
