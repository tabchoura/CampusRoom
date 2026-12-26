package model;

// Classe simple, comme Livre.java dans le TP.
public class TypeSalle {
    private int id;
    private String nom;

    public TypeSalle(int id, String nom) {
        this.id = id;
        this.nom = nom;
    }
    public int getId() { return id; }
    public String getNom() { return nom; }
    public void setId(int id) { this.id = id; }
    public void setNom(String nom) { this.nom = nom; }

    // Pour afficher le nom dans une JComboBox.
    public String toString() { return nom; }
}
