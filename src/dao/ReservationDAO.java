package dao;
import java.sql.*;
import java.sql.Date;
import java.util.*;
import model.*;
import util.DatabaseManager;

public class ReservationDAO  {
    private static final String SELECT = "SELECT r.id,r.date_reservation,r.heure_debut,r.heure_fin,"
        +"s.code,s.capacite,b.id AS bid,b.nom AS batiment,t.id AS tid,t.nom AS type_salle,"
        +"e.matricule,e.nom AS enseignant_nom,e.departement,e.email "
        +"FROM Reservation r JOIN Salle s ON r.salle_code=s.code "
        +"JOIN Batiment b ON s.batiment_id=b.id JOIN TypeSalle t ON s.type_id=t.id "
        +"JOIN Enseignant e ON r.enseignant_matricule=e.matricule";
    private Reservation lire(ResultSet rs) throws SQLException {
        return new Reservation(rs.getInt("id"),SalleDAO.lire(rs),
            new Enseignant(rs.getString("matricule"),rs.getString("enseignant_nom"),rs.getString("departement"),rs.getString("email")),
            rs.getDate("date_reservation"),rs.getTime("heure_debut"),rs.getTime("heure_fin"));
    }
    private List<Reservation> lireListe(PreparedStatement p) throws SQLException {
        List<Reservation> liste = new ArrayList<>();
        try (ResultSet rs = p.executeQuery()) { while(rs.next()) liste.add(lire(rs)); }
        return liste;
    }
    public List<Reservation> trouverTous() throws SQLException {
        try (Connection cnx=DatabaseManager.getConnection(); PreparedStatement p=cnx.prepareStatement(
                SELECT+" ORDER BY r.date_reservation,r.heure_debut,r.id")) {
            return lireListe(p);
        }
    }
    public List<Reservation> rechercher(Date debut,Date fin,String salle,String enseignant) throws SQLException {
        String sql=SELECT+" WHERE r.date_reservation BETWEEN ? AND ? AND (?='' OR r.salle_code=?) "
            +"AND (?='' OR r.enseignant_matricule=?) ORDER BY r.date_reservation,r.heure_debut,r.id";
        try (Connection cnx=DatabaseManager.getConnection(); PreparedStatement p=cnx.prepareStatement(sql)) {
            p.setDate(1,debut); p.setDate(2,fin); p.setString(3,salle); p.setString(4,salle);
            p.setString(5,enseignant); p.setString(6,enseignant);
            return lireListe(p);
        }
    }
    public List<Reservation> prochaines() throws SQLException {
        try (Connection cnx=DatabaseManager.getConnection(); PreparedStatement p=cnx.prepareStatement(
                SELECT+" WHERE r.date_reservation>CURDATE() OR (r.date_reservation=CURDATE() AND r.heure_debut>=CURTIME())"
                    +" ORDER BY r.date_reservation,r.heure_debut,r.id LIMIT 20")) {
            return lireListe(p);
        }
    }
    public boolean ajouter(Reservation r) throws SQLException { return enregistrer(r,false); }
    public boolean modifier(Reservation r) throws SQLException { return enregistrer(r,true); }

    // Une transaction pour verrouiller la salle, vérifier puis écrire.
    // Deux réservations simultanées de la même salle ne peuvent pas contourner ce contrôle.
    private boolean enregistrer(Reservation r,boolean modifier) throws SQLException {
        if (!r.getHeureFin().after(r.getHeureDebut()))
            throw new IllegalArgumentException("L’heure de fin doit être après l’heure de début.");
        if (r.getSalle()==null || r.getEnseignant()==null || r.getDate()==null)
            throw new IllegalArgumentException("Salle, enseignant et date obligatoires.");
        try (Connection cnx=DatabaseManager.getConnection()) {
            cnx.setAutoCommit(false);
            try {
                try (PreparedStatement p=cnx.prepareStatement("SELECT code FROM Salle WHERE code=? FOR UPDATE")) {
                    p.setString(1,r.getSalle().getCode());
                    try (ResultSet rs=p.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Salle introuvable.");
                    }
                }
                // Le test de chevauchement utilise des inégalités strictes :
                // deux créneaux consécutifs (10h-12h, 12h-14h) sont autorisés.
                String conflit="SELECT id FROM Reservation WHERE salle_code=? AND date_reservation=? "
                    +"AND heure_debut < ? AND heure_fin > ? AND id <> ? LIMIT 1 FOR UPDATE";
                try (PreparedStatement p=cnx.prepareStatement(conflit)) {
                    p.setString(1,r.getSalle().getCode()); p.setDate(2,r.getDate());
                    p.setTime(3,r.getHeureFin()); p.setTime(4,r.getHeureDebut());
                    p.setInt(5,modifier?r.getId():0);
                    try (ResultSet rs=p.executeQuery()) {
                        if (rs.next()) throw new SQLException("Conflit horaire : cette salle est déjà réservée sur ce créneau.");
                    }
                }
                String sql=modifier
                    ?"UPDATE Reservation SET salle_code=?,enseignant_matricule=?,date_reservation=?,heure_debut=?,heure_fin=? WHERE id=?"
                    :"INSERT INTO Reservation(salle_code,enseignant_matricule,date_reservation,heure_debut,heure_fin) VALUES(?,?,?,?,?)";
                boolean ok;
                try (PreparedStatement p=cnx.prepareStatement(sql)) {
                    p.setString(1,r.getSalle().getCode()); p.setString(2,r.getEnseignant().getMatricule());
                    p.setDate(3,r.getDate()); p.setTime(4,r.getHeureDebut()); p.setTime(5,r.getHeureFin());
                    if(modifier) p.setInt(6,r.getId());
                    ok=p.executeUpdate()>0;
                }
                cnx.commit();
                return ok;
            } catch (SQLException | RuntimeException e) {
                try { cnx.rollback(); } catch(SQLException retour) { e.addSuppressed(retour); }
                throw e;
            }
        }
    }
    public boolean supprimer(int id) throws SQLException {
        try (Connection cnx=DatabaseManager.getConnection(); PreparedStatement p=cnx.prepareStatement("DELETE FROM Reservation WHERE id=?")) {
            p.setInt(1,id); return p.executeUpdate()>0;
        }
    }
}
