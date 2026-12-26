package dao;
import util.DatabaseManager;
import java.sql.*;
import java.sql.Date;
import java.util.*;
import model.Salle;

public class StatistiqueDAO  {
    private int compter(String sql) throws SQLException {
        try(Connection cnx=DatabaseManager.getConnection(); PreparedStatement p=cnx.prepareStatement(sql); ResultSet rs=p.executeQuery()){
            return rs.next()?rs.getInt(1):0;
        }
    }
    public int nombreSalles() throws SQLException { return compter("SELECT COUNT(*) FROM Salle"); }
    public int reservationsDuJour() throws SQLException {
        return compter("SELECT COUNT(*) FROM Reservation WHERE date_reservation=CURDATE()");
    }
    public List<Salle> sallesDisponibles(Date date,Time debut,Time fin) throws SQLException {
        String sql=SalleDAO.SELECT+" WHERE NOT EXISTS (SELECT 1 FROM Reservation r WHERE r.salle_code=s.code "
            +"AND r.date_reservation=? AND r.heure_debut<? AND r.heure_fin>?) ORDER BY s.code";
        List<Salle> liste=new ArrayList<>();
        try(Connection cnx=DatabaseManager.getConnection(); PreparedStatement p=cnx.prepareStatement(sql)) {
            p.setDate(1,date); p.setTime(2,fin); p.setTime(3,debut);
            try(ResultSet rs=p.executeQuery()) { while(rs.next()) liste.add(SalleDAO.lire(rs)); }
        }
        return liste;
    }
    // Chaque ligne : code salle, bâtiment, nombre de réservations, total de minutes.
    public List<Object[]> occupation(Date debut,Date fin,String salle,String enseignant) throws SQLException {
        String sql="SELECT s.code,b.nom,COUNT(r.id) AS nb,COALESCE(SUM(TIME_TO_SEC(TIMEDIFF(r.heure_fin,r.heure_debut))/60),0) AS minutes "
            +"FROM Salle s JOIN Batiment b ON s.batiment_id=b.id "
            +"LEFT JOIN Reservation r ON r.salle_code=s.code AND r.date_reservation BETWEEN ? AND ? "
            +"AND (?='' OR r.enseignant_matricule=?) WHERE (?='' OR s.code=?) "
            +"GROUP BY s.code,b.nom ORDER BY minutes DESC,s.code";
        List<Object[]> lignes=new ArrayList<>();
        try(Connection cnx=DatabaseManager.getConnection(); PreparedStatement p=cnx.prepareStatement(sql)) {
            p.setDate(1,debut); p.setDate(2,fin); p.setString(3,enseignant); p.setString(4,enseignant);
            p.setString(5,salle); p.setString(6,salle);
            try(ResultSet rs=p.executeQuery()) {
                while(rs.next()) {
                    int minutes=rs.getInt("minutes");
                    lignes.add(new Object[]{rs.getString("code"),rs.getString("nom"),rs.getInt("nb"),
                        String.format("%dh %02d",minutes/60,minutes%60)});
                }
            }
        }
        return lignes;
    }
}
