package model;
import java.sql.Date;
import java.sql.Time;

public class Reservation {
    private int id;
    private Salle salle;
    private Enseignant enseignant;
    private Date date;
    private Time heureDebut, heureFin;
    public Reservation(int id, Salle salle, Enseignant enseignant, Date date, Time heureDebut, Time heureFin) {
        this.id = id; this.salle = salle; this.enseignant = enseignant;
        this.date = date; this.heureDebut = heureDebut; this.heureFin = heureFin;
    }
    public int getId() { return id; }
    public Salle getSalle() { return salle; }
    public Enseignant getEnseignant() { return enseignant; }
    public Date getDate() { return date; }
    public Time getHeureDebut() { return heureDebut; }
    public Time getHeureFin() { return heureFin; }
    public void setId(int id) { this.id = id; }
    public void setSalle(Salle salle) { this.salle = salle; }
    public void setEnseignant(Enseignant enseignant) { this.enseignant = enseignant; }
    public void setDate(Date date) { this.date = date; }
    public void setHeureDebut(Time heureDebut) { this.heureDebut = heureDebut; }
    public void setHeureFin(Time heureFin) { this.heureFin = heureFin; }
}
