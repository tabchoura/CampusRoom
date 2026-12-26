package model;

public class Salle {
    private String code;
    private Batiment batiment;
    private int capacite;
    private TypeSalle type;

    public Salle(String code, Batiment batiment, int capacite, TypeSalle type) {
        this.code = code; this.batiment = batiment; this.capacite = capacite; this.type = type;
    }
    public String getCode() { return code; }
    public Batiment getBatiment() { return batiment; }
    public int getCapacite() { return capacite; }
    public TypeSalle getType() { return type; }
    public void setCode(String code) { this.code = code; }
    public void setBatiment(Batiment batiment) { this.batiment = batiment; }
    public void setCapacite(int capacite) { this.capacite = capacite; }
    public void setType(TypeSalle type) { this.type = type; }
    @Override public String toString() { return code + " — " + (batiment == null ? "" : batiment.getNom()); }
}
