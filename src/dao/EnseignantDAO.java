package dao;
import util.DatabaseManager;
import java.sql.*;
import java.util.*;
import model.Enseignant;

public class EnseignantDAO  {
    public boolean ajouter(Enseignant e) throws SQLException {
        try (Connection cnx = DatabaseManager.getConnection(); PreparedStatement p = cnx.prepareStatement(
                "INSERT INTO Enseignant(matricule,nom,departement,email) VALUES (?,?,?,?)")) {
            p.setString(1,e.getMatricule()); p.setString(2,e.getNom()); p.setString(3,e.getDepartement()); p.setString(4,e.getEmail());
            return p.executeUpdate()>0;
        }
    }
    public boolean modifier(Enseignant e) throws SQLException {
        try (Connection cnx = DatabaseManager.getConnection(); PreparedStatement p = cnx.prepareStatement(
                "UPDATE Enseignant SET nom=?,departement=?,email=? WHERE matricule=?")) {
            p.setString(1,e.getNom()); p.setString(2,e.getDepartement()); p.setString(3,e.getEmail()); p.setString(4,e.getMatricule());
            return p.executeUpdate()>0;
        }
    }
    public boolean supprimer(String matricule) throws SQLException {
        try (Connection cnx = DatabaseManager.getConnection(); PreparedStatement p = cnx.prepareStatement("DELETE FROM Enseignant WHERE matricule=?")) {
            p.setString(1,matricule); return p.executeUpdate()>0;
        }
    }
    public List<Enseignant> trouverTous() throws SQLException { return rechercher("",""); }
    public List<Enseignant> rechercher(String nom,String departement) throws SQLException {
        List<Enseignant> liste = new ArrayList<>();
        try (Connection cnx = DatabaseManager.getConnection(); PreparedStatement p = cnx.prepareStatement(
                "SELECT matricule,nom,departement,email FROM Enseignant WHERE nom LIKE ? AND departement LIKE ? ORDER BY nom")) {
            p.setString(1,"%"+nom+"%"); p.setString(2,"%"+departement+"%");
            try (ResultSet rs = p.executeQuery()) {
                while(rs.next()) liste.add(new Enseignant(rs.getString("matricule"),rs.getString("nom"),rs.getString("departement"),rs.getString("email")));
            }
        }
        return liste;
    }
}
