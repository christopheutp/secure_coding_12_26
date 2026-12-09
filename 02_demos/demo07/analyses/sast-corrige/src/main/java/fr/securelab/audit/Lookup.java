package fr.securelab.audit;
import java.sql.*;
public class Lookup {
    public boolean exists(Connection connection, String name) throws SQLException {
        // Le paramètre reste une donnée, séparée de la syntaxe SQL.
        String sql = "SELECT id FROM items WHERE name = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next();
            }
        }
    }
}
