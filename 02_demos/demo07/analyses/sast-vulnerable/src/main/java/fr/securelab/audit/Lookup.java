package fr.securelab.audit;
import java.sql.*;
public class Lookup {
    public boolean exists(Connection connection, String name) throws SQLException {
        // Une donnée externe ne doit pas devenir une partie de la syntaxe SQL.
        String sql = "SELECT id FROM items WHERE name = '" + name + "'";
        try (Statement statement = connection.createStatement();
             ResultSet rows = statement.executeQuery(sql)) {
            return rows.next();
        }
    }
}
