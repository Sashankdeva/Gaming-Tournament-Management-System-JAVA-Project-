import java.sql.*;
import com.tournament.util.DatabaseConnection;

public class FixDB {
    public static void main(String[] args) throws Exception {
        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement()) {

            stmt.executeUpdate("DELETE FROM team_players");
            stmt.executeUpdate("DELETE FROM players");
            System.out.println("Legacy players cleared!");

            ResultSet rs = stmt.executeQuery("SELECT * FROM users");
            System.out.println("--- USERS ---");
            while (rs.next()) {
                System.out.println("User ID=" + rs.getInt("id") + " Username=" + rs.getString("username"));
            }
        }
    }
}
