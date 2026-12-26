package dao;
import util.DatabaseManager;
import java.sql.*;
import java.util.*;
import model.*;

public class SalleDAO  {
    static final String SELECT = "SELECT s.code,s.capacite,b.id AS bid,b.nom AS batiment,t.id AS tid,t.nom AS type_salle "
        + "FROM Salle s JOIN Batiment b ON s.batiment_id=b.id JOIN TypeSalle t ON s.type_id=t.id";
    static Salle lire(ResultSet rs) throws SQLException {
        return new Salle(rs.getString("code"),new Batiment(rs.getInt("bid"),rs.getString("batiment")),
            rs.getInt("capacite"),new TypeSalle(rs.getInt("tid"),rs.getString("type_salle")));
    }
    public boolean ajouter(Salle salle) throws SQLException {
        String sql = "INSERT INTO Salle(code,batiment_id,capacite,type_id) VALUES (?,?,?,?)";
        try (Connection cnx = DatabaseManager.getConnection(); PreparedStatement p = cnx.prepareStatement(sql)) {
            p.setString(1,salle.getCode()); p.setInt(2,salle.getBatiment().getId());
            p.setInt(3,salle.getCapacite()); p.setInt(4,salle.getType().getId());
            return p.executeUpdate()>0;
        }
    }
    public boolean modifier(Salle salle) throws SQLException {
        String sql = "UPDATE Salle SET batiment_id=?,capacite=?,type_id=? WHERE code=?";
        try (Connection cnx = DatabaseManager.getConnection(); PreparedStatement p = cnx.prepareStatement(sql)) {
            p.setInt(1,salle.getBatiment().getId()); p.setInt(2,salle.getCapacite());
            p.setInt(3,salle.getType().getId()); p.setString(4,salle.getCode());
            return p.executeUpdate()>0;
        }
    }
    public boolean supprimer(String code) throws SQLException {
        try (Connection cnx = DatabaseManager.getConnection(); PreparedStatement p = cnx.prepareStatement("DELETE FROM Salle WHERE code=?")) {
            p.setString(1,code); return p.executeUpdate()>0;
        }
    }
    public List<Salle> trouverTous() throws SQLException {
        return rechercher("", 0, "", "");
    }

    public List<Salle> rechercher(String code, int capaciteMin, String batiment, String type)
            throws SQLException {
        String sql = SELECT + " WHERE s.code LIKE ? AND s.capacite >= ? "
                + "AND b.nom LIKE ? AND t.nom LIKE ? ORDER BY s.code";
        List<Salle> liste = new ArrayList<>();
        try (Connection cnx = DatabaseManager.getConnection();
             PreparedStatement p = cnx.prepareStatement(sql)) {
            p.setString(1, "%" + code + "%");
            p.setInt(2, capaciteMin);
            p.setString(3, "%" + batiment + "%");
            p.setString(4, "%" + type + "%");
            try (ResultSet rs = p.executeQuery()) {
                while (rs.next()) liste.add(lire(rs));
            }
        }
        return liste;
    }
}
