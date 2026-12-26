package dao;
import util.DatabaseManager;
import java.sql.*;
import java.util.*;
import model.*;

public class ReferenceDAO  {
    public List<Batiment> batiments() throws SQLException {
        List<Batiment> liste = new ArrayList<>();
        try (Connection cnx = DatabaseManager.getConnection();
             PreparedStatement p = cnx.prepareStatement("SELECT id,nom FROM Batiment ORDER BY nom");
             ResultSet rs = p.executeQuery()) {
            while (rs.next()) liste.add(new Batiment(rs.getInt("id"),rs.getString("nom")));
        }
        return liste;
    }
    public List<TypeSalle> types() throws SQLException {
        List<TypeSalle> liste = new ArrayList<>();
        try (Connection cnx = DatabaseManager.getConnection();
             PreparedStatement p = cnx.prepareStatement("SELECT id,nom FROM TypeSalle ORDER BY nom");
             ResultSet rs = p.executeQuery()) {
            while (rs.next()) liste.add(new TypeSalle(rs.getInt("id"),rs.getString("nom")));
        }
        return liste;
    }
}
