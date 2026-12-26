package util;
import java.sql.*;

// Même principe que DatabaseManager dans le TP Bibliothèque.
public class DatabaseManager {
    private static final String URL = "jdbc:mysql://localhost:3306/campusroom";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    private static Connection connection = null;

    private DatabaseManager() { }

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
            } catch (ClassNotFoundException e) {
                throw new SQLException("Pilote JDBC introuvable. Vérifiez le dossier lib.", e);
            }
        }
        return connection;
    }

    public static void closeConnection() {
        try {
            if (connection != null) {
                connection.close();
                connection = null;
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}
