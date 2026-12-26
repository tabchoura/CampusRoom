package util;
import java.sql.*;

public class TestConnexion {
    public static void main(String[] args) {
        try {
            Connection cnx = DatabaseManager.getConnection();
            System.out.println("Connexion à campusroom réussie !");
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        } finally {
            DatabaseManager.closeConnection();
        }
    }
}
